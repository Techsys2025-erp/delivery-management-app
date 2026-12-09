package uae.synergia.delivery_techsys.utils;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import jxl.Workbook;
import jxl.write.Label;
import jxl.write.WritableCellFormat;
import jxl.write.WritableFont;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;

import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;
import uae.synergia.delivery_techsys.data.local.database.MyDB;

public class LogHelper {

    public static final String ACTION_PICK_DELIVERY = "Pick Delivery";
    public static final String ACTION_DELIVER = "Delivery Completed";
    public static final String ACTION_COLLECT = "Collection Completed";
    public static final String ACTION_IMAGE_UPLOAD = "Image Upload";
    public static final String ACTION_SIGNATURE_UPLOAD = "Signature Upload";
    public static final String ACTION_RMA_PICK = "RMA Picked";
    public static final String ACTION_RMA_DELIVER = "RMA Delivered";

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILURE = "FAILURE";
    public static final String STATUS_ERROR = "ERROR";
    public static final String STATUS_LOADING = "LOADING";

    private static final String LOG_FILE_PREFIX = "delivery_management_";
    private static final String LOG_FILE_SUFFIX = ".log";
    private static final String LOG_DIR_NAME = "ActivityLogs";

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
    private static final SimpleDateFormat FILE_DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

    private static final Object FILE_LOCK = new Object();

    public static void log(Context context, String actionType, String docNumber,
                           String customerName, String userName, String status, String message) {
        Context appContext = context.getApplicationContext();
        ActivityLog log = new ActivityLog();
        log.setTimestamp(DATE_FORMAT.format(new Date()));
        log.setAction_type(actionType);
        log.setDoc_number(docNumber != null ? docNumber : "");
        log.setCustomer_name(customerName != null ? customerName : "");
        log.setUser_name(userName != null ? userName : "");
        log.setStatus(status);
        log.setMessage(message != null ? message : "");

        Executors.newSingleThreadExecutor().execute(() -> {
            MyDB.getDatabase(appContext).activityLogDao().insert(log);
            appendToDailyFile(appContext, log);
        });
    }

    private static void appendToDailyFile(Context context, ActivityLog entry) {
        try {
            File dir = getLogsDir(context);
            if (!dir.exists())
                dir.mkdirs();

            File file = new File(dir, LOG_FILE_PREFIX + FILE_DATE_FORMAT.format(new Date()) + LOG_FILE_SUFFIX);
            String line = String.format(Locale.ENGLISH, "[%s] %-20s %-8s Doc:%-15s Customer:%-20s User:%-12s - %s%n",
                    entry.getTimestamp(), entry.getAction_type(), entry.getStatus(),
                    entry.getDoc_number(), entry.getCustomer_name(), entry.getUser_name(), entry.getMessage());

            synchronized (FILE_LOCK) {
                try (FileWriter writer = new FileWriter(file, true)) {
                    writer.append(line);
                }
            }
        } catch (IOException e) {
            MLog.trace(e);
        }
    }

    /** Directory holding one text file per day's activity log. */
    public static File getLogsDir(Context context) {
        return new File(context.getApplicationContext().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), LOG_DIR_NAME);
    }

    /** All daily log files that exist on device, newest date first. */
    public static List<File> listLogFiles(Context context) {
        File dir = getLogsDir(context);
        File[] files = dir.listFiles((d, name) -> name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_SUFFIX));
        List<File> list = files != null ? new ArrayList<>(Arrays.asList(files)) : new ArrayList<>();
        // File names embed yyyy-MM-dd, so a plain name sort is also a date sort.
        Collections.sort(list, (a, b) -> b.getName().compareTo(a.getName()));
        return list;
    }

    /** The yyyy-MM-dd date this daily log file was created for, parsed from its name. */
    public static String dateFromLogFile(File file) {
        String name = file.getName();
        if (name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_SUFFIX)) {
            return name.substring(LOG_FILE_PREFIX.length(), name.length() - LOG_FILE_SUFFIX.length());
        }
        return name;
    }

    /** Builds a formatted .xls table of the given log entries, e.g. for a single day, and returns the file written. */
    public static File exportToExcelFile(Context context, List<ActivityLog> logs, String label) throws Exception {
        File dir = getLogsDir(context);
        if (!dir.exists())
            dir.mkdirs();

        File file = new File(dir, LOG_FILE_PREFIX + label + ".xls");
        WritableWorkbook workbook = Workbook.createWorkbook(file);
        WritableSheet sheet = workbook.createSheet("Activity Logs", 0);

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
            sheet.addCell(new Label(1, row, orEmpty(log.getTimestamp())));
            sheet.addCell(new Label(2, row, orEmpty(log.getAction_type())));
            sheet.addCell(new Label(3, row, orEmpty(log.getDoc_number())));
            sheet.addCell(new Label(4, row, orEmpty(log.getCustomer_name())));
            sheet.addCell(new Label(5, row, orEmpty(log.getUser_name())));
            sheet.addCell(new Label(6, row, orEmpty(log.getStatus())));
            sheet.addCell(new Label(7, row, orEmpty(log.getMessage())));
        }

        workbook.write();
        workbook.close();
        return file;
    }

    private static String orEmpty(String value) {
        return value != null ? value : "";
    }
}
