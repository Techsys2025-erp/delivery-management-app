package uae.synergia.delivery_techsys.pdf;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.lang.reflect.Method;

import uae.synergia.delivery_techsys.R;

public class Report {

    private Context context;
    private Context baseContext;


    public static void printPdf(Context context, Context baseContext, File pdfFile) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    PrintManager printManager = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        printManager = (PrintManager) baseContext.getSystemService(Context.PRINT_SERVICE);
                        try {
                            PrintDocumentAdapter printAdapter = new PdfPrintDocumentAdapter(context,
                                    pdfFile.getAbsolutePath());

                            printManager.print("Delivery Report", printAdapter, new PrintAttributes.Builder().build());
                        } catch (Exception e) {
                            MLog.trace(e);
                            alert(context,e.getMessage());
                        }
                    } else
                        openPdf(context, pdfFile);
                } catch (Exception e) {
                    MLog.trace(e);
                    alert(context,e.getMessage());
                }
//        }
            }
        });


    }

    public static void openPdf(Context context, File pdfFile) {
        if (pdfFile != null)
            try {
                if (Build.VERSION.SDK_INT >= 24) {
                    try {
                        Method m = StrictMode.class.getMethod("disableDeathOnFileUriExposure");
                        m.invoke(null);
                    } catch (Exception e) {
                        MLog.trace(e);
                    }
                }

                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(FileProvider.getUriForFile(context,
                        context.getPackageName()+".provider", pdfFile));
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(intent);
            } catch (Exception e) {
                MLog.trace(e);
                alert(context, context.getString(R.string.not_able_to_open_file));
            }
        else {
            alert(context, context.getString(R.string.file_not_found));
        }
    }

    public static void alert(Context context, String message) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                android.app.AlertDialog.Builder alertDialogBuilder = new android.app.AlertDialog.Builder(context);
                alertDialogBuilder.setTitle(context.getString(R.string.alert__title));

                alertDialogBuilder.setMessage(message)
                        .setPositiveButton(context.getString(R.string.ok), new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                dialog.dismiss();
                            }
                        });

                alertDialogBuilder.setCancelable(false);
                android.app.AlertDialog alertDialog = alertDialogBuilder.create();
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.show();
            }
        });

    }

    static void toast(Context context, String message) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

}
