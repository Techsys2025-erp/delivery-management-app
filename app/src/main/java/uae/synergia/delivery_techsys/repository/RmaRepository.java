package uae.synergia.delivery_techsys.repository;

import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.data.remote.ApiRow;
import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;
import uae.synergia.delivery_techsys.model.Rma;

/**
 * RMA pickups / returns from Odoo (driver jobs of type rma_pickup / rma_return), read as the
 * old RMA_Data rows through {@link OdooLegacyApi}. No Room caching (unlike Delivery/Collection).
 * Odoo returns only the logged-in driver's jobs (managers see all).
 */
public class RmaRepository {

    /** @param state "all", "done" or "pending" */
    public static List<Rma> fetchList(String state) throws IOException {
        String s = "done".equalsIgnoreCase(state) ? "done" : "pending".equalsIgnoreCase(state) ? "pending" : "all";
        List<Rma> list = new ArrayList<>();
        for (ApiRow row : ApiRow.list(OdooLegacyApi.rma(s)))
            list.add(mapRow(row));
        return list;
    }

    /** {total, done, pending} */
    public static int[] fetchCounts() throws IOException {
        ApiRow row = new ApiRow(OdooLegacyApi.rmaCounts());
        return new int[]{row.getInt("total"), row.getInt("done"), row.getInt("pending")};
    }

    /** Marks the item picked. With Odoo, CmpyCode holds the driver job id (see OdooLegacyApi.rmaRow). */
    public static int updatePick(Rma rma, String pickedFrom, String pickLocation, String pickingImage, String pickingSignature, String pickingDateTime) throws IOException {
        return OdooLegacyApi.rmaPick(rma.getCmpyCode(), pickedFrom, pickLocation, pickingImage, pickingSignature, pickingDateTime);
    }

    /** Marks the item handed over (completes the Odoo job). */
    public static int updateDeliver(Rma rma, String deliverTo, String deliveryLocation, String deliveredImage, String deliverySignature, String deliveryDateTime) throws IOException {
        return OdooLegacyApi.rmaDeliver(rma.getCmpyCode(), deliverTo, deliveryLocation, deliveredImage, deliverySignature, deliveryDateTime);
    }

    private static Rma mapRow(ApiRow r) {
        Rma rma = new Rma();
        rma.setCmpyCode(r.getString("CmpyCode"));
        rma.setDocType(r.getString("DocType"));
        rma.setDocNumber(r.getString("DocNumber"));
        rma.setDocDate(nonNull(r.getString("DocDate")));
        rma.setActionDate(nonNull(r.getString("ActionDate")));
        rma.setCustomerCode(r.getString("CustomerCode"));
        rma.setCustomerName(r.getString("CustomerName"));
        rma.setContactPerson(r.getString("ContactPerson"));
        rma.setItemCode(r.getString("ItemCode"));
        rma.setDescription(r.getString("Description"));
        rma.setSerialNo(r.getString("SerialNo"));
        rma.setRemarks(r.getString("Remarks"));
        rma.setAddress(r.getString("Address"));
        rma.setMobileNo(r.getString("MobileNo"));
        rma.setQtyIssue(r.getString("QtyIssue"));
        rma.setEmpCode(r.getString("EmpCode"));
        rma.setPicked(r.getBoolean("IsPicked"));
        rma.setPickingImage(r.getString("PickingImage"));
        rma.setPickLocation(r.getString("PickLocation"));
        rma.setPickingDateTime(r.getString("PickingDateTime"));
        rma.setPickedFrom(r.getString("PickedFrom"));
        rma.setPickingSignature(r.getString("PickingSignature"));
        rma.setDelivered(r.getBoolean("IsDelivered"));
        rma.setDeliveredImage(r.getString("DeliveredImage"));
        rma.setDeliveryLocation(r.getString("DeliveryLocation"));
        rma.setDeliveryDateTime(r.getString("DeliveryDateTime"));
        rma.setDeliverto(r.getString("Deliverto"));
        rma.setDeliverySignature(r.getString("DeliverySignature"));
        return rma;
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }
}
