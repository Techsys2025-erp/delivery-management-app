package uae.synergia.delivery_techsys.utils;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AppPasswordHelper {

    private static final String TAG = "AppPasswordHelper";
    public static final String APP_PASSWORD_URL = "https://document.itunlockd.com/api/app-password";

    public interface VerifyCallback {
        void onVerified(boolean verified);

        void onError(String message);
    }

    private static final OkHttpClient CLIENT = new OkHttpClient();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private AppPasswordHelper() {
    }

    /**
     * Called only when the user submits the password. Fetches the current app password from the
     * server, compares it against [enteredPassword] and reports only the boolean result. The
     * fetched password is kept in a local variable for the duration of the comparison and is never
     * returned, stored or cached anywhere in the app.
     */
    public static void verifyPassword(final String enteredPassword, final VerifyCallback callback) {
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                Request request = new Request.Builder()
                        .url(APP_PASSWORD_URL)
                        .get()
                        .build();
                try (Response response = CLIENT.newCall(request).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        notifyError(callback, "Unable to verify password (code " + response.code() + ")");
                        return;
                    }
                    JSONObject json = new JSONObject(response.body().string());
                    final String fetchedPassword = json.optString("app_password", "");
                    final boolean verified = !fetchedPassword.isEmpty()
                            && fetchedPassword.equals(enteredPassword);
                    MAIN_HANDLER.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onVerified(verified);
                        }
                    });
                } catch (Exception e) {
                    MLog.e(TAG, "verifyPassword failed", e);
                    notifyError(callback, "Unable to verify password. Please check your connection");
                }
            }
        });
    }

    private static void notifyError(final VerifyCallback callback, final String message) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                callback.onError(message);
            }
        });
    }
}