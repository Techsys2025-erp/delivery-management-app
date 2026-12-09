package uae.synergia.delivery_techsys.data.local.database.Entity;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "delivery_data", indices = {@Index("UNQID")})
public class Delivery implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String UNQID;
    private String EmpCode;
    private String user_name;
    private String password;
    private String EmpName;
    private String TelNo;
    private String EmailID;
    private String LocCode;
    private String CustomerCode;
    private String CustomerName;
    private String CustomerMob;
    private String InvNumber;
    private String LocalAmount;
    private String PONumber;
    private String DnNumber;
    private String expectedDelivery;
    private String CurCode;
    private String AmountToColect;
    private String ItemCode;
    private String ItemDesc;
    private String QtyIssued;
    private String NetTotal;
    private String longitude;
    private String latitude;
    private String CollectionYN;
    private String PaymentMethod;
    private String PaymentType;
    private String DeliveryStatus;
    private String DeliveryDate;
    private String Signature;
    private String date_time;
    private int is_admin;
    public Delivery() {
    }


    protected Delivery(Parcel in) {
        id = in.readInt();
        UNQID = in.readString();
        EmpCode = in.readString();
        user_name = in.readString();
        password = in.readString();
        EmpName = in.readString();
        TelNo = in.readString();
        EmailID = in.readString();
        LocCode = in.readString();
        CustomerCode = in.readString();
        CustomerName = in.readString();
        CustomerMob = in.readString();
        InvNumber = in.readString();
        LocalAmount = in.readString();
        PONumber = in.readString();
        DnNumber = in.readString();
        expectedDelivery = in.readString();
        CurCode = in.readString();
        AmountToColect = in.readString();
        ItemCode = in.readString();
        ItemDesc = in.readString();
        QtyIssued = in.readString();
        NetTotal = in.readString();
        longitude = in.readString();
        latitude = in.readString();
        CollectionYN = in.readString();
        PaymentMethod = in.readString();
        PaymentType = in.readString();
        DeliveryStatus = in.readString();
        DeliveryDate = in.readString();
        Signature = in.readString();
        date_time = in.readString();
        is_admin = in.readInt();
    }

    public static final Creator<Delivery> CREATOR = new Creator<Delivery>() {
        @Override
        public Delivery createFromParcel(Parcel in) {
            return new Delivery(in);
        }

        @Override
        public Delivery[] newArray(int size) {
            return new Delivery[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUNQID() {
        return UNQID;
    }

    public void setUNQID(String UNQID) {
        this.UNQID = UNQID;
    }

    public String getEmpCode() {
        return EmpCode;
    }

    public void setEmpCode(String empCode) {
        EmpCode = empCode;
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmpName() {
        return EmpName;
    }

    public void setEmpName(String empName) {
        EmpName = empName;
    }

    public String getTelNo() {
        return TelNo;
    }

    public void setTelNo(String telNo) {
        TelNo = telNo;
    }

    public String getEmailID() {
        return EmailID;
    }

    public void setEmailID(String emailID) {
        EmailID = emailID;
    }

    public String getLocCode() {
        return LocCode;
    }

    public void setLocCode(String locCode) {
        LocCode = locCode;
    }

    public String getCustomerCode() {
        return CustomerCode;
    }

    public void setCustomerCode(String customerCode) {
        CustomerCode = customerCode;
    }

    public String getCustomerName() {
        return CustomerName;
    }

    public void setCustomerName(String customerName) {
        CustomerName = customerName;
    }

    public String getInvNumber() {
        return InvNumber;
    }

    public void setInvNumber(String invNumber) {
        InvNumber = invNumber;
    }

    public String getLocalAmount() {
        return LocalAmount;
    }

    public void setLocalAmount(String localAmount) {
        LocalAmount = localAmount;
    }

    public String getPONumber() {
        return PONumber;
    }

    public void setPONumber(String PONumber) {
        this.PONumber = PONumber;
    }

    public String getDnNumber() {
        return DnNumber;
    }

    public void setDnNumber(String dnNumber) {
        DnNumber = dnNumber;
    }

    public String getExpectedDelivery() {
        return expectedDelivery;
    }

    public void setExpectedDelivery(String expectedDelivery) {
        this.expectedDelivery = expectedDelivery;
    }

    public String getCurCode() {
        return CurCode;
    }

    public void setCurCode(String curCode) {
        CurCode = curCode;
    }

    public String getAmountToColect() {
        return AmountToColect;
    }

    public void setAmountToColect(String amountToColect) {
        AmountToColect = amountToColect;
    }

    public String getItemCode() {
        return ItemCode;
    }

    public void setItemCode(String itemCode) {
        ItemCode = itemCode;
    }

    public String getQtyIssued() {
        return QtyIssued;
    }

    public void setQtyIssued(String qtyIssued) {
        QtyIssued = qtyIssued;
    }

    public String getNetTotal() {
        return NetTotal;
    }

    public void setNetTotal(String netTotal) {
        NetTotal = netTotal;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getPaymentMethod() {
        return PaymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        PaymentMethod = paymentMethod;
    }

    public String getPaymentType() {
        return PaymentType;
    }

    public void setPaymentType(String paymentType) {
        PaymentType = paymentType;
    }

    public String getDeliveryStatus() {
        return DeliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        DeliveryStatus = deliveryStatus;
    }

    public String getSignature() {
        return Signature;
    }

    public void setSignature(String signature) {
        Signature = signature;
    }

    public String getDate_time() {
        return date_time;
    }

    public void setDate_time(String date_time) {
        this.date_time = date_time;
    }

    public String getItemDesc() {
        return ItemDesc;
    }

    public void setItemDesc(String itemDesc) {
        ItemDesc = itemDesc;
    }

    public String getCustomerMob() { return CustomerMob; }

    public void setCustomerMob(String customerMob) { CustomerMob = customerMob; }

    public String getCollectionYN() {
        return CollectionYN;
    }

    public void setCollectionYN(String collectionYN) {
        CollectionYN = collectionYN;
    }

    public String getDeliveryDate() {
        return DeliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        DeliveryDate = deliveryDate;
    }

    public int getIs_admin() {
        return is_admin;
    }

    public void setIs_admin(int is_admin) {
        this.is_admin = is_admin;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(UNQID);
        dest.writeString(EmpCode);
        dest.writeString(user_name);
        dest.writeString(password);
        dest.writeString(EmpName);
        dest.writeString(TelNo);
        dest.writeString(EmailID);
        dest.writeString(LocCode);
        dest.writeString(CustomerCode);
        dest.writeString(CustomerName);
        dest.writeString(CustomerMob);
        dest.writeString(InvNumber);
        dest.writeString(LocalAmount);
        dest.writeString(PONumber);
        dest.writeString(DnNumber);
        dest.writeString(expectedDelivery);
        dest.writeString(CurCode);
        dest.writeString(AmountToColect);
        dest.writeString(ItemCode);
        dest.writeString(ItemDesc);
        dest.writeString(QtyIssued);
        dest.writeString(NetTotal);
        dest.writeString(longitude);
        dest.writeString(latitude);
        dest.writeString(CollectionYN);
        dest.writeString(PaymentMethod);
        dest.writeString(PaymentType);
        dest.writeString(DeliveryStatus);
        dest.writeString(DeliveryDate);
        dest.writeString(Signature);
        dest.writeString(date_time);
        dest.writeInt(is_admin);
    }
}
