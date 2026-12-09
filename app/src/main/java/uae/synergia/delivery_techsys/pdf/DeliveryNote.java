package uae.synergia.delivery_techsys.pdf;

import static uae.synergia.delivery_techsys.pdf.Report.alert;
import static uae.synergia.delivery_techsys.pdf.Report.toast;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.List;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.pdfviewer.PdfViewerActivity;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class DeliveryNote extends BaseReport {

    private static final String TAG = "Delivery_Note";
    private File pdfFile;

    public DeliveryNote(Context context, Context baseContext, Delivery delivery, List<Delivery> deliveryList) {
        this.context = context;
        this.baseContext = baseContext;
        this.delivery = delivery;
        this.deliveryList = deliveryList;
    }
    @Override
    protected void generateReport() {
        try {
            pdfFile = Configs.getReceipt1File(context, "Delivery Report");
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);
            document.setMargins(25, 25, 120, 120);
            document.setMarginMirroring(false);

            PdfWriter writer = PdfWriter.getInstance(document, output);
            Rectangle rect = new Rectangle(25, 25, 570, 780);
            writer.setBoxSize("art", rect);

            document.open();

            // If the invoice printing type is dot matrix then we don't need header, footer
            Font fontBold = new Font(Configs.getOswald_Medium(), Configs.NORMAL_FONT_SIZE, Font.BOLD,
                    Configs.getTextDefaultColor());
            Font fontNormal = new Font(Configs.getOswald_Medium(), Configs.INVOICE_NO_FONT_SIZE, Font.NORMAL,
                    Configs.getTextDefaultColor());
            Font fontSmall = new Font(Configs.getOswald_Medium(), Configs.SMALL_FONT_SIZE, Font.NORMAL,
                    Configs.getTextDefaultColor1());
            Font fontUnderline = new Font(Configs.getOswald_Medium(), Configs.SMALL_FONT_SIZE, Font.UNDERLINE,
                    Configs.getTextDefaultColor1());
            Font fontBoldTheme = new Font(Configs.getOswald_Medium(), Configs.NORMAL_FONT_SIZE, Font.NORMAL,
                    Configs.getTextBlackColor());
            Font fontBoldThemeUnderline = new Font(Configs.getOswald_Medium(), Configs.NORMAL_FONT_SIZE, Font.UNDERLINE,
                    Configs.getTextBlackColor());
            Font fontSmall1 = new Font(Configs.getOswald_Medium(), Configs.SMALL_FONT_SIZE, Font.NORMAL,
                    BaseColor.DARK_GRAY);
            Font fontBoldTheme1 = new Font(Configs.getOswald_Medium(), Configs.TITLE_FONT_SIZEz, Font.NORMAL,
                    Configs.getTextBlackColor());
            Font titleFont = new Font(Configs.getOswald_Medium(), Configs.TITLE_FONT_SIZE, Font.NORMAL,
                    Configs.getTextBlackColor());


            PdfPTable header = new PdfPTable(1);
            header.setWidthPercentage(100);
            header.addCell(getCellItemHeading("Delivery Slip #" + delivery.getDnNumber(), fontBoldTheme1, PdfPCell.ALIGN_LEFT));
            document.add(header);

            PdfPTable tableTypes1 = new PdfPTable(1);
            tableTypes1.setWidthPercentage(100);
            tableTypes1.setSpacingAfter(10);
            tableTypes1.addCell(getCellItemHeadingsBorderBottom("SHIPMENT TO", fontNormal, PdfPCell.ALIGN_LEFT));
            tableTypes1.addCell(getCellItemHeadings(delivery.getCustomerName(), fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableTypes1.addCell(getCellItemHeadings(getAddress(delivery), fontNormal, PdfPCell.ALIGN_LEFT));
            PdfPCell pdfPCell = new PdfPCell();
            pdfPCell.setBorder(Rectangle.NO_BORDER);
            pdfPCell.addElement(tableTypes1);


            PdfPCell pdfPCell2 = new PdfPCell();
            pdfPCell2.setBorder(Rectangle.NO_BORDER);


            PdfPTable tableTypes2 = new PdfPTable(2);
            tableTypes2.setWidthPercentage(100);
            tableTypes2.setSpacingAfter(10);
            tableTypes2.addCell(getCellItemHeadingsBorderBottom("DELIVERY DATE", fontNormal, PdfPCell.ALIGN_LEFT));
            if(delivery.getExpectedDelivery()!=null) {
                Date sd = CommonUtil.server_format_date.parse(delivery.getExpectedDelivery());
                tableTypes2.addCell(getCellItemHeadingsBorderBottom(CommonUtil.format_date.format(sd), fontBoldTheme, PdfPCell.ALIGN_LEFT));
            }
            else {
                tableTypes2.addCell(getCellItemHeadingsBorderBottom("", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            }
            tableTypes2.addCell(getCellItemHeadingsBorderBottom("INVOICE NO", fontNormal, PdfPCell.ALIGN_LEFT));
            if(!TextUtils.isEmpty(delivery.getInvNumber()))
                tableTypes2.addCell(getCellItemHeadingsBorderBottom(delivery.getInvNumber(), fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableTypes2.addCell(getCellItemHeadings("PO Number", fontNormal, PdfPCell.ALIGN_LEFT));
            if(!TextUtils.isEmpty(delivery.getPONumber()))
                tableTypes2.addCell(getCellItemHeadings(delivery.getPONumber(), fontBoldTheme, PdfPCell.ALIGN_LEFT));

            PdfPCell pdfPCell1 = new PdfPCell();
            pdfPCell1.setBorder(Rectangle.NO_BORDER);
            pdfPCell1.addElement(tableTypes2);

            PdfPTable tableTypes = new PdfPTable(new float[]{50f,0.5f,50f});
            tableTypes.setWidthPercentage(100);
            tableTypes.setSpacingAfter(10);
            tableTypes.addCell(pdfPCell);
            tableTypes.addCell(pdfPCell2);
            tableTypes.addCell(pdfPCell1);

            document.add(tableTypes);

            PdfPTable tableItems = new PdfPTable(new float[]{20, 30, 15, 15});
            tableItems.setWidthPercentage(100);
            tableItems.setSpacingAfter(10);
            // No need to show. So im not adding

            tableItems.addCell(getCellItemHeadingsNoBg("ITEM CODE", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("ITEM NAME", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("QTY", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("AMOUNT", fontBoldTheme, PdfPCell.ALIGN_LEFT));


            for (int i = 0; i < deliveryList.size(); i++) {
                boolean needBGColor = false;
                if (i % 2 == 0)
                    needBGColor = true;
                Delivery pojo = deliveryList.get(i);
                tableItems.addCell(getCellItemDetails(pojo.getItemCode(), fontSmall, PdfPCell.ALIGN_LEFT,needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getItemCode(), fontSmall, PdfPCell.ALIGN_LEFT,needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getQtyIssued(), fontSmall, PdfPCell.ALIGN_LEFT,needBGColor));
                tableItems.addCell(getCellItemDetails(CommonUtil.convert_decimal(pojo.getNetTotal()), fontSmall, PdfPCell.ALIGN_LEFT,needBGColor));
            }

            document.add(tableItems);

            PdfPTable total = new PdfPTable(new float[]{16,25});
            total.setWidthPercentage(50);
            total.setHorizontalAlignment(Element.ALIGN_RIGHT);
            total.setSpacingAfter(30);
            total.addCell(getCellItemDetails("Total Amount : ", fontBoldTheme, PdfPCell.ALIGN_RIGHT,false));
            total.addCell(getCellItemDetails(CommonUtil.convert_decimal(delivery.getAmountToColect()), fontBoldTheme, PdfPCell.ALIGN_CENTER,false));
            document.add(total);


            document.close();

            toast(context, context.getString(R.string.delivery_report_generated));

            Intent intent = new Intent(context, PdfViewerActivity.class);
            intent.putExtra("url", pdfFile.getAbsolutePath());

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }catch (Exception e) {
            MLog.trace(e);
            MLog.w(TAG, "Exception : " + e.getMessage());
            alert(context, e.getMessage());
        }

    }
    static PdfPCell getCellItemSpan(String text, Font font, int span) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setRowspan(span);
        cell.setUseBorderPadding(true);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setVerticalAlignment(PdfPCell.ALIGN_TOP);
        cell.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
        return cell;
    }

    static PdfPCell getCellItemHeading(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    static PdfPCell getCellItemHeadings(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        BaseColor myColor = new BaseColor(240, 240, 240);
        cell.setBackgroundColor(myColor);
        return cell;
    }

    static PdfPCell getCellItemHeadingsBorderBottom(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BaseColor.RED);
        BaseColor myColor = new BaseColor(240, 240, 240);
        cell.setBackgroundColor(myColor);
        return cell;
    }

    static PdfPCell getCellItemHeadingsBorder(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.BOX);
        return cell;
    }

    static PdfPCell getCellItemDetailsNoBg(String text, Font font, int alignment, int border,
                                           boolean needBGColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPaddingRight(5);
        cell.setPaddingLeft(5);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    static PdfPCell getCellItemDetailsBg(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPaddingRight(5);
        cell.setPaddingLeft(5);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        BaseColor myColor = new BaseColor(216, 216, 216);
        cell.setBackgroundColor(myColor);
        return cell;
    }



    static PdfPCell getCellItemHeadingsNoBg(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPaddingLeft(5);
        cell.setPaddingRight(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    static PdfPCell getCellItemDetails(String text, Font font, int alignment,boolean needBGColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        if(needBGColor) {
            BaseColor myColor = new BaseColor(240, 240, 240);
            cell.setBackgroundColor(myColor);
        }
        return cell;
    }


    static PdfPCell getCellWithLine(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setHorizontalAlignment(alignment);
        BaseColor myColor = new BaseColor(240, 240, 240);
        cell.setBackgroundColor(myColor);
        return cell;
    }

    static PdfPCell getCellItemHeadingsBottom(String text, Font font, int alignment, int border) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(0);
        cell.setBorder(Rectangle.BOTTOM);
        return cell;
    }

    static PdfPCell getCellItemDetailsBottom(String text, Font font, int alignment, int border,
                                             boolean needBGColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(border);
        return cell;
    }
    private static String getAddress(Delivery delivery) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!TextUtils.isEmpty(delivery.getCustomerCode()))
            stringBuilder.append("Customer Code : " +delivery.getCustomerCode());
        if (!TextUtils.isEmpty(delivery.getCustomerMob())) {
            if (stringBuilder.length() != 0)
                stringBuilder.append("\n");
            stringBuilder.append("Phone : "+delivery.getCustomerMob());
        }
        return stringBuilder.toString();
    }
}
