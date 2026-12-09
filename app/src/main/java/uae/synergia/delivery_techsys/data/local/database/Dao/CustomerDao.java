package uae.synergia.delivery_techsys.data.local.database.Dao;

import androidx.paging.DataSource;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;

@Dao
public interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CustomerInfo customerInfo);

    @Query("SELECT * FROM customer ORDER BY id ASC")
    DataSource.Factory<Integer, CustomerInfo> getCustomer();

    @Query("SELECT * FROM customer where  (Customer_Name LIKE '%' || :search || '%' ) ORDER BY id ASC")
    DataSource.Factory<Integer, CustomerInfo> getCustomer(String search);


    @Query("delete from CUSTOMER")
    void clear();
}
