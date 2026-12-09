package uae.synergia.delivery_techsys.utils;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import uae.synergia.delivery_techsys.interfaces.LocationListener;

public class SingleShotLocationProvider {

    private final Context context;
    private final LocationListener callback;
    private FusedLocationProviderClient
            mFusedLocationClient;

    public SingleShotLocationProvider(Context context, LocationListener callback) {
        this.context = context;
        this.callback = callback;
        mFusedLocationClient
                = LocationServices
                .getFusedLocationProviderClient(context);
    }


    public void requestLocationUpdate() {
        new GpsUtils(context).turnGPSOn(new GpsUtils.onGpsListener() {
            @Override
            public void gpsStatus(boolean isGPSEnable) {
                getLastLocation();
            }
        });
    }

    @SuppressLint("MissingPermission")
    public void getLastLocation() {
        if (isLocationEnabled()) {
            mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                @Override
                public void onComplete(@NonNull Task<Location> task) {
                    try {
                        Location location = task.getResult();
                        if (location == null) {
                            requestNewLocationData();
                        } else if (callback != null)
                            callback.locationFound(location);
                    } catch (Exception e) {
                        MLog.trace(e);
                    }
                }
            });
        }
    }

    private boolean isLocationEnabled() {
        LocationManager
                locationManager
                = (LocationManager) context.getSystemService(
                Context.LOCATION_SERVICE);
        return locationManager
                .isProviderEnabled(
                        LocationManager.GPS_PROVIDER)
                || locationManager
                .isProviderEnabled(
                        LocationManager.NETWORK_PROVIDER);
    }

    @SuppressLint("MissingPermission")
    private void requestNewLocationData() {
        LocationRequest mLocationRequest = new LocationRequest();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(5);
        mLocationRequest.setFastestInterval(0);
        mLocationRequest.setNumUpdates(1);
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
        mFusedLocationClient
                .requestLocationUpdates(
                        mLocationRequest,
                        mLocationCallback,
                        Looper.myLooper());
    }

    private LocationCallback mLocationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(LocationResult locationResult) {
            if (callback != null)
                callback.locationFound(locationResult.getLastLocation());
        }
    };
}