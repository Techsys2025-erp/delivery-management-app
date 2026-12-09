package uae.synergia.delivery_techsys.adapter;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class CollectionMainAdapter extends PagedListAdapter<Collection, CollectionMainAdapter.SimpleViewHolder> {
    private Context context;
    private MPreference preference;
    private PublishSubject<Collection> go_detail = PublishSubject.create();
    private MyDB db;
    private final ObjectKey object;
    private final FragmentManager fragmentManager;

    public CollectionMainAdapter(Context context, FragmentManager fragmentManager) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.fragmentManager = fragmentManager;
        this.object = new ObjectKey(Long.toString(System.currentTimeMillis()));
        this.db = MyDB.getDatabase(context);
        this.preference = new AccountPreference(context);
    }

    @Override
    public void submitList(@Nullable PagedList<Collection> pagedList) {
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
    protected Collection getItem(int pos) {
        if (pos >= getItemCount()) {
            pos = pos - getItemCount();
            if (pos < 0 || pos >= getItemCount())
                pos = 0;
        }
        return super.getItem(pos);
    }

    @Override
    public SimpleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_collection_list, parent, false);
        return new SimpleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SimpleViewHolder holder, int position) {
        Collection item = getItem(position);
        if (item == null) return;

        // Set customer name
        holder.customer_name.setText(item.getCustomerName());

        // Set document number
        holder.doc_number.setText(item.getDocNumber());

        // Set document date if available
        if (!TextUtils.isEmpty(item.getDocDate())) {
            try {
                Date docDate = CommonUtil.server_format_date.parse(item.getDocDate());
                holder.doc_date.setText(CommonUtil.format_date.format(docDate));
            } catch (Exception e) {
                MLog.trace(e);
                holder.doc_date.setText("");
            }
        } else {
            holder.doc_date.setText("");
        }

        // Set collection date only if available
        holder.collection_date.setVisibility(View.GONE); // Hide by default
        if (!TextUtils.isEmpty(item.getCollectionDate())) {
            try {
                Date d = CommonUtil.server_format_date.parse(item.getCollectionDate());
                holder.collection_date.setText("Collection Date: " + CommonUtil.format_date.format(d));
                holder.collection_date.setVisibility(View.VISIBLE); // Show only if we have a date
            } catch (Exception e) {
                MLog.trace(e);
            }
        }

        // Show pending days if collection is pending
        holder.pending.setVisibility(View.GONE); // Hide by default
        if (!TextUtils.isEmpty(item.getCollectionDate()) && !"collected".equalsIgnoreCase(item.getCStatus())) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            try {
                Date collectionDate = sdf.parse(item.getCollectionDate());
                if (collectionDate != null) {
                    Calendar currentDate = Calendar.getInstance();
                    currentDate.set(Calendar.HOUR_OF_DAY, 0);
                    currentDate.set(Calendar.MINUTE, 0);
                    currentDate.set(Calendar.SECOND, 0);
                    currentDate.set(Calendar.MILLISECOND, 0);

                    long differenceInMillis = currentDate.getTimeInMillis() - collectionDate.getTime();
                    long differenceInDays = TimeUnit.MILLISECONDS.toDays(differenceInMillis);

                    if (differenceInDays > 0) {
                        String message = "Pending since " + differenceInDays + " day";
                        if (differenceInDays > 1) {
                            message += "s";
                        }
                        holder.pending.setVisibility(View.VISIBLE);
                        holder.pending.setText("* " + message);
                    }
                }
            } catch (ParseException e) {
                MLog.trace(e);
            }
        }

        // Set collection amount if available
        if (!TextUtils.isEmpty(item.getAmount())) {
            holder.collection_amt.setText("Collection Amount: " + item.getAmount());
        } else {
            holder.collection_amt.setText("");
        }

        holder.root.setTag(position);
        holder.root.setOnClickListener(v -> go_detail.onNext(item));
    }
    public PublishSubject<Collection> getGo_detail() {
        return go_detail;
    }

    static class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final TextView customer_name, doc_number, doc_date, collection_date, collection_amt, pending;
        private final View root;

        SimpleViewHolder(View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.main_lay);
            customer_name = itemView.findViewById(R.id.customer_name);
            doc_number = itemView.findViewById(R.id.doc_number);
            doc_date = itemView.findViewById(R.id.doc_date);
            collection_amt = itemView.findViewById(R.id.collection_amt);
            collection_date = itemView.findViewById(R.id.collection_date);
            pending = itemView.findViewById(R.id.pending);
        }
    }

    private static final DiffUtil.ItemCallback<Collection> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Collection>() {
                @Override
                public boolean areItemsTheSame(Collection oldDelivery, Collection newDelivery) {
                    return oldDelivery.getCustomerName().equals(newDelivery.getCustomerName());
                }

                @SuppressLint("DiffUtilEquals")
                @Override
                public boolean areContentsTheSame(Collection oldDelivery, Collection newDelivery) {
                    return oldDelivery.equals(newDelivery);
                }
            };
}