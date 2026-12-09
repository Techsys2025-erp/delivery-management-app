package uae.synergia.delivery_techsys.repository;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;
import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;

import io.reactivex.disposables.CompositeDisposable;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.LoginViewHelper;
import uae.synergia.delivery_techsys.utils.log.MLog;

public class LoginRepository {
    private static final String TAG = "LoginRepository";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public interface LoginCallback {
        /** Credentials accepted by the server. */
        void onSuccess(boolean isAdmin);

        /** Server answered that the user does not exist or the password is wrong. */
        void onInvalidCredentials();

        /** Server could not be reached or failed; the credentials were not checked. */
        void onError(String message);
    }

    private LoginViewHelper viewHelper;
    private RemoteHelper remoteHelper;
    private MPreference preference;
    private CompositeDisposable disposable;
    private MyDB db;
    private MutableLiveData<ArrayList<String>> dataBaseList = new MutableLiveData<>();

    public LoginRepository(Context context, CompositeDisposable disposable) {
        preference = new AccountPreference(context);
        remoteHelper = new RemoteHelper(preference, context);
        this.disposable = disposable;
        db = MyDB.getDatabase(context);
    }

    public void setHelper(LoginViewHelper viewHelper) {
        this.viewHelper = viewHelper;
    }

    /**
     * Logs in to Odoo (POST /api/driver/v1/auth/login) on a background thread with the driver's
     * Odoo login and password. On success the token is saved and sent on every later call; the
     * password is not kept. "Admin" = Odoo user in the Delivery Manager group.
     * Callbacks run on that background thread.
     */
    public void login(String userName, String password, LoginCallback callback) {
        EXECUTOR.execute(() -> {
            String[] token = new String[1];
            OdooLegacyApi.LoginResult result = OdooLegacyApi.login(userName, password, token);
            if (result.ok) {
                preference.setApiToken(token[0]);
                preference.setIs_admin(result.isManager);
                callback.onSuccess(result.isManager);
            } else if (result.invalidCredentials) {
                callback.onInvalidCredentials();
            } else {
                MLog.e(TAG, "Login failed: " + result.error);
                callback.onError(result.error);
            }
        });
    }

    public void changeDatabase(String database) {
        preference.setDatabase(database);
    }

    public void changeServerURL(String url) {
        preference.setServerURL(url);
    }

    public void addConfigs(String url,String port,String id,String pass,String db,String map_api) {
        preference.setServerURL(url);
        preference.setServerPort(port);
        preference.setServerID(id);
        preference.setServerPassword(pass);
        preference.setDatabase(db);
        preference.setGoogleMapKey(map_api);
    }


    public String getServerURL() {
        return preference.getServerURL();
    }
    public String getServerPort() {
        return preference.getServerPort();
    }
    public String getServerID() {
        return preference.getServerId();
    }
    public String getServerPassword() {
        return preference.getServerPassword();
    }
    public String getDatabase() {
        return preference.getDatabase();
    }
    
    public MutableLiveData<ArrayList<String>> getDataBaseList() {
        return dataBaseList;
    }

    public String getGoogleMapKey() {
        return preference.getGoogleMapKey();
    }

    public String getApiBaseUrl() {
        return preference.getApiBaseUrl();
    }

    public void setApiBaseUrl(String url) {
        preference.setApiBaseUrl(url);
    }

}
