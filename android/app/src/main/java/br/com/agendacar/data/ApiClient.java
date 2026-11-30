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

/**
 * Centraliza as requisições HTTP do aplicativo.
 *
 * <p>A chamada de rede roda em uma thread secundária e o resultado volta para
 * a thread principal antes de atualizar a interface.</p>
 */
public final class ApiClient {
    private static final String TAG = "AgendaCarApi";
    public interface Callback {
        void onSuccess(String body);

        void onError(String message);
    }
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private ApiClient() {
        // Classe utilitária: não precisa ser instanciada.
    }

    public static void get(String path, Callback callback) {
        request("GET", path, null, callback);
    }

    public static void post(String path, JSONObject body, Callback callback) {
        request("POST", path, body, callback);
    }

    public static void put(String path, JSONObject body, Callback callback) {
        request("PUT", path, body, callback);
    }

    public static void delete(String path, Callback callback) {
        request("DELETE", path, null, callback);
    }

    private static void request(String method, String path, JSONObject json, Callback callback) {
        // O Android proíbe rede na thread principal, pois ela controla a tela.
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
                if (status >= 200 && status < 300) {
                    MAIN.post(() -> callback.onSuccess(response));
                } else {
                    String message = message(response, "Erro " + status + " ao acessar a API.");
                    MAIN.post(() -> callback.onError(message));
                }
            } catch (Exception e) {
                Log.e(TAG, method + " " + BuildConfig.API_BASE_URL + path + " falhou", e);
                String detail = e.getMessage();
                String message = "Não foi possível conectar à API (" + e.getClass().getSimpleName()
                        + (detail == null || detail.isBlank() ? "" : ": " + detail) + ").";
                MAIN.post(() -> callback.onError(message));
            } finally {
                // A conexão é liberada tanto em caso de sucesso quanto de erro.
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
    private static String read(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }
        return result.toString();
    }
    private static String message(String body, String fallback) {
        try {
            return new JSONObject(body).optString("message", fallback);
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
