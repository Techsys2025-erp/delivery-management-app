package uae.synergia.delivery_techsys.interfaces;

import uae.synergia.delivery_techsys.model.UserAccount;

public interface MPreference {

    void setAccountPayload(String payload);

    void setDatabase(String database);

    void setServerID(String url);

    void setServerPassword(String url);

    void setServerURL(String url);

    void setServerPort(String port);

    void setUserName(String name);

    void setPassword(String psw);

    void setIMEI(String imei);

    void setOrgDetailPayload(String payload);

    void setActiveLoginPage(boolean isLoginPageActive);

    void setCheckIn(boolean status);

    void setFCM_ID(String fcm_id);

    void setSession(String session);

    void setGoogleMapKey(String name);

    void setIs_admin(boolean admin);

    void setLoggedIn(boolean log);

    Boolean isLoggedIn();

    UserAccount getAccountPayload();

    Boolean isLoginPageActive();

    Boolean isCheckInActive();

    String getDatabase();

    String getServerId();

    String getServerPassword();

    String getServerURL();

    String getServerPort();

    String getIMEI();

    String getUserName();

    String getPassword();

    boolean isValidUserSession();

    void setDefaultLanguage(String language);

    String getDefaultLanguage();

    String getFCM_ID();

    String getGoogleMapKey();

    boolean isAdmin();

    /** Backend REST API base URL; empty means use BuildConfig.API_BASE_URL. */
    void setApiBaseUrl(String url);

    String getApiBaseUrl();

    /** Odoo driver-app token from POST /api/driver/v1/auth/login; empty when logged out. */
    void setApiToken(String token);

    String getApiToken();
}
