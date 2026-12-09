package uae.synergia.delivery_techsys.utils.log;

import android.util.Log;

import uae.synergia.delivery_techsys.BuildConfig;
import uae.synergia.delivery_techsys.utils.Constants;


/** All app logging goes through here so release builds write nothing to logcat. */
public class MLog {
    public static void d(String msg) {
        d(Constants.TAG, msg);
    }

    public static void v(String msg) {
        v(Constants.TAG, msg);
    }

    public static void e(String msg) {
        e(Constants.TAG, msg);
    }

    public static void d(String tag, String msg) {
        if (BuildConfig.DEBUG) Log.d(tag, msg);
    }

    public static void d(String tag, String msg, Throwable t) {
        if (BuildConfig.DEBUG) Log.d(tag, msg, t);
    }

    public static void v(String tag, String msg) {
        if (BuildConfig.DEBUG) Log.v(tag, msg);
    }

    public static void i(String tag, String msg) {
        if (BuildConfig.DEBUG) Log.i(tag, msg);
    }

    public static void w(String tag, String msg) {
        if (BuildConfig.DEBUG) Log.w(tag, msg);
    }

    public static void w(String tag, String msg, Throwable t) {
        if (BuildConfig.DEBUG) Log.w(tag, msg, t);
    }

    public static void w(String tag, Throwable t) {
        if (BuildConfig.DEBUG) Log.w(tag, t);
    }

    public static void e(String tag, String msg) {
        if (BuildConfig.DEBUG) Log.e(tag, msg);
    }

    public static void e(String tag, String msg, Throwable t) {
        if (BuildConfig.DEBUG) Log.e(tag, msg, t);
    }

    public static void trace(Throwable t) {
        if (BuildConfig.DEBUG) Log.e(Constants.TAG, "", t);
    }
}
