package it.jarvis.mobile

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var status by mutableStateOf("SISTEMA PRONTO")
    private var transcript by mutableStateOf("")
    private var search by mutableStateOf("")
    private var showApps by mutableStateOf(false)
    private var apps by mutableStateOf(emptyList<LaunchableApp>())
    private var ttsReady = false
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        loadLaunchableApps()
        setContent {
            JarvisHome(
                status = status,
                transcript = transcript,
                search = search,
                showApps = showApps,
                apps = apps,
                onSearchChange = { search = it },
                onToggleApps = { showApps = !showApps },
                onLaunchApp = { launchApp(it) },
                onRequestHome = { requestHomeRole() },
                onListen = { beginListening() },
                onSpeak = { speak("Sono a sua disposizione, Signor Beneduce.") }
            )
        }
    }

    override fun onInit(result: Int) {
        ttsReady = result == TextToSpeech.SUCCESS
        if (ttsReady) {
            tts?.language = Locale.ITALIAN
        }
    }

    private fun loadLaunchableApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .map { LaunchableApp(it.loadLabel(packageManager).toString(), it.activityInfo.packageName) }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.ITALIAN) }
    }

    private fun launchApp(app: LaunchableApp) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            runCatching { startActivity(launchIntent) }
                .onSuccess { status = "APERTURA: ${app.label}" }
                .onFailure { status = "IMPOSSIBILE APRIRE ${app.label}" }
        } else status = "APP NON DISPONIBILE"
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                startActivity(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } else status = "JARVIS È GIÀ HOME O RUOLO NON DISPONIBILE"
        } else {
            startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
        }
    }

    private fun beginListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41)
            status = "AUTORIZZARE IL MICROFONO"
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status = "RICONOSCIMENTO VOCALE NON DISPONIBILE"
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(this)
        ) {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
        } else {
            status = "MOTORE VOCALE OFFLINE NON DISPONIBILE SU QUESTO DISPOSITIVO"
            return
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status = "IN ASCOLTO" }
            override fun onBeginningOfSpeech() { status = "TI ASCOLTO" }
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { status = "ELABORAZIONE" }
            override fun onError(error: Int) { status = "ASCOLTO TERMINATO (CODICE $error)" }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                transcript = text
                status = if (text.isBlank()) "NESSUN COMANDO RILEVATO" else "COMANDO RICEVUTO"
                handleCommand(text)
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "it-IT")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "it-IT")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { speechRecognizer?.startListening(request) }
            .onFailure { status = "AVVIO MICROFONO NON RIUSCITO" }
    }

    private fun handleCommand(raw: String) {
        val command = raw.trim().lowercase(Locale.ITALIAN)
        when {
            command.startsWith("apri ") -> {
                val requested = command.removePrefix("apri ").trim()
                val match = apps.firstOrNull { it.label.lowercase(Locale.ITALIAN).contains(requested) }
                if (match != null) launchApp(match) else speak("Non trovo l'applicazione richiesta.")
            }
            command.contains("che ore sono") -> speak("Sono le " + java.text.SimpleDateFormat("HH:mm", Locale.ITALIAN).format(java.util.Date()))
            command.contains("ciao") || command.contains("buongiorno") -> speak("Buongiorno, Signor Beneduce.")
            else -> speak("Comando ricevuto. Questa funzione non è ancora implementata.")
        }
    }

    private fun speak(message: String) {
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
        else status = "SINTESI VOCALE NON PRONTA"
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) beginListening()
        else if (requestCode == 41) status = "PERMESSO MICROFONO NEGATO"
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

private val Night = Color(0xFF050B16)
private val Cyan = Color(0xFF39D9FF)
private val Blue = Color(0xFF176BCE)

@Composable
private fun JarvisHome(
    status: String,
    transcript: String,
    search: String,
    showApps: Boolean,
    apps: List<LaunchableApp>,
    onSearchChange: (String) -> Unit,
    onToggleApps: () -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onRequestHome: () -> Unit,
    onListen: () -> Unit,
    onSpeak: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "core").animateFloat(
        initialValue = 0.94f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0B1C35), Night)))
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("J.A.R.V.I.S.", color = Cyan, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("JUST A RATHER VERY INTELLIGENT SYSTEM", color = Color(0xFF8DAFCB), fontSize = 9.sp)
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.size(150.dp).scale(pulse).background(
                        Brush.radialGradient(listOf(Color(0xFF1D9DDF), Color(0xFF103A70), Color.Transparent)),
                        CircleShape
                    ), contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(90.dp).background(
                        Brush.radialGradient(listOf(Color(0xFFB8F6FF), Blue, Color(0xFF071A36))), CircleShape
                    ))
                }
                Spacer(Modifier.height(18.dp))
                Text(status, color = Color(0xFFB6D7EC), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                if (transcript.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("«$transcript»", color = Color.White, fontSize = 13.sp)
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ActionButton("MICROFONO", onListen, Modifier.weight(1f))
                    ActionButton("RISPOSTA VOCALE", onSpeak, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ActionButton("APPLICAZIONI", onToggleApps, Modifier.weight(1f))
                    ActionButton("IMPOSTA COME HOME", onRequestHome, Modifier.weight(1f))
                }
                if (showApps) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = search, onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Cerca applicazione", color = Color.LightGray) }
                    )
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                        items(apps.filter { it.label.contains(search, ignoreCase = true) }) { app ->
                            Button(
                                onClick = { onLaunchApp(app) },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10243B))
                            ) { Text(app.label, color = Color.White) }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Assistente locale • le funzioni non disponibili sono segnalate", color = Color(0xFF6F8CA7), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick, modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Blue),
        shape = RoundedCornerShape(13.dp)
    ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
}
