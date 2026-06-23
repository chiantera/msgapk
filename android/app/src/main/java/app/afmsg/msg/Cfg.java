package app.afmsg.msg;

// Costanti condivise (valori pubblici: URL progetto + anon key).
public final class Cfg {
    public static final String SUPABASE_URL = "https://bxqayljicgnndaencjav.supabase.co";
    public static final String ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJ4cWF5bGppY2dubmRhZW5jamF2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIxNzExNDYsImV4cCI6MjA5Nzc0NzE0Nn0.Nus0HkP138bfx9cUpKAvqB3Je4GmFL1j1XEcYH8g5wQ";

    public static final String CHANNEL_ID = "messages";
    public static final String GROUP_KEY = "msg_conversation";
    public static final String SHORTCUT_ID = "msg_chat";
    public static final int NOTIF_ID = 4242;

    // Chiavi nel SharedPreferences di Capacitor Preferences ("CapacitorStorage").
    public static final String PREFS = "CapacitorStorage";
    public static final String K_ACCESS = "msg_access_token";
    public static final String K_REFRESH = "msg_refresh_token";
    public static final String K_USER = "msg_user_id";

    private Cfg() {}
}
