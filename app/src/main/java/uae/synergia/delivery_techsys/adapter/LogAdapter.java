package uae.synergia.delivery_techsys.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    private List<ActivityLog> logs = new ArrayList<>();

    public void setData(List<ActivityLog> data) {
        this.logs = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        ActivityLog log = logs.get(position);

        holder.tvActionType.setText(log.getAction_type() != null ? log.getAction_type() : "");
        holder.tvDocNumber.setText(log.getDoc_number() != null ? log.getDoc_number() : "");
        holder.tvCustomerName.setText(log.getCustomer_name() != null ? log.getCustomer_name() : "");
        holder.tvUserName.setText(log.getUser_name() != null ? log.getUser_name() : "");
        holder.tvTimestamp.setText(log.getTimestamp() != null ? log.getTimestamp() : "");
        holder.tvMessage.setText(log.getMessage() != null ? log.getMessage() : "");

        String status = log.getStatus() != null ? log.getStatus() : "";
        holder.tvStatus.setText(status);
        int statusColor;
        switch (status) {
            case "SUCCESS":
                statusColor = Color.parseColor("#4CAF50");
                break;
            case "FAILURE":
                statusColor = Color.parseColor("#F44336");
                break;
            case "ERROR":
                statusColor = Color.parseColor("#FF9800");
                break;
            case "LOADING":
                statusColor = Color.parseColor("#2196F3");
                break;
            default:
                statusColor = Color.parseColor("#9E9E9E");
        }
        holder.tvStatus.setBackgroundColor(statusColor);
        holder.accentStrip.setBackgroundTintList(android.content.res.ColorStateList.valueOf(statusColor));
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvActionType, tvDocNumber, tvCustomerName, tvUserName, tvTimestamp, tvStatus, tvMessage;
        View accentStrip;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvActionType = itemView.findViewById(R.id.tv_action_type);
            tvDocNumber = itemView.findViewById(R.id.tv_doc_number);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvMessage = itemView.findViewById(R.id.tv_message);
            accentStrip = itemView.findViewById(R.id.accent_strip);
        }
    }
}
