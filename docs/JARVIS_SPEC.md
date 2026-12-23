# J.A.R.V.I.S. — Specifica funzionale completa

Questo documento definisce il risultato atteso. È una specifica di sviluppo e collaudo: una voce è "completata" solo quando è implementata, testata sul dispositivo e documentata. La presenza di una schermata o di una classe non prova che una funzione sia operativa.

## 1. Identità e obiettivo
- Nome visualizzato: J.A.R.V.I.S.
- Application ID stabile: `it.jarvis.mobile`.
- Dispositivo primario di riferimento: Motorola G05 con Android 15.
- Linguaggio e piattaforma: Kotlin, Android SDK, Jetpack Compose; componenti Android nativi quando necessari.
- Lingua primaria: italiano.
- Stile conversazionale: assistente educato, competente, conciso; rivolgersi all'utente come "Signor Beneduce" quando appropriato.
- Obiettivo: assistente personale Android con interfaccia HUD, interazione vocale, automazioni consentite dal sistema e launcher Home opzionale.
- Priorità: affidabilità, sicurezza, funzionamento locale/offline, consumi contenuti, accessibilità e assenza di perdita dei dati.

## 2. Principi non negoziabili
1. Nessuna funzione deve essere mostrata come attiva se è solo un mockup.
2. Ogni azione deve avere stato, risultato e gestione degli errori visibili.
3. Nessun permesso deve essere richiesto senza spiegare a cosa serve.
4. Le funzioni offline devono funzionare senza account o server; eventuali funzioni online devono essere opzionali e dichiarate.
5. Le preferenze e i dati locali devono sopravvivere alla chiusura e al riavvio dell'app.
6. Nessun comando pericoloso o irreversibile deve essere eseguito senza conferma esplicita.
7. Le API Android pubbliche e i ruoli autorizzati sono l'unica base per controllare il dispositivo. Non aggirare sandbox, permessi o policy.
8. Se Android, il produttore o il modello non consentono una funzione, mostrare il limite e proporre un'alternativa lecita.
9. Evitare servizi persistenti inutili, consumo eccessivo di batteria, surriscaldamento e uso continuo del microfono non autorizzato.
10. Tutte le schermate devono essere utilizzabili su display mobile, con testo leggibile, aree touch adeguate e supporto alle dimensioni dinamiche.

## 3. Interfaccia HUD
- Tema principale nero/blu, dettagli ciano e luminosità controllata.
- Home con nucleo centrale animato, effetti di luce e movimento fluidi, senza compromettere prestazioni o autonomia.
- Nucleo con stati distinguibili: inattivo, pronto, ascolto, elaborazione, risposta, errore e modalità offline.
- Animazioni rispettose di "riduci movimento" e delle preferenze di accessibilità.
- Pannelli compatti per stato voce, connettività, modalità locale, batteria e attività recente.
- Feedback audio/visivo discreto; possibilità di disattivare suoni ed effetti.
- Layout adattivo a orientamento, risoluzione e dimensioni del Motorola G05.
- Nessun pulsante puramente decorativo: ogni controllo deve eseguire un'azione reale o risultare chiaramente disabilitato.

## 4. Launcher Home Android
- L'app deve poter dichiarare un'attività compatibile con il ruolo HOME e permettere all'utente di selezionarla dalle impostazioni Android come launcher predefinito.
- Non sostituire la Home senza consenso esplicito; fornire istruzioni per tornare al launcher precedente.
- Schermata Home con orologio, data, ricerca, collegamenti configurabili e stato assistente.
- App drawer con elenco delle applicazioni installate che Android consente di rendere visibili.
- Ricerca applicazioni e apertura tramite intent standard.
- Preferiti modificabili, ordine personalizzabile e rimozione semplice.
- Pagine o sezioni organizzabili senza creare icone duplicate.
- Gestione corretta dei pacchetti non lanciabili, delle app disinstallate e delle icone mancanti.
- Widget e scorciatoie solo tramite API Android supportate.
- Comportamento coerente con tasto Home, indietro, panoramica/Recenti e gesture di sistema.
- Non nascondere le funzioni di emergenza o le impostazioni di sistema.

## 5. Assistente vocale
### 5.1 Input
- Pulsante microfono visibile e attivabile dall'utente.
- Richiesta del permesso RECORD_AUDIO solo quando serve.
- Indicatore inequivocabile quando il microfono è in uso.
- Riconoscimento vocale italiano con motore offline quando disponibile sul dispositivo.
- Se il motore offline non è installato o non supporta l'italiano, comunicarlo e non fingere il riconoscimento offline.
- Alternativa tramite tastiera e comandi rapidi.
- Gestione di silenzio, rumore, interruzione, timeout, permesso negato e motore non disponibile.

