package uae.synergia.delivery_techsys.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.utils.ui.DividerItemDecorationAbove;

public class MainAdapter extends RecyclerView.Adapter<MainAdapter.MainViewHolder> {

    private Context context;
    private Context baseContext;
    private MPreference preference;
    private List<DeliveryDetail> mainData = new ArrayList<>();
    private List<String> stringArrayList =  new ArrayList<>();
    private List<Delivery> innerDataList =  new ArrayList<>();
    private MyDB db;

    public MainAdapter(Context context) {
        this.context = context;
        db = MyDB.getDatabase(context);
        preference = new AccountPreference(context);
    }

    public void setData(List<DeliveryDetail> items) {
        if (!mainData.isEmpty())
            mainData.clear();
        mainData.addAll(items);
        notifyDataSetChanged();
    }

    @Override
    public MainViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_main, parent, false);
        return new MainViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MainViewHolder holder, int position) {
        DeliveryDetail mainItem = mainData.get(position);
        if(mainItem==null)
            return;

        stringArrayList = db.deliveryDao().getData_State(mainItem.getInvoice_number());
        for(String s : stringArrayList){
            Delivery d = db.deliveryDao().getDelivery(s);
            innerDataList.add(d);
        }
        holder.mainItemName.setText(mainItem.getInvoice_number());
        LinearLayoutManager layoutManager = new LinearLayoutManager(holder.itemView.getContext());
        MainDeliveryAdapter dashboardAdapter = new MainDeliveryAdapter(holder.itemView.getContext());
        holder.innerRecyclerView.addItemDecoration(new DividerItemDecorationAbove(holder.itemView.getContext(), layoutManager.getOrientation()));

        holder.innerRecyclerView.setLayoutManager(layoutManager);
        holder.innerRecyclerView.setAdapter(dashboardAdapter);
        dashboardAdapter.setData(innerDataList);
    }

    @Override
    public int getItemCount() {
        return mainData.size();
    }

    static class MainViewHolder extends RecyclerView.ViewHolder {
        private final TextView mainItemName;
        private final RecyclerView innerRecyclerView;
        private final View root;

        MainViewHolder(View itemView) {
            super(itemView);
            mainItemName = itemView.findViewById(R.id.mainItemName);
            innerRecyclerView = itemView.findViewById(R.id.innerRecyclerView);
            root = itemView.findViewById(R.id.root);
        }
    }

}
