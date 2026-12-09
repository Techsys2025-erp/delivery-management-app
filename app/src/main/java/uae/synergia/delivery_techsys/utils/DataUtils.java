package uae.synergia.delivery_techsys.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * All the data preferences stored here.
 *
 * @author Umayaesawaran
 */
public class DataUtils {

    SharedPreferences sharedPreferences;

    Context dContext;

    public DataUtils(Context context) {
        dContext = context;
    }


    public SharedPreferences getSharedPreferences() {
        if (sharedPreferences == null) {
            sharedPreferences = dContext.getSharedPreferences(dContext.getPackageName(), Context.MODE_PRIVATE);
        }
        return sharedPreferences;
    }

    public boolean shouldShowIntro() {
        return getSharedPreferences().getBoolean("show_intro", true);
    }

    public void disableIntro() {
        getSharedPreferences().edit().putBoolean("show_intro", false).apply();
    }

    public String getDeviceName(Context context) {
        try {
            String manufacturer = Build.MANUFACTURER;
            String model = Build.MODEL;
            if (model.startsWith(manufacturer)) {
                return capitalize(model);
            } else {
                return capitalize(manufacturer) + " " + model;
            }
        } catch (Exception e) {

        }
        return null;
    }

    private String capitalize(String s) {
        if (s == null || s.length() == 0) {
            return "";
        }
        char first = s.charAt(0);
        if (Character.isUpperCase(first)) {
            return s;
        } else {
            return Character.toUpperCase(first) + s.substring(1);
        }
    }
}
