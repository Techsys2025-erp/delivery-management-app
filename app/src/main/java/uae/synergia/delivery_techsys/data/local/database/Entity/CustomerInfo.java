package uae.synergia.delivery_techsys.data.local.database.Entity;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "Customer", indices = {@Index(value = {"Customer_Code"}, unique = true)})
public class CustomerInfo implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String Customer_Name;
    private String Customer_Mob;
    private String Customer_Code;

    public CustomerInfo() {
    }

    protected CustomerInfo(Parcel in) {
        id = in.readInt();
        Customer_Name = in.readString();
        Customer_Mob = in.readString();
        Customer_Code = in.readString();
    }

    public static final Creator<CustomerInfo> CREATOR = new Creator<CustomerInfo>() {
        @Override
        public CustomerInfo createFromParcel(Parcel in) {
            return new CustomerInfo(in);
        }

        @Override
        public CustomerInfo[] newArray(int size) {
            return new CustomerInfo[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomer_Name() {
        return Customer_Name;
    }

    public void setCustomer_Name(String customer_Name) {
        Customer_Name = customer_Name;
    }

    public String getCustomer_Mob() {
        return Customer_Mob;
    }

    public void setCustomer_Mob(String customer_Mob) {
        Customer_Mob = customer_Mob;
    }

    public String getCustomer_Code() {
        return Customer_Code;
    }

    public void setCustomer_Code(String customer_Code) {
        Customer_Code = customer_Code;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(Customer_Name);
        dest.writeString(Customer_Mob);
        dest.writeString(Customer_Code);
    }
}
