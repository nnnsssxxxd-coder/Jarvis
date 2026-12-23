package it.jarvis.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisHome() }
    }
}

private val Night = Color(0xFF050B16)
private val Cyan = Color(0xFF39D9FF)
private val Blue = Color(0xFF176BCE)

@Composable
private fun JarvisHome() {
    var status by remember { mutableStateOf("SISTEMA INIZIALIZZATO") }
    val pulse by rememberInfiniteTransition(label = "core").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0B1C35), Night)))
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("J.A.R.V.I.S.", color = Cyan, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("JUST A RATHER VERY INTELLIGENT SYSTEM", color = Color(0xFF8DAFCB), fontSize = 9.sp)
                Spacer(Modifier.height(46.dp))
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .scale(pulse)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF1D9DDF), Color(0xFF103A70), Color.Transparent)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .size(112.dp)
                            .background(Brush.radialGradient(listOf(Color(0xFFB8F6FF), Blue, Color(0xFF071A36))), CircleShape)
                    )
                }
                Spacer(Modifier.height(34.dp))
                Text(status, color = Color(0xFFB6D7EC), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StatusTile("VOCE", "NON ATTIVA", Modifier.weight(1f))
                    StatusTile("MODALITÀ", "LOCALE", Modifier.weight(1f))
                }
                Spacer(Modifier.height(26.dp))
                Button(
                    onClick = { status = "MODULO VOCALE IN PREPARAZIONE" },
                    colors = ButtonDefaults.buttonColors(containerColor = Blue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("ATTIVA ASSISTENTE", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Prototipo iniziale • funzioni vocali e launcher in sviluppo",
                    color = Color(0xFF6F8CA7),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun StatusTile(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF10243B), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(title, color = Color(0xFF6E9AB9), fontSize = 10.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
