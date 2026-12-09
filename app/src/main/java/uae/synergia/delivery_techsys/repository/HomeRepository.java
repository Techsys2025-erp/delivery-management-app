package uae.synergia.delivery_techsys.repository;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;

import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.paging.LivePagedListBuilder;
import androidx.paging.PagedList;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.data.remote.ApiClient;
import uae.synergia.delivery_techsys.data.remote.ApiRow;
import uae.synergia.delivery_techsys.data.remote.OdooLegacyApi;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.data.remote.RowMappers;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.model.UserAccount;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;

public class HomeRepository {
    private HomeViewHelper viewHelper;
    private RemoteHelper remoteHelper;
    private MPreference preference;
    private CompositeDisposable disposable;
    private MyDB db;
    private Context context;
    private LiveData<PagedList<DeliveryDetail>> delivery_;
    private MutableLiveData<String> filter = new MutableLiveData<>();


    public HomeRepository(Context context, CompositeDisposable disposable) {
        preference = new AccountPreference(context);
        remoteHelper = new RemoteHelper(preference, context);
        this.disposable = disposable;
        this.context = context;
        db = MyDB.getDatabase(context);
    }

    public void setHelper(HomeViewHelper viewHelper) {
        this.viewHelper = viewHelper;
        if (viewHelper != null)
            new RunTaskInBackground<Integer>() {
                @Override
                public Integer todo() {
                    int count = 0;
                    if (CommonUtil.isNetworkConnected(context)) {
                        if (!preference.isLoggedIn()) {
                            preference.setLoggedIn(true);
                            viewHelper.showProgressWithMessage();
                            loadDelivery();
                            loadCollection();
                        }
                    }

                    return count;
                }

                @Override
                public void addDisposable(Disposable d) {
                    disposable.add(d);
                }

                @Override
                public void success(Integer data) {
                    super.success(data);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            viewHelper.dismissProgress();
                        }
                    }, 10000);
                }
            };
    }

    public void loadDelivery(){
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Delivery> deliveries = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.deliveries()))
                    deliveries.add(RowMappers.delivery(row));
                db.deliveryDao().clear();
                for (Delivery delivery : deliveries) {
                    db.deliveryDao().insert(delivery);
                }
                addUserInfo();
            } catch (IOException | RuntimeException e) {
                MLog.trace(e);
                if (viewHelper != null)
                    viewHelper.showAlert("Error connecting to the server: " + e.getMessage());
                MLog.e("Delivery : ", "Error connecting to the server: " + e.getMessage());
            }
        });
    }


    public void loadCollection(){
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Collection> collections = new ArrayList<>();
                for (ApiRow row : ApiRow.list(OdooLegacyApi.collections(null)))
                    collections.add(RowMappers.collection(row));
                db.collectionDao().clear();
                for (Collection collection : collections) {
                    db.collectionDao().insert(collection);
                }
            } catch (IOException | RuntimeException e) {
                MLog.trace(e);
                if (viewHelper != null)
                    viewHelper.showAlert("Error connecting to the server: " + e.getMessage());
                MLog.e("Delivery : ", "Error connecting to the server: " + e.getMessage());
            }
        });
    }

    public void addUserInfo(){
        Delivery delivery = db.deliveryDao().getDelivery();
        if(delivery!=null)
        {
            Gson gson = new Gson();
            UserAccount userAccount = new UserAccount();
            String username = preference.getUserName();
            String password = preference.getPassword();
            userAccount.setUser_name(username);
            userAccount.setPassword(password);
            if(!preference.isAdmin()) {
                userAccount.setEmpCode(delivery.getEmpCode());
                userAccount.setEmpName(delivery.getEmpName());
                userAccount.setEmailID(delivery.getEmailID());
                userAccount.setTelNo(delivery.getTelNo());
            }else{
                userAccount.setEmpName("Administrator");
            }
            preference.setAccountPayload(gson.toJson(userAccount));
        }
    }

    public int total_delivery() {return db.deliveryDao().count();}
    public int total_delivered() {
        return db.deliveryDao().total_delivered();
    }
    public int total_pending() {
        return db.deliveryDao().total_pending();
    }
    public int total_overdue() {
        return db.deliveryDao().total_overdue();
    }
    public int total_collection() {
        return db.collectionDao().count();
    }
    public int total_collected() {
        return db.collectionDao().total_collected();
    }
    public int total_col_pending() {
        return db.collectionDao().total_col_pending();
    }
}
