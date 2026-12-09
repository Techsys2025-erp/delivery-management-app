package uae.synergia.delivery_techsys.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.fragment.AccountFragment;
import uae.synergia.delivery_techsys.fragment.CollectionFragment;
import uae.synergia.delivery_techsys.fragment.DeliveryFragment;
import uae.synergia.delivery_techsys.interfaces.HomeCommunicator;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.model.UserAccount;
import uae.synergia.delivery_techsys.service.ForegroundService;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.HomeViewModel;

public class HomeActivity extends BaseActivity implements HomeViewHelper, HomeCommunicator {

    @BindView(R.id.bottom_navigation)
    BottomNavigationView bottomNavigationView;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.header)
    View header;

    private DeliveryFragment deliveryFragment;
    private HomeViewModel viewModel;
    private MPreference preference;
    private Unbinder unbinder;
    private MProgressDialog progressDialog;
    private MyDB db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        unbinder = ButterKnife.bind(this);
        initUI();

    }

    @Override
    protected void dispose() {

    }

    @Override
    protected void print() {

    }

    private void initUI() {
        title.setText(R.string.delivery);
        preference = new AccountPreference(this);
        progressDialog = new MProgressDialog(this);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        viewModel.setViewHelper(this);

        bottomNavigationView = (BottomNavigationView) findViewById(R.id.bottom_navigation);
        db = MyDB.getDatabase(this);
        deliveryFragment = new DeliveryFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.framecontainer, new DeliveryFragment()).commit();

        if (!ForegroundService.isMyServiceRunning(this)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(new Intent(getApplicationContext(), ForegroundService.class));
            } else
                startService(new Intent(getApplicationContext(), ForegroundService.class));
        }



        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
                switch (item.getItemId()) {
                    case R.id.delivery:
                        header.setVisibility(View.VISIBLE);
                        title.setText(R.string.delivery);
                        selectedFragment = new DeliveryFragment();
                        break;
                    case R.id.collection:
                        header.setVisibility(View.VISIBLE);
                        title.setText(R.string.collection);
                        selectedFragment = new CollectionFragment();
                        break;
                    case R.id.profile:
                        header.setVisibility(View.GONE);
                        selectedFragment = new AccountFragment();
                        break;
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.framecontainer, selectedFragment)
                            .commit();
                }
                return true;
        });


    }



    @OnClick(R.id.back)
    public void back() {
        finish();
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
                if (progressDialog != null)
                    progressDialog.dismiss();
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
    public void openCustomers() {
        bottomNavigationView.setSelectedItemId(R.id.customer);
    }



}