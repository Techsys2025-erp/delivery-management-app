package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.os.Bundle;

import androidx.lifecycle.ViewModelProvider;

import butterknife.ButterKnife;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.SplashViewHelper;
import uae.synergia.delivery_techsys.viewmodel.SplashViewModel;

public class SplashActivity extends BaseActivity implements SplashViewHelper {

    private Unbinder unbinder;
    private SplashViewModel viewModel;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        unbinder = ButterKnife.bind(this);
        initUI();
    }

    private void initUI() {
        viewModel = new ViewModelProvider(this).get(SplashViewModel.class);
        viewModel.setHelper(this);
    }



    @Override
    protected void dispose() {
        try {
            if (unbinder != null)
                unbinder.unbind();
            if (viewModel != null)
                viewModel.dispose();
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    @Override
    protected void print() {

    }

    @Override
    public void gotoHome() {
        startActivity(new Intent(getApplicationContext(), MainDashboardActivity.class));
        finish();
        enter();
    }

    @Override
    public void gotoLogin() {
        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
        finish();
        enter();
    }

    @Override
    public void gotoDashboard() {
        startActivity(new Intent(getApplicationContext(), MainDashboardActivity.class));
        finish();
        enter();
    }

}
