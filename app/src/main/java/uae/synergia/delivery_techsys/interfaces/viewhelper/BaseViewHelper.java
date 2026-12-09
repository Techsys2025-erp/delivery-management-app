package uae.synergia.delivery_techsys.interfaces.viewhelper;

public interface BaseViewHelper {

    void liveDataLoaded();

    void showAlert(String msg);

    void somethingWrong();

    void showProgress();

    void dismissProgress();

    void success(String msg);


}
