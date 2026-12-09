package uae.synergia.delivery_techsys.model;

import android.os.Parcel;
import android.os.Parcelable;

/** Maps 1:1 to silveradmin.RMA_Data. Not Room-backed - fetched/updated directly over JDBC. */
public class Rma implements Parcelable {

    private String cmpyCode;
    private String docType;
    private String docNumber;
    private String docDate;
    private String actionDate;
    private String customerCode;
    private String customerName;
    private String contactPerson;
    private String itemCode;
    private String description;
    private String serialNo;
    private String remarks;
    private String address;
    private String mobileNo;
    private String qtyIssue;
    private String empCode;

    private boolean isPicked;
    private String pickingImage;
    private String pickLocation;
    private String pickingDateTime;
    private String pickedFrom;
    private String pickingSignature;

    private boolean isDelivered;
    private String deliveredImage;
    private String deliveryLocation;
    private String deliveryDateTime;
    private String deliverto;
    private String deliverySignature;

    public Rma() {
    }

    protected Rma(Parcel in) {
        cmpyCode = in.readString();
        docType = in.readString();
        docNumber = in.readString();
        docDate = in.readString();
        actionDate = in.readString();
        customerCode = in.readString();
        customerName = in.readString();
        contactPerson = in.readString();
        itemCode = in.readString();
        description = in.readString();
        serialNo = in.readString();
        remarks = in.readString();
        address = in.readString();
        mobileNo = in.readString();
        qtyIssue = in.readString();
        empCode = in.readString();
        isPicked = in.readByte() != 0;
        pickingImage = in.readString();
        pickLocation = in.readString();
        pickingDateTime = in.readString();
        pickedFrom = in.readString();
        pickingSignature = in.readString();
        isDelivered = in.readByte() != 0;
        deliveredImage = in.readString();
        deliveryLocation = in.readString();
        deliveryDateTime = in.readString();
        deliverto = in.readString();
        deliverySignature = in.readString();
    }

    public static final Creator<Rma> CREATOR = new Creator<Rma>() {
        @Override
        public Rma createFromParcel(Parcel in) {
            return new Rma(in);
        }

        @Override
        public Rma[] newArray(int size) {
            return new Rma[size];
        }
    };

    public String getCmpyCode() {
        return cmpyCode;
    }

    public void setCmpyCode(String cmpyCode) {
        this.cmpyCode = cmpyCode;
    }

    public String getDocType() {
        return docType;
    }

    public void setDocType(String docType) {
        this.docType = docType;
    }

    public String getDocNumber() {
        return docNumber;
    }

    public void setDocNumber(String docNumber) {
        this.docNumber = docNumber;
    }

    public String getDocDate() {
        return docDate;
    }

    public void setDocDate(String docDate) {
        this.docDate = docDate;
    }

    public String getActionDate() {
        return actionDate;
    }

    public void setActionDate(String actionDate) {
        this.actionDate = actionDate;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getQtyIssue() {
        return qtyIssue;
    }

    public void setQtyIssue(String qtyIssue) {
        this.qtyIssue = qtyIssue;
    }

    public String getEmpCode() {
        return empCode;
    }

    public void setEmpCode(String empCode) {
        this.empCode = empCode;
    }

    public boolean isPicked() {
        return isPicked;
    }

    public void setPicked(boolean picked) {
        isPicked = picked;
    }

    public String getPickingImage() {
        return pickingImage;
    }

    public void setPickingImage(String pickingImage) {
        this.pickingImage = pickingImage;
    }

    public String getPickLocation() {
        return pickLocation;
    }

    public void setPickLocation(String pickLocation) {
        this.pickLocation = pickLocation;
    }

    public String getPickingDateTime() {
        return pickingDateTime;
    }

    public void setPickingDateTime(String pickingDateTime) {
        this.pickingDateTime = pickingDateTime;
    }

    public String getPickedFrom() {
        return pickedFrom;
    }

    public void setPickedFrom(String pickedFrom) {
        this.pickedFrom = pickedFrom;
    }

    public String getPickingSignature() {
        return pickingSignature;
    }

    public void setPickingSignature(String pickingSignature) {
        this.pickingSignature = pickingSignature;
    }

    public boolean isDelivered() {
        return isDelivered;
    }

    public void setDelivered(boolean delivered) {
        isDelivered = delivered;
    }

    public String getDeliveredImage() {
        return deliveredImage;
    }

    public void setDeliveredImage(String deliveredImage) {
        this.deliveredImage = deliveredImage;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getDeliveryDateTime() {
        return deliveryDateTime;
    }

    public void setDeliveryDateTime(String deliveryDateTime) {
        this.deliveryDateTime = deliveryDateTime;
    }

    public String getDeliverto() {
        return deliverto;
    }

    public void setDeliverto(String deliverto) {
        this.deliverto = deliverto;
    }

    public String getDeliverySignature() {
        return deliverySignature;
    }

    public void setDeliverySignature(String deliverySignature) {
        this.deliverySignature = deliverySignature;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(cmpyCode);
        dest.writeString(docType);
        dest.writeString(docNumber);
        dest.writeString(docDate);
        dest.writeString(actionDate);
        dest.writeString(customerCode);
        dest.writeString(customerName);
        dest.writeString(contactPerson);
        dest.writeString(itemCode);
        dest.writeString(description);
        dest.writeString(serialNo);
        dest.writeString(remarks);
        dest.writeString(address);
        dest.writeString(mobileNo);
        dest.writeString(qtyIssue);
        dest.writeString(empCode);
        dest.writeByte((byte) (isPicked ? 1 : 0));
        dest.writeString(pickingImage);
        dest.writeString(pickLocation);
        dest.writeString(pickingDateTime);
        dest.writeString(pickedFrom);
        dest.writeString(pickingSignature);
        dest.writeByte((byte) (isDelivered ? 1 : 0));
        dest.writeString(deliveredImage);
        dest.writeString(deliveryLocation);
        dest.writeString(deliveryDateTime);
        dest.writeString(deliverto);
        dest.writeString(deliverySignature);
    }
}
