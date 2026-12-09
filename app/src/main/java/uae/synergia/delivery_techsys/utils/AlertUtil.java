package uae.synergia.delivery_techsys.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.interfaces.AlertListener;
import uae.synergia.delivery_techsys.interfaces.LanguageCallback;


public class AlertUtil {

    public static Dialog showErrorAlert(Context context, String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context/*, R.style.AlertDialogCustom*/);
        builder.setTitle(R.string.alert_title);
        builder.setMessage(msg);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        Dialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        return dialog;
    }

    public static void showLanguageSelector(Activity activity, final LanguageCallback languageCallback) {
        android.app.AlertDialog.Builder builderSingle = new android.app.AlertDialog.Builder(activity);
        builderSingle.setTitle(activity.getString(R.string.choose_language));
        String[] items = {Constants.ENGLISH, Constants.ARABIC};
        builderSingle.setNegativeButton(activity.getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builderSingle.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                if (languageCallback != null)
                    languageCallback.selected(items[which]);
            }
        });
        Dialog dialog = builderSingle.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    public static void showErrorAlertWithAction(Context context, String msg, final AlertListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context/*, R.style.AlertDialogCustom*/);
        builder.setTitle(R.string.alert_title);
        builder.setMessage(msg);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (listener != null)
                    listener.actionPerformed();
            }
        });
        Dialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    public static void showErrorAlertWithTwoButtonsAndAction(Context context, String msg, final AlertListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context/*, R.style.AlertDialogCustom*/);
        builder.setTitle(R.string.alert_title);
        builder.setMessage(msg);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (listener != null)
                    listener.actionPerformed();
                dialog.dismiss();
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (listener != null)
                    listener.canceled();
                dialog.dismiss();
            }
        });
        Dialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    public static void showErrorAlertForYesOrNo(Context context, String msg, final AlertListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context/*, R.style.AlertDialogCustom*/);
        builder.setTitle(R.string.alert_title);
        builder.setMessage(msg);
        builder.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (listener != null)
                    listener.actionPerformed();
                dialog.dismiss();
            }
        });
        builder.setNegativeButton(R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (listener != null)
                    listener.canceled();
                dialog.dismiss();
            }
        });
        Dialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    public static void errorSnackBar(Activity activity, String msg) {
        Toast.makeText(activity,msg,Toast.LENGTH_SHORT).show();
    }



    public static void informationSnackBar(Activity activity, String msg) {
        Toast.makeText(activity,msg,Toast.LENGTH_SHORT).show();
    }



}
