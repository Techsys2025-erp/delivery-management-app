package uae.synergia.delivery_techsys.sync;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * File-backed queue of PendingUpload jobs in the app's private storage, so
 * saved deliveries survive the app being closed or the phone restarting.
 * Each job is <id>.json plus <id>_signature.jpg / <id>_image.jpg.
 */
public final class PendingUploadStore {
    private static final String TAG = "PendingUploadStore";
    private static final String DIR = "pending_uploads";
    private static final Gson GSON = new Gson();
    private static final Object LOCK = new Object();

    private PendingUploadStore() {
    }

    /** Saves the job and its files, then asks the system to send it as soon as there is a connection. */
    public static void enqueue(Context context, PendingUpload job, byte[] signature, byte[] image) throws IOException {
        synchronized (LOCK) {
            job.id = UUID.randomUUID().toString();
            job.createdAt = System.currentTimeMillis();
            if (signature != null && job.signatureUrl.isEmpty())
                writeBytes(signatureFile(context, job), signature);
            if (image != null && job.imageUrl.isEmpty())
                writeBytes(imageFile(context, job), image);
            save(context, job);
        }
        PendingUploadService.schedule(context);
    }

    public static List<PendingUpload> list(Context context) {
        List<PendingUpload> jobs = new ArrayList<>();
        synchronized (LOCK) {
            File[] files = dir(context).listFiles((d, name) -> name.endsWith(".json"));
            if (files == null)
                return jobs;
            for (File file : files) {
                try {
                    PendingUpload job = GSON.fromJson(new String(readBytes(file), StandardCharsets.UTF_8), PendingUpload.class);
                    if (job != null && job.id != null)
                        jobs.add(job);
                } catch (Exception e) {
                    MLog.e(TAG, "Unreadable pending upload " + file.getName(), e);
                }
            }
        }
        // Oldest first, so e.g. an RMA pick is written before its delivery.
        Collections.sort(jobs, (a, b) -> Long.compare(a.createdAt, b.createdAt));
        return jobs;
    }

    public static boolean hasPending(Context context) {
        File[] files = dir(context).listFiles((d, name) -> name.endsWith(".json"));
        return files != null && files.length > 0;
    }

    public static boolean isPending(Context context, String type, String key) {
        for (PendingUpload job : list(context)) {
            if (type.equals(job.type) && key.equals(job.key))
                return true;
        }
        return false;
    }

    static void save(Context context, PendingUpload job) throws IOException {
        synchronized (LOCK) {
            File target = new File(dir(context), job.id + ".json");
            File temp = new File(dir(context), job.id + ".json.tmp");
            writeBytes(temp, GSON.toJson(job).getBytes(StandardCharsets.UTF_8));
            if (!temp.renameTo(target))
                throw new IOException("Could not save pending upload " + job.id);
        }
    }

    static void delete(Context context, PendingUpload job) {
        synchronized (LOCK) {
            signatureFile(context, job).delete();
            imageFile(context, job).delete();
            new File(dir(context), job.id + ".json").delete();
        }
    }

    static byte[] readSignature(Context context, PendingUpload job) throws IOException {
        File file = signatureFile(context, job);
        return file.exists() ? readBytes(file) : null;
    }

    static byte[] readImage(Context context, PendingUpload job) throws IOException {
        File file = imageFile(context, job);
        return file.exists() ? readBytes(file) : null;
    }

    /** Same naming as the live upload: <doc>_<label>_<timestamp>.jpg */
    public static String uploadFileName(String docNumber, String label) {
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        return docNumber + "_" + label + "_" + timestamp + ".jpg";
    }

    private static File dir(Context context) {
        File dir = new File(context.getFilesDir(), DIR);
        if (!dir.exists())
            dir.mkdirs();
        return dir;
    }

    private static File signatureFile(Context context, PendingUpload job) {
        return new File(dir(context), job.id + "_signature.jpg");
    }

    private static File imageFile(Context context, PendingUpload job) {
        return new File(dir(context), job.id + "_image.jpg");
    }

    private static void writeBytes(File file, byte[] bytes) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
            out.getFD().sync();
        }
    }

    private static byte[] readBytes(File file) throws IOException {
        byte[] bytes = new byte[(int) file.length()];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < bytes.length) {
                int read = in.read(bytes, offset, bytes.length - offset);
                if (read < 0)
                    break;
                offset += read;
            }
        }
        return bytes;
    }
}
