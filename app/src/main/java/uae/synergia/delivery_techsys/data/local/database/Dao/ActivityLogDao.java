package uae.synergia.delivery_techsys.data.local.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;

@Dao
public interface ActivityLogDao {

    @Insert
    void insert(ActivityLog log);

    @Query("SELECT * FROM activity_log ORDER BY id DESC")
    List<ActivityLog> getAllLogs();

    @Query("SELECT * FROM activity_log WHERE timestamp LIKE :datePrefix || '%' ORDER BY id DESC")
    List<ActivityLog> getLogsForDate(String datePrefix);

    @Query("DELETE FROM activity_log")
    void clearAll();
}
