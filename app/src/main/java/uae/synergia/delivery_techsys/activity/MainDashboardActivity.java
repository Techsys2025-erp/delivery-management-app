package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;

import uae.synergia.delivery_techsys.utils.log.MLog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.signature.ObjectKey;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.model.UserAccount;
import uae.synergia.delivery_techsys.repository.RmaRepository;
import uae.synergia.delivery_techsys.service.ForegroundService;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.Constants;
import uae.synergia.delivery_techsys.utils.FileUploadHelper;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.HomeViewModel;

public class MainDashboardActivity extends BaseActivity implements HomeViewHelper {
    @BindView(R.id.user_name)
    TextView user_name;
    @BindView(R.id.ibMenu)
    ImageButton ibMenu;

    @BindView(R.id.location_name)
    TextView location_name;
    @BindView(R.id.time)
    AppCompatTextView time;
    @BindView(R.id.today_date)
    AppCompatTextView today_date;
    @BindView(R.id.count_delivery)
    AppCompatTextView count_delivery;
    @BindView(R.id.count_delivered)
    AppCompatTextView count_delivered;
    @BindView(R.id.count_pending)
    AppCompatTextView count_pending;
    @BindView(R.id.count_overdue)
    AppCompatTextView count_overdue;
    @BindView(R.id.count_collection)
    MaterialButton count_collection;
    @BindView(R.id.count_collected)
    AppCompatTextView count_collected;
    @BindView(R.id.count_col_pending)
    AppCompatTextView count_col_pending;
    @BindView(R.id.rma_count_jobs)
    AppCompatTextView rma_count_jobs;
    @BindView(R.id.rma_count_done)
    AppCompatTextView rma_count_done;
    @BindView(R.id.rma_count_pending)
    AppCompatTextView rma_count_pending;
    @BindView(R.id.rma_section)
    LinearLayout rma_section;

    private Unbinder unbinder;
    private MProgressDialog progressDialog;
    private MyDB db;
    private MPreference preference;
    private HomeViewModel viewModel;
    private UserAccount userAccount;

    private FusedLocationProviderClient fusedLocationClient;
    private Geocoder geocoder;