### 5.2 Output
- Sintesi vocale italiana, preferibilmente con voce installata localmente.
- Selezione e test della voce, velocità e volume.
- Possibilità di interrompere la risposta e di usare solo testo.
- Nessun audio riprodotto inaspettatamente.

### 5.3 Dialogo
- Comprendere richieste e comandi supportati, mantenendo il contesto della sessione.
- Distinguere una domanda informativa da un'azione sul dispositivo.
- Chiedere chiarimenti quando il comando è ambiguo.
- Confermare prima di chiamate, messaggi, eliminazioni, invii, acquisti o altre azioni sensibili.
- Risposte in italiano, con tono professionale e senza inventare esiti.
- Cronologia locale consultabile e cancellabile dall'utente.

## 6. Parola di attivazione "Ehi Jarvis"
- Progettare un modulo wake-word separato, attivabile/disattivabile nelle impostazioni.
- Obiettivo: rilevamento locale della frase "Ehi Jarvis", senza inviare audio a server.
- Misurare consumo CPU, RAM e batteria, falsi positivi e falsi negativi.
- Non dichiarare disponibilità in background se Android o il produttore la impediscono.
- Usare un foreground service solo quando consentito, con notifica persistente e consenso dell'utente.
- Spiegare che Android può limitare microfono e servizi in background, soprattutto a schermo spento o dopo riavvio.
- Fornire sempre un pulsante manuale alternativo.
- Non registrare o conservare audio grezzo senza consenso esplicito.

## 7. Overlay e accesso rapido
- Microfono flottante opzionale, spostabile e ridimensionabile entro limiti sicuri.
- Richiedere il permesso "Mostra sopra altre app" solo dopo spiegazione e scelta dell'utente.
- Interruttore per mostrare/nascondere overlay e scelta di posizione.
- Overlay non deve coprire pulsanti di sistema, tastiera, notifiche o controlli essenziali.
- Chiusura immediata, gestione dei permessi revocati e ripristino dopo crash.
- Se l'overlay non è consentito, offrire notifica/quick settings shortcut o collegamento standard, ove supportato.

## 8. Comandi Android
Implementare solo tramite API pubbliche, intent, ruoli e permessi validi. Catalogo iniziale:
- Aprire app installate e schermate Android supportate.
- Aprire impostazioni Wi-Fi, Bluetooth, rete, display, suono, batteria e accessibilità.
- Leggere data e ora e impostare timer/promemoria locali.
- Controllare riproduzione multimediale tramite API e sessioni autorizzate.
- Regolare volume nei limiti consentiti.
- Gestire torcia tramite CameraManager, se disponibile e autorizzata.
- Aprire navigazione, mappe, browser e altre app tramite intent.
- Preparare chiamate e SMS tramite intent; invio diretto solo se l'app possiede ruolo e permessi legittimi e l'utente ha confermato.
- Wi-Fi e Bluetooth: su versioni recenti Android molte modifiche dirette sono limitate; usare pannelli/impostazioni di sistema quando richiesto.
- Non promettere controllo universale di GPS, dati mobili, modalità aereo, chiamate, SMS o impostazioni protette.
- Per ogni comando: validazione, conferma quando necessaria, esito, timeout e messaggio d'errore.

## 9. Memoria e dati locali
- Preferenze persistenti con DataStore.
- Database Room per cronologia, promemoria e dati strutturati quando necessario.
- Schema versionato e migrazioni testate.
- Dati minimizzati: conservare solo ciò che serve.
- Impostazioni per consultare, esportare e cancellare cronologia e memoria.
- Proteggere dati sensibili con Android Keystore e cifratura appropriata se vengono memorizzati.
- Nessuna password o chiave segreta hardcoded nel codice o nel repository.
- Backup solo con comportamento chiaro e configurabile; non includere segreti.
- Gestire spazio insufficiente, database corrotto, migrazione fallita e ripristino.

## 10. Modalità offline e online
- Funzioni principali di interfaccia, preferenze, comandi locali e sintesi/riconoscimento supportati devono poter funzionare senza rete.
- Stato offline/online sempre visibile quando rilevante.
- Nessun invio di audio o cronologia a servizi esterni senza consenso esplicito.
- Eventuali moduli online devono essere separati, documentati e disattivabili.
- Non incorporare chiavi API nel client Android. Per servizi esterni usare un backend sicuro e configurazione separata; l'app deve restare utilizzabile nelle funzioni locali senza backend.
- Nessun account obbligatorio per l'esperienza locale.

