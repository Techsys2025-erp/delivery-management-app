package uae.synergia.delivery_techsys.viewmodel;

import android.app.Application;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;

import uae.synergia.delivery_techsys.interfaces.viewhelper.LoginViewHelper;
import uae.synergia.delivery_techsys.repository.LoginRepository;


public class LoginViewModel extends BaseViewModel {
    private LoginViewHelper viewHelper;
    private LoginRepository repository;

    public LoginViewModel(Application application) {
        super(application);
    }

    @Override
    protected void setNullViewHelper() {
        repository.setHelper(null);
    }

    @Override
    protected void initRepo(Application application) {
        repository = new LoginRepository(application.getApplicationContext(), disposable);
    }

    public void setViewHelper(LoginViewHelper viewHelper) {
        this.viewHelper = viewHelper;
        repository.setHelper(this.viewHelper);
    }

    public void login(String userName, String password, LoginRepository.LoginCallback callback) {
        repository.login(userName, password, callback);
    }

    public void changeDatabase(String database) {
        repository.changeDatabase(database);
    }

    public String getServerURL() {
        return repository.getServerURL();
    }
    public String getServerPort() {
        return repository.getServerPort();
    }
    public String getServerID() {
        return repository.getServerID();
    }
    public String getServerPassword() {
        return repository.getServerPassword();
    }
    public String getDatabase() {
        return repository.getDatabase();
    }
    public void changeServerURL(String url) {
        repository.changeServerURL(url);
    }
    public void addConfigs(String url,String port,String id , String pass,String db,String map_api) {
        repository.addConfigs(url,port,id,pass,db,map_api);
    }
    public MutableLiveData<ArrayList<String>> getDataBaseList() {
        return repository.getDataBaseList();
    }

    public String getGoogleMapKey() {
        return repository.getGoogleMapKey();
    }

    public String getApiBaseUrl() {
        return repository.getApiBaseUrl();
    }

    public void setApiBaseUrl(String url) {
        repository.setApiBaseUrl(url);
    }
}
