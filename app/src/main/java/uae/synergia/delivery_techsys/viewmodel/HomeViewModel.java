package uae.synergia.delivery_techsys.viewmodel;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.paging.PagedList;

import java.util.List;

import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.interfaces.viewhelper.HomeViewHelper;
import uae.synergia.delivery_techsys.model.DeliveryDetail;
import uae.synergia.delivery_techsys.repository.HomeRepository;

public class HomeViewModel extends BaseViewModel {

    private HomeRepository repository;
    public HomeViewModel(Application application) {
        super(application);
    }

    @Override
    protected void setNullViewHelper() {
        repository.setHelper(null);
    }

    @Override
    protected void initRepo(Application application) {
        repository = new HomeRepository(application.getApplicationContext(), disposable);
    }


    public void setViewHelper(HomeViewHelper viewHelper) {
        repository.setHelper(viewHelper);
    }

    public int total_delivery() {return repository.total_delivery();}
    public int total_delivered() {return repository.total_delivered();}
    public int total_pending() {return repository.total_pending();}
    public int total_overdue() {return repository.total_overdue();}

    public int total_collection() {return repository.total_collection();}
    public int total_collected() {return repository.total_collected();}
    public int total_col_pending() {return repository.total_col_pending();}

}
