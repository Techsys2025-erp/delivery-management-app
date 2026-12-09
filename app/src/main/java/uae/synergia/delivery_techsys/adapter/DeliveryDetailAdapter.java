package uae.synergia.delivery_techsys.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class DeliveryDetailAdapter extends RecyclerView.Adapter<DeliveryDetailAdapter.SimpleViewHolder> {

    private Context context;
    private Context baseContext;
    private MPreference preference;
    private MyDB db;
    private List<Delivery> consignmentDetails = new ArrayList<>();

    public PublishSubject<Integer> getCheck_pod() {
        return check_pod;
    }

    private PublishSubject<Integer> check_pod = io.reactivex.subjects.PublishSubject.create();

    public DeliveryDetailAdapter(Context context) {
        this.context = context;
        db = MyDB.getDatabase(context);
        preference = new AccountPreference(context);
    }


    public void setData(List<Delivery> items) {
        if (!consignmentDetails.isEmpty())
            consignmentDetails.clear();
        consignmentDetails.addAll(items);
        notifyDataSetChanged();

    }

    @NonNull
    @Override
    public DeliveryDetailAdapter.SimpleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.delivery_detail_adapter, parent, false);
        return new DeliveryDetailAdapter.SimpleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeliveryDetailAdapter.SimpleViewHolder holder, int position) {
        Delivery item = consignmentDetails.get(position);
        if (item == null)
            return;

        if(!TextUtils.isEmpty(item.getItemDesc()))
          holder.product_name.setText(item.getItemDesc());
        if(!TextUtils.isEmpty(item.getItemCode()))
         holder.item_code.setText(item.getItemCode());
        if(!TextUtils.isEmpty(item.getQtyIssued()))
            holder.qty.setText("Qty Issued : "+item.getQtyIssued());
        if(!TextUtils.isEmpty(item.getNetTotal()))
            holder.amount.setText(CommonUtil.convert_decimal(item.getNetTotal())+" "+item.getCurCode());

    }

    public List<Delivery> getDetail() {
        return consignmentDetails;
    }

    @Override
    public int getItemCount() { return consignmentDetails.size();
    }


    class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final TextView product_name,item_code,qty,amount;
        SimpleViewHolder(View itemView) {
            super(itemView);
            product_name = itemView.findViewById(R.id.product_name);
            item_code = itemView.findViewById(R.id.item_code);
            qty = itemView.findViewById(R.id.qty);
            amount = itemView.findViewById(R.id.amount);
        }
    }
}
