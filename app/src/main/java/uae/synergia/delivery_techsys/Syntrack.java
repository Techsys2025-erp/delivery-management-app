package uae.synergia.delivery_techsys;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import androidx.appcompat.app.AppCompatDelegate;

import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.sync.PendingUploadService;
import uae.synergia.delivery_techsys.utils.LanguageHelper;


public class Syntrack extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init(this);
//        Fabric.with(this, new Crashlytics());
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        }
//        NotificationHelper.createChannel(this);
        // Pick up deliveries saved for later in an earlier session.
        PendingUploadService.scheduleIfPending(this);
    }
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LanguageHelper.onAttach(base));
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LanguageHelper.onAttach(this);
    }
}
