# Stato implementazione J.A.R.V.I.S.

Aggiornato insieme alla prima tranche di sviluppo.

## Implementato nei sorgenti
- Schermata HUD Compose con nucleo animato e stato visibile.
- Dichiarazione dell'attività come launcher standard e candidata Home Android.
- Richiesta del ruolo Home tramite RoleManager su Android 10+.
- Elenco applicazioni avviabili tramite intent MAIN/LAUNCHER.
- Ricerca testuale delle applicazioni e apertura dell'app selezionata.
- Richiesta runtime del permesso microfono.
- Tentativo di riconoscimento vocale on-device su Android 12+ quando il servizio locale risulta disponibile.
- Sintesi vocale Android con lingua italiana.
- Riconoscimento di pochi comandi locali dimostrativi: aprire un'app per nome, ora, saluto.
- Fallback esplicito quando il motore offline non è disponibile o il comando non è implementato.

## Non ancora implementato
- Wake word sempre attiva e servizio microfono persistente.
- Overlay flottante.
- Memoria conversazionale e cronologia persistenti.
- Database e migrazioni.
- Motore di intent/comandi esteso, timer e promemoria persistenti.
- Impostazioni complete, backup/esportazione e privacy UI.
- Test automatici unitari/strumentali e test di accessibilità.
- Verifica su Motorola G05 Android 15.

## Nota sulla voce offline
Il codice usa il riconoscitore on-device solo quando Android dichiara disponibile il relativo servizio. La disponibilità del pacchetto/lingua offline dipende dal dispositivo e dai servizi installati. Il flag prefer-offline da solo non garantisce che il riconoscimento resti offline; per questo l'app controlla l'API on-device e segnala quando non è disponibile.

## Verifiche
Le build GitHub Actions precedenti sono risultate fallite durante il passaggio di compilazione; non è stato ancora ottenuto un APK. Le nuove modifiche devono superare CI e test su dispositivo prima di essere considerate stabili.
