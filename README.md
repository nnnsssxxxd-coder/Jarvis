# J.A.R.V.I.S. — Independent Android Assistant

Nuova implementazione da zero del progetto Android.

## Identità
- Nome: J.A.R.V.I.S.
- Application ID: `it.jarvis.mobile`
- Dispositivo di riferimento: Motorola G05, Android 15
- Stack: Kotlin, Android SDK, Jetpack Compose
- Approccio: locale-first; nessun backend o account obbligatorio.

## Specifica completa

La specifica funzionale, tecnica, di sicurezza e di collaudo è in [docs/JARVIS_SPEC.md](docs/JARVIS_SPEC.md). Le funzioni elencate sono obiettivi: non sono da considerare implementate finché non superano i test indicati.

## Funzioni previste
- HUD blu/nero con nucleo animato.
- Launcher Android selezionabile come Home predefinita, app drawer, ricerca e preferiti.
- Assistente in italiano, input vocale e sintesi vocale.
- Attivazione “Ehi Jarvis”, se realizzabile nei limiti Android e con consumo accettabile.
- Memoria e preferenze locali.
- Accesso rapido al microfono/overlay, con permessi espliciti.
- Comandi del dispositivo tramite API Android pubbliche, autorizzazioni e conferme.

## Limiti tecnici dichiarati
Android limita l'uso del microfono da servizi in background e l'avvio di foreground service. Non si garantisce ascolto continuo in ogni stato del dispositivo. Le funzioni Wi-Fi, Bluetooth, chiamate e SMS dipendono da API, permessi, ruoli e policy Android.

## Stato attuale
Baseline Android nativa iniziale. La presenza dei sorgenti non equivale a una build o a un APK verificati. Ogni funzione sarà dichiarata completa solo dopo test.

## Roadmap
1. Baseline Gradle/Kotlin e build CI.
2. HUD, navigazione e impostazioni.
3. Launcher Home e app drawer.
4. Motore comandi locale e memoria persistente.
5. Speech-to-text e Text-to-speech offline, dove supportati.
6. Wake phrase sperimentale e misurazione consumi.
7. Test su Android 15 e APK verificato.
