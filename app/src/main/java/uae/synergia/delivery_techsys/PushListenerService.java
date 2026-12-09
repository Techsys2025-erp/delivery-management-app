package uae.synergia.delivery_techsys;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.log.MLog;


public class PushListenerService extends FirebaseMessagingService {

    private MPreference preference;
    private RemoteHelper remoteHelper;

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        preference = new AccountPreference(getApplicationContext());
        preference.setFCM_ID(token);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        preference = new AccountPreference(getApplicationContext());
        MLog.d("FCM Message: " + remoteMessage.getData());
        String msg = remoteMessage.getData().get("message");
    }
}