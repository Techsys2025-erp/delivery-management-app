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
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.SimpleViewHolder>   {
    private Context context;
    private Context baseContext;
    private MPreference preference;
    private List<Collection> collectionArrayList = new ArrayList<>();
    private PublishSubject<Collection> go_detail = PublishSubject.create();
    private MyDB db;

    public CollectionAdapter(Context context, Context baseContext) {
        this.context = context;
        this.baseContext = baseContext;

    }

    public CollectionAdapter(Context context) {
        this.context = context;
        db = MyDB.getDatabase(context);
        preference = new AccountPreference(context);
    }

    public void setData(List<Collection> items) {
        if (!collectionArrayList.isEmpty())
            collectionArrayList.clear();
        collectionArrayList.addAll(items);
        notifyDataSetChanged();
    }

    @Override
    public SimpleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_collection_list, parent, false);
        return new SimpleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SimpleViewHolder holder, int position) {
        Collection item = collectionArrayList.get(position);
        if(item == null)
            return;
        holder.root.setAnimation(AnimationUtils.loadAnimation(context,R.anim.fade_transition_animator));

        holder.customer_name.setText(item.getCustomerName());
        holder.doc_number.setText(item.getDocNumber());
        try {
            Date d = CommonUtil.server_format_date.parse(item.getCollectionDate());
            holder.collection_date.setText("Collection Date : " + CommonUtil.format_date.format(d));
        }catch (Exception e){
            MLog.trace(e);
        }
        if(!TextUtils.isEmpty(item.getAmount()))
            holder.collection_amt.setText("Collection Amount : "+item.getAmount());

        holder.root.setTag(position);
        holder.root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                go_detail.onNext(collectionArrayList.get(pos));
            }
        });

    }

    @Override
    public int getItemCount() {
        return collectionArrayList.size();
    }

    public PublishSubject<Collection> getGo_detail() {
        return go_detail;
    }



    class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final TextView customer_name,doc_number,collection_date,state,collection_amt;
        private final View root;

        SimpleViewHolder(View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.main_lay);
            customer_name = itemView.findViewById(R.id.customer_name);
            doc_number = itemView.findViewById(R.id.doc_number);
            collection_amt = itemView.findViewById(R.id.collection_amt);
            collection_date = itemView.findViewById(R.id.collection_date);
            state = itemView.findViewById(R.id.state);
        }
    }

}