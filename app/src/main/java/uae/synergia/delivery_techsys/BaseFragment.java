package uae.synergia.delivery_techsys;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import io.reactivex.disposables.CompositeDisposable;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.LocationListener;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.GpsUtils;
import uae.synergia.delivery_techsys.utils.SingleShotLocationProvider;

public abstract class BaseFragment extends Fragment {

    protected static final int locationPermissionRequest = 101;

    protected abstract void dispose();

    public FragmentManager fragmentManager;
    public BaseActivity baseActivity;
    protected CompositeDisposable disposable;
    protected Location mLocation;
    protected SingleShotLocationProvider locationProvider;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        baseActivity = (BaseActivity) getActivity();
        if (baseActivity != null) {
            fragmentManager = baseActivity.fragmentManager;
        }
        disposable = new CompositeDisposable();
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    protected void goBack() {
        if (getActivity().isDestroyed())
            return;
        getActivity().onBackPressed();
    }

    protected void closeKeyboard(View view) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    protected void initLocation(LocationListener locationListener) {
        locationProvider = new SingleShotLocationProvider(getActivity(), locationListener);
        if (checkLocationPermission())
            locationProvider.getLastLocation();
        else
            requestLocationPermission();
    }

    protected void fetchLocation() {
        try {
            if (checkLocationPermission() && locationProvider != null)
                locationProvider.requestLocationUpdate();
        } catch (Exception e) {

        }
    }

    protected void requestLocationPermission() {
        ActivityCompat.requestPermissions(getActivity(), new
                String[]{ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION}, locationPermissionRequest);
    }

    protected boolean checkLocationPermission() {
        int result_1 = ContextCompat.checkSelfPermission(getActivity(),
                ACCESS_FINE_LOCATION);
        int result_2 = ContextCompat.checkSelfPermission(getActivity(),
                ACCESS_COARSE_LOCATION);
        return result_1 == PackageManager.PERMISSION_GRANTED && result_2 == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (disposable != null)
            disposable.dispose();
        dispose();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == locationPermissionRequest) {
            fetchLocation();
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GpsUtils.GPS_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                locationProvider.getLastLocation();
            } else if (resultCode == Activity.RESULT_CANCELED) {
                AlertUtil.showErrorAlertWithAction(getActivity(), getString(R.string.please_enable_enable_as_we_need), new AlertListener() {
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

}

