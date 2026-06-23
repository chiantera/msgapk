package app.afmsg.msg;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.core.app.RemoteInput;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

// Gestisce la risposta rapida inline: invia il messaggio a Supabase e aggiorna la notifica.
public class ReplyReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(final Context context, Intent intent) {
        Bundle remote = RemoteInput.getResultsFromIntent(intent);
        if (remote == null) return;
        CharSequence cs = remote.getCharSequence(MsgMessagingService.REPLY_KEY);
        final String text = cs == null ? "" : cs.toString().trim();
        if (text.isEmpty()) return;

        final String senderName = intent.getStringExtra("senderName");
        final String body = intent.getStringExtra("body");

        final PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                boolean ok = sendMessage(context, text);
                if (ok) {
                    // Aggiorna la notifica mostrando la risposta inviata
                    MsgMessagingService.showConversation(context, senderName, body, text);
                }
            } catch (Exception ignored) {
            } finally {
                pending.finish();
            }
        }).start();
    }

    private boolean sendMessage(Context ctx, String text) throws Exception {
        SharedPreferences sp = ctx.getSharedPreferences(Cfg.PREFS, Context.MODE_PRIVATE);
        String access = sp.getString(Cfg.K_ACCESS, null);
        String refresh = sp.getString(Cfg.K_REFRESH, null);
        String userId = sp.getString(Cfg.K_USER, null);
        if (access == null || userId == null) return false;

        int code = insert(text, userId, access);
        if (code == 401 && refresh != null) {
            String newAccess = refreshToken(ctx, refresh);
            if (newAccess != null) {
                code = insert(text, userId, newAccess);
            }
        }
        return code >= 200 && code < 300;
    }

    private int insert(String text, String userId, String access) throws Exception {
        URL url = new URL(Cfg.SUPABASE_URL + "/rest/v1/messages");
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("apikey", Cfg.ANON_KEY);
        c.setRequestProperty("Authorization", "Bearer " + access);
        c.setRequestProperty("Prefer", "return=minimal");

        JSONObject body = new JSONObject();
        body.put("sender_id", userId);
        body.put("content", text);

        byte[] out = body.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream os = c.getOutputStream()) {
            os.write(out);
        }
        int code = c.getResponseCode();
        c.disconnect();
        return code;
    }

    // Rinnova l'access token col refresh token; salva i nuovi token. Ritorna il nuovo access token.
    private String refreshToken(Context ctx, String refresh) {
        try {
            URL url = new URL(Cfg.SUPABASE_URL + "/auth/v1/token?grant_type=refresh_token");
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            c.setRequestProperty("apikey", Cfg.ANON_KEY);

            JSONObject req = new JSONObject();
            req.put("refresh_token", refresh);
            try (OutputStream os = c.getOutputStream()) {
                os.write(req.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (c.getResponseCode() != 200) {
                c.disconnect();
                return null;
            }
            java.util.Scanner sc = new java.util.Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A");
            String resp = sc.hasNext() ? sc.next() : "";
            c.disconnect();

            JSONObject json = new JSONObject(resp);
            String newAccess = json.optString("access_token", null);
            String newRefresh = json.optString("refresh_token", null);
            if (newAccess != null) {
                SharedPreferences.Editor e = ctx.getSharedPreferences(Cfg.PREFS, Context.MODE_PRIVATE).edit();
                e.putString(Cfg.K_ACCESS, newAccess);
                if (newRefresh != null) e.putString(Cfg.K_REFRESH, newRefresh);
                e.apply();
            }
            return newAccess;
        } catch (Exception e) {
            return null;
        }
    }
}
