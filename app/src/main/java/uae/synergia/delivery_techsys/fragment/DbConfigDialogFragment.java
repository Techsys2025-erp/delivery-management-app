package uae.synergia.delivery_techsys.fragment;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import uae.synergia.delivery_techsys.BuildConfig;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.activity.LoginActivity;
import uae.synergia.delivery_techsys.utils.Constants;
import uae.synergia.delivery_techsys.viewmodel.LoginViewModel;

/**
 * DialogFragment version of LoginActivity's old add_config() dialog, tried purely as
 * an experiment at the user's request - functionally identical fields/validation/save
 * behavior. Worth being upfront about what this does and doesn't change: onCreateDialog()
 * below still hands back a plain AlertDialog, so it's still a separate Window with its
 * own compositor Surface under the hood - the same mechanism the iMin logcat flagged.
 * What DialogFragment actually buys is lifecycle correctness (survives rotation/process
 * death via the FragmentManager instead of leaking a Window across a destroyed Activity),
 * not reduced rendering cost. Shares the host Activity's LoginViewModel instance via
 * ViewModelProvider(requireActivity()), same as the dialog read/wrote it directly before.
 */
public class DbConfigDialogFragment extends DialogFragment {

    private static final String DEFAULT_SERVER_URL = Constants.DEFAULT_SERVER_URL;
    private static final String DEFAULT_SERVER_PORT = Constants.DEFAULT_SERVER_PORT;
    private static final String DEFAULT_SERVER_USER = Constants.DEFAULT_SERVER_USER;
    private static final String DEFAULT_SERVER_PASSWORD = Constants.DEFAULT_SERVER_PASSWORD;
    private static final String DEFAULT_DATABASE = Constants.DEFAULT_DATABASE;
    private static final String DEFAULT_MAP_API = Constants.DEFAULT_MAP_API;

    private static final String ARG_FROM_SETTINGS = "from_settings";

