package uae.synergia.delivery_techsys.data.local.database.Dao;

import androidx.paging.DataSource;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;
import uae.synergia.delivery_techsys.model.DeliveryDetail;

@Dao
public interface DeliveryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Delivery delivery);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(List<Delivery> deliveries);

    @Query("select COUNT(DISTINCT InvNumber) FROM delivery_data ORDER BY id DESC")
    int count();

    @Query("select COUNT(DISTINCT InvNumber) FROM delivery_data where DeliveryStatus='delivered' ORDER BY id DESC")
    int total_delivered();

    @Query("select COUNT(DISTINCT InvNumber) FROM delivery_data  where(DeliveryStatus!='delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '')  ORDER BY id DESC")
    int total_pending();

    @Query("SELECT COUNT(DISTINCT InvNumber) FROM delivery_data WHERE (DeliveryStatus != 'delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '') AND expectedDelivery < DATE('now') ORDER BY id DESC")
    int total_overdue();

    @Query("select * from delivery_data  ORDER BY id DESC")
    Delivery getDelivery();

    @Query("select Distinct(InvNumber) from delivery_data order BY EmpName")
    List<String> getDeliveryList();

    @Query("select Distinct(InvNumber) from delivery_data where  DeliveryStatus=:state order BY EmpName")
    List<String> getDeliveryByState(String state);

    @Query("select Distinct(InvNumber) from delivery_data where  DeliveryStatus=:state  AND expectedDelivery < DATE('now')order BY EmpName")
    List<String> getDeliveryOverdue(String state);

    @Query("select Distinct(InvNumber) from delivery_data where  DeliveryStatus='delivered' and CustomerCode=:code AND expectedDelivery=:date  ORDER BY id ASC")
    List<String> getList(String code, String date);

    @Query("select Distinct(InvNumber) from delivery_data where  DeliveryStatus='delivered' and expectedDelivery=:date  ORDER BY id ASC")
    List<String> getList(String date);

    @Query("select * from delivery_data where InvNumber=:inv_no  ORDER BY id DESC")
    Delivery getDelivery(String inv_no);

    @Query("select * from delivery_data where InvNumber=:inv_no  ORDER BY id DESC")
    List<Delivery> getDeliveryList(String inv_no);

    @Query("select Distinct(InvNumber)  from delivery_data where user_name=:name  ORDER BY id DESC")
    List<String> getData_State(String name);


    @Query("select * from delivery_data  ORDER BY id DESC")
    DataSource.Factory<Integer, Delivery> getLiveData();

    @Query("select *  from delivery_data where  (InvNumber LIKE '%' || :search || '%' )  ORDER BY id DESC")
    DataSource.Factory<Integer, Delivery> getLiveData(String search);

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where (DeliveryStatus!='delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '')  ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getLiveData_();

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where  (InvNumber LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%') and (DeliveryStatus!='delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '') ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getLiveData_(String search);


    @Query("select Distinct(InvNumber) as invoice_number from delivery_data  ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getAllDelivery();

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data WHERE (DeliveryStatus != 'delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '')  AND expectedDelivery < DATE('now') order BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getOverDueDeliveries();


    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where (DeliveryStatus='delivered')  order BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getDelivered();

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data  where (DeliveryStatus=:status)  ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getDelivered(String status);

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data  where (DeliveryStatus != 'delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '')  ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getPending();

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where  (InvNumber LIKE '%' || :search || '%' or user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%'  or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%') and (DeliveryStatus=:status) " +
            " ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getDelivered(String status,String search);

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where  (InvNumber LIKE '%' || :search || '%' or user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%'  or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%') and (DeliveryStatus != 'delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '') " +
            " ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getPending(String search);

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data where  (InvNumber LIKE '%' || :search || '%' or user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%'  or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%') ORDER BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getAllDelivery(String search);

    @Query("select Distinct(InvNumber) as invoice_number from delivery_data WHERE (DeliveryStatus != 'delivered' OR DeliveryStatus IS NULL OR DeliveryStatus = '') " +
            "and  (InvNumber LIKE '%' || :search || '%' or user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%'  or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%')  " +
            " AND expectedDelivery < DATE('now') order BY id ASC")
    DataSource.Factory<Integer, DeliveryDetail> getOverDueDeliveries(String search);

    @Query("delete from delivery_data")
    void clear();



}
