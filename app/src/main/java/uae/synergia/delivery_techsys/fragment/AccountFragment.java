package uae.synergia.delivery_techsys.fragment;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.os.Bundle;

import androidx.lifecycle.ViewModelProvider;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseFragment;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.activity.LoginActivity;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.model.UserAccount;
import uae.synergia.delivery_techsys.service.ForegroundService;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;


public class AccountFragment extends BaseFragment implements BaseViewHelper {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    private Unbinder unbinder;
    @BindView(R.id.name)
    TextView name;
    @BindView(R.id.user_name)
    TextView user_name;
    @BindView(R.id.emp_code)
    TextView emp_code;
    @BindView(R.id.email)
    TextView email;
    @BindView(R.id.phone)
    TextView phone;
    @BindView(R.id.logout)
    TextView logout;
    private MPreference preference;
    private UserAccount userAccount;
    private MyDB db;
    private Delivery delivery;
    private DeliveryViewModel viewModel;
    public AccountFragment() {

    }

    public static AccountFragment newInstance(String param1, String param2) {
        AccountFragment fragment = new AccountFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    protected void dispose() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);
        unbinder = ButterKnife.bind(this, view);
        initUI();
        return view;
    }

    private void initUI(){
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        preference = new AccountPreference(getActivity());
        userAccount = preference.getAccountPayload();
        db = MyDB.getDatabase(getActivity());
        user_name.setEnabled(false);
        emp_code.setEnabled(false);
        email.setEnabled(false);
        phone.setEnabled(false);
        if(!TextUtils.isEmpty(userAccount.getUser_name())) {
            String string = userAccount.getUser_name().substring(0, 1).toUpperCase() + userAccount.getUser_name().substring(1);
            name.setText(string);
        }
        if(!TextUtils.isEmpty(userAccount.getEmpName()))
            user_name.setText(userAccount.getEmpName());
        if(!TextUtils.isEmpty(userAccount.getEmpCode()))
            emp_code.setText(userAccount.getEmpCode());
        if(!TextUtils.isEmpty(userAccount.getEmailID()))
            email.setText(userAccount.getEmailID());
        if(!TextUtils.isEmpty(userAccount.getTelNo()))
            phone.setText(userAccount.getTelNo());
    }
    @OnClick(R.id.logout)
    public void logout() {
        AlertUtil.showErrorAlertWithTwoButtonsAndAction(getActivity(), getString(R.string.are_you_sure_want_to_logout), new AlertListener() {
            @Override
            public void canceled() {

            }

            @Override
            public void actionPerformed() {
                clearLocalData();
                try {
                    if (ForegroundService.isMyServiceRunning(getActivity()))
                        getActivity().stopService(new Intent(getActivity(), ForegroundService.class));
                } catch (Exception e) {
                    MLog.trace(e);
                }
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                getActivity().finish();
            }

        });
    }
    private void clearLocalData() {
        db.deliveryDao().clear();
        db.collectionDao().clear();
        db.customerDao().clear();
        db.userDao().clear();
        preference.setIs_admin(false);
        preference.setLoggedIn(false);
        preference.setAccountPayload("");
        preference.setOrgDetailPayload("");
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

    }

    @Override
    public void dismissProgress() {

    }

    @Override
    public void success(String msg) {

    }
}