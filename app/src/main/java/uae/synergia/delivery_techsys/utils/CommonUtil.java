package uae.synergia.delivery_techsys.utils;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import io.reactivex.disposables.Disposable;
import jxl.Workbook;
import jxl.WorkbookSettings;
import jxl.format.Alignment;
import jxl.format.Colour;
import jxl.format.VerticalAlignment;
import jxl.write.Label;
import jxl.write.WritableCellFormat;
import jxl.write.WritableFont;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;
import jxl.write.WriteException;
import jxl.write.biff.RowsExceededException;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.interfaces.ExportCallBack;
import uae.synergia.delivery_techsys.interfaces.LocationAddressUpdate;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.utils.log.MLog;

/**
 * CommonUtil is common util class
 */
public class CommonUtil {
    public static final NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
    public static final SimpleDateFormat simpleDate = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
    public static final DecimalFormat decimalFormat = new DecimalFormat("0.##");
    public static final DecimalFormat decimalFormatTax = new DecimalFormat("0.#");
    public static final SimpleDateFormat format_date = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
    public static final SimpleDateFormat server_format_date = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
    public static final SimpleDateFormat format_date_time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
    public static final SimpleDateFormat format_time = new SimpleDateFormat("HH:mm:ss", Locale.ENGLISH);
    public static final SimpleDateFormat format_time_only = new SimpleDateFormat("HH:mm", Locale.ENGLISH);
    public static final SimpleDateFormat format_journey_time = new SimpleDateFormat("HH:mm", Locale.ENGLISH);
    public static final SimpleDateFormat format_day = new SimpleDateFormat("EEE dd MMM", Locale.ENGLISH);
    public static final SimpleDateFormat format_only_day = new SimpleDateFormat("EEEE", Locale.ENGLISH);
    public static final SimpleDateFormat origin_date = new SimpleDateFormat("yyyyMM", Locale.ENGLISH);
    public static final SimpleDateFormat return_name = new SimpleDateFormat("yyyyMMddHHmmss", Locale.ENGLISH);

