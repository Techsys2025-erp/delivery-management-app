package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.tsongkha.spinnerdatepicker.SpinnerDatePickerDialogBuilder;

import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.functions.Consumer;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.AutoCompleteCustomerListAdapter;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;
import uae.synergia.delivery_techsys.pdf.ReportUtils;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;

public class ReportActivity extends BaseActivity implements BaseViewHelper {

    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.etSearch)
    AutoCompleteTextView etSearch;
    @BindView(R.id.date)
    MaterialButton date;

    private DeliveryViewModel viewModel;

    private AutoCompleteCustomerListAdapter customerListAdapter;
    private Unbinder unbinder;
    private String date_ ="",code="";
    private MProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        unbinder = ButterKnife.bind(this);
        initUI();
    }
    private void initUI() {

        title.setText(getString(R.string.delivery_report));
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);
        customerListAdapter = new AutoCompleteCustomerListAdapter(this);
        etSearch.setAdapter(customerListAdapter);

        disposable.add(customerListAdapter.getItemClick().subscribe(new Consumer<CustomerInfo>() {
            @Override
            public void accept(CustomerInfo customer) throws Exception {
                if (customer == null)
                    return;

                if (customer != null) {
                    etSearch.setText(customer.getCustomer_Name(), false);
                    code = customer.getCustomer_Code();

                }
                etSearch.dismissDropDown();
                closeKeyboard(etSearch);
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                MLog.e("Order Fragment", throwable.getMessage());
            }
        }));

        viewModel.loadCustomerData();
        viewModel.getCustomerData().observe(this, new Observer<List<CustomerInfo>>() {
            @Override
            public void onChanged(List<CustomerInfo> customerEntities) {
                dismissProgress();
                if (customerEntities != null) {
                    customerListAdapter.setData(customerEntities);
                }
            }
        });
        viewModel.getCustomerFilter().setValue("");

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s!=null && s.length()==0)
                    code = "";
                viewModel.getCustomerFilter().setValue(s.toString());
            }
        });

    }
    @OnClick(R.id.back)
    public void back() {
        finish();
    }

    @OnClick(R.id.date)
    public void date() {
        SpinnerDatePickerDialogBuilder builder = new SpinnerDatePickerDialogBuilder();
        builder.context(ReportActivity.this)
                .callback(new com.tsongkha.spinnerdatepicker.DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(com.tsongkha.spinnerdatepicker.DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        long time = CommonUtil.fromDate(year, monthOfYear, dayOfMonth);
                        String d = CommonUtil.format_date.format(time);
                        date.setText(d);
                        date_ = CommonUtil.server_format_date.format(time);
                    }
                })
                .spinnerTheme(R.style.NumberPickerStyle)
                .showTitle(true)
                .showDaySpinner(true)
                .defaultDate(Calendar.getInstance());
        builder.build().show();
    }

    @OnClick(R.id.search)
    public void report() {
        showProgress();
        viewModel.loadDeliveredData(code,date_);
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
            }
        });
    }

    @Override
    public void success(String msg) {
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                code = "";
                date_ = "";
                date.setText("DATE");
                ReportUtils.deliveryReport(ReportActivity.this,ReportActivity.this,viewModel.getDeliveryList());
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadCustomers();

    }
}