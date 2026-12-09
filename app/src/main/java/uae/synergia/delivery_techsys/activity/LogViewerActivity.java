package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;

import jxl.Workbook;
import jxl.write.Label;
import jxl.write.WritableCellFormat;
import jxl.write.WritableFont;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.LogAdapter;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;

public class LogViewerActivity extends AppCompatActivity {

    private RecyclerView recyclerLogs;
    private TextView tvLogCount;
    private TextView tvEmpty;
    private Button btnExport;
    private ImageView btnBack;

    private LogAdapter adapter;
    private MyDB db;
    private MPreference preference;
    private List<ActivityLog> logs;
    private String filterDate;

    public static final String EXTRA_DATE = "date";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preference = new AccountPreference(this);
        filterDate = getIntent() != null ? getIntent().getStringExtra(EXTRA_DATE) : null;

        // The full, all-time record browser stays admin-only. A single day's
        // log (opened from the Log Files screen) is available to any user.
        if (filterDate == null && !preference.isAdmin()) {
            Toast.makeText(this, "Access denied. Admin only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_log_viewer);

        btnBack = findViewById(R.id.btn_back);
        btnExport = findViewById(R.id.btn_export);
        recyclerLogs = findViewById(R.id.recycler_logs);
        tvLogCount = findViewById(R.id.tv_log_count);
        tvEmpty = findViewById(R.id.tv_empty);

        TextView tvTitle = findViewById(R.id.tv_title);
        if (tvTitle != null && filterDate != null)
            tvTitle.setText("Log - " + filterDate);

        db = MyDB.getDatabase(this);
        adapter = new LogAdapter();

        recyclerLogs.setLayoutManager(new LinearLayoutManager(this));
        recyclerLogs.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnExport.setOnClickListener(v -> exportToExcel());

        loadLogs();
    }

    private void loadLogs() {
        Executors.newSingleThreadExecutor().execute(() -> {
            logs = filterDate != null
                    ? db.activityLogDao().getLogsForDate(filterDate)
                    : db.activityLogDao().getAllLogs();
            runOnUiThread(() -> {
                if (logs == null || logs.isEmpty()) {
                    recyclerLogs.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvLogCount.setText("0 records");
                } else {
                    recyclerLogs.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);
                    tvLogCount.setText(logs.size() + " record" + (logs.size() == 1 ? "" : "s"));
                    adapter.setData(logs);
                }
            });
        });
    }

    private void exportToExcel() {
        if (logs == null || logs.isEmpty()) {
            Toast.makeText(this, "No logs to export", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                File dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
                if (dir != null && !dir.exists()) dir.mkdirs();

                String fileName = "ActivityLogs_" + System.currentTimeMillis() + ".xls";
                File file = new File(dir, fileName);

                WritableWorkbook workbook = Workbook.createWorkbook(file);
                WritableSheet sheet = workbook.createSheet("Activity Logs", 0);

                // Header style
                WritableFont headerFont = new WritableFont(WritableFont.ARIAL, 10, WritableFont.BOLD);
                WritableCellFormat headerFormat = new WritableCellFormat(headerFont);

                String[] headers = {"#", "Timestamp", "Action", "Doc / Invoice", "Customer", "User", "Status", "Details"};
                for (int i = 0; i < headers.length; i++) {
                    sheet.addCell(new Label(i, 0, headers[i], headerFormat));
                }

                for (int i = 0; i < logs.size(); i++) {
                    ActivityLog log = logs.get(i);
                    int row = i + 1;
                    sheet.addCell(new Label(0, row, String.valueOf(i + 1)));
                    sheet.addCell(new Label(1, row, safe(log.getTimestamp())));
                    sheet.addCell(new Label(2, row, safe(log.getAction_type())));
                    sheet.addCell(new Label(3, row, safe(log.getDoc_number())));
                    sheet.addCell(new Label(4, row, safe(log.getCustomer_name())));
                    sheet.addCell(new Label(5, row, safe(log.getUser_name())));
                    sheet.addCell(new Label(6, row, safe(log.getStatus())));
                    sheet.addCell(new Label(7, row, safe(log.getMessage())));
                }

                workbook.write();
                workbook.close();

                Uri uri = FileProvider.getUriForFile(this,
                        getApplicationContext().getPackageName() + ".provider", file);

                runOnUiThread(() -> {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("application/vnd.ms-excel");
                    shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Activity Logs Export");
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(shareIntent, "Share Log File"));
                });

            } catch (Exception e) {
                MLog.trace(e);
                runOnUiThread(() ->
                        Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
