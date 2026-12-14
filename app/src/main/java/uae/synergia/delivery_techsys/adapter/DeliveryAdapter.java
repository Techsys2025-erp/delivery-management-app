package uae.synergia.delivery_techsys.adapter;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.paging.PagedList;
import androidx.paging.PagedListAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.signature.ObjectKey;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class DeliveryAdapter  extends PagedListAdapter<DeliveryDetail, DeliveryAdapter.SimpleViewHolder> {
    private Context context;
    private Context baseContext;
    private MPreference preference;
    private PublishSubject<Delivery> change_status = PublishSubject.create();
    private PublishSubject<DeliveryDetail> go_detail = PublishSubject.create();
    private PublishSubject<Delivery> navigate = PublishSubject.create();
    private PublishSubject<Delivery> call = PublishSubject.create();
    private MyDB db;
    private final ObjectKey object;
    private final FragmentManager fragmentManager;

    public DeliveryAdapter(Context context, FragmentManager fragmentManager) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.fragmentManager = fragmentManager;

        object = new ObjectKey(Long.toString(System.currentTimeMillis()));
        db = MyDB.getDatabase(context);
        preference = new AccountPreference(context);
    }

    @Override
    public void submitList(@Nullable PagedList<DeliveryDetail> pagedList) {
        super.submitList(pagedList);
        notifyDataSetChanged();
        try {
            getCurrentList().getDataSource().invalidate();
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    @Nullable
    @Override
    protected DeliveryDetail getItem(int pos) {
        if (pos >= getItemCount()) {
            pos = pos - getItemCount();
            if (pos < 0 || pos >= getItemCount())
                pos = 0;
        }
        return super.getItem(pos);
    }

    @Override
    public SimpleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_delivery_list, parent, false);
        return new SimpleViewHolder(view);
    }


    @Override
    public void onBindViewHolder(SimpleViewHolder holder, int position) {
        DeliveryDetail item = getItem(position);
        if (item == null)
            return;

        Delivery delivery = db.deliveryDao().getDelivery(item.getInvoice_number());
        if (delivery != null) {
            // Set basic delivery information
            if (!TextUtils.isEmpty(item.getInvoice_number()))
                holder.inv_number.setText(item.getInvoice_number());
            if (!TextUtils.isEmpty(delivery.getCustomerName()))
                holder.customer.setText(delivery.getCustomerName());
            if (!TextUtils.isEmpty(delivery.getInvNumber()))
                holder.delivery_no.setText("Delivery Number : " + delivery.getDnNumber());
            if (!TextUtils.isEmpty(delivery.getPONumber()))
                holder.po_number.setText("PO Number : " + delivery.getPONumber());

            // Set delivery status
            if (!TextUtils.isEmpty(delivery.getDeliveryStatus())) {
                if (delivery.getDeliveryStatus().equalsIgnoreCase("picked")) {
                    holder.state.setVisibility(View.VISIBLE);
                    holder.state.setText("Picked");
                    tintState(holder.state, R.color.ui_orange, R.color.ui_orange_soft);
                } else if (delivery.getDeliveryStatus().equalsIgnoreCase("delivered")) {
                    holder.state.setVisibility(View.VISIBLE);
                    holder.state.setText("Delivered");
                    tintState(holder.state, R.color.ui_green, R.color.ui_green_soft);
                } else {
                    holder.state.setVisibility(View.GONE);
                }
            } else {
                holder.state.setVisibility(View.GONE);
            }

            // Set call button visibility
            holder.call.setVisibility(TextUtils.isEmpty(delivery.getCustomerMob()) ? View.GONE : View.VISIBLE);

            // Set navigation button visibility
            holder.navigation.setVisibility(TextUtils.isEmpty(delivery.getLongitude()) ? View.GONE : View.VISIBLE);

            // Set delivery date
            if (!TextUtils.isEmpty(delivery.getExpectedDelivery())) {
                try {
                    Date d = CommonUtil.server_format_date.parse(delivery.getExpectedDelivery());
                    holder.delivery_date.setText("Delivery Date : " + CommonUtil.format_date.format(d));
                } catch (Exception e) {
                    MLog.trace(e);
                }
            }

            // Calculate and show pending status
            holder.pending.setVisibility(View.GONE); // Default to hidden
            if (!TextUtils.isEmpty(delivery.getExpectedDelivery()) &&
                    !delivery.getDeliveryStatus().equalsIgnoreCase("delivered")) {

                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date expectedDate = sdf.parse(delivery.getExpectedDelivery());

                    if (expectedDate != null) {
                        Calendar today = Calendar.getInstance();
                        today.set(Calendar.HOUR_OF_DAY, 0);
                        today.set(Calendar.MINUTE, 0);
                        today.set(Calendar.SECOND, 0);
                        today.set(Calendar.MILLISECOND, 0);

                        Calendar expectedCal = Calendar.getInstance();
                        expectedCal.setTime(expectedDate);
                        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
                        expectedCal.set(Calendar.MINUTE, 0);
                        expectedCal.set(Calendar.SECOND, 0);
                        expectedCal.set(Calendar.MILLISECOND, 0);

                        // Compare dates
                        if (today.after(expectedCal)) {
                            long diffInMillis = today.getTimeInMillis() - expectedCal.getTimeInMillis();
                            long daysLate = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                            if (daysLate > 0) {
                                String message = "Pending since " + daysLate + " day" + (daysLate > 1 ? "s" : "");
                                holder.pending.setVisibility(View.VISIBLE);
                                holder.pending.setText("* " + message);
                            }
                        }
                    }
                } catch (ParseException e) {
                    MLog.trace(e);
                }
            }
        }

        // Set click listeners
        holder.root.setTag(position);
        holder.root.setOnClickListener(v -> {
            int pos = (int) v.getTag();
            go_detail.onNext(getItem(pos));
        });

        holder.navigation.setTag(position);
        holder.navigation.setOnClickListener(v -> {
            int pos = (int) v.getTag();
            navigate.onNext(delivery);
        });

        holder.call.setTag(position);
        holder.call.setOnClickListener(v -> {
            int pos = (int) v.getTag();
            call.onNext(delivery);
        });
    }

    public PublishSubject<DeliveryDetail> getGo_detail() {
        return go_detail;
    }

    public PublishSubject<Delivery> getNavigate() {
        return navigate;
    }

    public PublishSubject<Delivery> getCall() {
        return call;
    }

    public void setNavigate(PublishSubject<Delivery> navigate) {
        this.navigate = navigate;
    }

    private static void tintState(TextView chip, int textColor, int bgColor) {
        android.content.Context ctx = chip.getContext();
        chip.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, textColor));
        androidx.core.view.ViewCompat.setBackgroundTintList(chip,
                android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(ctx, bgColor)));
    }

    class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final TextView delivery_no, customer, po_number, state, inv_number, delivery_date,pending;
        private final View root;
        private final MaterialButton navigation, call;

        SimpleViewHolder(View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.main_lay);
            delivery_no = itemView.findViewById(R.id.delivery_no);
            customer = itemView.findViewById(R.id.customer);
            inv_number = itemView.findViewById(R.id.inv_number);
            po_number = itemView.findViewById(R.id.po_number);
            navigation = itemView.findViewById(R.id.btnNavigate);
            call = itemView.findViewById(R.id.btnCall);
            state = itemView.findViewById(R.id.state);
            pending = itemView.findViewById(R.id.pending);
            delivery_date = itemView.findViewById(R.id.delivery_date);
        }
    }

    public PublishSubject<Delivery> getChange_status() {
        return change_status;
    }

    private static final DiffUtil.ItemCallback<DeliveryDetail> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<DeliveryDetail>() {
                @Override
                public boolean areItemsTheSame(DeliveryDetail oldDelivery, DeliveryDetail newDelivery) {
                    // Compare invoice numbers to check if they represent the same item
                    return oldDelivery.getInvoice_number().equals(newDelivery.getInvoice_number());
                }

                @Override
                public boolean areContentsTheSame(DeliveryDetail oldDelivery,
                                                  DeliveryDetail newDelivery) {
                    // Check if the contents of the old and new items are the same
                    return oldDelivery.equals(newDelivery);
                }
            };

}