package uae.synergia.delivery_techsys.data.local.database.Entity;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "User", indices = {@Index(value = {"EmpCode"}, unique = true)})
public class UserInfo implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String EmpCode;
    private String user_name;
    private String password;
    private String EmpName;
    private String TelNo;
    private String EmailID;

    public UserInfo() {
    }

    protected UserInfo(Parcel in) {
        id = in.readInt();
        EmpCode = in.readString();
        user_name = in.readString();
        password = in.readString();
        EmpName = in.readString();
        TelNo = in.readString();
        EmailID = in.readString();
    }

    public static final Creator<UserInfo> CREATOR = new Creator<UserInfo>() {
        @Override
        public UserInfo createFromParcel(Parcel in) {
            return new UserInfo(in);
        }

        @Override
        public UserInfo[] newArray(int size) {
            return new UserInfo[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(EmpCode);
        dest.writeString(user_name);
        dest.writeString(password);
        dest.writeString(EmpName);
        dest.writeString(TelNo);
        dest.writeString(EmailID);
    }
}
