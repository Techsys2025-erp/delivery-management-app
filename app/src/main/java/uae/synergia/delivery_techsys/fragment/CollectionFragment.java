package uae.synergia.delivery_techsys.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.functions.Consumer;
import uae.synergia.delivery_techsys.BaseFragment;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.activity.CollectionDetailActivity;
import uae.synergia.delivery_techsys.adapter.CollectionAdapter;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.pdf.ReportUtils;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.MyLinearLayoutManager;
import uae.synergia.delivery_techsys.utils.RunTimerTask;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;


public class CollectionFragment extends BaseFragment implements BaseViewHelper  {

    @BindView(R.id.recycle_view)
    RecyclerView recycle_view;
    @BindView(R.id.swipe_to_refresh)
    SwipeRefreshLayout swipe_to_refresh;
    @BindView(R.id.etSearch)
    EditText etSearch;
    @BindView(R.id.count_label)
    TextView count_label;
    private Unbinder unbinder;

    private CollectionAdapter adapter;
    private DeliveryViewModel viewModel;
    private MProgressDialog progressDialog;

    public CollectionFragment() {

    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_collection, container, false);
        unbinder = ButterKnife.bind(this, view);
        initUI();
        return view;
    }

    private void initUI() {
        progressDialog = new MProgressDialog(getActivity());
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);


        adapter = new CollectionAdapter(getActivity());
        recycle_view.setLayoutManager(new MyLinearLayoutManager(getActivity()));
        recycle_view.setAdapter(adapter);
        recycle_view.setItemAnimator(null);

        viewModel.loadCollection_();
        viewModel.getCollection().observe(getViewLifecycleOwner(), new Observer<PagedList<Collection>>() {
            @Override
            public void onChanged(PagedList<Collection> deliveries) {
                dismissProgress();
                if(deliveries!=null) {
                    adapter.setData(deliveries);
                    count_label.setText(getString(R.string.total_collection) + " : " + deliveries.size());
                }

            }
        });
        swipe_to_refresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                viewModel.loadCollection();
            }
        });
        swipe_to_refresh.setColorSchemeResources(android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light);



        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                new RunTimerTask(1) {
                    @Override
                    public void todo() {
                        viewModel.getFilter_collection().setValue(s.toString());
                    }
                };
            }
        });

        adapter.getGo_detail().subscribe(new Consumer<Collection>() {
            @Override
            public void accept(Collection string) throws Exception {
                Intent intent = new Intent(getActivity(), CollectionDetailActivity.class);
                intent.putExtra("collection", string);
                startActivity(intent);
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {

            }
        });

    }
    @OnClick(R.id.report)
    public void report() {
        viewModel.loadCollected();
    }


    @Override
    public void liveDataLoaded() {

    }

    @Override
    public void showAlert(final String msg) {
        if (getActivity().isDestroyed())
            return;
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                if (!TextUtils.isEmpty(msg))
                    AlertUtil.informationSnackBar(getActivity(), msg);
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
        if (getActivity() == null)
            return;
        if (getActivity().isDestroyed())
            return;
        getActivity().runOnUiThread(new Runnable() {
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
        if (getActivity() == null)
            return;
        if (getActivity().isDestroyed())
            return;
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                if(msg.equalsIgnoreCase("show_report"))
                    ReportUtils.collectionReport(getActivity(),getActivity(),viewModel.getCollectionList());
            }
        });

    }


    @Override
    public void onResume() {
        super.onResume();
        viewModel.getFilter_collection().setValue("");
    }

    @Override
    protected void dispose() {
        if (unbinder != null)
            unbinder.unbind();
        if (viewModel != null)
            viewModel.dispose();
    }
}