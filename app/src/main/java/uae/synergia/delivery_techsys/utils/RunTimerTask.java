package uae.synergia.delivery_techsys.utils;


import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import uae.synergia.delivery_techsys.utils.log.MLog;

public abstract class RunTimerTask {

    public RunTimerTask(long time) {
        Observable.timer(time, TimeUnit.SECONDS).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Long>() {
                    @Override
                    public void accept(Long aLong) throws Exception {
                        todo();
                        MLog.d("RunTimerTask success");
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Exception {
                        exception(throwable.getMessage());
                        MLog.e("RunTimerTask exception :" + throwable.getMessage());
                    }
                }, new Action() {
                    @Override
                    public void run() throws Exception {

                    }
                });
    }

    public abstract void todo();

    public void exception(String exception) {

    }


}
