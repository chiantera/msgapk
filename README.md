# msg — APK Android

App Android di **msg** (PWA impacchettata come TWA, Trusted Web Activity).
Apre `https://afmsg.netlify.app/chat` a schermo intero.

| File | Cosa è |
|---|---|
| `msg.apk` | APK firmato, da installare sul telefono |
| `msg.aab` | Android App Bundle (solo per eventuale pubblicazione sul Play Store) |
| `.well-known/assetlinks.json` | Digital Asset Links (vedi sotto) |

## Installazione

1. Trasferisci `msg.apk` sul telefono (download diretto, Drive, ecc.)
2. Aprilo → Android avvisa "app da origine sconosciuta": consenti l'installazione
3. Apri l'app **msg**

## ⚠️ Permessi da concedere

Al primo utilizzo l'app chiederà alcuni permessi tramite le finestre di sistema/Chrome.
**Vanno tutti concessi**, altrimenti le relative funzioni non funzionano:

| Permesso | Serve per | Quando viene chiesto |
|---|---|---|
| 🔔 **Notifiche** | Ricevere le push dei messaggi | Al primo accesso |
| 🎤 **Microfono** | Registrare i messaggi vocali | Al primo tap su 🎤 |
| 📷 **Fotocamera** | Scattare foto da inviare | Al primo tap su 📸 |
| 🔈 **Audio / Altoparlante** | Riprodurre i vocali ricevuti | Nessun permesso esplicito — basta alzare il volume |

Se per errore neghi un permesso: **Impostazioni Android → App → msg → Autorizzazioni** e abilitalo manualmente.

## Digital Asset Links (schermo intero senza barra)

Perché l'app si apra **senza la barra dell'indirizzo di Chrome** in alto, il sito
deve servire il file `.well-known/assetlinks.json` qui incluso.

Va copiato nella web app in `public/.well-known/assetlinks.json` e deployato, così
diventa raggiungibile a `https://afmsg.netlify.app/.well-known/assetlinks.json`.
Finché non è online l'app funziona comunque, ma mostra la barra Chrome in cima.

- **Package name:** `app.netlify.afmsg.twa`
- **SHA-256:** `A2:A2:C7:47:2F:BD:1B:B1:B6:21:DD:71:A8:55:4C:FE:91:C6:D0:25:9A:95:E9:BF:92:F1:1F:09:FE:ED:FE:38`

> La chiave di firma (`android.keystore`) **non** è in questo repo. Conservala al
> sicuro: serve per firmare gli aggiornamenti futuri dell'APK con la stessa identità.
