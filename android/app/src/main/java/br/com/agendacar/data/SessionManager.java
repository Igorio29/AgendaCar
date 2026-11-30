package br.com.agendacar.data;

import android.content.Context;

/** Guarda localmente os dados básicos retornados pelo login. */
public final class SessionManager {
    private static final String PREFS = "agendacar_session";
    private SessionManager() {
        // Classe utilitária: todos os métodos são estáticos.
    }

    public static void save(Context c, int id, String nome, String email) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt("id", id)
                .putString("nome", nome)
                .putString("email", email)
                .apply();
    }

    public static int userId(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt("id", 0);
    }

    public static String name(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("nome", "");
    }

    public static String email(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("email", "");
    }

    public static void clear(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