## 11. Architettura e qualità del codice
- Separazione tra UI, dominio, dati e integrazioni Android.
- ViewModel e StateFlow per stato osservabile; repository per persistenza.
- Gestione lifecycle corretta per microfono, TTS, overlay e launcher.
- Coroutines per operazioni asincrone; nessun lavoro bloccante sul main thread.
- Dependency injection solo se giustificata dalla dimensione del progetto.
- Logging utile in debug, senza audio, token o dati personali nei log di produzione.
- Gestione centralizzata degli errori e degli stati di permesso.
- Test unitari per logica, test strumentali per componenti Android e test UI per flussi principali.
- Dipendenze aggiornate e compatibili; controllare licenze e vulnerabilità.

## 12. Sicurezza e privacy
- Principio del minimo privilegio.
- Spiegare e richiedere i permessi al momento dell'uso.
- Nessun ascolto nascosto, sorveglianza, registrazione o invio non dichiarato.
- Nessuna esecuzione di comandi arbitrari ricevuti da testo o rete.
- Convalidare input e intent; impedire injection e azioni non autorizzate.
- Conferma per azioni con conseguenze esterne.
- Possibilità di disattivare microfono, wake word e overlay.
- Privacy policy chiara se in futuro vengono introdotti servizi remoti.

## 13. Accessibilità e usabilità
- Supporto TalkBack e descrizioni semantiche per pulsanti/icone.
- Contrasto sufficiente e dimensioni testo configurabili.
- Target touch adeguati, navigazione da tastiera dove applicabile.
- Non comunicare gli stati solo tramite colore.
- Rispetto delle impostazioni di animazione e font di sistema.
- Messaggi d'errore comprensibili e azioni di recupero.

## 14. Prestazioni e batteria
- Animazioni limitate e sospese quando l'app non è visibile, salvo funzioni esplicitamente autorizzate.
- Evitare polling continuo e wake lock non necessari.
- Misurare cold start, memoria, CPU, frame rendering e consumo batteria.
- Test su dispositivo reale Motorola G05 e non solo su emulatore.
- Gestire pressione memoria, rotazione, process death e ripristino stato.
- Nessun crash o blocco dell'interfaccia nei flussi principali.

## 15. Build, distribuzione e aggiornamenti
- Gradle Wrapper versionato nel repository; CI non deve dipendere da un Gradle installato implicitamente.
- Build debug e release separate.
- CI su push e pull request: compilazione, test, lint e caricamento APK debug solo se tutti i passaggi richiesti passano.
- Firma release sicura fuori dal repository tramite secrets; mai committare keystore o password.
- VersionCode incrementale e note di rilascio.
- APK pubblicato solo dopo build verde e test installazione/avvio.
- Conservare report dei test e log degli errori.
- Verificare installazione, aggiornamento sopra versione precedente e disinstallazione sul dispositivo di riferimento.

## 16. Piano di implementazione
1. Rendere riproducibile la build: Gradle Wrapper, CI, lint e test di base.
2. Strutturare moduli, tema, navigazione, stati e impostazioni.
3. Completare HUD e feedback accessibili.
4. Implementare launcher HOME, app drawer, ricerca e preferiti.
5. Implementare persistenza locale e cronologia.
6. Integrare TTS e input vocale con fallback e verifica offline.
7. Implementare catalogo comandi Android autorizzati.
8. Aggiungere overlay opzionale e permessi.
9. Prototipare wake word e misurare batteria/affidabilità prima di abilitarla come funzione stabile.
10. Eseguire test automatici e manuali sul Motorola G05 Android 15.
11. Correggere crash, regressioni e problemi di consumo.
12. Preparare release firmata e documentazione installazione/recupero.

## 17. Criteri di accettazione
- Build CI verde e riproducibile.
- APK generato e scaricabile come artifact; hash e versione documentati.
- Installazione e avvio verificati sul Motorola G05 Android 15.
- Home launcher selezionabile e ripristinabile.
- App drawer, ricerca e preferiti funzionanti.
- Preferenze e cronologia persistono dopo riavvio.
- Input vocale e TTS testati; modalità offline verificata senza rete, se il motore locale è disponibile.
- Ogni comando supportato produce l'azione corretta o un errore esplicito; nessun falso successo.
- Overlay e wake word sono opzionali, autorizzati e con fallback.
- Permessi revocati, process death, riavvio e assenza rete gestiti.
- Nessun segreto nel repository; lint e test passano.
- Le funzioni non disponibili sono elencate chiaramente come limitazioni, non spacciate per completate.

## 18. Stato iniziale verificato
La prima baseline contiene configurazione Gradle, manifest, una MainActivity Compose con HUD dimostrativo e workflow Android CI. La schermata corrente non implementa ancora launcher, riconoscimento vocale, TTS, memoria persistente, overlay, wake word o comandi Android. Il workflow deve essere controllato fino a conclusione e l'APK non va considerato verificato prima di un esito positivo e di un test sul dispositivo.
