package uae.synergia.delivery_techsys.fragment;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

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
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.functions.Consumer;
import uae.synergia.delivery_techsys.BaseFragment;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.activity.DeliveryDetailActivity;
import uae.synergia.delivery_techsys.activity.ReportActivity;
import uae.synergia.delivery_techsys.adapter.DeliveryAdapter;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.pdf.ReportUtils;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.MyLinearLayoutManager;
import uae.synergia.delivery_techsys.utils.RunTimerTask;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;

public class DeliveryFragment extends BaseFragment implements BaseViewHelper {

    @BindView(R.id.recycle_view)
    RecyclerView recycle_view;
    @BindView(R.id.swipe_to_refresh)
    SwipeRefreshLayout swipe_to_refresh;
    @BindView(R.id.etSearch)
    EditText etSearch;
    @BindView(R.id.count_label)
    TextView count_label;
    private Unbinder unbinder;
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private List<Delivery> deliveryList = new ArrayList<>();

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private DeliveryAdapter adapter;
    private DeliveryViewModel viewModel;
    private MProgressDialog progressDialog;
    public DeliveryFragment() {

    }

    public static DeliveryFragment newInstance(String param1, String param2) {
        DeliveryFragment fragment = new DeliveryFragment();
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_delivery, container, false);
        unbinder = ButterKnife.bind(this, view);
        initUI();
        return view;
    }

    private void initUI() {
        progressDialog = new MProgressDialog(getActivity());
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);

        adapter = new DeliveryAdapter(getActivity(),getActivity().getSupportFragmentManager());
        recycle_view.setLayoutManager(new MyLinearLayoutManager(getActivity()));
        recycle_view.setAdapter(adapter);
        recycle_view.setItemAnimator(null);

        viewModel.loadDelivery_();
        viewModel.getLiveData().observe(getViewLifecycleOwner(), new Observer<PagedList<DeliveryDetail>>() {
            @Override
            public void onChanged(PagedList<DeliveryDetail> deliveries) {
                dismissProgress();
                if(deliveries!=null)
                    adapter.submitList(deliveries);
                count_label.setText(getString(R.string.total_delivery) + " : " + deliveries.size());

            }
        });

        swipe_to_refresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                viewModel.loadDelivery();
            }
        });
        swipe_to_refresh.setColorSchemeResources(android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light);

        adapter.getGo_detail().subscribe(new Consumer<DeliveryDetail>() {
            @Override
            public void accept(DeliveryDetail string) throws Exception {
                Intent intent = new Intent(getActivity(), DeliveryDetailActivity.class);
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
                    if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        Toast.makeText(getActivity(), "Google Maps app not installed", Toast.LENGTH_SHORT).show();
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
                new RunTimerTask(1) {
                    @Override
                    public void todo() {
                        viewModel.getFilterDelivery().setValue(s.toString());
                    }
                };
            }
        });
    }
    @OnClick(R.id.report)
    public void report() {
        startActivity(new Intent(getActivity(), ReportActivity.class));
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
        if (progressDialog != null)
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

    }


    @Override
    public void onResume() {
        super.onResume();
        viewModel.getFilterDelivery().setValue("");
    }

    @Override
    protected void dispose() {
        if (unbinder != null)
            unbinder.unbind();
        if (viewModel != null)
            viewModel.dispose();
    }
}