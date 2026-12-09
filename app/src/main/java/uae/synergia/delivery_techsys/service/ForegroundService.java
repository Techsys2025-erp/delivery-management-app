package uae.synergia.delivery_techsys.service;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

import io.reactivex.disposables.CompositeDisposable;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.activity.HomeActivity;
import uae.synergia.delivery_techsys.activity.MainDashboardActivity;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.repository.SyncHelper;
import uae.synergia.delivery_techsys.utils.log.MLog;
import uae.synergia.delivery_techsys.utils.log.TelegramLogger;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

public class ForegroundService extends Service {
    public static final String CHANNEL_ID = "ForegroundServiceChannel";
    private SyncHelper syncHelper;
    private RemoteHelper remoteHelper;
    private Location mLocation;
    private CompositeDisposable disposable;
    private FusedLocationProviderClient
            mFusedLocationClient;
    private AccountPreference preference;

    @Override
    public void onCreate() {
        super.onCreate();
        preference=new AccountPreference(getApplicationContext());
        createNotificationChannel();
        Intent notificationIntent = new Intent(this, MainDashboardActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        notification = new NotificationCompat.Builder(this, CHANNEL_ID);
        else
            notification = new NotificationCompat.Builder(this);
        notification.setContentTitle("App is running in background")
                .setSmallIcon(R.drawable.ic_notification_icon)
                .setContentIntent(pendingIntent)
                .build();
        startForeground(1, notification.build());
        disposable = new CompositeDisposable();
        MPreference preference = new AccountPreference(getApplicationContext());
        remoteHelper = new RemoteHelper(preference, getApplicationContext());
        syncHelper = new SyncHelper(MyDB.getDatabase(getApplicationContext()), remoteHelper, preference);
        mFusedLocationClient = LocationServices
                .getFusedLocationProviderClient(getApplicationContext());

        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        crashlytics.setCustomKey("IP Address", preference.getServerURL());

    }

    @SuppressLint("CheckResult")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {


        return START_STICKY;
    }

    private void fetchLocation() {
        try {
            if (checkLocationPermission())
                mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                    @Override
                    public void onComplete(@NonNull Task<Location> task) {
                        try {
                            mLocation = task.getResult();
                        } catch (Exception e) {
                            MLog.trace(e);
                        }
                    }
                });
        } catch (Exception e) {
            MLog.e("Error while fetch location");
            TelegramLogger.logError("ForegroundService", "Error while fetching location", e);
        }
    }

    private boolean checkLocationPermission() {
        int result_1 = ContextCompat.checkSelfPermission(getApplicationContext(),
                ACCESS_FINE_LOCATION);
        int result_2 = ContextCompat.checkSelfPermission(getApplicationContext(),
                ACCESS_COARSE_LOCATION);
        return result_1 == PackageManager.PERMISSION_GRANTED && result_2 == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean isMyServiceRunning(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (ForegroundService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (disposable != null)
            disposable.dispose();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }
}