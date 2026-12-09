package uae.synergia.delivery_techsys;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.Manifest.permission.POST_NOTIFICATIONS;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import io.reactivex.disposables.CompositeDisposable;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.LocationListener;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.DataUtils;
import uae.synergia.delivery_techsys.utils.GpsUtils;
import uae.synergia.delivery_techsys.utils.LanguageHelper;
import uae.synergia.delivery_techsys.utils.SingleShotLocationProvider;

public abstract class BaseActivity extends AppCompatActivity  {
    protected static final int locationPermissionRequest = 101;
    protected static final int notificationPermissionRequest = 102;
    public Context context;
    public Context baseContext;
    public FragmentManager fragmentManager;
    public DataUtils dataUtils;
    protected CompositeDisposable disposable;
    public Location mLocation;
    protected SingleShotLocationProvider locationProvider;
    protected boolean scanEnabled = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;
        disposable = new CompositeDisposable();
        dataUtils = new DataUtils(this);
        fragmentManager = getSupportFragmentManager();
        locationProvider = new SingleShotLocationProvider(this, new LocationListener() {
            @Override
            public void locationFound(Location location) {
                mLocation = location;
            }

            @Override
            public void error(String err) {

            }
        });
    }

    protected abstract void dispose();
    protected void hideSoftKeyBoard(View view) {
        if (view.getWindowToken()!=null) {
            InputMethodManager inputManager = (InputMethodManager)
                    context.getSystemService(Context.INPUT_METHOD_SERVICE);
            inputManager.hideSoftInputFromWindow(view.getWindowToken(),
                    InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }
    ActivityResultLauncher<Intent> printActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                handlePrintResult(result.getResultCode());
            });

    private void handlePrintResult(int resultCode) {
        try {
            if (resultCode == Activity.RESULT_OK) {
                print();
            }
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    protected abstract void print();

    protected void initLocation(LocationListener locationListener) {
        locationProvider = new SingleShotLocationProvider(this, locationListener);
        if (checkLocationPermission())
            locationProvider.getLastLocation();
        else
            requestLocationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();

//        context = this;
    }

    protected void closeKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    protected void closeKeyboard(View view) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    protected void fetchLocation() {
        try {
            if (checkLocationPermission() && locationProvider != null)
                locationProvider.requestLocationUpdate();
        } catch (Exception e) {

        }
    }

    protected void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new
                String[]{ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION}, locationPermissionRequest);
    }

    protected boolean checkLocationPermission() {
        int result_1 = ContextCompat.checkSelfPermission(this,
                ACCESS_FINE_LOCATION);
        int result_2 = ContextCompat.checkSelfPermission(this,
                ACCESS_COARSE_LOCATION);
        return result_1 == PackageManager.PERMISSION_GRANTED && result_2 == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Android 13+ (API 33) requires runtime consent to show any notification,
     * including the foreground service's own persistent one and FCM push
     * notifications. No-op below API 33, where notifications don't need it.
     */
    protected void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{POST_NOTIFICATIONS}, notificationPermissionRequest);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (disposable != null)
            disposable.dispose();
        if (disposable != null)
            disposable.dispose();
        dispose();
    }

    protected void enter() {
        overridePendingTransition(R.anim.slide_from_right, R.anim.slide_to_left);
    }

    protected void exit() {
        overridePendingTransition(R.anim.slide_from_left, R.anim.slide_to_right);
    }

    @Override
    protected void attachBaseContext(Context base) {
        this.baseContext = base;
        super.attachBaseContext(LanguageHelper.onAttach(base));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == locationPermissionRequest) {
            fetchLocation();
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GpsUtils.GPS_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                locationProvider.getLastLocation();
            } else if (resultCode == Activity.RESULT_CANCELED) {
                AlertUtil.showErrorAlertWithAction(this, getString(R.string.please_enable_enable_as_we_need), new AlertListener() {
                    @Override
                    public void canceled() {

                    }

                    @Override
                    public void actionPerformed() {
                        locationProvider.requestLocationUpdate();
                    }
                });
            }
        }
    }

    protected float getDistance(double s_lat, double s_lng) {
        if (mLocation == null)
            return -1;
        try {
            float[] distances = new float[1];
            Location.distanceBetween(s_lat, s_lng,
                    mLocation.getLatitude(), mLocation.getLongitude(),
                    distances);
            MLog.d("Distance: " + distances[0]);
            return distances[0];
        } catch (Exception e) {
            MLog.trace(e);
            return -1;
        }
    }

}



