package uae.synergia.delivery_techsys.data.local.database.Dao;

import androidx.paging.DataSource;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserInfo userInfo);

    @Query("SELECT * FROM User ORDER BY id ASC")
    DataSource.Factory<Integer, UserInfo> getUser();

    @Query("SELECT * FROM User where  (EmpName LIKE '%' || :search || '%' ) ORDER BY id ASC")
    DataSource.Factory<Integer, UserInfo> getUser(String search);

    @Query("SELECT * FROM User WHERE user_name = :username LIMIT 1")
    UserInfo getByUsername(String username);

    @Query("delete from User")
    void clear();
}
