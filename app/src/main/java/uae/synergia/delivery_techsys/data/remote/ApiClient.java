package uae.synergia.delivery_techsys.data.remote;

import android.content.Context;
import android.text.TextUtils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import uae.synergia.delivery_techsys.BuildConfig;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.log.MLog;

/**
 * Single entry point to the Odoo driver API (module driver_delivery). Base URL: the "API Base URL"
 * saved in the config dialog (the Odoo server, e.g. https://erp.example.com/), otherwise
 * BuildConfig.API_BASE_URL. After login every request carries {@code Authorization: Bearer <token>};
 * Odoo then returns only the logged-in driver's jobs (managers see all).
 *
 * All calls are synchronous; callers already run them on background executors.
 */
public final class ApiClient {

    private static MPreference preference;
    private static ApiService service;
    private static String serviceBaseUrl;

    private ApiClient() {
    }

    /** Called from Application.onCreate(). */
    public static synchronized void init(Context context) {
        if (preference == null)
            preference = new AccountPreference(context.getApplicationContext());
    }

    public static String baseUrl() {
        String url = preference != null ? preference.getApiBaseUrl() : null;
        if (TextUtils.isEmpty(url))
            url = BuildConfig.API_BASE_URL;
        return url.endsWith("/") ? url : url + "/";
    }

    public static synchronized ApiService service() {
        if (preference == null)
            throw new IllegalStateException("ApiClient.init() was not called");
        String url = baseUrl();
        if (service == null || !url.equals(serviceBaseUrl)) {
            Retrofit.Builder builder = new Retrofit.Builder()
                    .client(buildClient())
                    .addConverterFactory(GsonConverterFactory.create());
            try {
                builder.baseUrl(url);
            } catch (IllegalArgumentException e) {
                // A malformed URL saved in settings must not crash every screen.
                MLog.e("ApiClient", "Invalid API base URL '" + url + "', using build default", e);
                builder.baseUrl(BuildConfig.API_BASE_URL);
            }
            service = builder.build().create(ApiService.class);
            serviceBaseUrl = url;
        }
        return service;
    }

    /** An HTTP error from the API, with Odoo's error code ("not_found", "validation_error", ...). */
    public static class ApiException extends IOException {
        public final int status;
        public final String code;

        ApiException(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }
    }

    /** Runs the call and returns its body, or throws ApiException (HTTP error) / IOException (network). */
    public static <T> T execute(Call<T> call) throws IOException {
        Response<T> response;
        try {
            response = call.execute();
        } catch (RuntimeException e) {
            throw new IOException(e.getMessage(), e);
        }
        if (response.isSuccessful() && response.body() != null)
            return response.body();
        String code = "http_" + response.code();
        String message = "HTTP " + response.code();
        ResponseBody error = response.errorBody();
        if (error != null) {
            try {
                JsonObject json = JsonParser.parseString(error.string()).getAsJsonObject();
                JsonObject err = json.getAsJsonObject("error");
                if (err != null) {
                    if (err.has("code")) code = err.get("code").getAsString();
                    if (err.has("message")) message = err.get("message").getAsString();
                }
            } catch (Exception ignored) {
                // not JSON (proxy error page etc.) - keep the HTTP status
            }
        }
        throw new ApiException(response.code(), code,
                "API " + call.request().url().encodedPath() + " failed (HTTP " + response.code() + "): " + message);
    }

    /** The "data" member of an Odoo API answer. */
    public static JsonElement data(Call<JsonObject> call) throws IOException {
        JsonObject body = execute(call);
        JsonElement data = body.get("data");
        if (data == null)
            throw new IOException("API answer without data: " + body);
        return data;
    }

    private static OkHttpClient buildClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(90, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request.Builder request = chain.request().newBuilder()
                            .header("Accept", "application/json");
                    String token = preference.getApiToken();
                    if (!TextUtils.isEmpty(token))
                        request.header("Authorization", "Bearer " + token);
                    return chain.proceed(request.build());
                });
        if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
            builder.addInterceptor(logging);
        }
        return builder.build();
    }
}
