package uae.synergia.delivery_techsys.data.remote;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.os.Build;
import android.text.TextUtils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bridges the Odoo driver API to what the rest of the app expects.
 *
 * The screens, Room tables and offline queue were written against TechERP's tables
 * (delivery_data, CollectionDetailA, RMA_Data). Odoo has one "driver job" per visit instead.
 * This class reads Odoo jobs and hands back rows with the old column names, and turns the old
 * "update by invoice / document number" calls into Odoo job actions. Nothing else in the app
 * has to know about Odoo.
 *
 * Keys used to find the job again:
 * - delivery: InvNumber (invoice number, else delivery order number, else job reference)
 * - collection: Sno = Odoo job id
 * - RMA: CmpyCode = Odoo job id
 *
 * All methods block; call them from a background thread (as the old code did).
 */
public final class OdooLegacyApi {

    private static final String STATE_OPEN = "assigned,in_progress";
    private static final int PAGE = 500;
    /** Completed jobs older than this are not downloaded into the phone lists. */
    private static final int DONE_DAYS = 60;
    private static final Pattern LAT_LNG = Pattern.compile("(-?\\d{1,3}\\.\\d+)\\s*,\\s*(-?\\d{1,3}\\.\\d+)");

    private OdooLegacyApi() {
    }

    // ------------------------------------------------------------------ auth

    /** Result of {@link #login}. */
    public static final class LoginResult {
        public final boolean ok;
        public final boolean invalidCredentials;
        public final boolean isManager;
        public final String error;

        LoginResult(boolean ok, boolean invalidCredentials, boolean isManager, String error) {
            this.ok = ok;
            this.invalidCredentials = invalidCredentials;
            this.isManager = isManager;
            this.error = error;
        }
    }

    /** POST /auth/login. Returns the token through {@code tokenOut[0]}; the caller stores it. */
    public static LoginResult login(String login, String password, String[] tokenOut) {
        JsonObject body = new JsonObject();
        body.addProperty("login", login);
        body.addProperty("password", password);
        body.addProperty("device_name", Build.MANUFACTURER + " " + Build.MODEL);
        try {
            JsonObject data = ApiClient.data(ApiClient.service().login(body)).getAsJsonObject();
            tokenOut[0] = str(data, "token");
            JsonObject user = data.getAsJsonObject("user");
            boolean manager = user != null && user.has("is_manager") && user.get("is_manager").getAsBoolean();
            return new LoginResult(true, false, manager, null);
        } catch (ApiClient.ApiException e) {
            if (e.status == 401)
                return new LoginResult(false, true, false, null);
            if (e.status == 403)
                return new LoginResult(false, false, false, "This user is not set up as a driver in Odoo.");
            return new LoginResult(false, false, false, e.getMessage());
        } catch (IOException | RuntimeException e) {
            return new LoginResult(false, false, false, e.getMessage());
        }
    }

    /** POST /auth/logout; failures are ignored (the token is dropped on the phone anyway). */
    public static void logout() {
        try {
            ApiClient.execute(ApiClient.service().logout(new JsonObject()));
        } catch (Exception ignored) {
        }
    }

    // ------------------------------------------------------------------ reads (old row format)

    /** delivery_data rows: open deliveries + those done in the last DONE_DAYS days, one row per item. */
    public static JsonArray deliveries() throws IOException {
        JsonArray rows = new JsonArray();
        for (JsonObject job : jobs("delivery", STATE_OPEN, null))
            addDeliveryRows(job, rows, false);
        for (JsonObject job : jobs("delivery", "done", recentDoneParams()))
            addDeliveryRows(job, rows, false);
        return rows;
    }

