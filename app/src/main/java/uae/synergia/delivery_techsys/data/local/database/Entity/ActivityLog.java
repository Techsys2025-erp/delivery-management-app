package uae.synergia.delivery_techsys.data.local.database.Entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "activity_log")
public class ActivityLog {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String timestamp;
    private String action_type;
    private String doc_number;
    private String customer_name;
    private String user_name;
    private String status;
    private String message;

    public ActivityLog() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getAction_type() { return action_type; }
    public void setAction_type(String action_type) { this.action_type = action_type; }

    public String getDoc_number() { return doc_number; }
    public void setDoc_number(String doc_number) { this.doc_number = doc_number; }

    public String getCustomer_name() { return customer_name; }
    public void setCustomer_name(String customer_name) { this.customer_name = customer_name; }

    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
