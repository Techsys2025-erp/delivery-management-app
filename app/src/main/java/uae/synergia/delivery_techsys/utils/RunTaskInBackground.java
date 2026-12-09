package uae.synergia.delivery_techsys.utils;


import java.util.concurrent.Callable;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import uae.synergia.delivery_techsys.utils.log.MLog;

public abstract class RunTaskInBackground<T> {

    public RunTaskInBackground() {
        addDisposable(Observable.fromCallable(new Callable<T>() {
            @Override
            public T call() throws Exception {
                return todo();
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<T>() {
                    @Override
                    public void accept(T t) throws Exception {
                        success(t);
                        MLog.d("RunTaskInBackground success");
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Exception {
                        exception(throwable.getMessage());
                        MLog.e("RunTaskInBackground exception :" + throwable.getMessage());
                    }
                }, new Action() {
                    @Override
                    public void run() throws Exception {
                        MLog.d("RunTaskInBackground completed");
                    }
                }));
    }

    public abstract T todo();

    public abstract void addDisposable(Disposable d);

    public void exception(String exception) {

    }

    public void success(T data) {

    }

}
