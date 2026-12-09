package uae.synergia.delivery_techsys.pdf;

import android.content.Context;

import java.util.List;

import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;

public abstract class BaseReport {

    protected Context context;
    protected Context baseContext;
    protected Delivery delivery;
    protected List<Delivery> deliveryList;
    protected List<Collection> collections;


    protected abstract void generateReport();
}
