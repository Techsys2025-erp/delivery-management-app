package uae.synergia.delivery_techsys.interfaces.viewhelper;

public interface LoginViewHelper {
    void emptyUserName();

    void emptyPassword();

    void showAlert(String msg);

    void somethingWrong();

    void showProgress();

    void dismissProgress();

    void gotoHome();

    void success(String msg);

}
