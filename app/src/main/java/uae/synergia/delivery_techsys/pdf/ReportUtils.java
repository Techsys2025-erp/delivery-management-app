package uae.synergia.delivery_techsys.pdf;

import android.content.Context;

import java.util.List;

import io.reactivex.disposables.Disposable;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;

public class ReportUtils {

    protected Context context;
    protected Context baseContext;
    protected String lang = "en";
    private static BaseReport report = null;

    public static BaseReport  deliveryNote(Context context, Context baseContext, Delivery delivery, List<Delivery> deliveryList) {
        return base(context, baseContext, delivery,deliveryList);
    }

    public static BaseReport  deliveryReport(Context context, Context baseContext,List<Delivery> deliveryList) {
        return delivery(context, baseContext,deliveryList);
    }
    public static BaseReport  collectionReport(Context context, Context baseContext,List<Collection> collections) {
        return collection(context, baseContext,collections);
    }

    public static BaseReport base(Context context, Context baseContext, Delivery delivery,List<Delivery> deliveryList) {
        report = new DeliveryNote(context, baseContext,delivery,deliveryList);
        new RunTaskInBackground<Boolean>() {
            @Override
            public Boolean todo() {
                report.generateReport();
                return true;
            }

            @Override
            public void addDisposable(Disposable d) {
            }
        };

        return report;
    }

    public static BaseReport delivery(Context context, Context baseContext,List<Delivery> deliveryList) {
        report = new DeliveryReport(context, baseContext,deliveryList);
        new RunTaskInBackground<Boolean>() {
            @Override
            public Boolean todo() {
                report.generateReport();
                return true;
            }

            @Override
            public void addDisposable(Disposable d) {
            }
        };

        return report;
    }
    public static BaseReport collection(Context context, Context baseContext,List<Collection> collections) {
        report = new CollectionReport(context, baseContext,collections);
        new RunTaskInBackground<Boolean>() {
            @Override
            public Boolean todo() {
                report.generateReport();
                return true;
            }

            @Override
            public void addDisposable(Disposable d) {
            }
        };

        return report;
    }
}
