package uae.synergia.delivery_techsys.utils;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLException;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import uae.synergia.delivery_techsys.BuildConfig;
import uae.synergia.delivery_techsys.utils.log.TelegramLogger;

/**
 * Uploads proof-of-delivery/collection photos and signatures to the REST
 * upload server and returns the URL the file is retrievable at. Server
 * base URL is BuildConfig.UPLOAD_BASE_URL, so swapping the local dev
 * server for a production endpoint is a one-line build config change.
 *
 * Drivers are often on weak mobile data, so a failed upload is retried
 * quietly a couple of times before the error reaches the screen, and the
 * error passed to onError is a plain-language message followed by a
 * technical details line for the activity log.
 */
public class FileUploadHelper {
    private static final String TAG = "FileUploadHelper";

    // The server groups uploads by app into folders (see server/main.py);
    // this app's files always land in this one.
    private static final String UPLOAD_FOLDER = "Delivery Management";

    // Proof photos are resized/compressed to this before upload: plenty of
    // detail for proof, and roughly half the bytes of 1024px @ 70.
    public static final int PROOF_IMAGE_MAX_SIZE = 800;
    public static final int PROOF_IMAGE_QUALITY = 60;

    private static final int MAX_ATTEMPTS = 3;
    private static final long[] RETRY_DELAYS_MS = {2000, 5000};
    // No new attempt is started once this much time has passed, so a driver
    // on a dead connection is not left watching a spinner for minutes.
    private static final long RETRY_BUDGET_MS = 60_000;

    private static final String DETAILS_PREFIX = "\n(Details: ";

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build();

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    private final Context appContext;

    public interface UploadCallback {
        void onSuccess(String fileUrl);
        void onError(String error);
    }

