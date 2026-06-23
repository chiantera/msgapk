package app.afmsg.msg;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.Person;
import androidx.core.app.RemoteInput;
import androidx.core.content.LocusIdCompat;
import androidx.core.content.pm.ShortcutInfoCompat;
import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.graphics.drawable.IconCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Collections;
import java.util.Map;

// Riceve i messaggi FCM data-only e costruisce una notifica stile conversazione con bolla.
public class MsgMessagingService extends FirebaseMessagingService {

    public static final String REPLY_KEY = "reply_text";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Map<String, String> data = remoteMessage.getData();
        String senderName = data.containsKey("senderName") ? data.get("senderName") : "msg";
        String body = data.containsKey("body") ? data.get("body") : "";
        showConversation(this, senderName, body, null);
    }

    // Costruisce/aggiorna la notifica. replyText != null = mostra anche la risposta inviata.
    static void showConversation(Context ctx, String senderName, String body, String replyText) {
        ensureChannel(ctx);

        Person sender = new Person.Builder().setName(senderName).setKey("peer").build();
        ensureShortcut(ctx, senderName, sender);

        Person me = new Person.Builder().setName("Tu").setKey("me").build();
        NotificationCompat.MessagingStyle style = new NotificationCompat.MessagingStyle(me);
        if (body != null && body.length() > 0) {
            style.addMessage(body, System.currentTimeMillis(), sender);
        }
        if (replyText != null && replyText.length() > 0) {
            style.addMessage(replyText, System.currentTimeMillis(), (Person) null); // null = "Tu"
        }

        int icon = ctx.getApplicationInfo().icon;

        // Tap sulla notifica: apre la chat a schermo intero
        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPending = PendingIntent.getActivity(
                ctx, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | piImmutable());

        // Bolla: apre la chat in finestra fluttuante (BubbleActivity)
        Intent bubbleIntent = new Intent(ctx, BubbleActivity.class);
        PendingIntent bubblePending = PendingIntent.getActivity(
                ctx, 3, bubbleIntent, PendingIntent.FLAG_UPDATE_CURRENT | piImmutable());

        NotificationCompat.BubbleMetadata bubble = new NotificationCompat.BubbleMetadata.Builder(
                bubblePending, IconCompat.createWithResource(ctx, icon))
                .setDesiredHeight(640)
                .setAutoExpandBubble(false)
                .setSuppressNotification(false)
                .build();

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, Cfg.CHANNEL_ID)
                .setSmallIcon(icon)
                .setStyle(style)
                .setContentIntent(openPending)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setGroup(Cfg.GROUP_KEY)
                .setShortcutId(Cfg.SHORTCUT_ID)
                .setLocusId(new LocusIdCompat(Cfg.SHORTCUT_ID))
                .setBubbleMetadata(bubble)
                .setOnlyAlertOnce(replyText != null);

        // Azione "Rispondi" inline
        RemoteInput remoteInput = new RemoteInput.Builder(REPLY_KEY).setLabel("Rispondi").build();
        Intent replyIntent = new Intent(ctx, ReplyReceiver.class);
        replyIntent.putExtra("senderName", senderName);
        replyIntent.putExtra("body", body);
        PendingIntent replyPending = PendingIntent.getBroadcast(
                ctx, 2, replyIntent, PendingIntent.FLAG_UPDATE_CURRENT | piMutable());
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

    // Shortcut di conversazione long-lived: requisito per bolle e sezione "conversazioni".
    private static void ensureShortcut(Context ctx, String senderName, Person person) {
        ShortcutInfoCompat shortcut = new ShortcutInfoCompat.Builder(ctx, Cfg.SHORTCUT_ID)
                .setShortLabel(senderName)
                .setLongLived(true)
                .setIntent(new Intent(ctx, MainActivity.class).setAction(Intent.ACTION_VIEW))
                .setPerson(person)
                .setLocusId(new LocusIdCompat(Cfg.SHORTCUT_ID))
                .setIcon(IconCompat.createWithResource(ctx, ctx.getApplicationInfo().icon))
                .build();
        ShortcutManagerCompat.pushDynamicShortcut(ctx, shortcut);
    }

    private static void ensureChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm.getNotificationChannel(Cfg.CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        Cfg.CHANNEL_ID, "Messaggi", NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription("Notifiche dei messaggi");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    ch.setAllowBubbles(true);
                }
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
