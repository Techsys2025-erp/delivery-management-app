package uae.synergia.delivery_techsys.data;

import static uae.synergia.delivery_techsys.utils.Constants.KEY_ACCOUNT;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_API_BASE_URL;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_API_TOKEN;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_CHECK_IN_STATUS;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_DATABASE;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_DEFAULT_LANG;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_FCM_ID;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_IMEI;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_ISADMIN;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_ISLOGGEDIN;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_LOGIN_PAGE_STATUS;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_MAP_API_KEY;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_ORG_DETAIL;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_PASSWORD;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_SERVER_ID;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_SERVER_PASSWORD;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_SERVER_PORT;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_SERVER_URL;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_SESSION;
import static uae.synergia.delivery_techsys.utils.Constants.KEY_USER_NAME;
import static uae.synergia.delivery_techsys.utils.Constants.SHARED_PREFERENCE_NAME;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.gson.Gson;

import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.model.UserAccount;

public class AccountPreference implements MPreference {
    private Context context;
    private SharedPreferences preferences;

    public AccountPreference(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public void setAccountPayload(String payload) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_ACCOUNT, payload);
        editor.apply();
    }

    @Override
    public void setDatabase(String database) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_DATABASE, database);
        editor.apply();
    }

    @Override
    public void setServerID(String url) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_SERVER_ID, url);
        editor.apply();
    }

    @Override
    public void setServerPassword(String url) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_SERVER_PASSWORD, url);
        editor.apply();
    }

    @Override
    public void setServerURL(String url) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_SERVER_URL, url);
        editor.apply();
    }

    @Override
    public void setServerPort(String port) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_SERVER_PORT, port);
        editor.apply();
    }

    @Override
    public void setUserName(String name) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    @Override
    public void setPassword(String psw) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_PASSWORD, psw);
        editor.apply();
    }

    @Override
    public void setIMEI(String imei) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_IMEI, imei);
        editor.apply();
    }

    @Override
    public void setOrgDetailPayload(String payload) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_ORG_DETAIL, payload);
        editor.apply();
    }


    @Override
    public void setActiveLoginPage(boolean isLoginPageActive) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_LOGIN_PAGE_STATUS, isLoginPageActive);
        editor.apply();
    }

    @Override
    public void setCheckIn(boolean status) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_CHECK_IN_STATUS, status);
        editor.apply();
    }



    @Override
    public void setFCM_ID(String fcm_id) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_FCM_ID, fcm_id);
        editor.apply();
    }

    @Override
    public void setSession(String session) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_SESSION, session);
        editor.apply();
    }

    @Override
    public void setGoogleMapKey(String name) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_MAP_API_KEY, name);
        editor.apply();
    }

    @Override
    public void setIs_admin(boolean admin) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_ISADMIN, admin);
        editor.apply();
    }

    @Override
    public void setLoggedIn(boolean log) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_ISLOGGEDIN, log);
        editor.apply();
    }

    @Override
    public Boolean isLoggedIn() {
        return preferences.getBoolean(KEY_ISLOGGEDIN, false);
    }

    @Override
    public UserAccount getAccountPayload() {
        try {
            String payload = preferences.getString(KEY_ACCOUNT, "");
            if (!TextUtils.isEmpty(payload)) {
                Gson gson = new Gson();
                UserAccount userAccount = gson.fromJson(payload, UserAccount.class);
                if (!TextUtils.isEmpty(userAccount.getUser_name()))
                    return userAccount;
            }
        } catch (Exception e) {

        }
        return new UserAccount();
    }


    @Override
    public Boolean isLoginPageActive() {
        return preferences.getBoolean(KEY_LOGIN_PAGE_STATUS, false);
    }

    @Override
    public Boolean isCheckInActive() {
        return preferences.getBoolean(KEY_CHECK_IN_STATUS, false);
    }



    @Override
    public String getDatabase() {
        return preferences.getString(KEY_DATABASE, "");
    }

    @Override
    public String getServerId() {
        return preferences.getString(KEY_SERVER_ID, "");
    }

    @Override
    public String getServerPassword() {
        return preferences.getString(KEY_SERVER_PASSWORD, "");
    }

    @Override
    public String getServerURL() {
        return preferences.getString(KEY_SERVER_URL, "");
    }

    @Override
    public String getServerPort() {
        return preferences.getString(KEY_SERVER_PORT, "");
    }

    @Override
    public String getIMEI() {
        return preferences.getString(KEY_IMEI, "");
    }

    @Override
    public String getUserName() {
        return preferences.getString(KEY_USER_NAME, "");
    }

    @Override
    public String getPassword() {
        return preferences.getString(KEY_PASSWORD, "");
    }

    @Override
    public boolean isValidUserSession() {
        try {
            String session = preferences.getString(KEY_SESSION, "");
            if (!TextUtils.isEmpty(session))
                return true;
        } catch (Exception e) {

        }
        return false;
    }


    @Override
    public void setDefaultLanguage(String language) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_DEFAULT_LANG, language);
        editor.apply();
    }

    @Override
    public String getDefaultLanguage() {
        return preferences.getString(KEY_DEFAULT_LANG, "en");
    }

    @Override
    public String getFCM_ID() {
        return preferences.getString(KEY_FCM_ID, "");
    }

    @Override
    public String getGoogleMapKey() {
        return preferences.getString(KEY_MAP_API_KEY, "");
    }

    @Override
    public boolean isAdmin() {
        return preferences.getBoolean(KEY_ISADMIN, false);
    }


    @Override
    public void setApiBaseUrl(String url) {
        preferences.edit().putString(KEY_API_BASE_URL, url == null ? "" : url.trim()).apply();
    }

    @Override
    public String getApiBaseUrl() {
        return preferences.getString(KEY_API_BASE_URL, "");
    }

    @Override
    public void setApiToken(String token) {
        preferences.edit().putString(KEY_API_TOKEN, token == null ? "" : token).apply();
    }

    @Override
    public String getApiToken() {
        return preferences.getString(KEY_API_TOKEN, "");
    }
}
