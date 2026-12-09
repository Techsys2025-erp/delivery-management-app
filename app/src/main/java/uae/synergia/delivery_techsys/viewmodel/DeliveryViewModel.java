package uae.synergia.delivery_techsys.viewmodel;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.app.Application;
import android.text.TextUtils;

import androidx.core.util.Pair;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.paging.LivePagedListBuilder;
import androidx.paging.PagedList;

import kotlin.jvm.functions.Function1;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.data.remote.ApiRow;
import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.data.remote.RowMappers;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;
import uae.synergia.delivery_techsys.model.CustomDeliverySearch;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.utils.CommonUtil;


public class DeliveryViewModel extends BaseViewModel{
    private RemoteHelper remoteHelper;
    private MPreference preference;
    private MyDB db;
    private BaseViewHelper viewHelper;
    private LiveData<PagedList<Collection>> collection;
    private MutableLiveData<String> filter_collection  = new MutableLiveData<>();
    private LiveData<PagedList<DeliveryDetail>> delivery_;
    private MutableLiveData<String> filter = new MutableLiveData<>();
    private MutableLiveData<String> statusFilter = new MutableLiveData<>();
    private final MutableLiveData<String> customerFilter = new MutableLiveData<>();
    private LiveData<PagedList<CustomerInfo>> customerData;
    private final MutableLiveData<String> userFilter = new MutableLiveData<>();
    private LiveData<PagedList<UserInfo>> userData;
    private List<Delivery> delivery_live_data = new ArrayList<>();
    private List<Collection> collection_live_data = new ArrayList<>();
    public DeliveryViewModel(Application application) {
        super(application);
    }

    @Override
    protected void setNullViewHelper() { viewHelper = null; }


    @Override
    protected void initRepo(Application application) {
        preference = new AccountPreference(application);
        remoteHelper = new RemoteHelper(preference, application);
        db = MyDB.getDatabase(application);
    }
    public void setViewHelper(BaseViewHelper viewHelper) {
        this.viewHelper = viewHelper;
    }


    public void loadDelivery_() {

        PagedList.Config config = (new PagedList.Config.Builder())
                .setPageSize(100)
                .setEnablePlaceholders(false)
                .build();
        delivery_ = Transformations.switchMap(filter, new Function1<String, LiveData<PagedList<DeliveryDetail>>>() {
            @Override
            public LiveData<PagedList<DeliveryDetail>> invoke(String input) {
                if (input == null || input.equals("") || input.equals("%%")) {
                    return new LivePagedListBuilder<>(
                            db.deliveryDao().getLiveData_(), config)
                            .build();
                } else {
                    return new LivePagedListBuilder<>(
                            db.deliveryDao().getLiveData_(input), config)
                            .build();
                }

            }
        });

    }

    public void loadDelivery(){
        loadDeliveriesIntoRoom();
    }

