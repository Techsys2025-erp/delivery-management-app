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
import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;


public class AutoCompleteUserListAdapter extends ArrayAdapter<UserInfo> {
    private List<UserInfo> userInfos = new ArrayList<>();
    private final List<UserInfo> permanent_items = new ArrayList<>();
    private final PublishSubject<UserInfo> itemClick = PublishSubject.create();
    private final Context context;
    private AutoCompleteListener listener;

    public AutoCompleteUserListAdapter(Context context) {
        super(context, R.layout.item_auto_complete_customer_list);
        this.context = context;
    }

    public void setData(List<UserInfo> items) {
        if (userInfos == null)
            userInfos = new ArrayList<>();
        if (!userInfos.isEmpty())
            userInfos.clear();
        if (!permanent_items.isEmpty())
            permanent_items.clear();

        userInfos.addAll(items);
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
        if (userInfos == null || userInfos.isEmpty())
            return 0;
        return userInfos.size();
    }

    @Nullable
    @Override
    public UserInfo getItem(int position) {
        if (userInfos == null || userInfos.isEmpty())
            return null;
        return userInfos.get(position);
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

        if (userInfos.isEmpty())
            return convertView;
        if (userInfos.size() <= position)
            return convertView;
        UserInfo item = userInfos.get(position);
        if (item == null) {
            return convertView;
        }

        holder.tvCustomerName.setText(item.getEmpName());


        holder.viewList.setTag(position);
        holder.viewList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = (int) v.getTag();
                itemClick.onNext(userInfos.get(pos));
            }
        });
        return convertView;

    }

    public PublishSubject<UserInfo> getItemClick() {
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
                UserInfo userInfo = (UserInfo) resultValue;
                if (userInfo != null)
                    return userInfo.getEmpCode();
                else
                    return "";
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String charString = "";
                if (constraint != null)
                    charString = constraint.toString();
                if (TextUtils.isEmpty(charString)) {
                    userInfos.clear();
//                    customerEntities.addAll(permanent_items);
                } else {
                    userInfos.clear();
                    if (constraint.length() > 1) {
                        List<UserInfo> filteredList = new ArrayList<>();
                        for (UserInfo row : permanent_items) {
                            if (row == null)
                                continue;
                            if (row.getEmpName().toLowerCase().contains(charString.toLowerCase())
                                    || row.getEmpCode().toLowerCase().contains(charString.toLowerCase())
                                    || row.getUser_name().toLowerCase().contains(charString.toLowerCase())) {
                                filteredList.add(row);
                            }
                        }
                        userInfos = filteredList;
                    }
                }
                FilterResults filterResults = new FilterResults();
                filterResults.values = userInfos;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                userInfos = (List<UserInfo>) results.values;
                if (userInfos == null || userInfos.isEmpty()) {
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