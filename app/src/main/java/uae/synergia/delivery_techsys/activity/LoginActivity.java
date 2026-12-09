package uae.synergia.delivery_techsys.activity;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;



import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.BuildConfig;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.fragment.DbConfigDialogFragment;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.LoginViewHelper;
import uae.synergia.delivery_techsys.repository.LoginRepository;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.AppPasswordHelper;
import uae.synergia.delivery_techsys.utils.Constants;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.LoginViewModel;

public class LoginActivity extends BaseActivity implements LoginViewHelper {

    @BindView(R.id.etUsername)
    TextInputEditText etUsername;
    @BindView(R.id.etPassword)
    TextInputEditText etPassword;

    @BindView(R.id.btnSettings)
    LinearLayout btnSettings;

    @BindView(R.id.tvVersion)
    TextView tvVersion;

    @BindView(R.id.tvConnectedServer)
    TextView tvConnectedServer;

    @BindView(R.id.ivToggleLoginPassword)
    ImageView ivToggleLoginPassword;

    private boolean loginPasswordVisible = false;

    private Unbinder unbinder;
    private LoginViewModel viewModel;
    private MProgressDialog progressDialog;
    String name ="", password ="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        unbinder = ButterKnife.bind(this);

        // No permission requests on the login screen anymore - MainDashboardActivity
        // (where gotoHome() below lands after a successful login) already requests
        // location permission itself in its own onResume(), and DeliveryDetailActivity
        // requests storage permission where it's actually needed. Asking here too was
        // redundant, and meant a system permission dialog could appear before the user
        // had even logged in.
        initUI();
    }

    private MPreference preference;

    private void initUI() {
        preference = new AccountPreference(this);
        preference.setActiveLoginPage(true);
        bootstrapDefaultServerConfig();
        progressDialog = new MProgressDialog(this);
        viewModel = new ViewModelProvider(LoginActivity.this).get(LoginViewModel.class);
        viewModel.setViewHelper(this);
        etUsername.setText(preference.getUserName());
        etPassword.setText("");
        tvVersion.setText("Version " + BuildConfig.VERSION_NAME);
        updateConnectedServerLabel();

        // Set click listener for settings button
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAppPasswordPrompt(true);
            }
        });

        ivToggleLoginPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginPasswordVisible = !loginPasswordVisible;
                if (loginPasswordVisible) {
                    etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ivToggleLoginPassword.setImageResource(R.drawable.ic_visibility_24dp);
                } else {
                    etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ivToggleLoginPassword.setImageResource(R.drawable.ic_visibility_off_24dp);
                }
                etPassword.setSelection(etPassword.getText().length());
            }
        });
    }

    private void bootstrapDefaultServerConfig() {
        if (TextUtils.isEmpty(preference.getServerURL())) {
            preference.setServerURL(Constants.DEFAULT_SERVER_URL);
            preference.setServerPort(Constants.DEFAULT_SERVER_PORT);
            preference.setServerID(Constants.DEFAULT_SERVER_USER);
            preference.setServerPassword(Constants.DEFAULT_SERVER_PASSWORD);
            preference.setDatabase(Constants.DEFAULT_DATABASE);
            preference.setGoogleMapKey(Constants.DEFAULT_MAP_API);
        }
    }

    public void refreshConnectedServerLabel() {
        updateConnectedServerLabel();
    }

    private void updateConnectedServerLabel() {
        String url = preference.getServerURL();
        String port = preference.getServerPort();
        if (TextUtils.isEmpty(url) || TextUtils.isEmpty(port)) {
            tvConnectedServer.setText(getString(R.string.not_connected));
            tvConnectedServer.setBackgroundResource(R.drawable.chip_bg_red);
            tvConnectedServer.setTextColor(getResources().getColor(R.color.red_active));
        } else {
            tvConnectedServer.setText(getString(R.string.server_connected));
            tvConnectedServer.setBackgroundResource(R.drawable.chip_bg_green);
            tvConnectedServer.setTextColor(getResources().getColor(R.color.green_active));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (preference != null) {
            updateConnectedServerLabel();
        }
    }

//
//    @OnClick(R.id.btnLogin)
//    public void btnLogin() {
//
//         name = etUsername.getText().toString();
//         password = etPassword.getText().toString();
//        if (TextUtils.isEmpty(name)) {
//            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_userName));
//            return;
//        }
//        if (TextUtils.isEmpty(password)) {
//            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_password));
//            return;
//        }
//        closeKeyboard(etPassword);
//        showProgress();
//
//        ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.execute(new Runnable() {
//            @Override
//            public void run() {
//                Connection connection = null;
//                PreparedStatement statement = null;
//                ResultSet resultSet = null;
//
//                try {
//                    Class.forName("net.sourceforge.jtds.jdbc.Driver");
//                    try {
//                        connection = DatabaseHelper.getConnection();
//                    } catch (SQLException e) {
//                        e.printStackTrace();
//                        showAlert("Error connecting to the database: " + e.getMessage());
//                        Log.e("Price Checker : ", "Error connecting to the database: " + e.getMessage());
//                        return;
//                    }
//                    // Prepare the SQL statement with parameters for username and password
//                    String sql = "SELECT * FROM delivery_data WHERE user_name = ? AND password = ?";
//                    statement = connection.prepareStatement(sql);
//                    statement.setString(1, name);
//                    statement.setString(2, password);
//
//                    resultSet = statement.executeQuery();
//
//                    if (resultSet.next()) {
//                        runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                gotoHome();
//                                Toast.makeText(LoginActivity.this, "Valid credentials, user exists in the database", Toast.LENGTH_SHORT).show();
//                            }
//                        });
//
//                    } else {
//                        runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                dismissProgress();
//                                Toast.makeText(LoginActivity.this, "Invalid credentials, user does not exist in the database or password is incorrect", Toast.LENGTH_SHORT).show();
//                            }
//                        });
//                    }
//                } catch (SQLException | ClassNotFoundException e) {
//                    e.printStackTrace();
//                } finally {
//                    // Close the resources
//                    try {
//                        if (resultSet != null) {
//                            resultSet.close();
//                        }
//                        if (statement != null) {
//                            statement.close();
//                        }
//                        if (connection != null) {
//                            connection.close();
//                        }
//                    } catch (SQLException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//        });
//
//
//
//
//    }

    @OnClick(R.id.btnLogin)
    public void btnLogin() {
        name = etUsername.getText().toString();
        password = etPassword.getText().toString();

        if (TextUtils.isEmpty(name)) {
            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_userName));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_password));
            return;
        }
        if (TextUtils.isEmpty(preference.getServerURL()) || TextUtils.isEmpty(preference.getServerPort())) {
            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.server_not_configured));
            return;
        }
        closeKeyboard(etPassword);
        showProgress();

        // Every login (admin included) is checked by the backend; only a valid
        // user_name/password gets into the dashboard.
        viewModel.login(name, password, new LoginRepository.LoginCallback() {
            @Override
            public void onSuccess(boolean isAdmin) {
                runOnUiThread(() -> {
                    if (isDestroyed())
                        return;
                    Toast.makeText(LoginActivity.this, R.string.login_valid_credentials, Toast.LENGTH_SHORT).show();
                    gotoHome();
                });
            }

            @Override
            public void onInvalidCredentials() {
                showAlert(getString(R.string.login_invalid_credentials));
            }

            @Override
            public void onError(String message) {
                showAlert(getString(R.string.login_server_error, message == null ? "" : message));
            }
        });
    }


    @Override
    protected void dispose() {
        if (unbinder != null)
            unbinder.unbind();
        if (viewModel != null)
            viewModel.dispose();
    }

    @Override
    protected void print() {

    }

    @Override
    public void emptyUserName() {
        dismissProgress();
        AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_userName));
    }

    @Override
    public void emptyPassword() {
        dismissProgress();
        AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_password));
    }


    @Override
    public void showAlert(final String msg) {
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                AlertUtil.errorSnackBar(LoginActivity.this, msg);
            }
        });
    }


    @Override
    public void somethingWrong() {
        showAlert(getString(R.string.something_went_wrong));
    }

    @Override
    public void showProgress() {
        progressDialog.show();
    }

    @Override
    public void dismissProgress() {
        progressDialog.dismiss();
    }

    @Override
    public void gotoHome() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                preference.setActiveLoginPage(false);
                preference.setUserName(name);
                // Odoo gave us a token (saved in LoginRepository); the password is not kept on the phone.
                preference.setPassword("");
                preference.setSession("0000");
                startActivity(new Intent(getApplicationContext(), MainDashboardActivity.class));
                finish();
            }
        });

    }

    @Override
    public void success(String msg) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDialog != null)
            progressDialog.dismiss();
    }

    private void showAppPasswordPrompt(final boolean fromSettings) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_app_password, null);
        final TextInputEditText etAppPassword = view.findViewById(R.id.etAppPassword);
        ImageView togglePassword = view.findViewById(R.id.ivTogglePassword);
        ImageView back = view.findViewById(R.id.back);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnConfirm = view.findViewById(R.id.btnConfirm);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(fromSettings);
        dialog.setCanceledOnTouchOutside(fromSettings);
        dialog.show();

        final boolean[] passwordVisible = {false};
        togglePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                passwordVisible[0] = !passwordVisible[0];
                if (passwordVisible[0]) {
                    etAppPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    togglePassword.setImageResource(R.drawable.ic_visibility_24dp);
                } else {
                    etAppPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    togglePassword.setImageResource(R.drawable.ic_visibility_off_24dp);
                }
                etAppPassword.setSelection(etAppPassword.getText().length());
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String entered = etAppPassword.getText() == null
                        ? "" : etAppPassword.getText().toString().trim();
                if (TextUtils.isEmpty(entered)) {
                    AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.empty_app_password));
                    return;
                }
                showProgress();
                AppPasswordHelper.verifyPassword(entered, new AppPasswordHelper.VerifyCallback() {
                    @Override
                    public void onVerified(boolean verified) {
                        dismissProgress();
                        etAppPassword.setText("");
                        if (verified) {
                            dialog.dismiss();
                            showDbConfigDialog(fromSettings);
                        } else {
                            AlertUtil.errorSnackBar(LoginActivity.this, getString(R.string.wrong_app_password));
                        }
                    }

                    @Override
                    public void onError(String message) {
                        dismissProgress();
                        etAppPassword.setText("");
                        AlertUtil.errorSnackBar(LoginActivity.this, message);
                    }
                });
            }
        });
    }

    private void showDbConfigDialog(boolean fromSettings) {
        DbConfigDialogFragment.newInstance(fromSettings).show(getSupportFragmentManager(), "db_config");
    }

}
