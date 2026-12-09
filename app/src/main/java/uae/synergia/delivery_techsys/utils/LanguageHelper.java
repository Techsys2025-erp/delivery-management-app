package uae.synergia.delivery_techsys.utils;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;


import java.util.Locale;

import uae.synergia.delivery_techsys.data.AccountPreference;


public class LanguageHelper {

    public static Context onAttach(Context context) {
        return setLanguage(context, new AccountPreference(context).getDefaultLanguage());
    }

    public static Context onAttach(Context context, String defaultLanguage) {
        return setLanguage(context, defaultLanguage);
    }

    public static Context setLanguage(Context context, String language) {
        if (language.equals(Constants.ARABIC))
            language = "ar";
        else if (language.equals(Constants.ENGLISH))
            language="en";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, language);
        }
        return updateResourcesLegacy(context, language);
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static Context updateResources(Context context, String language) {
        try {
            Locale locale = new Locale(language);
            Configuration configuration = new Configuration();
            LocaleList localeList = new LocaleList(locale);
            localeList.setDefault(localeList);
            configuration.setLocales(localeList);
            configuration.setLayoutDirection(locale);
            return context.createConfigurationContext(configuration);
        } catch (Exception e) {
            MLog.trace(e);
        }
        return context;
    }

    private static Context updateResourcesLegacy(Context context, String language) {
        try {
            Locale locale = new Locale(language);
            Locale.setDefault(locale);
            Resources resources = context.getResources();
            Configuration configuration = resources.getConfiguration();
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        } catch (Exception e) {
            MLog.trace(e);
        }
        return context;
    }

    public static void relaunch(Activity activity,Class className) {
        Intent intent = new Intent(activity, className);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
        Runtime.getRuntime().exit(0);
        activity.finish();
    }
}