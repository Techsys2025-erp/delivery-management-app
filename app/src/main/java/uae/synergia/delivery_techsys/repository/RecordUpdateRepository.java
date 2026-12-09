package uae.synergia.delivery_techsys.repository;

import com.google.gson.JsonObject;

import java.io.IOException;

import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;

/**
 * Delivery / collection completion, shared by the detail screens and the background sync so
 * both send exactly the same thing. Goes to Odoo (POST /api/driver/v1/jobs/{id}/complete) through
 * {@link OdooLegacyApi}. Returns 1 when saved, 0 when the job no longer exists on the server
 * (the callers treat 0 as "record not found" and stop retrying, as before).
 */
public final class RecordUpdateRepository {

    private RecordUpdateRepository() {
    }

    /** @param status "picked" (first step: Pick button) or "delivered" (signature + photo). */
    public static int updateDelivery(String inv_no, String status, String signaturePath, String date,
                                     String imagePath, String c_no, String c_date, String collection_status,
                                     String delivered_to, String mob_no, String geoLocation) throws IOException {
        return OdooLegacyApi.updateDelivery(inv_no, status, signaturePath, date, imagePath, c_no, c_date,
                collection_status, delivered_to, mob_no, geoLocation);
    }

    /** {@code sl_no} is the Odoo job id (collection rows carry it as Sno). */
    public static int updateCollection(double amount, String status, String signaturePath, String date,
                                       String time, String imagePath, String c_date, String c_no,
                                       String cust_code, String doc_no, int sl_no) throws IOException {
        return OdooLegacyApi.updateCollection(amount, signaturePath, date, imagePath, c_date, c_no, sl_no);
    }
}
