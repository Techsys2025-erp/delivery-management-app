package uae.synergia.delivery_techsys.data.remote;

import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;

/** Backend rows -> Room entities. Same column mapping the old JDBC loaders used. */
public final class RowMappers {

    private RowMappers() {
    }

    public static Delivery delivery(ApiRow r) {
        Delivery delivery = new Delivery();
        delivery.setUNQID(r.getString("UNQID"));
        delivery.setEmpCode(r.getString("EmpCode"));
        delivery.setUser_name(r.getString("user_name"));
        delivery.setPassword(r.getString("password"));
        delivery.setEmpName(r.getString("EmpName"));
        delivery.setTelNo(r.getString("TelNo"));
        delivery.setEmailID(r.getString("EmailID"));
        delivery.setLocCode(String.valueOf(r.getInt("LocCode")));
        delivery.setCustomerCode(r.getString("CustomerCode"));
        delivery.setCustomerName(r.getString("CustomerName"));
        delivery.setCustomerMob(r.getString("CustomerMob"));
        delivery.setInvNumber(r.getString("InvNumber"));
        delivery.setLocalAmount(r.getString("LocalAmount"));
        delivery.setPONumber(r.getString("PONumber"));
        delivery.setDnNumber(r.getString("DnNumber"));
        delivery.setExpectedDelivery(r.getString("expectedDelivery"));
        delivery.setCurCode(r.getString("CurCode"));
        delivery.setAmountToColect(r.getString("AmounttoCollect"));
        delivery.setItemCode(r.getString("ItemCode"));
        delivery.setItemDesc(r.getString("ItemDesc"));
        delivery.setQtyIssued(r.getString("QtyIssue"));
        delivery.setNetTotal(r.getString("NetTotal"));
        delivery.setLongitude(r.getString("longitude"));
        delivery.setLatitude(r.getString("latitude"));
        delivery.setCollectionYN(r.getString("CollectionYN"));
        delivery.setPaymentMethod(r.getString("PaymentMethod"));
        delivery.setPaymentType(r.getString("PaymentType"));
        delivery.setDeliveryStatus(r.getString("DeliveryStatus"));
        delivery.setDeliveryDate(r.getString("DeliveryDate"));
        return delivery;
    }

    public static Collection collection(ApiRow r) {
        Collection collection = new Collection();
        collection.setCmpyCode(r.getString("CmpyCode"));
        collection.setDocNumber(r.getString("DocNumber"));
        collection.setDocDate(r.getString("DocDate"));
        collection.setSno(r.getInt("Sno"));
        collection.setCustomerCode(r.getString("CustomerCode"));
        collection.setCustomerName(r.getString("CustomerName"));
        collection.setAmount(r.getString("Amount"));
        collection.setCtype(r.getString("Ctype"));
        collection.setChequeNo(r.getString("ChequeNo"));
        collection.setChequeDate(r.getString("ChequeDate"));
        collection.setRemarks(r.getString("Remarks"));
        collection.setCollectionDate(r.getString("CollectionDate"));
        collection.setCtime(r.getString("Ctime"));
        collection.setCStatus(r.getString("CStatus"));
        collection.setEmpCode(r.getString("EmpCode"));
        collection.setEmpName(r.getString("EmpName"));
        collection.setAmountCollected(r.getString("AmountCollected"));
        collection.setActualCollectionTime(r.getString("ActualCollectionTime"));
        collection.setActualCollectionDate(r.getString("ActualCollectionDate"));
        collection.setUser_name(r.getString("user_name"));
        collection.setPassword(r.getString("password"));
        return collection;
    }
}
