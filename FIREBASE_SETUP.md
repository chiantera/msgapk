# Attivare le push notification (FCM)

Tutto il codice è già pronto. Mancano solo **due file che devi generare tu** dal
tuo account Google, perché richiedono l'accesso alla console Firebase.

## Passo 1 — Crea il progetto Firebase

1. Vai su <https://console.firebase.google.com> → **Aggiungi progetto** (nome: `msg`)
2. Disabilita pure Google Analytics (non serve)

## Passo 2 — Aggiungi l'app Android → `google-services.json`

1. Nel progetto: **⚙️ → Impostazioni progetto → Le tue app → Aggiungi app → Android**
2. **Nome pacchetto Android:** `app.afmsg.msg`  ← deve essere esatto
3. Registra l'app → **scarica `google-services.json`**
4. Mettilo in: `android/app/google-services.json`

## Passo 3 — Service account → secret su Supabase

1. **⚙️ → Impostazioni progetto → Account di servizio → Genera nuova chiave privata**
2. Si scarica un file JSON (è un **segreto**, non committarlo)
3. Su Supabase: **Edge Functions → send-push → Secrets** (oppure Project Settings →
   Edge Functions secrets) → aggiungi:
   - **Nome:** `FCM_SERVICE_ACCOUNT`
   - **Valore:** incolla **tutto** il contenuto del JSON del service account

> La Cloud Messaging API v1 è già attiva di default nei progetti Firebase nuovi.

## Passo 4 — Ricompila l'APK

Una volta messo `google-services.json` in `android/app/`:

```bash
cd android
JAVA_HOME=~/android-tools/jdk ANDROID_HOME=~/android-tools/sdk \
  GRADLE_OPTS=-Djava.net.preferIPv4Stack=true ./gradlew assembleRelease
# poi firma (vedi README) → releases/msg.apk
```

Reinstalla l'APK sul telefono, apri l'app, concedi le notifiche.
Il token FCM viene salvato in `profiles.fcm_token` e la Edge Function `send-push`
invia automaticamente la notifica nativa quando arriva un messaggio.

## Come verificare

- Dopo il login, in Supabase la riga `profiles` del tuo utente deve avere
  `fcm_token` valorizzato.
- Logga la Edge Function: se vedi `FCM send failed` controlla il secret;
  se non c'è nessun log FCM, il token non è stato salvato (permesso negato?).

---

Finché non completi questi passi, **tutto il resto dell'app funziona** (testo,
foto, vocali, realtime, login). Solo le push native restano inattive.
