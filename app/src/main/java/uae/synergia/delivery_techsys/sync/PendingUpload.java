package uae.synergia.delivery_techsys.sync;

import java.util.HashMap;
import java.util.Map;

/**
 * A delivery/collection/RMA update the driver saved while the network was
 * too weak to send it. The signature and photo bytes live next to the job's
 * JSON (see PendingUploadStore); URLs are filled in as each file uploads, so
 * a retry only sends what is still missing.
 */
public class PendingUpload {
    public static final String TYPE_DELIVERY = "delivery";
    public static final String TYPE_COLLECTION = "collection";
    public static final String TYPE_RMA_PICK = "rma_pick";
    public static final String TYPE_RMA_DELIVER = "rma_deliver";

    public String id;
    public String type;
    /** Identifies the record so the same document can't be submitted twice while it waits. */
    public String key;
    public String docNumber;
    public String customerName;
    public String userName;

    public String signatureFileName;
    public String imageFileName;
    public String signatureUrl = "";
    public String imageUrl = "";

    /** Record fields captured when the driver pressed Submit (the delivery time is when it happened, not when it synced). */
    public Map<String, String> fields = new HashMap<>();

    public long createdAt;
    public int attempts;
    public String lastError;

    public String field(String name) {
        String value = fields.get(name);
        return value == null ? "" : value;
    }
}
