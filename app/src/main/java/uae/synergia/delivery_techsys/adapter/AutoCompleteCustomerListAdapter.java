package uae.synergia.delivery_techsys.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;


public class AutoCompleteCustomerListAdapter extends ArrayAdapter<CustomerInfo> {
    private List<CustomerInfo> customerEntities = new ArrayList<>();
    private final List<CustomerInfo> permanent_items = new ArrayList<>();
    private final PublishSubject<CustomerInfo> itemClick = PublishSubject.create();
    private final Context context;
    private AutoCompleteListener listener;

    public AutoCompleteCustomerListAdapter(Context context) {
        super(context, R.layout.item_auto_complete_customer_list);
        this.context = context;
    }

    public void setData(List<CustomerInfo> items) {
        if (customerEntities == null)
            customerEntities = new ArrayList<>();
        if (!customerEntities.isEmpty())
            customerEntities.clear();
        if (!permanent_items.isEmpty())
            permanent_items.clear();

        customerEntities.addAll(items);
        permanent_items.addAll(items);
        notifyDataSetChanged();
    }

    public interface AutoCompleteListener {
        void noDataFund();

        void foundData(String q);
    }

    public void setListener(AutoCompleteListener listener) {
        this.listener = listener;
    }

    @Override
    public int getCount() {
        if (customerEntities == null || customerEntities.isEmpty())
            return 0;
        return customerEntities.size();
    }

    @Nullable
    @Override
    public CustomerInfo getItem(int position) {
        if (customerEntities == null || customerEntities.isEmpty())
            return null;
        return customerEntities.get(position);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        SimpleViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_auto_complete_customer_list, null);
            holder = new SimpleViewHolder(convertView);
            convertView.setTag(holder);
        } else
            holder = (SimpleViewHolder) convertView.getTag();

        if (customerEntities.isEmpty())
            return convertView;
        if (customerEntities.size() <= position)
            return convertView;
        CustomerInfo item = customerEntities.get(position);
        if (item == null) {
            return convertView;
        }

        holder.tvCustomerName.setText(item.getCustomer_Name());


        holder.viewList.setTag(position);
        holder.viewList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                itemClick.onNext(customerEntities.get(pos));
            }
        });
        return convertView;

    }

    public PublishSubject<CustomerInfo> getItemClick() {
        return itemClick;
    }


    class SimpleViewHolder {

        private final View viewList;
        private final TextView tvCustomerName;

        SimpleViewHolder(View itemView) {
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            viewList = itemView.findViewById(R.id.viewList);
        }
    }

    public Filter getFilter() {
        return new Filter() {
            @Override
            public CharSequence convertResultToString(Object resultValue) {
                CustomerInfo customer = (CustomerInfo) resultValue;
                if (customer != null)
                    return customer.getCustomer_Name();
                else
                    return "";
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String charString = "";
                if (constraint != null)
                    charString = constraint.toString();
                if (TextUtils.isEmpty(charString)) {
                    customerEntities.clear();
//                    customerEntities.addAll(permanent_items);
                } else {
                    customerEntities.clear();
                    if (constraint.length() > 1) {
                        List<CustomerInfo> filteredList = new ArrayList<>();
                        for (CustomerInfo row : permanent_items) {
                            if (row == null)
                                continue;
                            if (row.getCustomer_Name().toLowerCase().contains(charString.toLowerCase())
                                    || row.getCustomer_Mob().toLowerCase().contains(charString.toLowerCase())
                                    || row.getCustomer_Code().toLowerCase().contains(charString.toLowerCase())) {
                                filteredList.add(row);
                            }
                        }
                        customerEntities = filteredList;
                    }
                }
                FilterResults filterResults = new FilterResults();
                filterResults.values = customerEntities;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                customerEntities = (List<CustomerInfo>) results.values;
                if (customerEntities == null || customerEntities.isEmpty()) {
                    if (listener != null) {
                        listener.noDataFund();
                    }
                } else if (listener != null) {
                    listener.foundData(constraint.toString());
                }

                notifyDataSetChanged();
            }
        };
    }
}