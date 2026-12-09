package uae.synergia.delivery_techsys.data.local.database.Dao;

import androidx.paging.DataSource;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.model.DeliveryDetail;

@Dao
public interface CollectionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Collection collection);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(List<Collection> collections);

    @Query("select * from COLLECTIONDETAIL  ORDER BY id DESC")
    List<Collection> getAllCollection();

    @Query("select * from COLLECTIONDETAIL where CStatus=:state ORDER BY id DESC")
    List<Collection> getCollectionByState(String state);

    @Query("select * from COLLECTIONDETAIL where CStatus='Y' ORDER BY id DESC")
    List<Collection> getCollection();

    @Query("select count(*) from COLLECTIONDETAIL ORDER BY id DESC")
    int  count();

    @Query("select count(*) from COLLECTIONDETAIL where CStatus='Y'ORDER BY id DESC")
    int total_collected();

    @Query("select count(*) from COLLECTIONDETAIL where(CStatus!='Y' OR CStatus IS NULL OR CStatus = '')  ORDER BY id DESC")
    int total_col_pending();

    @Query("select * from COLLECTIONDETAIL where DocNumber=:doc and Sno=:sl and CustomerCode=:cust_code ORDER BY id DESC")
    Collection getCollection(String doc,int sl,String cust_code);

    @Query("select * from COLLECTIONDETAIL where (CStatus!='Y' OR CStatus IS NULL OR CStatus = '')  ORDER BY id DESC")
    DataSource.Factory<Integer, Collection> getLiveData();

    @Query("select *  from COLLECTIONDETAIL where  (CStatus!='Y' OR CStatus IS NULL OR CStatus = '' ) and (CustomerName LIKE '%' || :search || '%' or CustomerCode LIKE '%' || :search || '%') ORDER BY id DESC")
    DataSource.Factory<Integer, Collection> getLiveData(String search);

    @Query("select *  from COLLECTIONDETAIL where (CStatus='Y') order BY id ASC")
    DataSource.Factory<Integer, Collection> getCollected();

    @Query("select *  from COLLECTIONDETAIL  ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getAllCollections();

    @Query("select *  from COLLECTIONDETAIL where  (user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%' or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%' or CustomerCode LIKE '%' || :search || '%')  ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getAllCollection(String search);

    @Query("select *  from COLLECTIONDETAIL where  (user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%' or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%' or CustomerCode LIKE '%' || :search || '%') and (CStatus=:status)  ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getCollected(String status,String search);

    @Query("select *  from COLLECTIONDETAIL where (CStatus=:status)  ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getCollected(String status);

    @Query("select *  from COLLECTIONDETAIL where (CStatus!='Y' OR CStatus IS NULL OR CStatus = '') ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getPending();

    @Query("select *  from COLLECTIONDETAIL where  (user_name LIKE '%' || :search || '%' or EmpName LIKE '%' || :search || '%' or EmpCode LIKE '%' || :search || '%' or CustomerName LIKE '%' || :search || '%' or CustomerCode LIKE '%' || :search || '%') and (CStatus!='Y' OR CStatus IS NULL OR CStatus = '')  ORDER BY id ASC")
    DataSource.Factory<Integer, Collection> getPending(String search);

    @Query("delete from COLLECTIONDETAIL")
    void clear();


}
