package com.example.car4u;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Lightweight HTTP client that sends Car4U user questions to the local
 * agy CLI bridge server (server/car4u_agent_server.py).
 */
public class AiAgentClient {

    public static final String PREFS_NAME = "car4u_ai_prefs";
    public static final String KEY_SERVER_URL = "server_url";
    // Default for Android Emulator reaching the host computer's localhost:8080.
    // On a physical phone, change this to http://<your-computer-lan-ip>:8080 via the app settings dialog.
    public static final String DEFAULT_SERVER_URL = "http://10.0.2.2:8080";

    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 90000;

    public static class AgentResponse {
        public final boolean success;
        public final boolean relevant;
        public final String answer;
        public final String sqlQuery;
        public final int rowsCount;
        public final String engine;
        public final String errorMessage;

        public AgentResponse(
                boolean success,
                boolean relevant,
                String answer,
                String sqlQuery,
                int rowsCount,
                String engine,
                String errorMessage
        ) {
            this.success = success;
            this.relevant = relevant;
            this.answer = answer;
            this.sqlQuery = sqlQuery;
            this.rowsCount = rowsCount;
            this.engine = engine;
            this.errorMessage = errorMessage;
        }
    }

    public static String getServerUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String url = prefs.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL);
        if (url == null || url.trim().isEmpty()) {
            return DEFAULT_SERVER_URL;
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    public static void setServerUrl(Context context, String url) {
        String cleaned = url == null ? "" : url.trim();
        while (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        if (cleaned.isEmpty()) {
            cleaned = DEFAULT_SERVER_URL;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_SERVER_URL, cleaned).apply();
    }

    public AgentResponse ask(String baseUrl, String question, List<String> history) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(baseUrl + "/api/ask");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            JSONObject payload = new JSONObject();
            payload.put("question", question);
            JSONArray historyArr = new JSONArray();
            if (history != null) {
                int start = Math.max(0, history.size() - 6);
                for (int i = start; i < history.size(); i++) {
                    historyArr.put(history.get(i));
                }
            }
            payload.put("history", historyArr);

            byte[] bytes = payload.toString().getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }

            int status = conn.getResponseCode();
            InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = readStream(is);

            if (status >= 200 && status < 300) {
                JSONObject json = new JSONObject(body);
                boolean relevant = json.optBoolean("relevant", true);
                String answer = json.optString("answer", "");
                String sql = json.isNull("sql") ? null : json.optString("sql", null);
                int rowsCount = json.optInt("rows_count", 0);
                String engine = json.optString("engine", "agy");
                return new AgentResponse(true, relevant, answer, sql, rowsCount, engine, null);
            } else {
                String err = body;
                try {
                    JSONObject json = new JSONObject(body);
                    err = json.optString("error", body);
                } catch (Exception ignored) {
                }
                return new AgentResponse(false, true, "", null, 0, "error", "HTTP " + status + ": " + err);
            }
        } catch (Exception e) {
            return new AgentResponse(
                    false,
                    true,
                    "",
                    null,
                    0,
                    "offline",
                    e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()
            );
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readStream(InputStream is) throws Exception {
        if (is == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString().trim();
    }
}
