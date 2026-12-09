package uae.synergia.delivery_techsys.sync;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.model.Rma;
import uae.synergia.delivery_techsys.repository.RecordUpdateRepository;
import uae.synergia.delivery_techsys.repository.RmaRepository;
import uae.synergia.delivery_techsys.utils.FileUploadHelper;
import uae.synergia.delivery_techsys.utils.LogHelper;
import uae.synergia.delivery_techsys.utils.NotificationHelper;

/**
 * Sends saved PendingUpload jobs once the phone has a connection: uploads
 * whatever signature/photo is still missing, then writes the record. Runs on
 * JobScheduler (no extra dependency), survives reboots, and the system
 * retries with backoff while the network stays bad.
 */
public class PendingUploadService extends JobService {
    private static final String TAG = "PendingUploadService";
    private static final int JOB_ID = 4711;
    private static final long BACKOFF_MS = 30_000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private volatile boolean stopped;

    public static void schedule(Context context) {
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null)
            return;
        JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(context, PendingUploadService.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(BACKOFF_MS, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .setPersisted(true)
                .build();
        scheduler.schedule(job);
    }

    /** Called at app start so anything left over from an earlier session is picked up. */
    public static void scheduleIfPending(Context context) {
        if (PendingUploadStore.hasPending(context))
            schedule(context);
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        stopped = false;
        EXECUTOR.execute(() -> {
            boolean needsRetry = syncAll();
            if (!stopped)
                jobFinished(params, needsRetry);
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        stopped = true;
        return true;
    }

    /** Returns true when at least one job still has to be retried later. */
    private boolean syncAll() {
        Context context = getApplicationContext();
        ApiClient.init(context);
        FileUploadHelper uploadHelper = new FileUploadHelper(context);

        boolean needsRetry = false;
        List<PendingUpload> jobs = PendingUploadStore.list(context);
        for (PendingUpload job : jobs) {
            if (stopped)
                return true;
            try {
                sync(context, uploadHelper, job);
            } catch (Exception e) {
                MLog.w(TAG, "Background sync failed for " + job.docNumber, e);
                needsRetry = true;
                job.attempts++;
                job.lastError = e.getClass().getSimpleName() + ": " + e.getMessage();
                try {
                    PendingUploadStore.save(context, job);
                } catch (Exception saveError) {
                    MLog.e(TAG, "Could not save attempt count", saveError);
                }
                LogHelper.log(context, actionFor(job), job.docNumber, job.customerName, job.userName,
                        LogHelper.STATUS_FAILURE, "Background sync attempt " + job.attempts
                                + " failed, will retry automatically: " + job.lastError
                                + " | " + uploadHelper.networkInfo());
            }
        }
        // A job saved while this run was going is not in `jobs`; run again for it.
        if (!needsRetry && PendingUploadStore.hasPending(context))
            schedule(context);
        return needsRetry;
    }

    private void sync(Context context, FileUploadHelper uploadHelper, PendingUpload job) throws Exception {
        if (job.signatureUrl.isEmpty()) {
            byte[] signature = PendingUploadStore.readSignature(context, job);
            if (signature != null) {
                job.signatureUrl = uploadHelper.uploadFileBlocking(signature, job.signatureFileName);
                PendingUploadStore.save(context, job);
                LogHelper.log(context, LogHelper.ACTION_SIGNATURE_UPLOAD, job.docNumber, job.customerName, job.userName,
                        LogHelper.STATUS_SUCCESS, "Signature uploaded (background sync): " + job.signatureUrl);
            }
        }
        if (job.imageUrl.isEmpty()) {
            byte[] image = PendingUploadStore.readImage(context, job);
            if (image != null) {
                job.imageUrl = uploadHelper.uploadFileBlocking(image, job.imageFileName);
                PendingUploadStore.save(context, job);
                LogHelper.log(context, LogHelper.ACTION_IMAGE_UPLOAD, job.docNumber, job.customerName, job.userName,
                        LogHelper.STATUS_SUCCESS, "Image uploaded (background sync): " + job.imageUrl);
            }
        }

        int rows = updateRecord(job);
        PendingUploadStore.delete(context, job);
        String what = describe(job);
        if (rows > 0) {
            LogHelper.log(context, actionFor(job), job.docNumber, job.customerName, job.userName,
                    LogHelper.STATUS_SUCCESS, what + " synced in background | Signature: " + job.signatureUrl
                            + " | Image: " + job.imageUrl);
            NotificationHelper.showNotification(context, what + " sent",
                    job.docNumber + " (" + job.customerName + ") was saved to the server.", "sync");
        } else {
            // The record no longer matches anything on the server, so retrying can't help.
            LogHelper.log(context, actionFor(job), job.docNumber, job.customerName, job.userName,
                    LogHelper.STATUS_FAILURE, what + " background sync: no rows updated for " + job.docNumber);
            NotificationHelper.showNotification(context, what + " not saved",
                    job.docNumber + " could not be found on the server. Please contact the office.", "sync");
        }
    }

    private static int updateRecord(PendingUpload job) throws IOException {
        switch (job.type) {
            case PendingUpload.TYPE_DELIVERY:
                return RecordUpdateRepository.updateDelivery(job.docNumber, "delivered", job.signatureUrl,
                        job.field("date"), job.imageUrl, job.field("c_no"), job.field("c_date"),
                        job.field("collection_status"), job.field("delivered_to"), job.field("mob_no"),
                        job.field("geo_location"));
            case PendingUpload.TYPE_COLLECTION:
                return RecordUpdateRepository.updateCollection(parseDouble(job.field("amount")),
                        job.field("status"), job.signatureUrl, job.field("date"), job.field("time"),
                        job.imageUrl, job.field("c_date"), job.field("c_no"), job.field("cust_code"),
                        job.docNumber, parseInt(job.field("sl_no")));
            case PendingUpload.TYPE_RMA_PICK:
                return RmaRepository.updatePick(rmaFor(job), job.field("name"), job.field("geo_location"),
                        job.imageUrl, job.signatureUrl, job.field("date"));
            case PendingUpload.TYPE_RMA_DELIVER:
                return RmaRepository.updateDeliver(rmaFor(job), job.field("name"), job.field("geo_location"),
                        job.imageUrl, job.signatureUrl, job.field("date"));
            default:
                return 0;
        }
    }

    private static Rma rmaFor(PendingUpload job) {
        Rma rma = new Rma();
        rma.setCmpyCode(job.field("cmpy_code"));
        rma.setDocType(job.field("doc_type"));
        rma.setDocNumber(job.docNumber);
        return rma;
    }

    private static String actionFor(PendingUpload job) {
        switch (job.type) {
            case PendingUpload.TYPE_COLLECTION:
                return LogHelper.ACTION_COLLECT;
            case PendingUpload.TYPE_RMA_PICK:
                return LogHelper.ACTION_RMA_PICK;
            case PendingUpload.TYPE_RMA_DELIVER:
                return LogHelper.ACTION_RMA_DELIVER;
            default:
                return LogHelper.ACTION_DELIVER;
        }
    }

    private static String describe(PendingUpload job) {
        switch (job.type) {
            case PendingUpload.TYPE_COLLECTION:
                return "Collection";
            case PendingUpload.TYPE_RMA_PICK:
                return "RMA pick";
            case PendingUpload.TYPE_RMA_DELIVER:
                return "RMA delivery";
            default:
                return "Delivery";
        }
    }

    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}