    public static DbConfigDialogFragment newInstance(boolean fromSettings) {
        DbConfigDialogFragment fragment = new DbConfigDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_FROM_SETTINGS, fromSettings);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        boolean fromSettings = getArguments() != null && getArguments().getBoolean(ARG_FROM_SETTINGS, false);
        LoginViewModel viewModel = new ViewModelProvider(requireActivity()).get(LoginViewModel.class);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.ConfigDialogTheme);
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.add_configuration, null);
        builder.setView(view);

        TextView title = view.findViewById(R.id.title);
        TextInputLayout api_url_layout = view.findViewById(R.id.api_url_layout);
        TextInputEditText api_url_ed = view.findViewById(R.id.api_url_ed);
        TextInputLayout url_lay = view.findViewById(R.id.url_layout);
        TextInputEditText url_ed = view.findViewById(R.id.url_ed);
        TextInputLayout port_layout = view.findViewById(R.id.port_layout);
        TextInputEditText server_port = view.findViewById(R.id.server_port);
        TextInputLayout user_layout = view.findViewById(R.id.user_layout);
        TextInputEditText server_user = view.findViewById(R.id.server_user);
        TextInputLayout password_layout = view.findViewById(R.id.password_layout);
        TextInputEditText server_pass = view.findViewById(R.id.server_pass);
        TextInputLayout db_layout = view.findViewById(R.id.db_layout);
        TextInputEditText database = view.findViewById(R.id.database);
        TextInputLayout map_api_layout = view.findViewById(R.id.map_api_layout);
        TextInputEditText map_api = view.findViewById(R.id.map_api);
        ImageView back = view.findViewById(R.id.back);
        Button save = view.findViewById(R.id.save);

        // Backend REST API; blank falls back to BuildConfig.API_BASE_URL.
        api_url_ed.setText(ApiClient.baseUrl());

        if (!TextUtils.isEmpty(viewModel.getServerURL())) {
            title.setText(getString(R.string.edit_config));
            url_lay.setHint(getString(R.string.hint_service_link));
            url_ed.setText(viewModel.getServerURL());
        } else {
            title.setText(getString(R.string.edit_config));
            url_lay.setHint(getString(R.string.hint_service_link));
            url_ed.setText(DEFAULT_SERVER_URL);
        }
        if (!TextUtils.isEmpty(viewModel.getServerPort())) {
            port_layout.setHint(getString(R.string.server_port));
            server_port.setText(viewModel.getServerPort());
        } else {
            port_layout.setHint(getString(R.string.server_port));
            server_port.setText(DEFAULT_SERVER_PORT);
        }
        if (!TextUtils.isEmpty(viewModel.getServerID())) {
            user_layout.setHint(getString(R.string.server_user));
            server_user.setText(viewModel.getServerID());
        } else {
            user_layout.setHint(getString(R.string.server_user));
            server_user.setText(DEFAULT_SERVER_USER);
        }
        if (!TextUtils.isEmpty(viewModel.getServerPassword())) {
            password_layout.setHint(getString(R.string.server_pass));
            server_pass.setText(viewModel.getServerPassword());
        } else {
            password_layout.setHint(getString(R.string.server_pass));
            server_pass.setText(DEFAULT_SERVER_PASSWORD);
        }
        if (!TextUtils.isEmpty(viewModel.getDatabase())) {
            db_layout.setHint(getString(R.string.database));
            database.setText(viewModel.getDatabase());
        } else {
            db_layout.setHint(getString(R.string.database));
            database.setText(DEFAULT_DATABASE);
        }
        if (!TextUtils.isEmpty(viewModel.getGoogleMapKey())) {
            map_api_layout.setHint(getString(R.string.map_api));
            map_api.setText(viewModel.getGoogleMapKey());
        } else {
            map_api_layout.setHint(getString(R.string.map_api));
            map_api.setText(DEFAULT_MAP_API);
        }

        back.setOnClickListener(v -> dismiss());

        save.setOnClickListener(v -> {
            String apiUrl = api_url_ed.getText().toString().trim();
            String url = url_ed.getText().toString();
            String port = server_port.getText().toString();
            String user = server_user.getText().toString();
            String pass = server_pass.getText().toString();
            String db = database.getText().toString();
            String api = map_api.getText().toString();
            if (!TextUtils.isEmpty(apiUrl) && !apiUrl.startsWith("http://") && !apiUrl.startsWith("https://")) {
                api_url_layout.setError(getString(R.string.invalid_api_url));
                return;
            }
            if (TextUtils.isEmpty(url)) {
                url_lay.setError(getString(R.string.empty_url));
                return;
            }
            if (TextUtils.isEmpty(port)) {
                port_layout.setError(getString(R.string.empty_port));
                return;
            }
            if (TextUtils.isEmpty(user)) {
                user_layout.setError(getString(R.string.empty_id));
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                password_layout.setError(getString(R.string.empty_pass));
                return;
            }
            if (TextUtils.isEmpty(db)) {
                db_layout.setError(getString(R.string.empty_database));
                return;
            }

            viewModel.addConfigs(url, port, user, pass, db, api);
            // Store only an override; matching the build default keeps future build changes effective.
            viewModel.setApiBaseUrl(apiUrl.equals(BuildConfig.API_BASE_URL) ? "" : apiUrl);
            if (!api.isEmpty()) {
                try {
                    ApplicationInfo ai = requireContext().getPackageManager()
                            .getApplicationInfo(requireContext().getPackageName(), PackageManager.GET_META_DATA);
                    Bundle bundle = ai.metaData;
                    bundle.putString("com.google.android.geo.API_KEY", api);
                } catch (PackageManager.NameNotFoundException e) {
                    MLog.trace(e);
                }
            }

            dismiss();
        });

        Dialog dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setCancelable(fromSettings);
        dialog.setCanceledOnTouchOutside(fromSettings);
        setCancelable(fromSettings);
        return dialog;
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (getActivity() instanceof LoginActivity) {
            ((LoginActivity) getActivity()).refreshConnectedServerLabel();
        }
    }
}
