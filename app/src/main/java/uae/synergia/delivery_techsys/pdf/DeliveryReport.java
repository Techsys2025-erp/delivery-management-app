package uae.synergia.delivery_techsys.pdf;

import static uae.synergia.delivery_techsys.pdf.Report.alert;
import static uae.synergia.delivery_techsys.pdf.Report.toast;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.pdfviewer.PdfViewerActivity;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class DeliveryReport extends BaseReport {

    private static final String TAG = "Delivery_Report";
    private File pdfFile;

    public DeliveryReport(Context context, Context baseContext, List<Delivery> deliveryList) {
        this.context = context;
        this.baseContext = baseContext;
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


            Font fontSmall = new Font(Configs.getOswald_Medium(), Configs.SMALL_FONT_SIZE, Font.NORMAL,
                    Configs.getTextDefaultColor1());
            Font fontBold = new Font(Configs.getOswald_Medium(), Configs.NORMAL_FONT_SIZE, Font.NORMAL,
                    Configs.getReceiptThemeColor());
            Font fontBoldTheme = new Font(Configs.getOswald_Medium(), Configs.NORMAL_FONT_SIZE, Font.NORMAL,
                    Configs.getTextBlackColor());
            Font fontBoldTheme1 = new Font(Configs.getOswald_Medium(), Configs.TITLE_FONT_SIZEz, Font.NORMAL,
                    Configs.getTextBlackColor());


            PdfPTable header = new PdfPTable(1);
            header.setWidthPercentage(100);
            header.addCell(getCellItemHeading("Delivery Report", fontBoldTheme1, PdfPCell.ALIGN_CENTER));
            document.add(header);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");


//            Collections.sort(deliveryList, new Comparator<Delivery>() {
//                @Override
//                public int compare(Delivery d1, Delivery d2) {
//                    String paymentType1 = d1.getPaymentType();
//                    String paymentType2 = d2.getPaymentType();
//                    String collectionYN1 = d1.getCollectionYN();
//                    String collectionYN2 = d2.getCollectionYN();
//
//                    // Handling null values
//                    if (paymentType1 == null && paymentType2 == null) {
//                        return 0;
//                    } else if (paymentType1 == null) {
//                        return 1;
//                    } else if (paymentType2 == null) {
//                        return -1;
//                    }
//
//                    // First, sort based on CollectionYN
//                    int collectionCompare = collectionYN2.compareTo(collectionYN1); // Sorting Y before N
//                    if (collectionCompare != 0) {
//                        return collectionCompare;
//                    }
//
//                    // If both have the same CollectionYN, sort based on payment type
//                    if (paymentType1.equalsIgnoreCase("Cash") && !paymentType2.equalsIgnoreCase("Cash")) {
//                        return -1;
//                    } else if (!paymentType1.equalsIgnoreCase("Cash") && paymentType2.equalsIgnoreCase("Cash")) {
//                        return 1;
//                    } else {
//                        // If payment types are the same or both are not "Cash", sort based on delivery date
//                        try {
//                            Date date1 = dateFormat.parse(d1.getDeliveryDate());
//                            Date date2 = dateFormat.parse(d2.getDeliveryDate());
//                            return date1.compareTo(date2); // Sort in ascending order by delivery date
//                        } catch (ParseException e) {
//                            e.printStackTrace();
//                            return 0;
//                        }
//                    }
//                }
//            });
            Collections.sort(deliveryList, new Comparator<Delivery>() {
                @Override
                public int compare(Delivery c1, Delivery c2) {
                    String paymentType1 = c1.getPaymentType();
                    String paymentType2 = c2.getPaymentType();

                    // Handle "NA" case
                    if ("NA".equalsIgnoreCase(paymentType1) && !"NA".equalsIgnoreCase(paymentType2)) {
                        return -1; // "NA" comes before anything else
                    } else if (!"NA".equalsIgnoreCase(paymentType1) && "NA".equalsIgnoreCase(paymentType2)) {
                        return 1; // Anything else comes after "NA"
                    }

                    // Handle "Cash" and "Cheque"
                    if ("Cash".equalsIgnoreCase(paymentType1) && "Cheque".equalsIgnoreCase(paymentType2)) {
                        return -1;
                    } else if ("Cheque".equalsIgnoreCase(paymentType1) && "Cash".equalsIgnoreCase(paymentType2)) {
                        return 1;
                    }

                    return 0; // Default case when both are same or both are "NA"
                }
            });



            PdfPTable tableItems = new PdfPTable(new float[]{10, 15, 20, 15, 20});
            tableItems.setWidthPercentage(100);
            // Add headers
            tableItems.addCell(getCellItemDetails("S.No", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            tableItems.addCell(getCellItemDetails("Invoice Number", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            tableItems.addCell(getCellItemDetails("Customer Name", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            tableItems.addCell(getCellItemDetails("Payment Type", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            tableItems.addCell(getCellItemDetails("Amount", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));

            String lastPaymentType = "";
            double totalSum = 0;
            for (int i = 0; i < deliveryList.size(); i++) {
                boolean needBGColor = true;
                Delivery pojo = deliveryList.get(i);
                String amountString = pojo.getAmountToColect();
                double amountValue = Double.parseDouble(amountString);
                String formattedAmount = decimalFormat.format(amountValue);

//                Date deliveryDate = null;
//                try {
//                    if (!TextUtils.isEmpty(pojo.getDeliveryDate()))
//                        deliveryDate = dateFormat.parse(pojo.getDeliveryDate());
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }

                if (!pojo.getPaymentType().equalsIgnoreCase(lastPaymentType)) {
                    lastPaymentType = pojo.getPaymentType();
                    if (!TextUtils.isEmpty(lastPaymentType)) {
                        if (lastPaymentType.equalsIgnoreCase("Cash"))
                            tableItems.addCell(getCellItemDetails("Cash", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
                        else if (lastPaymentType.equalsIgnoreCase("Cheque"))
                            tableItems.addCell(getCellItemDetails("Cheque", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
                        else
                            tableItems.addCell(getCellItemDetails("NA", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
                    }
                    PdfPCell cell = new PdfPCell(new Phrase(""));
                    cell.setColspan(5);
                    cell.setBorder(Rectangle.NO_BORDER);
                    tableItems.addCell(cell);
                }

                // Add the item details as usual
                tableItems.addCell(getCellItemDetails(String.valueOf(i + 1), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getInvNumber(), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getCustomerName(), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(pojo.getPaymentType(), fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                tableItems.addCell(getCellItemDetails(formattedAmount, fontSmall, PdfPCell.ALIGN_LEFT, needBGColor));
                totalSum += Double.parseDouble(pojo.getAmountToColect());
            }

            document.add(tableItems);

            String formattedTotal = decimalFormat.format(totalSum);
            PdfPTable total = new PdfPTable(new float[]{20, 10, 40, 20, 20});
            total.setWidthPercentage(100);
            total.setSpacingAfter(10);
            total.addCell(getCellItemDetails("Total Amount", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            total.addCell(getCellItemDetails("", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            total.addCell(getCellItemDetails("", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            total.addCell(getCellItemDetails("", fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
            total.addCell(getCellItemDetails(formattedTotal, fontBoldTheme, PdfPCell.ALIGN_LEFT, false));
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
}
