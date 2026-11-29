package br.com.agendacar.data;

import android.content.Context;

public final class SessionManager {
    private static final String PREFS = "agendacar_session";
    private SessionManager() {}

    public static void save(Context c, int id, String nome, String email) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt("id", id).putString("nome", nome).putString("email", email).apply();
    }
    public static int userId(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("id", 0); }
    public static String name(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("nome", ""); }
    public static String email(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("email", ""); }
    public static void clear(Context c) { c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply(); }
}