    // TEMP: upload-server test button, remove once upload testing is done.
    private static final int REQUEST_TEST_UPLOAD_IMAGE = 9001;
    private FileUploadHelper fileUploadHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dashboard);
        unbinder = ButterKnife.bind(this);
        initUI();
    }

    private void initUI() {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);
        fileUploadHelper = new FileUploadHelper(this);
        preference = new AccountPreference(this);
        userAccount = preference.getAccountPayload();
        db = MyDB.getDatabase(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        geocoder = new Geocoder(this, Locale.getDefault());
        requestLocationAndGeocode();
        requestNotificationPermissionIfNeeded();
        startForegroundServiceIfPermitted();

        if(!TextUtils.isEmpty(userAccount.getEmpName())) {
            String string = userAccount.getUser_name().substring(0, 1).toUpperCase() + userAccount.getUser_name().substring(1);
            user_name.setText(userAccount.getEmpName());
        }

        ibMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPopupMenu(v);
            }
        });

        if (!Constants.SHOW_RMA) {
            rma_section.setVisibility(View.GONE);
        }

        setCount();
    }

    private void showPopupMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.menu_dropdown, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(this::onMenuItemSelected);
        popupMenu.show();
    }

    private boolean onMenuItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.nav_logs) {
            startActivity(new Intent(MainDashboardActivity.this, LogFilesActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.nav_logout) {
            AlertUtil.showErrorAlertWithTwoButtonsAndAction(MainDashboardActivity.this, getString(R.string.are_you_sure_want_to_logout), new AlertListener() {
                @Override
                public void canceled() {

                }

                @Override
                public void actionPerformed() {
                    clearLocalData();
                    try {
                        if (ForegroundService.isMyServiceRunning(MainDashboardActivity.this))
                            stopService(new Intent(MainDashboardActivity.this, ForegroundService.class));
                    } catch (Exception e) {
                        MLog.trace(e);
                    }
                    Intent intent = new Intent(MainDashboardActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }

            });
            return true;
        }
        return false;
    }

    // TEMP: upload-server test flow, remove alongside the menu item above once done.
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_TEST_UPLOAD_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            uploadTestImage(data.getData());
        }
    }

    private void uploadTestImage(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
            byte[] imageBytes = stream.toByteArray();

            Toast.makeText(this, "Uploading test image...", Toast.LENGTH_SHORT).show();
            String fileName = "test_" + System.currentTimeMillis() + ".jpg";
            fileUploadHelper.uploadFileFromBytes(imageBytes, fileName, new FileUploadHelper.UploadCallback() {
                @Override
                public void onSuccess(String fileUrl) {
                    showTestUploadResult(fileUrl);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainDashboardActivity.this, "Upload failed: " + error, Toast.LENGTH_LONG).show();
                }
            });
        } catch (IOException e) {
            Toast.makeText(this, "Could not read image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showTestUploadResult(String fileUrl) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        ImageView preview = new ImageView(this);
        int previewSize = (int) (220 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, previewSize);
        previewParams.bottomMargin = padding;
        preview.setLayoutParams(previewParams);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Glide.with(this).load(fileUrl).into(preview);
        layout.addView(preview);

        TextView urlText = new TextView(this);
        urlText.setText(fileUrl);
        urlText.setTextIsSelectable(true);
        layout.addView(urlText);

        new AlertDialog.Builder(this)
                .setTitle("Uploaded - loaded back from server")
                .setView(layout)
                .setPositiveButton("Copy URL", (dialog, which) -> {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(ClipData.newPlainText("upload url", fileUrl));
                    Toast.makeText(MainDashboardActivity.this, "URL copied", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        AlertUtil.showErrorAlertForYesOrNo(this, getString(R.string.are_you_sure_want_to_exit), new AlertListener() {
            @Override
            public void canceled() {

            }

            @Override
            public void actionPerformed() {
                finishAffinity();
            }
        });
    }
    private void clearLocalData() {
        // Revoke the Odoo token on the server, then forget it here.
        new Thread(() -> {
            OdooLegacyApi.logout();
            preference.setApiToken("");
        }).start();
        db.deliveryDao().clear();
        db.collectionDao().clear();
        db.customerDao().clear();
        db.userDao().clear();
        preference.setSession(null);
        preference.setIs_admin(false);
        preference.setLoggedIn(false);
        preference.setAccountPayload("");
        preference.setOrgDetailPayload("");
    }
    @OnClick(R.id.all_delivery)
    public void delivery() {
        Intent intent = new Intent(MainDashboardActivity.this, DeliveryActivity.class);
        intent.putExtra("state","all");
        startActivity(intent);
    }
    @OnClick(R.id.all_delivered)
    public void all_delivered() {
        Intent intent = new Intent(MainDashboardActivity.this, DeliveryActivity.class);
        intent.putExtra("state","delivered");
        startActivity(intent);
    }
    @OnClick(R.id.all_pending)
    public void all_pending() {
        Intent intent = new Intent(MainDashboardActivity.this, DeliveryActivity.class);
        intent.putExtra("state","pending");
        startActivity(intent);
    }
    @OnClick(R.id.all_overdue_delivery)
    public void all_overdue_delivery() {
        Intent intent = new Intent(MainDashboardActivity.this, DeliveryActivity.class);
        intent.putExtra("state","overdue");
        startActivity(intent);
    }

    @OnClick(R.id.all_collection)
    public void all_collection() {
        Intent intent = new Intent(MainDashboardActivity.this, CollectionActivity.class);
        intent.putExtra("state","all");
        startActivity(intent);

    }
    @OnClick(R.id.all_collected)
    public void all_collected() {
        Intent intent = new Intent(MainDashboardActivity.this, CollectionActivity.class);
        intent.putExtra("state","collected");
        startActivity(intent);
    }
    @OnClick(R.id.all_col_pending)
    public void all_col_pending() {
        Intent intent = new Intent(MainDashboardActivity.this, CollectionActivity.class);
        intent.putExtra("state","pending");
        startActivity(intent);
    }

    @OnClick(R.id.all_rma)
    public void all_rma() {
        Intent intent = new Intent(MainDashboardActivity.this, RmaActivity.class);
        intent.putExtra("state","all");
        startActivity(intent);
    }

    @OnClick(R.id.all_rma_done)
    public void all_rma_done() {
        Intent intent = new Intent(MainDashboardActivity.this, RmaActivity.class);
        intent.putExtra("state","done");
        startActivity(intent);
    }

    @OnClick(R.id.all_rma_pending)
    public void all_rma_pending() {
        Intent intent = new Intent(MainDashboardActivity.this, RmaActivity.class);
        intent.putExtra("state","pending");
        startActivity(intent);
    }

    /**
     * A "location"-typed foreground service can only be started once location
     * permission is actually granted - targeting API 34, the OS throws a
     * SecurityException at startForegroundService() otherwise. Safe to call
     * repeatedly (e.g. from onResume after the user grants permission); it's a
     * no-op once the service is already running.
     */
    private void startForegroundServiceIfPermitted() {
        if (ForegroundService.isMyServiceRunning(this) || !checkLocationPermission())
            return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(new Intent(getApplicationContext(), ForegroundService.class));
        } else
            startService(new Intent(getApplicationContext(), ForegroundService.class));
    }

    private void requestLocationAndGeocode() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        try {
                            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                            if (!addresses.isEmpty()) {
                                String addressLine = addresses.get(0).getAddressLine(0);
                                if(!TextUtils.isEmpty(addressLine))
                                    location_name.setText(addressLine);
                                else if(!TextUtils.isEmpty(addresses.get(0).getSubLocality()))
                                    location_name.setText(addresses.get(0).getSubLocality());
                                else if(!TextUtils.isEmpty(addresses.get(0).getLocality()))
                                    location_name.setText(addresses.get(0).getLocality());

                            }
                        } catch (IOException e) {
                            MLog.trace(e);
                        }
                    }
                });
    }

    private void updateTime() {
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);
        String formattedTime = sdf.format(date);
        if(!TextUtils.isEmpty(formattedTime))
            if (time != null) {
                time.setText(formattedTime);
            }

    }

    private void setCount() {

        int total_delivery = viewModel.total_delivery();
        int total_delivered = viewModel.total_delivered();
        int total_pending = viewModel.total_pending();
        int total_overdue = viewModel.total_overdue();
        int total_collection = viewModel.total_collection();
        int total_collected = viewModel.total_collected();
        int total_col_pending = viewModel.total_col_pending();
        userAccount = preference.getAccountPayload();
        if (!TextUtils.isEmpty(userAccount.getEmpName()) && userAccount.getEmpName().length() > 0) {
            String text = userAccount.getEmpName().substring(0, 1).toUpperCase() + userAccount.getEmpName().substring(1);
            user_name.setText(getString(R.string.welcome) + " " + text);
        }

        count_delivery.setText("" + total_delivery);
        count_delivered.setText("" + total_delivered);
        count_collected.setText("Total Collected : " + total_collected);
        count_pending.setText("" + total_pending);
        count_overdue.setText("Total Overdue Deliveries : " + total_overdue);
        count_collection.setText("" + total_collection);
        count_col_pending.setText("Total Collection Pending " + total_col_pending);
        if (Constants.SHOW_RMA)
            loadRmaCounts();
    }

    private void loadRmaCounts() {
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            int[] counts;
            try {
                counts = RmaRepository.fetchCounts();
            } catch (java.io.IOException e) {
                MLog.trace(e);
                return;
            }
            int total = counts[0];
            int done = counts[1];
            int pending = counts[2];
            runOnUiThread(() -> {
                rma_count_jobs.setText("" + total);
                rma_count_done.setText("" + done);
                rma_count_pending.setText("" + pending);
            });
        });
    }



    @Override
    protected void dispose() {

    }

    @Override
    protected void print() {

    }

    @Override
    public void liveDataLoaded() {

    }

    @Override
    public void showAlert(String msg) {

    }

    @Override
    public void somethingWrong() {

    }

    @Override
    public void showProgress() {
        if (progressDialog != null)
            progressDialog.show();
    }

    @Override
    public void dismissProgress() {
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
                setCount();
            }
        });
    }

    @Override
    public void success(String msg) {

    }

    @Override
    public void showProgressWithMessage() {
        if (isDestroyed())
            return;
        if (progressDialog != null) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (progressDialog != null)
                        progressDialog.show(getString(R.string.please_wait));
                }
            });
        }
    }

    @Override
    public void successCheckIn(String msg) {

    }
    @Override
    protected void onResume() {
        super.onResume();

        if (!TextUtils.isEmpty(userAccount.getEmpName()) && userAccount.getEmpName().length() > 0) {
            String text = userAccount.getEmpName().substring(0, 1).toUpperCase() + userAccount.getEmpName().substring(1);
            user_name.setText(getString(R.string.welcome) + " " + text);
        }

        Date date = new Date();
        SimpleDateFormat sd = new SimpleDateFormat("E, d MMMM yyyy", Locale.ENGLISH);
        String formattedDate = sd.format(date);
        today_date.setText(formattedDate);
        Handler handler = new Handler();
        Runnable updateTimeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTime();
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(updateTimeRunnable);

        if (checkLocationPermission())
            fetchLocation();
        else
            requestLocationPermission();

        startForegroundServiceIfPermitted();

        setCount();
    }
}