package uae.synergia.delivery_techsys.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.LogFileAdapter;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.AlertUtil;
import uae.synergia.delivery_techsys.utils.LogHelper;
import uae.synergia.delivery_techsys.utils.log.TelegramLogger;

/**
 * Lets any user pick one of the app's daily activity-log files and send it
 * straight to the support Telegram bot, without needing the file pulled off
 * the device manually. Admins additionally get a shortcut to the full
 * per-record log browser (LogViewerActivity).
 */
public class LogFilesActivity extends AppCompatActivity {

    private RecyclerView recyclerLogFiles;
    private TextView tvEmpty;
    private ImageView btnBack;
    private Button btnDetailedLogs;

    private LogFileAdapter adapter;
    private MPreference preference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_files);

        preference = new AccountPreference(this);

        btnBack = findViewById(R.id.btn_back);
        btnDetailedLogs = findViewById(R.id.btn_detailed_logs);
        recyclerLogFiles = findViewById(R.id.recycler_log_files);
        tvEmpty = findViewById(R.id.tv_empty);

        adapter = new LogFileAdapter(this::confirmAndSend, this::viewLogFile);
        recyclerLogFiles.setLayoutManager(new LinearLayoutManager(this));
        recyclerLogFiles.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        if (preference.isAdmin()) {
            btnDetailedLogs.setVisibility(View.VISIBLE);
            btnDetailedLogs.setOnClickListener(v ->
                    startActivity(new Intent(LogFilesActivity.this, LogViewerActivity.class)));
        }

        loadLogFiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLogFiles();
    }

    private void loadLogFiles() {
        List<File> files = LogHelper.listLogFiles(this);
        if (files.isEmpty()) {
            recyclerLogFiles.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerLogFiles.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            adapter.setData(files);
        }
    }

    private void viewLogFile(File file) {
        Intent intent = new Intent(this, LogViewerActivity.class);
        intent.putExtra(LogViewerActivity.EXTRA_DATE, LogHelper.dateFromLogFile(file));
        startActivity(intent);
    }

    private void confirmAndSend(File file, int position) {
        AlertUtil.showErrorAlertForYesOrNo(this, getString(R.string.confirm_send_log_to_support), new AlertListener() {
            @Override
            public void canceled() {

            }

            @Override
            public void actionPerformed() {
                showFormatChooser(file, position);
            }
        });
    }

    private void showFormatChooser(File file, int position) {
        String[] options = {getString(R.string.send_as_log_file), getString(R.string.send_as_excel)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_format_to_send)
                .setItems(options, (dialog, which) -> {
                    if (which == 0)
                        sendFileToTelegram(file, position);
                    else
                        prepareAndSendExcel(file, position);
                })
                .show();
    }

    private void prepareAndSendExcel(File logFile, int position) {
        adapter.updateRowStatus(position, "Preparing Excel…", Color.parseColor("#757575"), false);
        String date = LogHelper.dateFromLogFile(logFile);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<ActivityLog> logs = MyDB.getDatabase(this).activityLogDao().getLogsForDate(date);
                File excelFile = LogHelper.exportToExcelFile(this, logs, date);
                runOnUiThread(() -> sendFileToTelegram(excelFile, position, date));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    adapter.updateRowStatus(position, "Failed: " + e.getMessage(), Color.parseColor("#F44336"), true);
                    Toast.makeText(LogFilesActivity.this, "Failed to prepare Excel: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void sendFileToTelegram(File file, int position) {
        sendFileToTelegram(file, position, LogHelper.dateFromLogFile(file));
    }

    private void sendFileToTelegram(File file, int position, String date) {
        adapter.updateRowStatus(position, "Sending…", Color.parseColor("#757575"), false);

        String caption = "Delivery App Log - " + date + " - " + preference.getUserName();

        TelegramLogger.sendDocument(file, caption, new TelegramLogger.DocumentCallback() {
            @Override
            public void onSuccess() {
                adapter.updateRowStatus(position, "Sent ✓", Color.parseColor("#4CAF50"), true);
                Toast.makeText(LogFilesActivity.this, "Log sent to Telegram", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                adapter.updateRowStatus(position, "Failed: " + error, Color.parseColor("#F44336"), true);
                Toast.makeText(LogFilesActivity.this, "Failed to send: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
