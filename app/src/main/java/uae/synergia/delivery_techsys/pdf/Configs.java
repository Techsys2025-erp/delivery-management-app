package uae.synergia.delivery_techsys.pdf;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.os.Environment;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.BaseFont;

import java.io.File;
import java.io.IOException;

import uae.synergia.delivery_techsys.R;

/**
 * Created by Synergia Softwares IT Infrastructure.
 */
public class Configs {
    static final String TAG = "PdfReceipt_Configs";
    public static float TITLE_FONT_SIZEz = 18;
    public static float TITLE_FONT_SIZE = 8;
    public static float INVOICE_NO_FONT_SIZE = 10;
    public static float NORMAL_FONT_SIZE = 8;
    public static float SMALL_FONT_SIZE = 7;
    public static float SMALL_FONT_SIZE_1 = 6;

    static String COMPANY_NAME = "Synergia Soft LLC";
    static String PHONE_NUMBER = "+971-50-892-2937";
    static String MAIL_ID = "info@synergiasoft.com";
    static String WEB_SITE = "http://www.synergiasoft.com";
    static String FOOTER_HINT = "SynTrack - A Comprehensive suite of business applications including Sales, CRM, Purchase, Warehouse management, Manufacturing, Financial Management, Transportation & Logistics, HR & payroll and Distribution Management System.\nwww.syntrack.app";
    public static String POWERED_BY = "www.synergiasoft.com";

    public static File getReceipt1File(Context context, String subFolderName)
    {
        // Create PDF file path with sub folders
        String extStorageDirectory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                .toString();
        File docsFolder = new File(extStorageDirectory
                + File.separator + context.getString(R.string.app_name) + File.separator + subFolderName);
        if (!docsFolder.exists()) {
            boolean b = docsFolder.mkdirs();
            if(b)
            {
                MLog.i(TAG, "Created a new directory for PDF");
            }
            else
            {
                MLog.i(TAG, "Failed to create a new directory for PDF");
            }
        }

        String pdfName = "pdf_1.pdf";
        File pdfFile = new File(docsFolder.getAbsolutePath(), pdfName);

        MLog.i(TAG, "PDF File Name : "+pdfFile.getAbsolutePath());

        return pdfFile;
    }

    static String getLogoName()
    {
        return "logo_2.jpg";
    }

    static String getBackgroundImageName()
    {
        return "bg.jpg";

    }

    static String getBtmImagePartialName()
    {
        return "_1.png";
    }


    public static BaseFont getTitleFont()
    {
        //Dot matrix Roman, Sans Serif, Courier, Bold, Prestige, Script, Orator, Gothic, OCR-A, OCR-B.
        // Barcodes: UPC-A, UPC-E, EAN8,EAN13, Code 39, Code 128, Interleaved 2/5, Industrial 2/5
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont(/*"assets/fonts/brandon_medium.otf"*/
                    BaseFont.COURIER, "UTF-8", BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }
    public static BaseFont getTitleFont2()
    {
        //Dot matrix Roman, Sans Serif, Courier, Bold, Prestige, Script, Orator, Gothic, OCR-A, OCR-B.
        // Barcodes: UPC-A, UPC-E, EAN8,EAN13, Code 39, Code 128, Interleaved 2/5, Industrial 2/5
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/Roboto_Bold.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }
    public static BaseFont getFontNormal()
    {
        //Dot matrix Roman, Sans Serif, Courier, Bold, Prestige, Script, Orator, Gothic, OCR-A, OCR-B.
        // Barcodes: UPC-A, UPC-E, EAN8,EAN13, Code 39, Code 128, Interleaved 2/5, Industrial 2/5
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/almarai_regular.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getTitleFontArabic()
    {
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/almarai_bold.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getFont()
    {
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont(/*"assets/fonts/brandon_medium.otf"*/
                    BaseFont.COURIER, "UTF-8", BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getFontArabic()
    {
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/almarai_regular.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getPosFont()
    {
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont(/*"assets/fonts/brandon_medium.otf"*/
                    BaseFont.HELVETICA, "UTF-8", BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getPosFontArabic()
    {
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/trado.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }

    public static BaseFont getOswald_Medium()
    {
        //Dot matrix Roman, Sans Serif, Courier, Bold, Prestige, Script, Orator, Gothic, OCR-A, OCR-B.
        // Barcodes: UPC-A, UPC-E, EAN8,EAN13, Code 39, Code 128, Interleaved 2/5, Industrial 2/5
        BaseFont baseFont = null;
        try {
            baseFont = BaseFont.createFont("assets/fonts/Oswald_Medium.ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (DocumentException e) {
            MLog.trace(e);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return baseFont;
    }
    public static BaseColor getTextDefaultColor1()
    {
        return new BaseColor(110, 106, 106);
    }

    public static BaseColor getTextDefaultColor()
    {
        return new BaseColor(105, 106, 105);
    }

    public static BaseColor getReceiptThemeColor()
    {
        return new BaseColor(107, 106, 149);

    }
    public static BaseColor getLineThemeColor()
    {
        return new BaseColor(107);

    }

    public static BaseColor getTextBlackColor()
    {
        return new BaseColor(0, 0, 0);
    }
}
