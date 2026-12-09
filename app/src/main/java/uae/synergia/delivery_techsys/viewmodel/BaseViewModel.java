package uae.synergia.delivery_techsys.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;

import io.reactivex.disposables.CompositeDisposable;

public abstract class BaseViewModel extends AndroidViewModel {
    public CompositeDisposable disposable;

    public BaseViewModel(Application application) {
        super(application);
        disposable = new CompositeDisposable();
        initRepo(application);
    }

    public void dispose() {
        disposable.dispose();
        setNullViewHelper();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (disposable != null)
            disposable.dispose();
        setNullViewHelper();
    }

    protected abstract void setNullViewHelper();

    protected abstract void initRepo(Application application);

}
