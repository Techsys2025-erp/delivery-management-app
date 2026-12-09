package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import androidx.core.app.ShareCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.AutoCompleteUserListAdapter;
import uae.synergia.delivery_techsys.adapter.CollectionMainAdapter;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.ExportCallBack;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.pdf.ReportUtils;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.MyLinearLayoutManager;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;
import uae.synergia.delivery_techsys.utils.RunTimerTask;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;

public class CollectionActivity extends BaseActivity implements HomeViewHelper {
    @BindView(R.id.recycle_view) RecyclerView recycle_view;
    @BindView(R.id.collected) MaterialButton collected;
    @BindView(R.id.pending) MaterialButton pending;
    @BindView(R.id.etSearch) AutoCompleteTextView etSearch;
    @BindView(R.id.swipe_to_refresh) SwipeRefreshLayout swipe_to_refresh;
    @BindView(R.id.count_label) TextView count_label;
    @BindView(R.id.report) MaterialButton report;

    private Unbinder unbinder;
    private CollectionMainAdapter adapter;
    private DeliveryViewModel viewModel;
    private MProgressDialog progressDialog;
    private MyDB db;
    private MPreference preference;
    private AutoCompleteUserListAdapter userListAdapter;
    private String state;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection);
        unbinder = ButterKnife.bind(this);
        initUI();
    }

    private void initUI() {
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);

        adapter = new CollectionMainAdapter(this, getSupportFragmentManager());
        recycle_view.setLayoutManager(new MyLinearLayoutManager(this));
        recycle_view.setAdapter(adapter);
        recycle_view.setItemAnimator(null);

        db = MyDB.getDatabase(this);
        preference = new AccountPreference(this);

        // Get intent data
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("state")) {
            state = intent.getStringExtra("state");
            if (state.contains("collected")) {
                report.setVisibility(View.VISIBLE);
            }
        }
        TextView screenTitle = findViewById(R.id.title);
        if (screenTitle != null) {
            String st = state == null ? "" : state;
            screenTitle.setText(st.contains("collected") ? "Collected" : st.contains("pending") ? "Pending Collections" : "All Collections");
        }

        viewModel.loadCollectionList();
        viewModel.getCollection().observe(this, collections -> {
            if (collections != null) {
                adapter.submitList(collections);
                update_count(collections.size());
            }
            dismissProgress();
        });

        swipe_to_refresh.setOnRefreshListener(() -> viewModel.loadCollect());
        swipe_to_refresh.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                new RunTimerTask(1) {
                    @Override public void todo() {
                        viewModel.getSearchFilter().setValue(s.toString());
                    }
                };
            }
        });

        adapter.getGo_detail().subscribe(
                collection -> {
                    Intent detailIntent = new Intent(CollectionActivity.this, CollectionDetailActivity.class);
                    detailIntent.putExtra("collection", collection);
                    startActivity(detailIntent);
                },
                throwable -> MLog.e("CollectionActivity", throwable.getMessage())
        );

        userListAdapter = new AutoCompleteUserListAdapter(this);
        etSearch.setAdapter(userListAdapter);

        disposable.add(userListAdapter.getItemClick().subscribe(
                customer -> {
                    if (customer != null) {
                        etSearch.setText(customer.getEmpName(), false);
                        if (!TextUtils.isEmpty(customer.getEmpCode())) {
                            viewModel.getSearchFilter().setValue(customer.getEmpCode());
                        }
                        etSearch.dismissDropDown();
                        closeKeyboard(etSearch);
                    }
                },
                throwable -> MLog.e("CollectionActivity", throwable.getMessage())
        ));

        viewModel.loadUser();
        viewModel.getUser().observe(this, userInfos -> {
            dismissProgress();
            if (userInfos != null) {
                userListAdapter.setData(userInfos);
            }
        });

        viewModel.getUserFilter().setValue("");
    }

    @OnClick(R.id.back) public void back() {
        finish();
    }

    @OnClick(R.id.report) public void report() {
        viewModel.loadCollected();
    }

    @OnClick(R.id.collected) public void collected() {
        viewModel.getFilter_collection().setValue("Y");
    }

    @OnClick(R.id.pending) public void pending() {
        viewModel.getFilter_collection().setValue("pending");
    }

    @OnClick(R.id.excel) public void excel() {
        new RunTaskInBackground<ExportCallBack>() {
            @Override public ExportCallBack todo() {
                List<Collection> collections = viewModel.getAllCollection(state);
                return CommonUtil.exportToExcel1(collections, CollectionActivity.this, preference);
            }

            @Override public void addDisposable(Disposable d) {}

            @Override public void success(ExportCallBack data) {
                super.success(data);
                to_csv(String.valueOf(data.getFile()));
            }
        };
    }

    private void to_csv(String filePath) {
        File inputFile = new File(filePath);
        String fileName = "DSD_Product_List" + CommonUtil.getCurrentDayWeekAndMonth() + ".csv";

        File outputFile = null;
        File sdCard = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        File directory = new File(sdCard.getAbsolutePath() + "/Syntrack");
        if (!directory.isDirectory()) {
            directory.mkdirs();
        }

        outputFile = new File(directory, fileName);
        try {
            outputFile.createNewFile();
        } catch (IOException e1) {
            MLog.trace(e1);
        }

        try {
            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(new StringBuffer().toString().getBytes());
            fos.close();

            ShareCompat.IntentBuilder.from(this)
                    .addStream(FileProvider.getUriForFile(this,
                            getPackageName() + ".provider", inputFile))
                    .setType(URLConnection.guessContentTypeFromName(inputFile.getName()))
                    .startChooser();
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    private void update_count(int count) {
        if (!TextUtils.isEmpty(state)) {
            if (state.contains("all")) {
                count_label.setText(getString(R.string.total_collection) + " : " + count);
            } else if (state.contains("collected")) {
                count_label.setText(getString(R.string.total_collected) + " : " + count);
            } else if (state.contains("pending")) {
                count_label.setText(getString(R.string.total_collection_pending) + " : " + count);
            }
        }
    }

    @Override protected void dispose() {
        if (unbinder != null) unbinder.unbind();
        if (viewModel != null) viewModel.dispose();
    }

    @Override protected void print() {}
    @Override public void liveDataLoaded() {}
    @Override public void somethingWrong() {}

    @Override
    public void showAlert(String msg) {
        if (isDestroyed()) return;
        runOnUiThread(() -> {
            dismissProgress();
            if (!TextUtils.isEmpty(msg)) {
                AlertUtil.informationSnackBar(CollectionActivity.this, msg);
            }
        });
    }

    @Override
    public void showProgress() {
        if (progressDialog != null) progressDialog.show();
    }

    @Override
    public void dismissProgress() {
        if (isDestroyed()) return;
        runOnUiThread(() -> {
            if (progressDialog != null) {
                swipe_to_refresh.setRefreshing(false);
                progressDialog.dismiss();
            }
        });
    }

    @Override
    public void success(String msg) {
        if (isDestroyed()) return;
        runOnUiThread(() -> {
            dismissProgress();
            if (msg.equalsIgnoreCase("show_report")) {
                ReportUtils.collectionReport(this, this, viewModel.getCollectionList());
            }
        });
    }

    @Override
    public void showProgressWithMessage() {
        if (isDestroyed()) return;
        if (progressDialog != null) {
            runOnUiThread(() -> {
                if (progressDialog != null) {
                    progressDialog.show(getString(R.string.please_wait));
                }
            });
        }
    }

    @Override public void successCheckIn(String msg) {}

    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadUsers();
        viewModel.getFilter_collection().setValue(state);
    }
}