package uae.synergia.delivery_techsys.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;

import uae.synergia.delivery_techsys.interfaces.viewhelper.SplashViewHelper;
import uae.synergia.delivery_techsys.repository.SplashRepository;


public class SplashViewModel extends BaseViewModel {
    private SplashViewHelper helper;
    private SplashRepository repository;

    public SplashViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected void setNullViewHelper() {
        repository.setViewHelper(null);
    }

    @Override
    protected void initRepo(Application application) {
        repository = new SplashRepository(application.getApplicationContext());
    }


    public void setHelper(SplashViewHelper helper) {
        this.helper = helper;
        repository.setViewHelper(helper);
        if (disposable != null)
            disposable.add(repository.startCount());
        else
            repository.startCount();
    }
}
