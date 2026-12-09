package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ShareCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.AutoCompleteUserListAdapter;
import uae.synergia.delivery_techsys.adapter.DeliveryAdapter;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.ExportCallBack;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.MyLinearLayoutManager;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;

public class DeliveryActivity extends BaseActivity implements HomeViewHelper {
    @BindView(R.id.recycle_view)
    RecyclerView recycle_view;
    @BindView(R.id.delivere)
    MaterialButton delivere;
    @BindView(R.id.pending)
    MaterialButton pending;
    @BindView(R.id.etSearch)
    AutoCompleteTextView etSearch;
    @BindView(R.id.swipe_to_refresh)
    SwipeRefreshLayout swipe_to_refresh;
    @BindView(R.id.count_label)
    TextView count_label;
    @BindView(R.id.report)
    MaterialButton report;
    private Unbinder unbinder;
    private DeliveryAdapter adapter;
    private DeliveryViewModel viewModel;
    private MProgressDialog progressDialog;
    private MyDB db;
    private MPreference preference;
    private AutoCompleteUserListAdapter userListAdapter;
    private String state;
    private List<Delivery> deliveryArrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        unbinder = ButterKnife.bind(this);
        initUI();
    }
    private void initUI() {

        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);
        adapter = new DeliveryAdapter(this,getSupportFragmentManager());
        recycle_view.setLayoutManager(new MyLinearLayoutManager(this));
        recycle_view.setAdapter(adapter);
        recycle_view.setItemAnimator(null);
        db = MyDB.getDatabase(this);
        preference = new AccountPreference(this);

        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("state")) {
                state = intent.getStringExtra("state");
                if(state.contains("delivered"))
                    report.setVisibility(View.VISIBLE);
            }
        }

        TextView screenTitle = findViewById(R.id.title);
        if (screenTitle != null) {
            String st = state == null ? "" : state;
            screenTitle.setText(st.contains("delivered") ? "Delivered" : st.contains("overdue") ? "Overdue Deliveries"
                    : st.contains("pending") ? "Pending Deliveries" : "All Deliveries");
        }
        viewModel.loadDeliveryList();
        viewModel.getLiveData_().observe(this, new Observer<PagedList<DeliveryDetail>>() {
            @Override
            public void onChanged(PagedList<DeliveryDetail> deliveries) {
                if(deliveries!=null) {
                    adapter.submitList(deliveries);
                    update_count(deliveries.size());
                }
                dismissProgress();
            }
        });
        swipe_to_refresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                viewModel.loadDeliverys();
            }
        });
        swipe_to_refresh.setColorSchemeResources(android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light);


        adapter.getGo_detail().subscribe(new Consumer<DeliveryDetail>() {
            @Override
            public void accept(DeliveryDetail string) throws Exception {
                Intent intent = new Intent(DeliveryActivity.this, DeliveryDetailActivity.class);
                intent.putExtra("invoice_no", string.getInvoice_number());
                startActivity(intent);
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {

            }
        });
        adapter.getNavigate().subscribe(new Consumer<Delivery>() {
            @Override
            public void accept(Delivery delivery) throws Exception {
                // The "longitude" field holds the customer's location as a full
                // Google Maps URL, e.g. https://www.google.com/maps/search/?api=1&query=25.2048,55.2708
                String mapsUrl = delivery.getLongitude();
                if (!TextUtils.isEmpty(mapsUrl)) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        Toast.makeText(DeliveryActivity.this, "Google Maps app not installed", Toast.LENGTH_SHORT).show();
                    }
                }

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                MLog.e("Error in CustomerList", throwable.getMessage());
            }
        });
        adapter.getCall().subscribe(new Consumer<Delivery>() {
            @Override
            public void accept(Delivery delivery) throws Exception {
                try {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + delivery.getCustomerMob()));
                    startActivity(intent);
                } catch (Exception e) {
                    MLog.trace(e);
                }
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                MLog.e("Error in CustomerList", throwable.getMessage());
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.getSearchFilter().setValue(s.toString());
            }
        });

        userListAdapter = new AutoCompleteUserListAdapter(this);
        etSearch.setAdapter(userListAdapter);

        disposable.add(userListAdapter.getItemClick().subscribe(new Consumer<UserInfo>() {
            @Override
            public void accept(UserInfo customer) throws Exception {
                if (customer == null)
                    return;
                if (customer != null) {
                    etSearch.setText(customer.getEmpName(), false);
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

        viewModel.loadUser();
        viewModel.getUser().observe(this, new Observer<List<UserInfo>>() {
            @Override
            public void onChanged(List<UserInfo> userInfos) {
                dismissProgress();
                if (userInfos != null) {
                    userListAdapter.setData(userInfos);
                }
            }
        });
        viewModel.getUserFilter().setValue("");

    }
    private void  update_count(int count){
        if(!TextUtils.isEmpty(state)) {
            if (state.contains("all"))
                count_label.setText(getString(R.string.total_delivery) + " : " + count);
            else if (state.contains("delivered"))
                count_label.setText(getString(R.string.total_delivered) + " : " + count);
            else if (state.contains("pending"))
                count_label.setText(getString(R.string.total_pending) + " : " + count);
            else if (state.contains("overdue"))
                count_label.setText(getString(R.string.total_overdue_deliveries) + " : " + count);
        }
    }

    @OnClick(R.id.back)
    public void back() {
        finish();
    }

    @OnClick(R.id.delivere)
    public void delivere() {
        viewModel.getFilterDelivery().setValue("delivered");
    }


    @OnClick(R.id.pending)
    public void pending() {
        viewModel.getFilterDelivery().setValue("pending");
    }

    @OnClick(R.id.report)
    public void report() {
        startActivity(new Intent(DeliveryActivity.this, ReportActivity.class));
    }

    @OnClick(R.id.excel)
    public void excel() {

        new RunTaskInBackground<ExportCallBack>() {
            @Override
            public ExportCallBack todo() {
                List<String> deliveryKeys = viewModel.getDelivery_(state);
                List<Delivery> deliveryList = new ArrayList<>();

                if (deliveryKeys != null) {
                    for (String key : deliveryKeys) {
                        Delivery  deliveries = viewModel.getDelivery(key);
                        if (deliveries != null) {
                            deliveryList.add(deliveries);
                        }
                    }
                }

                return CommonUtil.exportToExcel(deliveryList, DeliveryActivity.this,preference);
            }

            @Override
            public void addDisposable(Disposable d) {

            }

            @Override
            public void success(ExportCallBack data) {
                super.success(data);

                to_csv(String.valueOf(data.getFile()));

            }
        };
    }

    public void to_csv(String fil)
    {
        // Creating a inputFile object with specific file path
        File inputFile = new File(fil);
        String fileName = "DSD_Product_List" + CommonUtil.getCurrentDayWeekAndMonth() + ".csv";
        // Creating a outputFile object to write excel data to csv

        File outputFile = null;
        File sdCard = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        File directory = new File(sdCard.getAbsolutePath() + "/Syntrack");
        if (!directory.isDirectory()) {
            directory.mkdirs();
        }
        //file path
        outputFile = new File(directory, fileName);
        try {
            outputFile.createNewFile(); // creating the file inside the folder
        } catch (IOException e1) {
            MLog.trace(e1);
        }


        // For storing data into CSV files
        StringBuffer data = new StringBuffer();

        try {


            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(data.toString().getBytes());
            fos.close();


            ShareCompat.IntentBuilder.from(DeliveryActivity.this)
                    .addStream(FileProvider.getUriForFile(DeliveryActivity.this,
                            DeliveryActivity.this.getPackageName() + ".provider", inputFile))
                    .setType(URLConnection.guessContentTypeFromName(inputFile.getName()))
                    .startChooser();

        } catch (Exception e) {
            MLog.trace(e);
        }

        MLog.d("Conversion of an Excel file to CSV file is done!");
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
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                if (!TextUtils.isEmpty(msg))
                    AlertUtil.informationSnackBar(DeliveryActivity.this, msg);
            }
        });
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
                    swipe_to_refresh.setRefreshing(false);
                    progressDialog.dismiss();
                }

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
    public void onResume() {
        super.onResume();
        viewModel.loadUsers();
        viewModel.getFilterDelivery().setValue(state);
    }
}