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
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.pdfviewer.PdfViewerActivity;
import uae.synergia.delivery_techsys.utils.CommonUtil;


public class CollectionReport extends BaseReport {

    private static final String TAG = "Collection_Report";
    private File pdfFile;

    public CollectionReport(Context context, Context baseContext, List<Collection> collections) {
        this.context = context;
        this.baseContext = baseContext;
        this.collections = collections;
    }

    @Override
    protected void generateReport() {
        try {
            pdfFile = Configs.getReceipt1File(context, "Collection Report");
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);
            document.setMargins(25, 25, 120, 120);
            document.setMarginMirroring(false);

            PdfWriter writer = PdfWriter.getInstance(document, output);
            Rectangle rect = new Rectangle(25, 25, 570, 780);
            writer.setBoxSize("art", rect);

            document.open();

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
            header.addCell(getCellItemHeading("Collection Report", fontBoldTheme1, PdfPCell.ALIGN_CENTER));
            document.add(header);


            PdfPTable tableItems = new PdfPTable(new float[]{10, 30, 30, 30});
            tableItems.setWidthPercentage(100);
            tableItems.setSpacingAfter(10);
            tableItems.setSpacingBefore(20);
            tableItems.addCell(getCellItemHeadingsNoBg("Sl No", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("Customer Name", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("Collection Type", fontBoldTheme, PdfPCell.ALIGN_LEFT));
            tableItems.addCell(getCellItemHeadingsNoBg("Amount", fontBoldTheme, PdfPCell.ALIGN_LEFT));

// Track last type encountered
            String lastType = "";

            Collections.sort(collections, new Comparator<Collection>() {
                @Override
                public int compare(Collection c1, Collection c2) {
                    if ("C".equalsIgnoreCase(c1.getCtype()) && "Q".equalsIgnoreCase(c2.getCtype())) {
                        return -1;
                    } else if ("Q".equalsIgnoreCase(c1.getCtype()) && "C".equalsIgnoreCase(c2.getCtype())) {
                        return 1;
                    }
                    return 0;
                }
            });

            double totalSum = 0;
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
            for (int i = 0; i < collections.size(); i++) {
                boolean needBGColor = true;
//                if (i % 2 == 0)
//                    needBGColor = true;
                Collection pojo = collections.get(i);
                totalSum += Double.parseDouble(pojo.getAmount());

                String amountString = pojo.getAmount();
                double amountValue = Double.parseDouble(amountString);
                String formattedAmount = decimalFormat.format(amountValue);

                // Check if type has changed since last item
                if (!pojo.getCtype().equalsIgnoreCase(lastType)) {
                    lastType = pojo.getCtype();
                    if (lastType.equalsIgnoreCase("C"))
                        tableItems.addCell(getCellItemDetails("Cash", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
                    else if (lastType.equalsIgnoreCase("Q"))
                        tableItems.addCell(getCellItemDetails("Cheque", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));

                    PdfPCell cell = new PdfPCell(new Phrase(""));
                    cell.setColspan(4);
                    cell.setBorder(Rectangle.NO_BORDER);
                    tableItems.addCell(cell);
                }

                // Add the item details as usual
                tableItems.addCell(getCellItemDetails(String.valueOf(i + 1), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getCustomerName(), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getCtype().equalsIgnoreCase("C") ? "Cash" : "Cheque", fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(formattedAmount, fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
            }


            document.add(tableItems);
            String formattedTotal = decimalFormat.format(totalSum);
            PdfPTable total = new PdfPTable(new float[]{40, 30, 30});
            total.setWidthPercentage(100);
            total.setSpacingAfter(10);
            total.addCell(getCellItemDetails("Total Amount", fontBoldTheme, PdfPCell.ALIGN_LEFT,false));
            total.addCell(getCellItemDetails("", fontBoldTheme, PdfPCell.ALIGN_LEFT,false));
            total.addCell(getCellItemDetails(formattedTotal, fontBoldTheme, PdfPCell.ALIGN_LEFT,false));
            document.add(total);


            document.close();

            toast(context, context.getString(R.string.collection_report_generated));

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

}


