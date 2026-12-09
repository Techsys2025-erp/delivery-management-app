package uae.synergia.delivery_techsys.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.utils.LogHelper;

public class LogFileAdapter extends RecyclerView.Adapter<LogFileAdapter.LogFileViewHolder> {

    public interface OnSendClickListener {
        void onSend(File file, int position);
    }

    public interface OnViewClickListener {
        void onView(File file);
    }

    private List<File> files = new ArrayList<>();
    private final OnSendClickListener sendListener;
    private final OnViewClickListener viewListener;

    public LogFileAdapter(OnSendClickListener sendListener, OnViewClickListener viewListener) {
        this.sendListener = sendListener;
        this.viewListener = viewListener;
    }

    public void setData(List<File> data) {
        this.files = data;
        notifyDataSetChanged();
    }

    /** Reflects the outcome of an in-flight/attempted send back onto a row without reloading the list. */
    public void updateRowStatus(int position, String statusText, int color, boolean enableButton) {
        if (position < 0 || position >= files.size())
            return;
        rowStatus.put(position, new String[]{statusText, String.valueOf(color), String.valueOf(enableButton)});
        notifyItemChanged(position);
    }

    private final java.util.Map<Integer, String[]> rowStatus = new java.util.HashMap<>();

    @NonNull
    @Override
    public LogFileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log_file, parent, false);
        return new LogFileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogFileViewHolder holder, int position) {
        File file = files.get(position);
        holder.tvFileDate.setText(LogHelper.dateFromLogFile(file));
        holder.tvFileMeta.setText(formatSize(file.length()));

        String[] status = rowStatus.get(position);
        if (status != null) {
            holder.tvSendStatus.setVisibility(View.VISIBLE);
            holder.tvSendStatus.setText(status[0]);
            holder.tvSendStatus.setTextColor(Integer.parseInt(status[1]));
            holder.btnSend.setEnabled(Boolean.parseBoolean(status[2]));
        } else {
            holder.tvSendStatus.setVisibility(View.GONE);
            holder.btnSend.setEnabled(true);
        }

        holder.btnSend.setOnClickListener(v -> {
            if (sendListener != null)
                sendListener.onSend(file, holder.getAdapterPosition());
        });
        holder.btnView.setOnClickListener(v -> {
            if (viewListener != null)
                viewListener.onView(file);
        });
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    private String formatSize(long bytes) {
        if (bytes < 1024)
            return bytes + " B";
        return String.format(Locale.ENGLISH, "%.1f KB", bytes / 1024f);
    }

    static class LogFileViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileDate, tvFileMeta, tvSendStatus;
        MaterialButton btnSend, btnView;

        LogFileViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileDate = itemView.findViewById(R.id.tv_file_date);
            tvFileMeta = itemView.findViewById(R.id.tv_file_meta);
            tvSendStatus = itemView.findViewById(R.id.tv_send_status);
            btnSend = itemView.findViewById(R.id.btn_send_telegram);
            btnView = itemView.findViewById(R.id.btn_view);
        }
    }
}
