# msg — App Android

Due modi di impacchettare la PWA **msg** come app Android. Entrambe parlano con
lo stesso backend Supabase (login, messaggi, foto, vocali, realtime).

| APK | Tecnologia | Dipende da Netlify? |
|---|---|---|
| **`releases/msg.apk`** | **Capacitor** — frontend bundlato dentro l'APK | ❌ No, autocontenuta |
| `releases/msg-twa.apk` | TWA — guscio che apre afmsg.netlify.app | ✅ Sì |

👉 **Usa `releases/msg.apk`** (Capacitor): contiene il frontend al suo interno e
si connette direttamente a Supabase, quindi **non serve più Netlify**.
Internet serve comunque per raggiungere Supabase (è un'app di messaggistica).

## Installazione

1. Trasferisci `releases/msg.apk` sul telefono
2. Aprilo → consenti l'installazione da origine sconosciuta
3. Apri l'app **msg**

## ⚠️ Permessi da concedere

Al primo avvio l'app chiede i permessi di sistema. **Concedili tutti:**

| Permesso | Serve per |
|---|---|
| 🎤 **Microfono** | Registrare i messaggi vocali |
| 📷 **Fotocamera** | Scattare foto da inviare |
| 🔔 **Notifiche** | (vedi limitazione sotto) |
| 🔈 **Audio / Altoparlante** | Riprodurre i vocali — nessun permesso, solo volume |

Se neghi per errore: **Impostazioni Android → App → msg → Autorizzazioni**.

## Push notification (FCM)

Le push native usano **FCM** (`@capacitor/push-notifications`). Il codice è già
integrato: registrazione del token in `profiles.fcm_token` e invio dalla Edge
Function `send-push`. Per attivarle servono due file dal tuo account Firebase —
istruzioni in **[FIREBASE_SETUP.md](FIREBASE_SETUP.md)**.

Finché non completi quel setup, le push restano inattive ma **tutto il resto**
(testo, foto, vocali, realtime, login persistente) funziona, diretto con Supabase.

## Sviluppo / rebuild

```bash
pnpm install
./node_modules/.bin/next build      # genera out/ (export statico)
npx cap sync android                # copia out/ in android/
cd android && ./gradlew assembleRelease
# poi zipalign + apksigner con la keystore (vedi sotto)
```

Variabili in `.env.local` (non versionato): `NEXT_PUBLIC_SUPABASE_URL`,
`NEXT_PUBLIC_SUPABASE_ANON_KEY`, `NEXT_PUBLIC_VAPID_PUBLIC_KEY`.

## Firma

Entrambi gli APK sono firmati con la stessa chiave (identità condivisa):

- **App ID Capacitor:** `app.afmsg.msg`
- **App ID TWA:** `app.netlify.afmsg.twa`
- **SHA-256:** `A2:A2:C7:47:2F:BD:1B:B1:B6:21:DD:71:A8:55:4C:FE:91:C6:D0:25:9A:95:E9:BF:92:F1:1F:09:FE:ED:FE:38`

> La keystore (`android.keystore`, password nota) **non** è nel repo. Va conservata
> per firmare gli aggiornamenti con la stessa identità.

`.well-known/assetlinks.json` serve solo alla variante TWA (per lo schermo intero);
la variante Capacitor non ne ha bisogno.
