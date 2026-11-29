package br.com.agendacar.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import br.com.agendacar.BuildConfig;

public final class ApiClient {
    private static final String TAG = "AgendaCarApi";
    public interface Callback { void onSuccess(String body); void onError(String message); }
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private ApiClient() {}
    public static void get(String path, Callback cb) { request("GET", path, null, cb); }
    public static void post(String path, JSONObject body, Callback cb) { request("POST", path, body, cb); }
    public static void put(String path, JSONObject body, Callback cb) { request("PUT", path, body, cb); }
    public static void delete(String path, Callback cb) { request("DELETE", path, null, cb); }

    private static void request(String method, String path, JSONObject json, Callback cb) {
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(BuildConfig.API_BASE_URL + path).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty("Accept", "application/json");
                if (json != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    try (OutputStream out = connection.getOutputStream()) { out.write(json.toString().getBytes(StandardCharsets.UTF_8)); }
                }
                int status = connection.getResponseCode();
                String response = read(status >= 400 ? connection.getErrorStream() : connection.getInputStream());
                if (status >= 200 && status < 300) MAIN.post(() -> cb.onSuccess(response));
                else {
                    String message = message(response, "Erro " + status + " ao acessar a API.");
                    MAIN.post(() -> cb.onError(message));
                }
            } catch (Exception e) {
                Log.e(TAG, method + " " + BuildConfig.API_BASE_URL + path + " falhou", e);
                String detail = e.getMessage();
                String message = "Não foi possível conectar à API (" + e.getClass().getSimpleName()
                        + (detail == null || detail.isBlank() ? "" : ": " + detail) + ").";
                MAIN.post(() -> cb.onError(message));
            } finally { if (connection != null) connection.disconnect(); }
        });
    }
    private static String read(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line; while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }
    private static String message(String body, String fallback) {
        try { return new JSONObject(body).optString("message", fallback); } catch (Exception ignored) { return fallback; }
    }
}
