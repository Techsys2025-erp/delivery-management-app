package uae.synergia.delivery_techsys.data.remote;


import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.content.Intent;
import retrofit2.Retrofit;

import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.MPreference;

import uae.synergia.delivery_techsys.service.ForegroundService;

public class RemoteHelper {
    private Retrofit retrofit;
    private MPreference preference;
    private Context context;

    public RemoteHelper(MPreference mPreference, Context context) {
        preference = mPreference;
        this.context = context;
    }


    public void clearLocalData() {
        try {
            if (ForegroundService.isMyServiceRunning(context)) {
                context.stopService(new Intent(context, ForegroundService.class));
            }
        } catch (Exception e) {
            MLog.trace(e);
        }
        MyDB db = MyDB.getDatabase(context);


        db.deliveryDao().clear();

        preference.setAccountPayload("");
        preference.setOrgDetailPayload("");
    }


}
