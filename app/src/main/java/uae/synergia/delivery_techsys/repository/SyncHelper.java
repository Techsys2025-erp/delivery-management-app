package uae.synergia.delivery_techsys.repository;

import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.data.remote.RemoteHelper;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;

public class SyncHelper {
    private final MyDB db;
    private final RemoteHelper remoteHelper;
    private final MPreference preference;
    private BaseViewHelper viewHelper;

    public SyncHelper(MyDB db, RemoteHelper remoteHelper, MPreference preference) {
        this.db = db;
        this.remoteHelper = remoteHelper;
        this.preference = preference;
    }

    public void setViewHelper(BaseViewHelper viewHelper) {
        this.viewHelper = viewHelper;
    }




//    private void createStockAdjustment(OfflineEntity offline) throws IOException {
//        Type typeToken = new TypeToken<BaseRequest<LanguageBaseParam<CreateStockAdjustMent>>>() {
//        }.getType();
//        BaseRequest<LanguageBaseParam<CreateStockAdjustMent>> request = new Gson().fromJson(offline.getJson(), typeToken);
//        Response<BaseResponse> response = remoteHelper.createStockAdjustment(request).execute();
//        if (!response.isSuccessful()) {
//            String msg = response.message();
//            if (TextUtils.isEmpty(msg))
//                msg = "Un known error";
//            msg = response.code() + " : " + msg;
//            db.getScan().updateOfflineReason(msg, Integer.valueOf(offline.getUnique()));
//            return;
//        }
//        BaseResponse baseResponse = response.body();
//        if (baseResponse != null && baseResponse.getResult() != null) {
//            BaseResult result = baseResponse.getResult();
//            if (result != null) {
//                showAlert(result);
//                if (result.isResult()) {
//                    clearOffline(offline.getTime());
//
//                } else {
//                    if (result.getError().getCode() == 200)
//                        db.getOfflineDao().clearOffline(offline.getTime());
//                    String msg = result.getError().getMessage();
//                    if (!TextUtils.isEmpty(result.getOdo_error())) {
//                        msg = "Internal server error " + result.getOdo_error();
//                    }
//                    db.getScan().updateOfflineReason(msg, Integer.valueOf(offline.getUnique()));
//                }
//            }
//        }
//    }


    private void showProgress() {
        if (viewHelper != null)
            viewHelper.showProgress();
    }

    private void dismissProgress() {
        if (viewHelper != null)
            viewHelper.dismissProgress();
    }

}
