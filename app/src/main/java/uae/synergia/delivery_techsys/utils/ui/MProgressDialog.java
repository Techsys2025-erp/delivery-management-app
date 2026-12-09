package uae.synergia.delivery_techsys.utils.ui;


import uae.synergia.delivery_techsys.utils.log.MLog;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import uae.synergia.delivery_techsys.R;


public class MProgressDialog extends ProgressDialog {

    private TextView message;

    public MProgressDialog(Context context) {
        super(context, R.style.ThemeDialog);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.progress_dialog);
        message = findViewById(R.id.message);
    }

    @Override
    public void show() {
        try {
            super.show();
            if (message != null)
                message.setVisibility(View.GONE);
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    public void show(String msg) {
        try {
            show();
            if (message != null) {
                if (!TextUtils.isEmpty(msg)) {
                    setCancelable(false);
                    setCanceledOnTouchOutside(false);
                    message.setText(msg);
                    message.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    public void updateMessage(String msg) {
        try {
            if (message != null) {
                message.setText(msg);
                message.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            MLog.trace(e);
        }
    }


}