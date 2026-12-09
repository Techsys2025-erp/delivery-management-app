package uae.synergia.delivery_techsys.data.local.database.Entity;


import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "CollectionDetail")
public class Collection implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String CmpyCode;
    private String DocNumber;
    private String DocDate;
    private int Sno;
    private String CustomerCode;
    private String CustomerName;
    private String Amount;
    private String Ctype;
    private String ChequeNo;
    private String ChequeDate;
    private String Remarks;
    private String CollectionDate;
    private String Ctime;
    private String CStatus;
    private String EmpCode;
    private String EmpName;
    private String AmountCollected;
    private String ActualCollectionTime;
    private String ActualCollectionDate;
    private String Img1;
    private String Img2;
    private String user_name;
    private String password;
    private int is_admin;

    public Collection() {
    }


    protected Collection(Parcel in) {
        id = in.readInt();
        CmpyCode = in.readString();
        DocNumber = in.readString();
        DocDate = in.readString();
        Sno = in.readInt();
        CustomerCode = in.readString();
        CustomerName = in.readString();
        Amount = in.readString();
        Ctype = in.readString();
        ChequeNo = in.readString();
        ChequeDate = in.readString();
        Remarks = in.readString();
        CollectionDate = in.readString();
        Ctime = in.readString();
        CStatus = in.readString();
        EmpCode = in.readString();
        EmpName = in.readString();
        AmountCollected = in.readString();
        ActualCollectionTime = in.readString();
        ActualCollectionDate = in.readString();
        Img1 = in.readString();
        Img2 = in.readString();
        user_name = in.readString();
        password = in.readString();
        is_admin = in.readInt();
    }

    public static final Creator<Collection> CREATOR = new Creator<Collection>() {
        @Override
        public Collection createFromParcel(Parcel in) {
            return new Collection(in);
        }

        @Override
        public Collection[] newArray(int size) {
            return new Collection[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCmpyCode() {
        return CmpyCode;
    }

    public void setCmpyCode(String cmpyCode) {
        CmpyCode = cmpyCode;
    }

    public String getDocNumber() {
        return DocNumber;
    }

    public void setDocNumber(String docNumber) {
        DocNumber = docNumber;
    }

    public String getDocDate() {
        return DocDate;
    }

    public void setDocDate(String docDate) {
        DocDate = docDate;
    }

    public int getSno() {
        return Sno;
    }

    public void setSno(int sno) {
        Sno = sno;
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

    public String getAmount() {
        return Amount;
    }

    public void setAmount(String amount) {
        Amount = amount;
    }

    public String getCtype() {
        return Ctype;
    }

    public void setCtype(String ctype) {
        Ctype = ctype;
    }

    public String getChequeNo() {
        return ChequeNo;
    }

    public void setChequeNo(String chequeNo) {
        ChequeNo = chequeNo;
    }

    public String getChequeDate() {
        return ChequeDate;
    }

    public void setChequeDate(String chequeDate) {
        ChequeDate = chequeDate;
    }

    public String getRemarks() {
        return Remarks;
    }

    public void setRemarks(String remarks) {
        Remarks = remarks;
    }

    public String getCollectionDate() {
        return CollectionDate;
    }

    public void setCollectionDate(String collectionDate) {
        CollectionDate = collectionDate;
    }

    public String getCtime() {
        return Ctime;
    }

    public void setCtime(String ctime) {
        Ctime = ctime;
    }

    public String getCStatus() {
        return CStatus;
    }

    public void setCStatus(String CStatus) {
        this.CStatus = CStatus;
    }

    public String getEmpCode() {
        return EmpCode;
    }

    public void setEmpCode(String empCode) {
        EmpCode = empCode;
    }

    public String getEmpName() {
        return EmpName;
    }

    public void setEmpName(String empName) {
        EmpName = empName;
    }

    public String getAmountCollected() {
        return AmountCollected;
    }

    public void setAmountCollected(String amountCollected) {
        AmountCollected = amountCollected;
    }

    public String getActualCollectionTime() {
        return ActualCollectionTime;
    }

    public void setActualCollectionTime(String actualCollectionTime) {
        ActualCollectionTime = actualCollectionTime;
    }

    public String getActualCollectionDate() {
        return ActualCollectionDate;
    }

    public void setActualCollectionDate(String actualCollectionDate) {
        ActualCollectionDate = actualCollectionDate;
    }

    public String getImg1() {
        return Img1;
    }

    public void setImg1(String img1) {
        Img1 = img1;
    }

    public String getImg2() {
        return Img2;
    }

    public void setImg2(String img2) {
        Img2 = img2;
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
        dest.writeString(CmpyCode);
        dest.writeString(DocNumber);
        dest.writeString(DocDate);
        dest.writeInt(Sno);
        dest.writeString(CustomerCode);
        dest.writeString(CustomerName);
        dest.writeString(Amount);
        dest.writeString(Ctype);
        dest.writeString(ChequeNo);
        dest.writeString(ChequeDate);
        dest.writeString(Remarks);
        dest.writeString(CollectionDate);
        dest.writeString(Ctime);
        dest.writeString(CStatus);
        dest.writeString(EmpCode);
        dest.writeString(EmpName);
        dest.writeString(AmountCollected);
        dest.writeString(ActualCollectionTime);
        dest.writeString(ActualCollectionDate);
        dest.writeString(Img1);
        dest.writeString(Img2);
        dest.writeString(user_name);
        dest.writeString(password);
        dest.writeInt(is_admin);
    }
}