    /**
     * Get unique id
     *
     * @param context Application context
     * @return unique id as string
     */
    public static String getUID(Context context) {
        return Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ANDROID_ID);
    }

    public static boolean isValidPhoneNumber(String phone_number) {
        return Patterns.PHONE.matcher(phone_number).matches();
    }

    public static boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private static final java.util.regex.Pattern MAPS_URL_LAT_LNG_PATTERN =
            java.util.regex.Pattern.compile("(?:query|origin)=(-?\\d+(?:\\.\\d+)?),(-?\\d+(?:\\.\\d+)?)");

    /**
     * Extracts a lat/lng pair from a Google Maps URL stored in the "longitude" column, e.g.
     * ".../maps/search/?api=1&query=25.2048,55.2708" or ".../maps/dir/?api=1&origin=25.25,55.28&destination=...".
     * Returns {lat, lng} or null if the URL doesn't contain a parseable coordinate pair.
     */
    public static double[] parseLatLngFromMapsUrl(String mapsUrl) {
        if (TextUtils.isEmpty(mapsUrl))
            return null;
        java.util.regex.Matcher matcher = MAPS_URL_LAT_LNG_PATTERN.matcher(mapsUrl);
        if (!matcher.find())
            return null;
        try {
            double lat = Double.parseDouble(matcher.group(1));
            double lng = Double.parseDouble(matcher.group(2));
            return new double[]{lat, lng};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String getCurrentWeekAndMonth() {
        Date d1 = new Date();
        Calendar cl = Calendar.getInstance();
        cl.setTime(d1);
        return cl.get(Calendar.WEEK_OF_MONTH) + "_" + (cl.get(Calendar.MONTH) + 1) + "_" + cl.get(Calendar.YEAR);
    }

    public static String getCurrentWeekAndMonth(String startDay, String visitDay) {
        Calendar cl = Calendar.getInstance(Locale.US);
        cl.setFirstDayOfWeek(getDay(startDay));
        if (!TextUtils.isEmpty(visitDay)) {
            cl.set(Calendar.DAY_OF_WEEK, getDay(visitDay));
            cl.set(Calendar.HOUR_OF_DAY, 0);
            cl.set(Calendar.MINUTE, 0);
            cl.set(Calendar.SECOND, 0);
        }
        DateFormat df = new SimpleDateFormat("dd-MM-yyyy");
        String cycle_number = df.format(cl.getTime());
        MLog.d("Cycle number " + cycle_number);
        return cycle_number;
    }

    public static int getDay(String day) {
        switch (day.toUpperCase()) {
            case "SUNDAY":
                return 1;
            case "MONDAY":
                return 2;
            case "TUESDAY":
                return 3;
            case "WEDNESDAY":
                return 4;
            case "THURSDAY":
                return 5;
            case "FRIDAY":
                return 6;
            case "SATURDAY":
                return 7;
            default:
                return 1;
        }
    }

    public static String getCurrentDayWeekAndMonth() {
        Date d1 = new Date();
        Calendar cl = Calendar.getInstance();
        cl.setTime(d1);
        return cl.get(Calendar.HOUR_OF_DAY) + "_" + cl.get(Calendar.DAY_OF_MONTH) + "_" + cl.get(Calendar.WEEK_OF_MONTH) + "_" + (cl.get(Calendar.MONTH) + 1) + "_" + cl.get(Calendar.YEAR);
    }

    public static boolean isValidWeb(String web) {
        return Patterns.WEB_URL.matcher(web).matches();
    }

    public static int getRandomDoubleBetweenRange(int min, int max) {
        int x = (int) ((Math.random() * ((max - min) + 1)) + min);
        return x;
    }

    public static int getRandomRefNumber() {
        return getRandomDoubleBetweenRange(1000, 9999);
    }

    public static String getAddress(Address item) {
        if (item == null)
            return "";
        StringBuilder builder = new StringBuilder();
        try {
            String[] a = item.getAddressLine(0).split(",");
            builder.append(a[0]);
            if (a.length > 1) {
                builder.append(",");
                builder.append(a[1]);
            }
            builder.append("\n");
            for (int i = 2; i < a.length; i++) {
                builder.append(a[i]);
                if (i < a.length - 1)
                    builder.append(",");
            }
        } catch (Exception e) {
            MLog.trace(e);
        }
        return builder.toString();
    }


    public static void copyToClipBoard(Context context, String code) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Lat&Lng", code);
        clipboard.setPrimaryClip(clip);
    }

    /**
     * Get day difference between two dates
     *
     * @param day1 Day 1 in long
     * @param day2 Day 2 in long
     * @return difference in integer
     */
    public static int differentDays(long day1, long day2) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTimeInMillis(day1);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Calendar endCal = Calendar.getInstance();
        endCal.setTimeInMillis(day2);
        endCal.set(Calendar.MINUTE, 0);
        endCal.set(Calendar.HOUR_OF_DAY, 24);
        endCal.set(Calendar.SECOND, 0);
        endCal.set(Calendar.MILLISECOND, 0);
        day1 = startCal.getTimeInMillis();
        day2 = endCal.getTimeInMillis();
        long diff = day2 - day1;
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        int days = (int) (hours / 24);
        return days;
    }

    /**
     * Get day difference in letter between two dates
     *
     * @param day1 Day 1 in long
     * @param day2 Day 2 in long
     * @return difference in string
     */
    public static String differentDaysInLetter(long day1, long day2) {
        StringBuilder builder = new StringBuilder();
        Calendar fromDate = Calendar.getInstance();
        Calendar toDate = Calendar.getInstance();
        fromDate.setTimeInMillis(day1);
        toDate.setTimeInMillis(day2);
        fromDate.getTimeInMillis();
        toDate.getTimeInMillis();
        int increment = 0;
        int year = 0, month = 0, day = 0;
        if (fromDate.get(Calendar.DAY_OF_MONTH) > toDate.get(Calendar.DAY_OF_MONTH)) {
            increment = fromDate.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (increment != 0) {
            day = (toDate.get(Calendar.DAY_OF_MONTH) + increment) - fromDate.get(Calendar.DAY_OF_MONTH);
            increment = 1;
        } else {
            day = toDate.get(Calendar.DAY_OF_MONTH) - fromDate.get(Calendar.DAY_OF_MONTH);
        }
        if ((fromDate.get(Calendar.MONTH) + increment) > toDate.get(Calendar.MONTH)) {
            month = (toDate.get(Calendar.MONTH) + 13) - (fromDate.get(Calendar.MONTH) + increment);
            increment = 1;
        } else {
            if (increment == 0)
                month = (toDate.get(Calendar.MONTH)) - (fromDate.get(Calendar.MONTH) + increment);
            else
                month = (toDate.get(Calendar.MONTH) + 1) - (fromDate.get(Calendar.MONTH) + increment);
            increment = 0;
        }
        year = toDate.get(Calendar.YEAR) - (fromDate.get(Calendar.YEAR) + increment);
        if (month == 12) {
            year += 1;
            month = 0;
        }
        if (year > 0) {
            builder.append(year + " Y");
        }
        if (month > 0) {
            builder.append(" ");
            builder.append(month + " M");
        }
        if (day > 0) {
            builder.append(" ");
            builder.append(day + " D");
        }

        return builder.toString();
    }

    /**
     * Get time from year,month,day
     *
     * @param year  year in integer
     * @param month month in integer
     * @param day   day in integer
     * @return time in long
     */
    public static long fromDate(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, day);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /**
     * get file mime type from url
     *
     * @param url url in string
     * @return url in string
     */
    public static String getMimeType(String url) {
        String type = null;
        String extension = MimeTypeMap.getFileExtensionFromUrl(url);
        if (extension != null) {
            type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        }
        return type;
    }

    /**
     * check whether the date is weekend
     *
     * @param time date in long
     * @return true if it's weekend false if it's not a weekend
     */
    public static boolean isWeekEnd(long time) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTimeInMillis(time);
        startCal.getTimeInMillis();
        return (startCal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || startCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY);
    }


    /**
     * get year difference from current year
     *
     * @param when date in long
     * @return number of years in integer
     */
    public static int yearDifference(long when) {
        int diff = 0;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(when);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.YEAR, 1);
        c.getTimeInMillis();
        long now = System.currentTimeMillis();
        while (c.getTimeInMillis() < now) {
            diff++;
            c.add(Calendar.YEAR, 1);
        }
        return diff;
    }

    /**
     * load json from asset folder
     *
     * @param context  application context
     * @param fileName file name
     * @return json in string
     */
    public static String loadJSONFromAsset(Context context, String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open(fileName + ".json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            MLog.trace(ex);
            return null;
        }
        return json;
    }

    public static String convertPrice(double amount, List<Integer> digits) {
        if (digits != null && !digits.isEmpty()) {
            try {
                String val = "";
                int digit = digits.get(1);
                return String.format(Locale.ENGLISH, "%." + digit + "f", amount);
            } catch (Exception e) {
                MLog.trace(e);
            }
        }
        return String.format(Locale.ENGLISH, "%." + 2 + "f", amount);
    }

    public static String convertPrice(double amount, int digit) {
        try {
            return String.format(Locale.ENGLISH, "%." + digit + "f", amount);
        } catch (Exception e) {
            MLog.trace(e);
        }
        return String.format(Locale.ENGLISH, "%." + 2 + "f", amount);
    }

    public static String milliSecsToString(long ms) {
        long totalSecs = ms / 1000;
        long hours = (totalSecs / 3600);
        long mins = (totalSecs / 60) % 60;
        long secs = totalSecs % 60;
        String minsString = (mins == 0)
                ? "00"
                : ((mins < 10)
                ? "0" + mins
                : "" + mins);
        String secsString = (secs == 0)
                ? "00"
                : ((secs < 10)
                ? "0" + secs
                : "" + secs);
        if (hours > 0)
            return hours + " hr " + minsString + " min " + secsString + " sec";
        else if (mins > 0)
            return mins + " min " + secsString + " sec";
        else return secsString + " sec";
    }


    public static String generateInvoiceNumber() {
        Calendar c = Calendar.getInstance();
        return "INV" + "/" + c.get(Calendar.YEAR) + "/" + System.currentTimeMillis();
    }


    public static String saveToInternalStorage(byte[] image_array, Context context, String name) {
        ContextWrapper cw = new ContextWrapper(context);
        File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
        File mypath = new File(directory, name + ".jpg");
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(mypath);
            fos.write(image_array);
        } catch (Exception e) {
            MLog.trace(e);
        } finally {
            try {
                fos.close();
            } catch (IOException e) {
                MLog.trace(e);
            }
        }
        return mypath.getAbsolutePath();
    }

    public static void removeStoredFile(String path) {
        try {
            if (TextUtils.isEmpty(path))
                return;
            File mypath = new File(path);
            if (mypath.exists())
                MLog.d("Cache file deleted " + mypath.delete());
        } catch (Exception e) {
            MLog.trace(e);
        }
    }

    public static byte[] readImageFromStorage(String path) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            MLog.trace(e);
        }
        return null;
    }

    public static boolean isNetworkConnected(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected();
        } catch (Exception e) {
            MLog.trace(e);
        }
        return true;
    }

    public static void showKeyPad(Context context, View v) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT);
    }
   public static Intent pdfFileShareIntent( Uri fileUri) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, fileUri);
        intent.setClipData(new ClipData("Invoice", new String[] { "application/pdf" }, new ClipData.Item(fileUri)));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(intent, "Pdf View");
    }
    public static void hideSoftKeyBoard(Context context, View view) {
        InputMethodManager inputManager = (InputMethodManager)
                context.getSystemService(Context.INPUT_METHOD_SERVICE);
        inputManager.hideSoftInputFromWindow(view.getWindowToken(),
                InputMethodManager.HIDE_NOT_ALWAYS);
    }

    public static void getAddressByLocation(Context context, double lat, double lng, LocationAddressUpdate listener) {
        new RunTaskInBackground<Address>() {
            @Override
            public Address todo() {
                Address address = null;
                List<Address> addresses = null; // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                try {
                    Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                    addresses = geocoder.getFromLocation(lat, lng, 1);
                    address = addresses.get(0);
                } catch (IOException e) {
                    MLog.trace(e);
                }
                return address;
            }

            @Override
            public void addDisposable(Disposable d) {

            }

            @Override
            public void exception(String exception) {
                super.exception(exception);
                if (listener != null) {
                    listener.success(null, null);
                }
            }

            @Override
            public void success(Address address) {
                super.success(address);
                StringBuilder builder = new StringBuilder();
                try {
                    if (address != null) {
                        String address1 = address.getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                        String city = address.getLocality();
                        String state = address.getAdminArea();
                        String country = address.getCountryName();
                        String postalCode = address.getPostalCode();
                        String knownName = address.getFeatureName();
                        if (!TextUtils.isEmpty(address1)) {
                            builder.append(address1);
                        }
                        if (!TextUtils.isEmpty(address1)) {
                            if (builder.length() > 0) {
                                builder.append(",");
                                builder.append(city);
                            } else
                                builder.append(city);
                        }
                    }
                } catch (Exception e) {
                    MLog.trace(e);
                }
                if (listener != null) {
                    listener.success(address, builder.toString());
                }
            }
        };

    }
    public static  String parseDateToFormat(String time) {
        String inputPattern = "yyyy-MM-dd";
        String outputPattern = "dd MMM yyyy";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            MLog.trace(e);
        }
        return str;
    }

    public static String convert_decimal(String numberString){
        double number = Double.parseDouble(numberString);

        DecimalFormat decimalFormat = new DecimalFormat("#.00");
        return decimalFormat.format(number);
    }

    public static ExportCallBack exportToExcel(List<Delivery> data, Context context, MPreference preference) {
        final String fileName = "Delivery Information's" + getCurrentDayWeekAndMonth() + ".xls";
        String error = "";
        File file = null;
        if (data != null && !data.isEmpty() && !TextUtils.isEmpty(data.get(0).getInvNumber())) {
            File sdCard = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File directory = new File(sdCard.getAbsolutePath() + "/Syntrack");
            if (!directory.isDirectory()) {
                directory.mkdirs();
            }
            //file path
            file = new File(directory, fileName);
            try {
                file.createNewFile(); // creating the file inside the folder
            } catch (IOException e1) {
                MLog.trace(e1);
            }

            WorkbookSettings wbSettings = new WorkbookSettings();
            wbSettings.setLocale(new Locale("en", "EN"));
            WritableWorkbook workbook;

            try {
                workbook = Workbook.createWorkbook(file, wbSettings);
                //Excel sheet name. 0 represents first sheet
                WritableSheet sheet = workbook.createSheet("Delivery", 0);

                WritableCellFormat headerFormat = new WritableCellFormat();
                headerFormat.setBackground(Colour.PALE_BLUE);
                headerFormat.setFont(new WritableFont(WritableFont.TIMES, 12, WritableFont.BOLD));

                WritableCellFormat dataFormat = new WritableCellFormat();
                dataFormat.setFont(new WritableFont(WritableFont.TIMES, 10, WritableFont.NO_BOLD));

                WritableCellFormat cellFormat = new WritableCellFormat();
                cellFormat.setWrap(true);
                cellFormat.setAlignment(Alignment.LEFT);
                cellFormat.setVerticalAlignment(VerticalAlignment.TOP);
                cellFormat.setFont(new WritableFont(WritableFont.ARIAL, 10, WritableFont.NO_BOLD));

                try {
                    int columnIndex = 0;
                    sheet.addCell(new Label(0, 1, "Sl No",headerFormat));
                    sheet.addCell(new Label(1, 1, "EmpCode",headerFormat));
                    sheet.addCell(new Label(2, 1, "EmpName",headerFormat));
                    sheet.addCell(new Label(3, 1, "Customer Code",headerFormat));
                    sheet.addCell(new Label(4, 1, "Customer Name",headerFormat));
                    sheet.addCell(new Label(5, 1, "Customer Mob",headerFormat));
                    sheet.addCell(new Label(6, 1, "Expected Delivery",headerFormat));
                    sheet.addCell(new Label(7, 1, "InvNumber",headerFormat));
                    sheet.addCell(new Label(8, 1, "PONumber",headerFormat));
                    sheet.addCell(new Label(9, 1, "DnNumber",headerFormat));
                    sheet.addCell(new Label(10, 1, "LocalAmount",headerFormat));
                    sheet.addCell(new Label(11, 1, "PaymentMethod",headerFormat));
                    sheet.addCell(new Label(12, 1, "PaymentType",headerFormat));
                    sheet.addCell(new Label(13, 1, "DeliveryStatus",headerFormat));
                    sheet.addCell(new Label(14, 1, "Delivery Date",headerFormat));

                    for (int i = 0; i < data.size(); i++) {
                        sheet.addCell(new Label(0, i + 2, String.valueOf(i+1)));
                        sheet.addCell(new Label(1, i + 2, data.get(i).getEmpCode()));
                        sheet.addCell(new Label(2, i + 2, data.get(i).getEmpName()));
                        sheet.addCell(new Label(3, i + 2, data.get(i).getCustomerCode()));
                        sheet.addCell(new Label(4, i + 2, data.get(i).getCustomerName()));
                        sheet.addCell(new Label(5, i + 2, data.get(i).getCustomerMob()));
                        sheet.addCell(new Label(6, i + 2, data.get(i).getExpectedDelivery()));
                        sheet.addCell(new Label(7, i + 2, data.get(i).getInvNumber()));
                        sheet.addCell(new Label(8, i + 2, data.get(i).getPONumber()));
                        sheet.addCell(new Label(9, i + 2, data.get(i).getDnNumber()));
                        sheet.addCell(new Label(10, i + 2, data.get(i).getLocalAmount()));
                        sheet.addCell(new Label(11, i + 2, data.get(i).getPaymentMethod()));
                        sheet.addCell(new Label(12, i + 2, data.get(i).getPaymentType()));
                        sheet.addCell(new Label(13, i + 2, data.get(i).getDeliveryStatus()));
                        sheet.addCell(new Label(14, i + 2, data.get(i).getDeliveryDate()));

                    }
                    workbook.write();

                    try {
                        workbook.close();
                    } catch (WriteException e) {
                        MLog.trace(e);
                        error = e.getMessage();
                    }
                } catch (IOException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                } catch (RowsExceededException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                } catch (WriteException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                }

            } catch (IOException e) {
                MLog.trace(e);
                error = e.getMessage();
            } catch (WriteException e) {
                MLog.trace(e);
            }
        } else error = "Sorry no data available for export";
        return new ExportCallBack(error, file);
    }


    public static ExportCallBack exportToExcel1(List<Collection> data, Context context, MPreference preference) {
        final String fileName = "Collection Information's" + getCurrentDayWeekAndMonth() + ".xls";
        String error = "";
        File file = null;
        if (data != null && !data.isEmpty() && !TextUtils.isEmpty(data.get(0).getCustomerName())) {
            File sdCard = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File directory = new File(sdCard.getAbsolutePath() + "/Syntrack");
            if (!directory.isDirectory()) {
                directory.mkdirs();
            }
            //file path
            file = new File(directory, fileName);
            try {
                file.createNewFile(); // creating the file inside the folder
            } catch (IOException e1) {
                MLog.trace(e1);
            }

            WorkbookSettings wbSettings = new WorkbookSettings();
            wbSettings.setLocale(new Locale("en", "EN"));
            WritableWorkbook workbook;

            try {
                workbook = Workbook.createWorkbook(file, wbSettings);
                //Excel sheet name. 0 represents first sheet
                WritableSheet sheet = workbook.createSheet("Collection", 0);

                WritableCellFormat headerFormat = new WritableCellFormat();
                headerFormat.setBackground(Colour.PALE_BLUE);
                headerFormat.setFont(new WritableFont(WritableFont.TIMES, 12, WritableFont.BOLD));

                WritableCellFormat dataFormat = new WritableCellFormat();
                dataFormat.setFont(new WritableFont(WritableFont.TIMES, 10, WritableFont.NO_BOLD));

                WritableCellFormat cellFormat = new WritableCellFormat();
                cellFormat.setWrap(true);
                cellFormat.setAlignment(Alignment.LEFT);
                cellFormat.setVerticalAlignment(VerticalAlignment.TOP);
                cellFormat.setFont(new WritableFont(WritableFont.ARIAL, 10, WritableFont.NO_BOLD));

                try {

                    sheet.addCell(new Label(0, 1, "Sl No",headerFormat));
                    sheet.addCell(new Label(1, 1, "EmpCode",headerFormat));
                    sheet.addCell(new Label(2, 1, "EmpName",headerFormat));
                    sheet.addCell(new Label(3, 1, "Customer Code",headerFormat));
                    sheet.addCell(new Label(4, 1, "Customer Name",headerFormat));
                    sheet.addCell(new Label(5, 1, "Doc Number",headerFormat));
                    sheet.addCell(new Label(6, 1, "Doc Date",headerFormat));
                    sheet.addCell(new Label(7, 1, "Collection Type",headerFormat));
                    sheet.addCell(new Label(8, 1, "Amount",headerFormat));


                    for (int i = 0; i < data.size(); i++) {
                        sheet.addCell(new Label(0, i + 2, String.valueOf(i+1)));
                        sheet.addCell(new Label(1, i + 2, data.get(i).getEmpCode()));
                        sheet.addCell(new Label(2, i + 2, data.get(i).getEmpName()));
                        sheet.addCell(new Label(3, i + 2, data.get(i).getCustomerCode()));
                        sheet.addCell(new Label(4, i + 2, data.get(i).getCustomerName()));
                        sheet.addCell(new Label(5, i + 2, data.get(i).getDocNumber()));
                        sheet.addCell(new Label(6, i + 2, data.get(i).getDocDate()));
                        String labelValue = uae.synergia.delivery_techsys.data.remote.OdooLegacyApi.ctypeLabel(data.get(i).getCtype());
                        sheet.addCell(new Label(7, i + 2, labelValue));
                        sheet.addCell(new Label(8, i + 2, data.get(i).getAmount()));
                    }
                    workbook.write();

                    try {
                        workbook.close();
                    } catch (WriteException e) {
                        MLog.trace(e);
                        error = e.getMessage();
                    }
                } catch (IOException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                } catch (RowsExceededException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                } catch (WriteException e) {
                    MLog.trace(e);
                    error = e.getMessage();
                }

            } catch (IOException e) {
                MLog.trace(e);
                error = e.getMessage();
            } catch (WriteException e) {
                MLog.trace(e);
            }
        } else error = "Sorry no data available for export";
        return new ExportCallBack(error, file);
    }

}
