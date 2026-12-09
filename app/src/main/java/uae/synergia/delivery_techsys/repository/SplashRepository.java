package uae.synergia.delivery_techsys.repository;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.SplashViewHelper;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.Constants;

public class SplashRepository {
    private MPreference preference;
    private SplashViewHelper viewHelper;

    public SplashRepository(Context context) {
        preference = new AccountPreference(context);
        preference.setIMEI(CommonUtil.getUID(context));
    }

    public void setViewHelper(SplashViewHelper viewHelper) {
        this.viewHelper = viewHelper;
    }

    public Disposable startCount() {
        return Observable.timer(Constants.SPLASH_TIME_SECS, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Long>() {
                    @Override
                    public void accept(Long aLong) throws Exception {
                        if (preference.isAdmin() && preference.isValidUserSession()) {
                            viewHelper.gotoDashboard();
                        } else if (preference.isValidUserSession()) {
                            viewHelper.gotoHome();
                        } else {
                            if (viewHelper != null) {
                                viewHelper.gotoLogin();
                            }
                        }

                    }});
    }

}