    public void loadDeliveredData(String code,String date){
        // Delivered-on-date report: the backend returns the first line of every matching invoice.
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String customerCode = TextUtils.isEmpty(code) ? null : code;
                List<Delivery> deliveries = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.deliveredReport(date, customerCode))) {
                    Delivery delivery = RowMappers.delivery(row);
                    deliveries.add(delivery);
                    CustomerInfo customerInfo = new CustomerInfo();
                    customerInfo.setCustomer_Name(delivery.getCustomerName());
                    customerInfo.setCustomer_Mob(delivery.getCustomerMob());
                    customerInfo.setCustomer_Code(delivery.getCustomerCode());
                    db.customerDao().insert(customerInfo);
                }
                delivery_live_data.clear();
                delivery_live_data.addAll(deliveries);
                if(viewHelper!=null)
                    viewHelper.success("");
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Delivery Data : ", e, true);
            }
        });
    }

    public List<Delivery> getDeliveryList(){
        return delivery_live_data;
    }


    public LiveData<PagedList<DeliveryDetail>> getLiveData() { return delivery_; }

    public MutableLiveData<String> getFilterDelivery() { return filter; }

    public Delivery getDelivery(String inv_no){
        return db.deliveryDao().getDelivery(inv_no);
    }
    public List<Delivery> getDeliveryList(String inv_no){
        return db.deliveryDao().getDeliveryList(inv_no);
    }

    public Delivery getDelivery(){
        return db.deliveryDao().getDelivery();
    }


    public void loadCollection(){
        loadCollectionsIntoRoom();
    }

    public void loadCollection_() {
        PagedList.Config config = (new PagedList.Config.Builder())
                .setPageSize(20)
                .setEnablePlaceholders(false)
                .build();
        collection = Transformations.switchMap(filter_collection, new Function1<String, LiveData<PagedList<Collection>>>() {
            @Override
            public LiveData<PagedList<Collection>> invoke(String input) {
                if (input == null || input.equals("") || input.equals("%%")) {
                    return new LivePagedListBuilder<>(
                            db.collectionDao().getLiveData(), config)
                            .build();
                } else {
                    return new LivePagedListBuilder<>(
                            db.collectionDao().getLiveData(input), config)
                            .build();
                }

            }
        });

    }
    public LiveData<PagedList<Collection>> getCollection() { return collection; }

    public MutableLiveData<String> getFilter_collection() { return filter_collection; }

    public Collection getCollectionData(String doc,int sl, String cust_code){
        return db.collectionDao().getCollection(doc,sl,cust_code);
    }
    public List<Collection> getCollectionList(){
        return collection_live_data ;
    }

    public List<Collection> getAllCollection(String state){
        List<Collection> collection = new ArrayList<>();
        if (state.contains("all"))
            collection = db.collectionDao().getAllCollection();
        else if (state.contains("collected"))
            collection = db.collectionDao().getCollectionByState("Y");
        else if (state.contains("pending"))
            collection = db.collectionDao().getCollectionByState("");

        return collection;
    }

    public void loadCustomerData() {
        customerData = Transformations.switchMap(customerFilter, new Function1<String, LiveData<PagedList<CustomerInfo>>>() {
            @Override
            public LiveData<PagedList<CustomerInfo>> invoke(String input) {
                if (input == null || input.equals("") || input.equals("%%")) {
                    return new LivePagedListBuilder<>(db.customerDao().getCustomer(), 20).build();
                } else {
                    int i = 0;
                    String name = input;
                    try {
                        i = Integer.valueOf(input);
                        // name = "";
                    } catch (NumberFormatException e) {
                        MLog.trace(e);
                    }
                    return new LivePagedListBuilder<>(db.customerDao().getCustomer(name), 20).build();
                }
            }
        });
    }

    public LiveData<PagedList<CustomerInfo>> getCustomerData() {return customerData;}

    public MutableLiveData<String> getCustomerFilter() {return customerFilter;}



    public void loadCollected(){
        // Collected report. As before, admin gets every collection line, others only CStatus = 'Y'.
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String cstatus = preference.isAdmin() ? null : "Y";
                List<Collection> collections = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.collections(cstatus)))
                    collections.add(RowMappers.collection(row));
                collection_live_data.clear();
                collection_live_data.addAll(collections);
                if(viewHelper!=null)
                    viewHelper.success("show_report");
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Delivery : ", e, true);
            }
        });
    }



    public void loadCustomers(){
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Delivery> deliveries = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.customers())) {
                    Delivery delivery = new Delivery();
                    delivery.setCustomerCode(row.getString("CustomerCode"));
                    delivery.setCustomerName(row.getString("CustomerName"));
                    delivery.setCustomerMob(row.getString("CustomerMob"));
                    deliveries.add(delivery);
                }
                db.customerDao().clear();
                for (Delivery delivery : deliveries) {
                    CustomerInfo customerInfo = new CustomerInfo();
                    customerInfo.setCustomer_Name(delivery.getCustomerName());
                    customerInfo.setCustomer_Mob(delivery.getCustomerMob());
                    customerInfo.setCustomer_Code(delivery.getCustomerCode());
                    db.customerDao().insert(customerInfo);
                }
                db.userDao().clear();
                for (Delivery delivery : deliveries) {
                    UserInfo userInfo = new UserInfo();
                    userInfo.setEmpName(delivery.getEmpName());
                    userInfo.setEmpCode(delivery.getEmpCode());
                    userInfo.setEmailID(delivery.getEmailID());
                    userInfo.setUser_name(delivery.getUser_name());
                    userInfo.setPassword(delivery.getPassword());
                    userInfo.setTelNo(delivery.getTelNo());
                    db.userDao().insert(userInfo);
                }
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Customer Data : ", e, false);
            }
        });
    }

    public List<String> getDelivery_(String state) {
        List<String> deliveryKeys = new ArrayList<>();
        if (state.contains("all"))
            deliveryKeys = db.deliveryDao().getDeliveryList();
        else if (state.contains("delivered"))
            deliveryKeys = db.deliveryDao().getDeliveryByState(state);
        else if (state.contains("pending"))
            deliveryKeys = db.deliveryDao().getDeliveryByState("");
        else if (state.contains("overdue"))
            deliveryKeys = db.deliveryDao().getDeliveryOverdue("");
        return deliveryKeys;
    }


    public void loadDeliveryList() {
        if (viewHelper!=null)
            viewHelper.showProgress();
        PagedList.Config config = (new PagedList.Config.Builder())
                .setPageSize(10000)
                .setEnablePlaceholders(false)
                .build();
        CustomDeliverySearch consignmentSearch = new CustomDeliverySearch(filter,statusFilter);
        delivery_ = Transformations.switchMap(consignmentSearch,new Function1<Pair<String, String>,LiveData<PagedList<DeliveryDetail>>>(){
            @Override
            public LiveData<PagedList<DeliveryDetail>> invoke(Pair<String, String> input) {
                boolean statusEmpty = input.first == null || input.first.equals("") || input.first.equals("%%");
                boolean searchEmpty = input.second == null || input.second.equals("") || input.second.equals("%%");
                if (searchEmpty && statusEmpty) {
                    return new LivePagedListBuilder<>(
                            db.deliveryDao().getAllDelivery(), config
                    ).build();
                } else {
                    if (!statusEmpty) {
                        if (!searchEmpty) {
                            if (input.first.equalsIgnoreCase("all"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getAllDelivery(input.second), config
                                ).build();
                            else if (input.first.equalsIgnoreCase("pending"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getPending(input.second), config
                                ).build();
                            else if (input.first.equalsIgnoreCase("overdue"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getOverDueDeliveries(input.second), config
                                ).build();
                            else
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getDelivered(input.first, input.second), config
                                ).build();
                        }
                        else {
                            if(input.first.equalsIgnoreCase("all"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getAllDelivery(), config
                                ).build();
                            else if(input.first.equalsIgnoreCase("pending"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getPending(), config
                                ).build();
                            else if(input.first.equalsIgnoreCase("overdue"))
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getOverDueDeliveries(), config
                                ).build();
                            else
                                return new LivePagedListBuilder<>(
                                        db.deliveryDao().getDelivered(input.first), config
                                ).build();
                        }
                    }
                    else
                        return new LivePagedListBuilder<>(
                                db.deliveryDao().getAllDelivery(), config
                        ).build();
                }
            }
        });

    }

    public LiveData<PagedList<DeliveryDetail>> getLiveData_() { return delivery_; }

    public MutableLiveData<String> getSearchFilter() { return statusFilter; }

    public void loadCollectionList() {
        if (viewHelper!=null)
            viewHelper.showProgress();
        PagedList.Config config = (new PagedList.Config.Builder())
                .setPageSize(10000)
                .setEnablePlaceholders(false)
                .build();
        CustomDeliverySearch consignmentSearch = new CustomDeliverySearch(filter_collection,statusFilter);
        collection = Transformations.switchMap(consignmentSearch,new Function1<Pair<String, String>,LiveData<PagedList<Collection>>>(){
            @Override
            public LiveData<PagedList<Collection>> invoke(Pair<String, String> input) {
                boolean statusEmpty = input.first == null || input.first.equals("") || input.first.equals("%%");
                boolean searchEmpty = input.second == null || input.second.equals("") || input.second.equals("%%");
                if (searchEmpty && statusEmpty) {
                    return new LivePagedListBuilder<>(
                            db.collectionDao().getAllCollections(), config
                    ).build();
                } else {
                    if (!statusEmpty) {
                        if (!searchEmpty) {
                            if (input.first.equalsIgnoreCase("all"))
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getAllCollection(input.second), config
                                ).build();
                            else if (input.first.equalsIgnoreCase("pending"))
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getPending(input.second), config
                                ).build();
                            else
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getCollected("Y", input.second), config
                                ).build();
                        }
                        else {
                            if (input.first.equalsIgnoreCase("all"))
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getAllCollections(), config
                                ).build();

                            if(input.first.equalsIgnoreCase("pending"))
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getPending(), config
                                ).build();
                            else
                                return new LivePagedListBuilder<>(
                                        db.collectionDao().getCollected("Y"), config
                                ).build();
                        }
                    }
                    else
                        return new LivePagedListBuilder<>(
                                db.collectionDao().getAllCollections(), config
                        ).build();
                }
            }
        });

    }

    public void loadDeliverys(){
        loadDeliveriesIntoRoom();
    }

    /** GET /api/v1/deliveries -> replaces the Room delivery_data cache. */
    private void loadDeliveriesIntoRoom() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Delivery> deliveries = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.deliveries()))
                    deliveries.add(RowMappers.delivery(row));
                db.deliveryDao().clear();
                for (Delivery delivery : deliveries) {
                    db.deliveryDao().insert(delivery);
                }
                if(viewHelper!=null)
                    viewHelper.success("");
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Delivery : ", e, true);
            }
        });
    }

    /** GET /api/v1/collections -> replaces the Room CollectionDetail cache. */
    private void loadCollectionsIntoRoom() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Collection> collections = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.collections(null)))
                    collections.add(RowMappers.collection(row));
                db.collectionDao().clear();
                for (Collection collection : collections) {
                    db.collectionDao().insert(collection);
                }
                if(viewHelper!=null)
                    viewHelper.success("");
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Delivery : ", e, true);
            }
        });
    }

    private void onLoadFailed(String tag, Exception e, boolean dismissProgress) {
        MLog.trace(e);
        MLog.e(tag, "Error connecting to the server: " + e.getMessage());
        if (viewHelper != null) {
            viewHelper.showAlert("Error connecting to the server: " + e.getMessage());
            if (dismissProgress)
                viewHelper.dismissProgress();
        }
    }


    public void loadUsers(){
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // delivery_data employees first, then CollectionDetailA employees (Room de-dupes by EmpCode).
                List<ApiRow> rows = ApiRow.list(OdooLegacyApi.users());
                db.userDao().clear();
                for (ApiRow row : rows) {
                    UserInfo userInfo = new UserInfo();
                    userInfo.setEmpName(row.getString("EmpName"));
                    userInfo.setEmpCode(row.getString("EmpCode"));
                    userInfo.setEmailID(row.getString("EmailID"));
                    userInfo.setUser_name(row.getString("user_name"));
                    userInfo.setPassword(row.getString("password"));
                    userInfo.setTelNo(row.getString("TelNo"));
                    db.userDao().insert(userInfo);
                }
            } catch (IOException | RuntimeException e) {
                onLoadFailed("Customer Data : ", e, false);
            }
        });
    }
    public void loadUser() {
        userData = Transformations.switchMap(userFilter, new Function1<String, LiveData<PagedList<UserInfo>>>() {
            @Override
            public LiveData<PagedList<UserInfo>> invoke(String input) {
                if (input == null || input.equals("") || input.equals("%%")) {
                    return new LivePagedListBuilder<>(db.userDao().getUser(), 20).build();
                } else {
                    int i = 0;
                    String name = input;
                    try {
                        i = Integer.valueOf(input);
                        // name = "";
                    } catch (NumberFormatException e) {
                        MLog.trace(e);
                    }
                    return new LivePagedListBuilder<>(db.userDao().getUser(name), 20).build();
                }
            }
        });
    }

    public LiveData<PagedList<UserInfo>> getUser() {return userData;}

    public MutableLiveData<String> getUserFilter() {return userFilter;}

    public void loadCollect(){
        loadCollectionsIntoRoom();
    }


}
