package uae.synergia.delivery_techsys.utils.log;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Ports the TelegramLogger from the delivery_note_app (Flutter) project to
 * this app: fire-and-forget error/event reporting to a Telegram chat, so
 * problems that happen on a delivery boy's device show up centrally without
 * needing device logs pulled off-hand.
 * <p>
 * Messages are rendered as a monospaced "table" (via Telegram's HTML
 * {@code parse_mode} and a {@code <pre>} block) so key/value rows line up
 * instead of reading as a wall of text.
 */
public class TelegramLogger {

    // Same bot/chat used by the delivery_note_app logger.
    private static final String BOT_TOKEN = "8522345024:AAEXrSpceBNgkCGohpekVf3i_G5NPBn5oPI";
    private static final String CHAT_ID = "457782794";
    private static final String API_URL = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";
    private static final String SEND_DOCUMENT_URL = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendDocument";

    private static final int MAX_MESSAGE_LENGTH = 4096; // Telegram hard limit
    private static final long MIN_REQUEST_INTERVAL_MS = 1000; // ~30 msg/sec allowed, stay well under it
    private static final int MAX_STACKTRACE_LINES = 20;

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build();

    // Single-thread executor: keeps network work off the caller thread and
    // naturally serializes requests, which is all the rate limiting needs.
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private static volatile long lastRequestElapsedMs = 0;

    private TelegramLogger() {
    }

    /** Plain fire-and-forget log line, e.g. a status update. */
    public static void sendLog(String message) {
        EXECUTOR.execute(() -> deliver(message));
    }

    /** Structured error report: tag + message + stacktrace, laid out as a table. */
    public static void logError(String tag, String message, Throwable throwable) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("Tag", tag);
        fields.put("Message", message);
        if (throwable != null) {
            fields.put("Error", String.valueOf(throwable));
        }
        String table = "🔴 <b>ERROR LOG</b>\n" + buildTable(fields);
        String body = throwable != null
                ? table + "\n<pre>" + escapeHtml(trimStackTrace(throwable)) + "</pre>"
                : table;
        EXECUTOR.execute(() -> deliver(body));
    }

    /** Structured informational event, e.g. "RMA approved", "Drive upload done". */
    public static void logEvent(String tag, String message, Map<String, String> details) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("Tag", tag);
        fields.put("Message", message);
        if (details != null) {
            fields.putAll(details);
        }
        String body = "🟢 <b>EVENT LOG</b>\n" + buildTable(fields);
        EXECUTOR.execute(() -> deliver(body));
    }

    public interface DocumentCallback {
        void onSuccess();
        void onError(String error);
    }

    /** Uploads a file (e.g. a daily log file the user picked) to the Telegram chat as a document. */
    public static void sendDocument(File file, String caption, DocumentCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                byte[] fileBytes = readFile(file);
                RequestBody fileBody = RequestBody.create(fileBytes, MediaType.parse("text/plain"));
                MultipartBody body = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("chat_id", CHAT_ID)
                        .addFormDataPart("caption", caption != null ? caption : "")
                        .addFormDataPart("document", file.getName(), fileBody)
                        .build();

                Request request = new Request.Builder()
                        .url(SEND_DOCUMENT_URL)
                        .post(body)
                        .build();

                try (Response response = CLIENT.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        postToMain(callback, true, null);
                    } else {
                        postToMain(callback, false, "Telegram API error: " + response.code());
                    }
                }
            } catch (Exception e) {
                postToMain(callback, false, e.getMessage());
            }
        });
    }

    private static void postToMain(DocumentCallback callback, boolean success, String error) {
        if (callback == null)
            return;
        new Handler(Looper.getMainLooper()).post(() -> {
            if (success)
                callback.onSuccess();
            else
                callback.onError(error);
        });
    }

    private static byte[] readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }

    // ---- table formatting -------------------------------------------------

    private static String buildTable(Map<String, String> fields) {
        int labelWidth = 0;
        for (String label : fields.keySet()) {
            labelWidth = Math.max(labelWidth, label.length());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<pre>");
        sb.append("┌────────────────────────────\n");
        sb.append("│ Time : ").append(timestamp()).append('\n');
        sb.append("├────────────────────────────\n");
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            String label = padRight(entry.getKey(), labelWidth);
            String value = entry.getValue() == null ? "-" : entry.getValue();
            sb.append("│ ").append(escapeHtml(label)).append(" : ").append(escapeHtml(value)).append('\n');
        }
        sb.append("└────────────────────────────");
        sb.append("</pre>");
        return sb.toString();
    }

    private static String padRight(String s, int width) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    private static String trimStackTrace(Throwable throwable) {
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String[] lines = sw.toString().split("\n");
        if (lines.length <= MAX_STACKTRACE_LINES) {
            return sw.toString();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MAX_STACKTRACE_LINES; i++) {
            sb.append(lines[i]).append('\n');
        }
        sb.append("... ").append(lines.length - MAX_STACKTRACE_LINES).append(" more");
        return sb.toString();
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    // ---- delivery -----------------------------------------------------------

    private static void deliver(String htmlMessage) {
        try {
            long sinceLast = SystemClock.elapsedRealtime() - lastRequestElapsedMs;
            if (lastRequestElapsedMs != 0 && sinceLast < MIN_REQUEST_INTERVAL_MS) {
                Thread.sleep(MIN_REQUEST_INTERVAL_MS - sinceLast);
            }
            send(htmlMessage, 0);
        } catch (Exception e) {
            // Never let logging bring down the caller; fall back to local logs.
            MLog.e("TelegramLogger failed: " + e.getMessage());
        }
    }

    private static void send(String htmlMessage, int retryCount) throws Exception {
        String text = htmlMessage.length() > MAX_MESSAGE_LENGTH
                ? htmlMessage.substring(0, MAX_MESSAGE_LENGTH)
                : htmlMessage;

        RequestBody body = new FormBody.Builder()
                .add("chat_id", CHAT_ID)
                .add("text", text)
                .add("parse_mode", "HTML")
                .build();

        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        try (Response response = CLIENT.newCall(request).execute()) {
            lastRequestElapsedMs = SystemClock.elapsedRealtime();

            if (response.isSuccessful()) {
                MLog.d("Log sent to Telegram");
                return;
            }

            if (response.code() == 429 && retryCount < 1) {
                String retryAfter = response.header("Retry-After", "5");
                long delaySec = 5;
                try {
                    delaySec = Long.parseLong(retryAfter);
                } catch (NumberFormatException ignored) {
                }
                Thread.sleep(TimeUnit.SECONDS.toMillis(delaySec));
                send(htmlMessage, retryCount + 1);
                return;
            }

            MLog.e("Telegram API error: " + response.code());
        }
    }
}