    /** Delivered report: one row per delivery completed on {@code date} (yyyy-MM-dd). */
    public static JsonArray deliveredReport(String date, String customerCode) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("type", "delivery");
        params.put("detail", "1");
        if (!TextUtils.isEmpty(date))
            params.put("date", date);
        if (!TextUtils.isEmpty(customerCode))
            params.put("customer_code", customerCode);
        JsonObject data = ApiClient.data(ApiClient.service().completedReport(params)).getAsJsonObject();
        JsonArray rows = new JsonArray();
        for (JsonElement e : arr(data, "items"))
            addDeliveryRows(e.getAsJsonObject(), rows, true);
        return rows;
    }

    /** CollectionDetailA rows. {@code cstatus} null = open + recently collected, "Y" = collected only. */
    public static JsonArray collections(String cstatus) throws IOException {
        JsonArray rows = new JsonArray();
        if (!"Y".equalsIgnoreCase(cstatus))
            for (JsonObject job : jobs("collection", STATE_OPEN, null))
                rows.add(collectionRow(job));
        for (JsonObject job : jobs("collection", "done", recentDoneParams()))
            rows.add(collectionRow(job));
        return rows;
    }

    /** {CustomerCode, CustomerName, CustomerMob} of the customers on the driver's jobs. */
    public static JsonArray customers() throws IOException {
        JsonArray rows = new JsonArray();
        for (JsonElement e : ApiClient.data(ApiClient.service().customers()).getAsJsonArray()) {
            JsonObject c = e.getAsJsonObject();
            JsonObject row = new JsonObject();
            row.addProperty("CustomerCode", customerCode(c));
            row.addProperty("CustomerName", str(c, "name"));
            row.addProperty("CustomerMob", str(c, "mobile"));
            rows.add(row);
        }
        return rows;
    }

    /** Driver list for the admin's user picker (delivery managers only). */
    public static JsonArray users() throws IOException {
        JsonArray rows = new JsonArray();
        JsonArray drivers;
        try {
            drivers = ApiClient.data(ApiClient.service().drivers()).getAsJsonArray();
        } catch (ApiClient.ApiException e) {
            if (e.status == 403)
                return rows; // not a Delivery Manager: no driver picker, not an error
            throw e;
        }
        for (JsonElement e : drivers) {
            JsonObject d = e.getAsJsonObject();
            JsonObject row = new JsonObject();
            row.addProperty("EmpCode", str(d, "login"));
            row.addProperty("user_name", str(d, "login"));
            row.addProperty("password", "");
            row.addProperty("EmpName", str(d, "name"));
            row.addProperty("TelNo", "");
            row.addProperty("EmailID", "");
            rows.add(row);
        }
        return rows;
    }

    /** RMA_Data rows. state: all | done | pending. */
    public static JsonArray rma(String state) throws IOException {
        String odooState = "done".equalsIgnoreCase(state) ? "done"
                : "pending".equalsIgnoreCase(state) ? STATE_OPEN : STATE_OPEN + ",done";
        JsonArray rows = new JsonArray();
        for (JsonObject job : jobs("rma_pickup,rma_return", odooState, null))
            rows.add(rmaRow(job));
        return rows;
    }

    /** {total, done, pending} for the dashboard tile. */
    public static JsonObject rmaCounts() throws IOException {
        int pending = count("rma_pickup,rma_return", STATE_OPEN);
        int done = count("rma_pickup,rma_return", "done");
        JsonObject row = new JsonObject();
        row.addProperty("total", pending + done);
        row.addProperty("done", done);
        row.addProperty("pending", pending);
        return row;
    }

    // ------------------------------------------------------------------ writes (old signatures)

    /**
     * Delivery completed. Returns 1 when saved (or already saved), 0 when the job no longer
     * exists / is not assigned to this driver - the same meaning as the old rows_updated.
     */
    public static int updateDelivery(String invNo, String status, String signatureUrl, String date, String imageUrl,
                                     String chequeNo, String chequeDate, String collectionStatus,
                                     String deliveredTo, String mobile, String geoLocation) throws IOException {
        JsonObject job = findDelivery(invNo);
        if (job == null)
            return 0;
        String state = str(job, "state");
        if ("done".equals(state))
            return 1;
        long id = job.get("id").getAsLong();
        if ("picked".equalsIgnoreCase(status)) {
            // First step: goods picked up from the warehouse -> job "In Progress" in Odoo.
            if (!"assigned".equals(state))
                return 1;
            JsonObject pick = new JsonObject();
            pick.addProperty("picked_from", "Warehouse");
            putIso(pick, "picked_at", date);
            if (!pick.has("picked_at"))
                pick.addProperty("picked_at", nowIsoUtc());
            putLatLng(pick, geoLocation);
            try {
                ApiClient.execute(ApiClient.service().startJob(id, pick));
                return 1;
            } catch (ApiClient.ApiException e) {
                if (e.status == 404)
                    return 0;
                String now = jobState(id);
                if ("in_progress".equals(now) || "done".equals(now))
                    return 1;
                throw e;
            }
        }
        JsonObject body = new JsonObject();
        body.addProperty("client_ref", "dlv-" + id + "-" + compact(date));
        body.addProperty("received_by", deliveredTo);
        body.addProperty("receiver_mobile", mobile);
        putUrl(body, "signature_url", signatureUrl);
        putUrl(body, "photo_url", imageUrl);
        putIso(body, "completed_at", date);
        putLatLng(body, geoLocation);
        double toCollect = num(job, "amount_to_collect");
        if ("Y".equalsIgnoreCase(collectionStatus) && toCollect > 0) {
            body.addProperty("amount_collected", toCollect);
            boolean cheque = !TextUtils.isEmpty(chequeNo);
            String expected = str(job, "expected_payment_method");
            body.addProperty("payment_method", cheque ? "cheque" : (TextUtils.isEmpty(expected) || "cheque".equals(expected) ? "cash" : expected));
            if (cheque) {
                body.addProperty("cheque_no", chequeNo);
                if (!TextUtils.isEmpty(chequeDate))
                    body.addProperty("cheque_date", chequeDate);
            }
        }
        // The invoice copy goes with the goods: fills "Submit DateTime" on the Odoo invoice.
        if (job.has("invoice") && job.get("invoice").isJsonObject())
            body.addProperty("invoice_submitted", true);
        return complete(id, body);
    }

    /** Collection done. {@code sno} is the Odoo job id (see collectionRow). */
    public static int updateCollection(double amount, String signatureUrl, String date, String imageUrl,
                                       String chequeDate, String chequeNo, int sno) throws IOException {
        if (sno <= 0)
            return 0;
        JsonObject body = new JsonObject();
        body.addProperty("client_ref", "col-" + sno + "-" + compact(date));
        body.addProperty("amount_collected", amount);
        boolean cheque = !TextUtils.isEmpty(chequeNo);
        String method = "cash";
        if (cheque) {
            method = "cheque";
        } else {
            // keep the type the office set on the job (card / bank transfer), not always cash
            try {
                JsonObject job = ApiClient.data(ApiClient.service().job(sno)).getAsJsonObject();
                String expected = str(job, "expected_payment_method");
                if ("card".equals(expected) || "transfer".equals(expected))
                    method = expected;
            } catch (Exception e) {
                MLog.trace(e);
            }
        }
        body.addProperty("payment_method", method);
        if (cheque) {
            body.addProperty("cheque_no", chequeNo);
            if (!TextUtils.isEmpty(chequeDate))
                body.addProperty("cheque_date", chequeDate);
        }
        putUrl(body, "signature_url", signatureUrl);
        putUrl(body, "photo_url", imageUrl);
        putIso(body, "completed_at", date);
        return complete(sno, body);
    }

    /** RMA item picked up. {@code jobId} = CmpyCode of the row (see rmaRow). */
    public static int rmaPick(String jobId, String pickedFrom, String geoLocation, String imageUrl,
                              String signatureUrl, String dateTime) throws IOException {
        long id = parseId(jobId);
        if (id <= 0)
            return 0;
        JsonObject body = new JsonObject();
        body.addProperty("picked_from", pickedFrom);
        putUrl(body, "photo_url", imageUrl);
        putUrl(body, "signature_url", signatureUrl);
        putIso(body, "picked_at", dateTime);
        putLatLng(body, geoLocation);
        try {
            ApiClient.execute(ApiClient.service().startJob(id, body));
            return 1;
        } catch (ApiClient.ApiException e) {
            if (e.status == 404)
                return 0;
            if (e.status == 400) {
                // A retry after the first attempt got through: the job is already picked.
                String state = jobState(id);
                if ("in_progress".equals(state) || "done".equals(state))
                    return 1;
            }
            throw e;
        }
    }

    /** RMA item handed over. */
    public static int rmaDeliver(String jobId, String deliverTo, String geoLocation, String imageUrl,
                                 String signatureUrl, String dateTime) throws IOException {
        long id = parseId(jobId);
        if (id <= 0)
            return 0;
        JsonObject body = new JsonObject();
        body.addProperty("client_ref", "rma-" + id + "-" + compact(dateTime));
        body.addProperty("received_by", deliverTo);
        putUrl(body, "signature_url", signatureUrl);
        putUrl(body, "photo_url", imageUrl);
        putIso(body, "completed_at", dateTime);
        putLatLng(body, geoLocation);
        return complete(id, body);
    }

    // ------------------------------------------------------------------ job -> row mapping

    private static void addDeliveryRows(JsonObject job, JsonArray rows, boolean firstLineOnly) {
        JsonArray lines = arr(job, "lines");
        if (lines.size() == 0) {
            rows.add(deliveryRow(job, null));
            return;
        }
        for (JsonElement line : lines) {
            rows.add(deliveryRow(job, line.getAsJsonObject()));
            if (firstLineOnly)
                return;
        }
    }

    private static JsonObject deliveryRow(JsonObject job, JsonObject line) {
        JsonObject customer = obj(job, "customer");
        JsonObject invoice = obj(job, "invoice");
        JsonObject driver = obj(job, "driver");
        double toCollect = num(job, "amount_to_collect");
        String paymentType = paymentLabel(str(job, "expected_payment_method"));
        JsonObject row = new JsonObject();
        row.addProperty("UNQID", String.valueOf(job.get("id").getAsLong()));
        row.addProperty("EmpCode", str(driver, "login"));
        row.addProperty("user_name", str(driver, "login"));
        row.addProperty("password", "");
        row.addProperty("EmpName", str(driver, "name"));
        row.addProperty("TelNo", "");
        row.addProperty("EmailID", "");
        row.addProperty("LocCode", "0");
        row.addProperty("CustomerCode", customerCode(customer));
        row.addProperty("CustomerName", str(customer, "name"));
        row.addProperty("CustomerMob", firstNonEmpty(str(job, "contact_phone"), str(customer, "mobile"), str(customer, "phone")));
        row.addProperty("InvNumber", invNumber(job));
        row.addProperty("LocalAmount", invoice != null ? plain(num(invoice, "amount_total")) : plain(toCollect));
        row.addProperty("PONumber", firstNonEmpty(str(invoice, "customer_reference"), str(job, "origin")));
        row.addProperty("DnNumber", str(job, "delivery_order"));
        row.addProperty("expectedDelivery", str(job, "scheduled_date"));
        row.addProperty("CurCode", str(job, "currency"));
        // Shown as "Total Amount" on the delivery screen: amount to collect, else the invoice total.
        // Collection itself is driven by CollectionYN, so this does not make the driver collect money.
        double invoiceTotal = invoice != null ? num(invoice, "amount_total") : 0;
        row.addProperty("AmounttoCollect", plain(toCollect > 0 ? toCollect : invoiceTotal));
        row.addProperty("ItemCode", line != null ? str(line, "product_code") : "");
        row.addProperty("ItemDesc", line != null ? firstNonEmpty(str(line, "description"), str(line, "product")) : "");
        row.addProperty("QtyIssue", line != null ? plain(num(line, "quantity")) : "0");
        // Line amount incl. tax (from the invoice / sale order); blank when Odoo has no price for it.
        row.addProperty("NetTotal", line != null && !str(line, "amount").isEmpty() ? plain(num(line, "amount")) : "");
        // As in TechERP: "longitude" holds the Google Maps link Navigate opens (exact pin when the
        // customer has one, else a search for the address); "latitude" is the pin's latitude, if any.
        row.addProperty("longitude", str(job, "customer_maps_url"));
        row.addProperty("latitude", plainOrEmpty(job, "customer_latitude"));
        row.addProperty("CollectionYN", toCollect > 0 ? "Y" : "N");
        row.addProperty("PaymentMethod", paymentType);
        row.addProperty("PaymentType", paymentType);
        String state = str(job, "state");
        row.addProperty("DeliveryStatus", "done".equals(state) ? "delivered" : "in_progress".equals(state) ? "picked" : "");
        row.addProperty("DeliveryDate", localDateTime(str(job, "completed_at")));
        return row;
    }

    private static JsonObject collectionRow(JsonObject job) {
        JsonObject customer = obj(job, "customer");
        JsonObject invoice = obj(job, "invoice");
        JsonObject driver = obj(job, "driver");
        String completed = str(job, "completed_at");
        JsonObject row = new JsonObject();
        row.addProperty("CmpyCode", "");
        row.addProperty("DocNumber", invNumber(job));
        row.addProperty("DocDate", invoice != null ? str(invoice, "date") : str(job, "scheduled_date"));
        row.addProperty("Sno", job.get("id").getAsLong());
        row.addProperty("CustomerCode", customerCode(customer));
        row.addProperty("CustomerName", str(customer, "name"));
        row.addProperty("Amount", plain(num(job, "amount_to_collect")));
        // TechERP codes used by the collection screen and report: C = cash, Q = cheque;
        // K = card and T = bank transfer were added for Odoo. Once collected, show what was actually received.
        String method = !TextUtils.isEmpty(str(job, "payment_method")) ? str(job, "payment_method")
                : str(job, "expected_payment_method");
        row.addProperty("Ctype", ctypeCode(method));
        row.addProperty("ChequeNo", str(job, "cheque_no"));
        row.addProperty("ChequeDate", str(job, "cheque_date"));
        row.addProperty("Remarks", str(job, "instructions"));
        row.addProperty("CollectionDate", str(job, "scheduled_date"));
        row.addProperty("Ctime", localTime(str(job, "expected_at")));
        row.addProperty("CStatus", "done".equals(str(job, "state")) ? "Y" : "");
        row.addProperty("EmpCode", str(driver, "login"));
        row.addProperty("EmpName", str(driver, "name"));
        row.addProperty("AmountCollected", plain(num(job, "amount_collected")));
        row.addProperty("ActualCollectionTime", localTime(completed));
        row.addProperty("ActualCollectionDate", localDateTime(completed));
        row.addProperty("user_name", str(driver, "login"));
        row.addProperty("password", "");
        return row;
    }

    private static JsonObject rmaRow(JsonObject job) {
        JsonObject customer = obj(job, "customer");
        JsonObject rma = obj(job, "rma");
        JsonObject driver = obj(job, "driver");
        JsonObject pick = obj(job, "pick");
        JsonArray lines = arr(job, "lines");
        JsonObject line = lines.size() > 0 ? lines.get(0).getAsJsonObject() : null;
        String state = str(job, "state");
        JsonObject row = new JsonObject();
        row.addProperty("CmpyCode", String.valueOf(job.get("id").getAsLong()));
        row.addProperty("DocType", "rma_pickup".equals(str(job, "type")) ? "PICKUP" : "RETURN");
        row.addProperty("DocNumber", firstNonEmpty(str(rma, "ticket"), str(job, "reference")));
        row.addProperty("DocDate", str(job, "scheduled_date"));
        row.addProperty("ActionDate", str(job, "scheduled_date"));
        row.addProperty("CustomerCode", customerCode(customer));
        row.addProperty("CustomerName", str(customer, "name"));
        row.addProperty("ContactPerson", firstNonEmpty(str(rma, "contact_person"), str(job, "contact_name")));
        row.addProperty("ItemCode", line != null ? str(line, "product_code") : "");
        row.addProperty("Description", firstNonEmpty(str(rma, "product"), line != null ? str(line, "product") : ""));
        row.addProperty("SerialNo", firstNonEmpty(str(rma, "serial_number"), line != null ? str(line, "serial_numbers") : ""));
        row.addProperty("Remarks", firstNonEmpty(str(rma, "problem"), str(job, "instructions")));
        row.addProperty("Address", str(job, "address"));
        row.addProperty("MobileNo", firstNonEmpty(str(rma, "phone"), str(job, "contact_phone"), str(customer, "mobile")));
        row.addProperty("QtyIssue", line != null ? plain(num(line, "quantity")) : "1");
        row.addProperty("EmpCode", str(driver, "login"));
        row.addProperty("IsPicked", "in_progress".equals(state) || "done".equals(state));
        row.addProperty("PickingImage", str(pick, "photo_url"));
        row.addProperty("PickLocation", mapsUrl(pick, "latitude", "longitude"));
        row.addProperty("PickingDateTime", localDateTime(str(pick, "picked_at")));
        row.addProperty("PickedFrom", str(pick, "picked_from"));
        row.addProperty("PickingSignature", str(pick, "signature_url"));
        row.addProperty("IsDelivered", "done".equals(state));
        row.addProperty("DeliveredImage", str(job, "photo_url"));
        row.addProperty("DeliveryLocation", mapsUrl(job, "latitude", "longitude"));
        row.addProperty("DeliveryDateTime", localDateTime(str(job, "completed_at")));
        row.addProperty("Deliverto", str(job, "received_by"));
        row.addProperty("DeliverySignature", str(job, "signature_url"));
        return row;
    }

    // ------------------------------------------------------------------ API helpers

    /** All jobs of a type/state with their lines, following pages. */
    private static List<JsonObject> jobs(String type, String state, Map<String, String> extra) throws IOException {
        List<JsonObject> result = new ArrayList<>();
        int offset = 0;
        while (true) {
            Map<String, String> params = new HashMap<>();
            params.put("type", type);
            params.put("state", state);
            params.put("detail", "1");
            params.put("limit", String.valueOf(PAGE));
            params.put("offset", String.valueOf(offset));
            if (extra != null)
                params.putAll(extra);
            JsonObject data = ApiClient.data(ApiClient.service().jobs(params)).getAsJsonObject();
            JsonArray items = arr(data, "items");
            for (JsonElement e : items)
                result.add(e.getAsJsonObject());
            int total = data.has("total") ? data.get("total").getAsInt() : result.size();
            offset += items.size();
            if (items.size() == 0 || offset >= total)
                return result;
        }
    }

    private static int count(String type, String state) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("type", type);
        params.put("state", state);
        params.put("limit", "1");
        JsonObject data = ApiClient.data(ApiClient.service().jobs(params)).getAsJsonObject();
        return data.has("total") ? data.get("total").getAsInt() : 0;
    }

    private static Map<String, String> recentDoneParams() {
        Calendar from = Calendar.getInstance();
        from.add(Calendar.DAY_OF_YEAR, -DONE_DAYS);
        Map<String, String> params = new HashMap<>();
        params.put("date_from", new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(from.getTime()));
        return params;
    }

    /** The delivery job whose invoice / delivery order / reference equals invNo (open jobs first). */
    private static JsonObject findDelivery(String invNo) throws IOException {
        if (TextUtils.isEmpty(invNo))
            return null;
        Map<String, String> params = new HashMap<>();
        params.put("type", "delivery");
        params.put("state", "all");
        params.put("search", invNo);
        params.put("limit", "50");
        JsonObject data = ApiClient.data(ApiClient.service().jobs(params)).getAsJsonObject();
        JsonObject done = null;
        for (JsonElement e : arr(data, "items")) {
            JsonObject job = e.getAsJsonObject();
            if (!invNo.equals(invNumber(job)) && !invNo.equals(str(job, "delivery_order")) && !invNo.equals(str(job, "reference")))
                continue;
            String state = str(job, "state");
            if ("assigned".equals(state) || "in_progress".equals(state))
                return job;
            if ("done".equals(state) && done == null)
                done = job;
        }
        return done;
    }

    private static String jobState(long id) {
        try {
            return str(ApiClient.data(ApiClient.service().job(id)).getAsJsonObject(), "state");
        } catch (Exception e) {
            return "";
        }
    }

    /** POST /jobs/{id}/complete -> 1 saved (or already saved), 0 job gone; other errors are thrown. */
    private static int complete(long id, JsonObject body) throws IOException {
        try {
            ApiClient.execute(ApiClient.service().completeJob(id, body));
            return 1;
        } catch (ApiClient.ApiException e) {
            if (e.status == 404)
                return 0;
            if (e.status == 409 && "already_done".equals(e.code))
                return 1;
            throw e;
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static String invNumber(JsonObject job) {
        JsonObject invoice = obj(job, "invoice");
        return firstNonEmpty(str(invoice, "number"), str(job, "delivery_order"), str(job, "reference"));
    }

    private static String customerCode(JsonObject customer) {
        if (customer == null)
            return "";
        String code = str(customer, "code");
        return !TextUtils.isEmpty(code) ? code : String.valueOf(customer.get("id").getAsLong());
    }

    /** Odoo payment method -> collection type code (C cash, Q cheque, K card, T bank transfer). */
    static String ctypeCode(String method) {
        if ("cheque".equals(method)) return "Q";
        if ("card".equals(method)) return "K";
        if ("transfer".equals(method)) return "T";
        return "C";
    }

    /** Label for a collection type code, for screens and reports. */
    public static String ctypeLabel(String ctype) {
        if (ctype == null) return "";
        switch (ctype.toUpperCase()) {
            case "Q": return "Cheque";
            case "K": return "Card";
            case "T": return "Bank Transfer";
            case "C": return "Cash";
            default: return "";
        }
    }

    /** Sort order of collection types in the report: cash, cheque, card, bank transfer. */
    public static int ctypeOrder(String ctype) {
        if (ctype == null) return 9;
        switch (ctype.toUpperCase()) {
            case "C": return 0;
            case "Q": return 1;
            case "K": return 2;
            case "T": return 3;
            default: return 9;
        }
    }

    private static String paymentLabel(String method) {
        if (TextUtils.isEmpty(method))
            return "";
        switch (method) {
            case "cheque":
                return "Cheque";
            case "card":
                return "Card";
            case "transfer":
                return "Bank Transfer";
            default:
                return "Cash";
        }
    }

    private static JsonObject obj(JsonObject parent, String name) {
        if (parent == null)
            return null;
        JsonElement e = parent.get(name);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }

    private static JsonArray arr(JsonObject parent, String name) {
        JsonElement e = parent == null ? null : parent.get(name);
        return e != null && e.isJsonArray() ? e.getAsJsonArray() : new JsonArray();
    }

    /** String member, "" for missing/null (the old rows never had nulls the app could not handle). */
    private static String str(JsonObject o, String name) {
        if (o == null)
            return "";
        JsonElement e = o.get(name);
        return e == null || e.isJsonNull() || !e.isJsonPrimitive() ? "" : e.getAsString();
    }

    private static double num(JsonObject o, String name) {
        try {
            String s = str(o, name);
            return s.isEmpty() ? 0 : Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String plain(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private static String plainOrEmpty(JsonObject o, String name) {
        String s = str(o, name);
        return s.isEmpty() ? "" : s;
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values)
            if (!TextUtils.isEmpty(v))
                return v;
        return "";
    }

    private static long parseId(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static String compact(String dateTime) {
        return dateTime == null ? String.valueOf(System.currentTimeMillis()) : dateTime.replaceAll("[^0-9]", "");
    }

    private static void putUrl(JsonObject body, String name, String url) {
        if (url != null && (url.startsWith("http://") || url.startsWith("https://")))
            body.addProperty(name, url);
    }

    private static void putLatLng(JsonObject body, String geo) {
        if (TextUtils.isEmpty(geo))
            return;
        Matcher m = LAT_LNG.matcher(geo);
        if (m.find()) {
            body.addProperty("latitude", Double.parseDouble(m.group(1)));
            body.addProperty("longitude", Double.parseDouble(m.group(2)));
        }
    }

    private static String mapsUrl(JsonObject o, String latName, String lngName) {
        String lat = str(o, latName), lng = str(o, lngName);
        if (lat.isEmpty() || lng.isEmpty())
            return "";
        return "https://www.google.com/maps/search/?api=1&query=" + lat + "," + lng;
    }

    // Phone times are local "yyyy-MM-dd HH:mm:ss"; the API uses UTC ISO 8601 ("...Z").

    private static void putIso(JsonObject body, String name, String localDateTime) {
        String iso = toIsoUtc(localDateTime);
        if (iso != null)
            body.addProperty(name, iso);
    }

    private static String nowIsoUtc() {
        SimpleDateFormat out = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH);
        out.setTimeZone(TimeZone.getTimeZone("UTC"));
        return out.format(new Date());
    }

    static String toIsoUtc(String local) {
        if (TextUtils.isEmpty(local))
            return null;
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd"};
        for (String p : patterns) {
            try {
                SimpleDateFormat in = new SimpleDateFormat(p, Locale.ENGLISH);
                in.setLenient(false);
                Date d = in.parse(local.trim());
                SimpleDateFormat out = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH);
                out.setTimeZone(TimeZone.getTimeZone("UTC"));
                return out.format(d);
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    private static Date parseIsoUtc(String iso) {
        if (TextUtils.isEmpty(iso))
            return null;
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH);
            in.setTimeZone(TimeZone.getTimeZone("UTC"));
            return in.parse(iso);
        } catch (ParseException e) {
            return null;
        }
    }

    static String localDateTime(String iso) {
        Date d = parseIsoUtc(iso);
        return d == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(d);
    }

    static String localTime(String iso) {
        Date d = parseIsoUtc(iso);
        return d == null ? "" : new SimpleDateFormat("HH:mm", Locale.ENGLISH).format(d);
    }
}
