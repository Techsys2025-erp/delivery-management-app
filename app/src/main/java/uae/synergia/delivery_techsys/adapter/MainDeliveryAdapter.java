package uae.synergia.delivery_techsys.adapter;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.CommonUtil;


public class MainDeliveryAdapter extends RecyclerView.Adapter<MainDeliveryAdapter.SimpleViewHolder>   {
    private Context context;
    private Context baseContext;
    private MPreference preference;
    private List<Delivery> deliveryEntities = new ArrayList<>();
    private PublishSubject<Delivery> change_status = PublishSubject.create();
    private PublishSubject<Delivery> go_detail = PublishSubject.create();
    private PublishSubject<Delivery> navigate = PublishSubject.create();
    private PublishSubject<Delivery> call = PublishSubject.create();
    private MyDB db;
    public MainDeliveryAdapter(Context context, Context baseContext) {
        this.context = context;
        this.baseContext = baseContext;

    }

    public MainDeliveryAdapter(Context context) {
        this.context = context;
        db = MyDB.getDatabase(context);
        preference = new AccountPreference(context);
    }

    public void setData(List<Delivery> items) {
        if (!deliveryEntities.isEmpty())
            deliveryEntities.clear();
        deliveryEntities.addAll(items);
        notifyDataSetChanged();
    }

    @Override
    public SimpleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_delivery, parent, false);
        return new SimpleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SimpleViewHolder holder, int position) {
        Delivery delivery = deliveryEntities.get(position);
        if(delivery == null)
            return;

            if (!TextUtils.isEmpty(delivery.getInvNumber()))
                holder.inv_number.setText(delivery.getInvNumber());
            if (!TextUtils.isEmpty(delivery.getCustomerName()))
                holder.customer.setText(delivery.getCustomerName());
            if (!TextUtils.isEmpty(delivery.getInvNumber()))
                holder.delivery_no.setText("Delivery Number : " + delivery.getDnNumber());
            if (!TextUtils.isEmpty(delivery.getPONumber()))
                holder.po_number.setText("PO Number : " + delivery.getPONumber());
            if (!TextUtils.isEmpty(delivery.getDeliveryStatus())
                    && delivery.getDeliveryStatus().equalsIgnoreCase("picked")) {
                holder.state.setVisibility(View.VISIBLE);
                holder.state.setText("Picked");
            } else if (!TextUtils.isEmpty(delivery.getDeliveryStatus())
                    && delivery.getDeliveryStatus().equalsIgnoreCase("delivered")) {
                holder.state.setVisibility(View.VISIBLE);
                holder.state.setText("Delivered");
            } else
                holder.state.setVisibility(View.GONE);
            if (TextUtils.isEmpty(delivery.getCustomerMob())) {
                holder.call.setVisibility(View.GONE);
            } else {
                holder.call.setVisibility(View.VISIBLE);
            }
            if (TextUtils.isEmpty(delivery.getLongitude())) {
                holder.navigation.setVisibility(View.GONE);
            } else {
                holder.navigation.setVisibility(View.VISIBLE);
            }
            if (!TextUtils.isEmpty(delivery.getExpectedDelivery())) {
                try {
                    Date d = CommonUtil.server_format_date.parse(delivery.getExpectedDelivery());
                    holder.delivery_date.setText("Delivery Date : " + CommonUtil.format_date.format(d));
                } catch (Exception e) {
                    MLog.trace(e);
                }
            }
        holder.root.setTag(position);
        holder.root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                go_detail.onNext(deliveryEntities.get(pos));

            }
        });
        holder.navigation.setTag(position);
        holder.navigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                navigate.onNext(deliveryEntities.get(pos));
            }
        });

        holder.call.setTag(position);
        holder.call.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                call.onNext(deliveryEntities.get(pos));
            }
        });



    }

    @Override
    public int getItemCount() {
        return deliveryEntities.size();
    }

    public PublishSubject<Delivery> getGo_detail() {
        return go_detail;
    }

    public PublishSubject<Delivery> getNavigate() {
        return navigate;
    }

    public PublishSubject<Delivery> getCall() {
        return call;
    }


    class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final TextView delivery_no, customer, po_number, state, inv_number, delivery_date;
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
            delivery_date = itemView.findViewById(R.id.delivery_date);
        }
    }
    public PublishSubject<Delivery> getChange_status() { return change_status; }
}