    public FileUploadHelper(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public void uploadFileFromBytes(byte[] fileBytes, String fileName, UploadCallback callback) {
        if (!CommonUtil.isNetworkConnected(appContext)) {
            postError(callback, "No internet connection. Please turn on mobile data or Wi-Fi and try again."
                    + details("no network", 0, fileBytes));
            return;
        }

        EXECUTOR.execute(() -> {
            long startTime = System.currentTimeMillis();
            Exception lastError = null;
            int lastHttpCode = 0;
            int attempt = 0;

            while (attempt < MAX_ATTEMPTS) {
                attempt++;
                try {
                    String fileUrl = executeUpload(fileBytes, fileName);
                    MLog.d(TAG, "File uploaded successfully on attempt " + attempt + ". URL: " + fileUrl);
                    postSuccess(callback, fileUrl);
                    return;
                } catch (HttpStatusException e) {
                    lastError = e;
                    lastHttpCode = e.code;
                    // A 4xx means the request itself is wrong; sending it again won't help.
                    if (e.code < 500)
                        break;
                } catch (Exception e) {
                    lastError = e;
                    lastHttpCode = 0;
                    if (!(e instanceof IOException))
                        break;
                }

                MLog.w(TAG, "Upload attempt " + attempt + " failed for " + fileName, lastError);
                boolean outOfBudget = System.currentTimeMillis() - startTime > RETRY_BUDGET_MS;
                if (attempt >= MAX_ATTEMPTS || outOfBudget)
                    break;
                if (!CommonUtil.isNetworkConnected(appContext)) {
                    // Connection dropped mid-upload: give it one short moment to come back.
                    sleep(RETRY_DELAYS_MS[RETRY_DELAYS_MS.length - 1]);
                    if (!CommonUtil.isNetworkConnected(appContext))
                        break;
                } else {
                    sleep(RETRY_DELAYS_MS[Math.min(attempt - 1, RETRY_DELAYS_MS.length - 1)]);
                }
                postToast("Weak connection, retrying upload (" + (attempt + 1) + "/" + MAX_ATTEMPTS + ")...");
            }

            MLog.e(TAG, "Error uploading file", lastError);
            TelegramLogger.logError(TAG, "Upload failed after " + attempt + " attempt(s): " + fileName, lastError);
            postError(callback, friendlyMessage(lastError, lastHttpCode)
                    + details(technicalReason(lastError), attempt, fileBytes));
        });
    }

    /** Single upload attempt on the calling thread, for the background sync (which has its own retry schedule). */
    public String uploadFileBlocking(byte[] fileBytes, String fileName) throws Exception {
        return executeUpload(fileBytes, fileName);
    }

    /** "size: 182 KB | network: MOBILE/LTE" - appended to upload log lines. */
    public String uploadInfo(byte[] fileBytes) {
        int sizeKb = fileBytes == null ? 0 : Math.round(fileBytes.length / 1024f);
        return "size: " + sizeKb + " KB | " + networkInfo();
    }

    public String networkInfo() {
        return "network: " + networkType();
    }

    /** The plain-language part of an onError message, without the details line - for dialogs shown to drivers. */
    public static String userMessage(String error) {
        if (error == null)
            return "";
        int detailsStart = error.indexOf(DETAILS_PREFIX);
        return detailsStart >= 0 ? error.substring(0, detailsStart) : error;
    }

    private String executeUpload(byte[] fileBytes, String fileName) throws Exception {
        RequestBody fileBody = RequestBody.create(fileBytes, MediaType.parse("image/jpeg"));
        MultipartBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileName, fileBody)
                .build();

        HttpUrl uploadUrl = HttpUrl.parse(BuildConfig.UPLOAD_BASE_URL)
                .newBuilder()
                .addPathSegment("upload")
                .addPathSegment(UPLOAD_FOLDER)
                .build();

        Request request = new Request.Builder()
                .url(uploadUrl)
                .post(body)
                .build();

        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null)
                throw new HttpStatusException(response.code());
            String json = response.body().string();
            return new JSONObject(json).getString("url");
        }
    }

    private String friendlyMessage(Exception e, int httpCode) {
        if (!CommonUtil.isNetworkConnected(appContext))
            return "Internet connection was lost. Please check mobile data or Wi-Fi and try again.";
        if (e instanceof SocketTimeoutException || e instanceof InterruptedIOException)
            return "The connection is too slow right now. Move to an area with better signal and try again.";
        if (e instanceof UnknownHostException || e instanceof ConnectException)
            return "Could not reach the upload server. Please check your internet connection and try again.";
        if (e instanceof SSLException)
            return "A secure connection to the upload server could not be made. Please try again.";
        if (httpCode >= 500)
            return "The upload server is having a problem. Please try again in a moment.";
        if (httpCode > 0)
            return "The upload server rejected the file (code " + httpCode + "). Please contact support.";
        return "The file could not be uploaded. Please try again.";
    }

    private static String technicalReason(Exception e) {
        if (e == null)
            return "unknown";
        String message = e.getMessage();
        return e.getClass().getSimpleName() + (message != null ? ": " + message : "");
    }

    /** Appended to every error so the activity log shows why an upload failed. */
    private String details(String reason, int attempts, byte[] fileBytes) {
        return String.format(Locale.ENGLISH, DETAILS_PREFIX + "%s | attempts: %d | %s)",
                reason, attempts, uploadInfo(fileBytes));
    }

    private String networkType() {
        try {
            ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo info = cm.getActiveNetworkInfo();
            if (info == null || !info.isConnected())
                return "none";
            String subtype = info.getSubtypeName();
            return info.getTypeName() + (subtype != null && !subtype.isEmpty() ? "/" + subtype : "");
        } catch (Exception e) {
            return "unknown";
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void postToast(String message) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show());
    }

    private void postSuccess(UploadCallback callback, String url) {
        new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(url));
    }

    private void postError(UploadCallback callback, String error) {
        new Handler(Looper.getMainLooper()).post(() -> callback.onError(error));
    }

    private static class HttpStatusException extends IOException {
        final int code;

        HttpStatusException(int code) {
            super("HTTP " + code);
            this.code = code;
        }
    }
}
