package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.model.Rma;
import uae.synergia.delivery_techsys.repository.RmaRepository;

public class RmaActivity extends BaseActivity {

    private RecyclerView recycle_view;
    private SwipeRefreshLayout swipe_to_refresh;
    private TextView count_label;
    private MPreference preference;
    private MyDB db;
    private String state = "all";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rma);

        preference = new AccountPreference(this);
        db = MyDB.getDatabase(this);
        state = getIntent().getStringExtra("state");
        if (TextUtils.isEmpty(state))
            state = "all";

        recycle_view = findViewById(R.id.recycle_view);
        swipe_to_refresh = findViewById(R.id.swipe_to_refresh);
        count_label = findViewById(R.id.count_label);

        findViewById(R.id.back).setOnClickListener(v -> finish());

        recycle_view.setLayoutManager(new LinearLayoutManager(this));

        swipe_to_refresh.setOnRefreshListener(this::loadList);
        swipe_to_refresh.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadList();
    }

    private void loadList() {
        swipe_to_refresh.setRefreshing(true);
        executor.execute(() -> {
            List<Rma> items = null;
            String error = null;
            try {
                items = RmaRepository.fetchList(state);
            } catch (IOException e) {
                MLog.trace(e);
                error = e.getMessage();
            }
            List<Rma> finalItems = items;
            String finalError = error;
            runOnUiThread(() -> {
                swipe_to_refresh.setRefreshing(false);
                if (finalItems != null) {
                    count_label.setText("Total RMA : " + finalItems.size());
                    RmaAdapter adapter = new RmaAdapter(finalItems, this::openDetail);
                    recycle_view.setAdapter(adapter);
                } else {
                    Toast.makeText(RmaActivity.this, "Error loading RMA list: " + finalError, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void openDetail(Rma item) {
        Intent intent = new Intent(RmaActivity.this, RmaDetailActivity.class);
        intent.putExtra("rma", item);
        startActivity(intent);
    }

    @Override
    protected void dispose() {
        executor.shutdown();
    }

    @Override
    protected void print() {}

    // --- Adapter ---

    public interface OnItemClickListener {
        void onItemClick(Rma item);
    }

    public static class RmaAdapter extends RecyclerView.Adapter<RmaAdapter.ViewHolder> {

        private static final SimpleDateFormat DISPLAY_DATE = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
        private static final SimpleDateFormat SERVER_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

        private final List<Rma> items;
        private final OnItemClickListener listener;

        public RmaAdapter(List<Rma> items, OnItemClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_rma_list, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Rma item = items.get(position);
            holder.siNumber.setText(item.getDocNumber());
            holder.status.setText(statusOf(item));
            holder.companyName.setText(TextUtils.isEmpty(item.getCustomerName()) ? "-" : item.getCustomerName());
            holder.deliveryNumber.setText("Delivery Number : " + item.getDocNumber());
            holder.deliveryDate.setText("Delivery Date : " + displayDate(item.getDocDate()));
            holder.pendingSince.setText("* Pending since " + pendingDays(item) + " days");
            holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
            holder.btnCall.setOnClickListener(v -> {
                if (TextUtils.isEmpty(item.getMobileNo())) {
                    Toast.makeText(v.getContext(), "No mobile number available", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + item.getMobileNo()));
                v.getContext().startActivity(callIntent);
            });
        }

        private static String statusOf(Rma item) {
            if (item.isDelivered())
                return "Delivered";
            else if (item.isPicked())
                return "Picked";
            else
                return "Pending";
        }

        private static String displayDate(String serverDate) {
            if (TextUtils.isEmpty(serverDate))
                return "";
            try {
                Date date = SERVER_DATE.parse(serverDate);
                return date != null ? DISPLAY_DATE.format(date) : serverDate;
            } catch (Exception e) {
                return serverDate;
            }
        }

        private static long pendingDays(Rma item) {
            String reference = !TextUtils.isEmpty(item.getActionDate()) ? item.getActionDate() : item.getDocDate();
            if (TextUtils.isEmpty(reference))
                return 0;
            try {
                Date date = SERVER_DATE.parse(reference);
                if (date == null)
                    return 0;
                long diffMs = new Date().getTime() - date.getTime();
                return Math.max(0, diffMs / (1000 * 60 * 60 * 24));
            } catch (Exception e) {
                return 0;
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView siNumber, status, companyName, deliveryNumber, deliveryDate, pendingSince;
            MaterialButton btnCall;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                siNumber = itemView.findViewById(R.id.si_number);
                status = itemView.findViewById(R.id.status);
                companyName = itemView.findViewById(R.id.company_name);
                deliveryNumber = itemView.findViewById(R.id.delivery_number);
                deliveryDate = itemView.findViewById(R.id.delivery_date);
                pendingSince = itemView.findViewById(R.id.pending_since);
                btnCall = itemView.findViewById(R.id.btn_call);
            }
        }
    }
}
