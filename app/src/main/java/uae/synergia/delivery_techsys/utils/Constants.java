package uae.synergia.delivery_techsys.utils;

public class Constants {
    public static final int SPLASH_TIME_SECS = 2;
    public static final int MAX_DATA_LOAD_TIME_SECS = 30;
    public static final int MIN_DATA_LOAD_TIME_SECS = 20;

    // Feature flags: set to true to show the RMA section on the dashboard.
    public static final boolean SHOW_RMA = false;
    public static final String TAG = "SynTrack";
    public static final String USER_LANG = "en_us";
    public static final int BARCODE_RECEIVED = 555;
    public static final int DEVICE_DISCONNECTED = 561;
    public static int COMMON_REQUEST_CODE = 501;

    //Shared preference

    public static final String SHARED_PREFERENCE_NAME = "SynTrack_Pref";
    public static final String KEY_ACCOUNT = "user_account";
    public static final String KEY_DATABASE = "database";
    public static final String KEY_SERVER_URL = "server_url";
    public static final String KEY_SERVER_PORT = "server_port";
    public static final String KEY_API_BASE_URL = "api_base_url";
    public static final String KEY_API_TOKEN = "api_token";
    public static final String KEY_SERVER_ID = "server_id";
    public static final String KEY_SERVER_PASSWORD = "server_pass";

    // Default server config, used to auto-configure the app on first launch
    // when no server settings have been saved yet.
    public static final String DEFAULT_SERVER_URL = "techsysho.fortiddns.com";
    public static final String DEFAULT_SERVER_PORT = "1990";
    public static final String DEFAULT_SERVER_USER = "silveradmin";
    public static final String DEFAULT_SERVER_PASSWORD = "admin$ilver";
    public static final String DEFAULT_DATABASE = "techsysdb";
    public static final String DEFAULT_MAP_API = "AIzaSyD6p9r55d57cneTmyg5FNldX596melOov0";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_IMEI = "imei";
    public static final String KEY_ORG_DETAIL = "org_detail";
    public static final String KEY_DEFAULT_PRINTER = "default_printer";
    public static final String KEY_CURRENCY = "default_currency";
    public static final String KEY_CUSTOMER_REF = "customer_ref";
    public static final String KEY_DEFAULT_LANG = "default_language";
    public static final String KEY_LOGIN_PAGE_STATUS = "login_page_active";
    public static final String KEY_CHECK_IN_STATUS = "login_checkIn_active";
    public static final String KEY_JOURNEY_DAY = "journey_day";
    public static final String KEY_FCM_ID = "fcm_id";
    public static final String ENGLISH = "English";
    public static final String ARABIC = "Arabic";
    public static final String KEY_SESSION = "session";
    public static final String KEY_MAP_API_KEY = "map_api";
    public static final String KEY_ISADMIN = "is_admin";
    public static final String KEY_ISLOGGEDIN = "is_loggedin";
}
