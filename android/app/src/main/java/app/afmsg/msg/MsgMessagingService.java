package app.afmsg.msg;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.Person;
import androidx.core.app.RemoteInput;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

// Riceve i messaggi FCM data-only e costruisce una notifica stile conversazione.
public class MsgMessagingService extends FirebaseMessagingService {

    public static final String REPLY_KEY = "reply_text";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Map<String, String> data = remoteMessage.getData();
        String senderName = data.containsKey("senderName") ? data.get("senderName") : "msg";
        String body = data.containsKey("body") ? data.get("body") : "";
        showConversation(this, senderName, body, null);
    }

    // Costruisce/aggiorna la notifica MessagingStyle. replyText != null = mostra anche la risposta inviata.
    static void showConversation(android.content.Context ctx, String senderName, String body, String replyText) {
        ensureChannel(ctx);

        Person sender = new Person.Builder().setName(senderName).setKey("peer").build();
        Person me = new Person.Builder().setName("Tu").setKey("me").build();

        NotificationCompat.MessagingStyle style = new NotificationCompat.MessagingStyle(me);
        if (body != null && body.length() > 0) {
            style.addMessage(body, System.currentTimeMillis(), sender);
        }
        if (replyText != null && replyText.length() > 0) {
            style.addMessage(replyText, System.currentTimeMillis(), (Person) null); // null = "Tu"
        }

        // Tap sulla notifica: apre la chat
        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPending = PendingIntent.getActivity(
                ctx, 1, open,
                PendingIntent.FLAG_UPDATE_CURRENT | piImmutable());

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, Cfg.CHANNEL_ID)
                .setSmallIcon(ctx.getApplicationInfo().icon)
                .setStyle(style)
                .setContentIntent(openPending)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setGroup(Cfg.GROUP_KEY)
                .setShortcutId(Cfg.SHORTCUT_ID)
                .setOnlyAlertOnce(replyText != null); // non risuonare quando aggiorno dopo la risposta

        // Azione "Rispondi" con campo di testo inline
        RemoteInput remoteInput = new RemoteInput.Builder(REPLY_KEY).setLabel("Rispondi").build();
        Intent replyIntent = new Intent(ctx, ReplyReceiver.class);
        replyIntent.putExtra("senderName", senderName);
        replyIntent.putExtra("body", body);
        PendingIntent replyPending = PendingIntent.getBroadcast(
                ctx, 2, replyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | piMutable());
        NotificationCompat.Action replyAction = new NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_send, "Rispondi", replyPending)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .build();
        b.addAction(replyAction);

        try {
            NotificationManagerCompat.from(ctx).notify(Cfg.NOTIF_ID, b.build());
        } catch (SecurityException ignored) {
            // permesso notifiche non concesso
        }
    }

    private static void ensureChannel(android.content.Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm.getNotificationChannel(Cfg.CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        Cfg.CHANNEL_ID, "Messaggi", NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription("Notifiche dei messaggi");
                nm.createNotificationChannel(ch);
            }
        }
    }

    private static int piImmutable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0;
    }

    private static int piMutable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0;
    }
}
