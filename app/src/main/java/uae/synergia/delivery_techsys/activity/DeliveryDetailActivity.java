package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

//import com.aminography.choosephotohelper.ChoosePhotoHelper;
//import com.aminography.choosephotohelper.callback.ChoosePhotoCallback;
import com.bumptech.glide.Glide;
import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tsongkha.spinnerdatepicker.SpinnerDatePickerDialogBuilder;

import java.io.ByteArrayOutputStream;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.disposables.Disposable;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.adapter.DeliveryDetailAdapter;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.MyDB;
import uae.synergia.delivery_techsys.interfaces.LocationListener;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.pdf.ReportUtils;
import uae.synergia.delivery_techsys.repository.RecordUpdateRepository;
import uae.synergia.delivery_techsys.sync.PendingUpload;
import uae.synergia.delivery_techsys.sync.PendingUploadStore;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.FileUploadHelper;
import uae.synergia.delivery_techsys.utils.LogHelper;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;

public class DeliveryDetailActivity extends BaseActivity implements BaseViewHelper, OnMapReadyCallback {
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.delivery_name)
    TextView delivery_name;
    @BindView(R.id.customer_name)
    TextView customer_name;
    @BindView(R.id.invoice_no)
    TextView invoice_no;
    @BindView(R.id.po_no)
    TextView po_no;
    @BindView(R.id.delivery_date)
    TextView delivery_date;
    @BindView(R.id.payment_type)
    TextView payment_type;
    @BindView(R.id.total_amount)
    TextView total_amount;
    @BindView(R.id.status)
    TextView status;
    @BindView(R.id.recycle_view)
    RecyclerView recycle_view;
    @BindView(R.id.state)
    MaterialButton state;
    @BindView(R.id.report)
    MaterialButton report;
    @BindView(R.id.linear)
    LinearLayout linear;
    @BindView(R.id.btn_zoom_in)
    ImageButton btn_zoom_in;
    @BindView(R.id.btn_zoom_out)
    ImageButton btn_zoom_out;
    @BindView(R.id.btn_sheet_toggle)
    ImageButton btn_sheet_toggle;
    @BindView(R.id.btn_navigate)
    FloatingActionButton btn_navigate;
    private GoogleMap googleMap;
    private BottomSheetBehavior bottomSheetBehavior;
    private Dialog dialog;
    private Unbinder unbinder;
    private Delivery delivery;
    private List<Delivery> order_lines;
    private DeliveryViewModel viewModel;
    private DeliveryDetailAdapter adapter;
    private MProgressDialog progressDialog;
    private MPreference preference;
    private MyDB db;
    public  String invoice_number = "";
    private String signature_image = "";
    //    private ChoosePhotoHelper choosePhotoHelper;
    private String proof_image;
    private byte[] imageArray,signatureArray;
    private String ch_date = "";
    private String customerMapsUrl = null;
    private Marker customerMarker;
    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 200;
    private Uri imageUri;
    private FileUploadHelper fileUploadHelper;
    private String imageFilePath = "";
    private String signatureFilePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_detail);
        unbinder = ButterKnife.bind(this);
        initUI();
    }

    private void initUI() {
        title.setText(getString(R.string.delivery_orders));
        adapter = new DeliveryDetailAdapter(this);
        recycle_view.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        recycle_view.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);
        preference = new AccountPreference(this);
        fileUploadHelper = new FileUploadHelper(this);
        bottomSheetBehavior = BottomSheetBehavior.from(linear);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        btn_sheet_toggle.setRotation(90);
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    btn_sheet_toggle.setRotation(90);
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    btn_sheet_toggle.setRotation(-90);
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
            }
        });

        btn_sheet_toggle.setOnClickListener(v -> {
            if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            } else {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        btn_zoom_in.setOnClickListener(v -> {
            if (googleMap != null)
                googleMap.animateCamera(CameraUpdateFactory.zoomIn());
        });

        btn_zoom_out.setOnClickListener(v -> {
            if (googleMap != null)
                googleMap.animateCamera(CameraUpdateFactory.zoomOut());
        });

        btn_navigate.setOnClickListener(v -> openGoogleMapsNavigation(customerMapsUrl));

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        mapFragment.getMapAsync(this);
        getLocation();

        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("invoice_no")) {
                invoice_number = intent.getStringExtra("invoice_no");
                if(!TextUtils.isEmpty(invoice_number))
                    invoice_no.setText(invoice_number);

                delivery = viewModel.getDelivery(invoice_number);
                MLog.d(MAPS_LOG_TAG, "Delivery loaded for invoice " + invoice_number + ", longitude column = " + (delivery != null ? delivery.getLongitude() : "delivery is null"));
                if(delivery!=null){
                    if(!TextUtils.isEmpty(delivery.getCustomerName()))
                        customer_name.setText(delivery.getCustomerName());
                    if(!TextUtils.isEmpty(delivery.getDnNumber()))
                        delivery_name.setText(delivery.getDnNumber());
                    if(!TextUtils.isEmpty(delivery.getPONumber()))
                        po_no.setText(delivery.getPONumber());
                    if(!TextUtils.isEmpty(delivery.getExpectedDelivery())) {
                        try {
                            Date d = CommonUtil.server_format_date.parse(delivery.getExpectedDelivery());
                            delivery_date.setText(CommonUtil.format_date.format(d));
                        }catch (Exception e){
                            MLog.trace(e);
                        }
                    }
                    if(!TextUtils.isEmpty(delivery.getPaymentType()))
                        payment_type.setText(delivery.getPaymentType());
                    if(!TextUtils.isEmpty(delivery.getAmountToColect()))
                        total_amount.setText(CommonUtil.convert_decimal(delivery.getAmountToColect()));
                    if(TextUtils.isEmpty(delivery.getDeliveryStatus())){
                        state.setVisibility(View.VISIBLE);
                        state.setText("Pick");
                    }else if(!TextUtils.isEmpty(delivery.getDeliveryStatus())
                            &&delivery.getDeliveryStatus().equalsIgnoreCase("picked")){
                        status.setText("Picked");
                        state.setVisibility(View.VISIBLE);
                        state.setText("Deliver");
                    }else if(!TextUtils.isEmpty(delivery.getDeliveryStatus())
                            &&delivery.getDeliveryStatus().equalsIgnoreCase("delivered")) {
                        status.setText("Delivered");
                        state.setVisibility(View.GONE);
                        report.setVisibility(View.VISIBLE);
                    }
                }
            }

        }
        order_lines = viewModel.getDeliveryList(invoice_number);
        if(order_lines!=null){
            adapter.setData(order_lines);
        }
    }
    @OnClick(R.id.back)
    public void back() {
        finish();
    }

    @OnClick(R.id.state)
    public void state() {
        if(TextUtils.isEmpty(delivery.getDeliveryStatus())){
            // send the driver's GPS with the pick-up too (stored on the job's pick-up leg in Odoo)
            UpdateRecordTask updateTask = new UpdateRecordTask(invoice_number, "picked", null,
                    "", "", "", "", "", "", "", currentGeoLocation());
            updateTask.execute();
            showProgress();
        }else if(!TextUtils.isEmpty(delivery.getDeliveryStatus())
                &&delivery.getDeliveryStatus().equalsIgnoreCase("picked")) {
            if (PendingUploadStore.isPending(this, PendingUpload.TYPE_DELIVERY, invoice_number)) {
                showSavedForLaterInfo();
                return;
            }
            showPopSignature();
        }
    }
    @OnClick(R.id.report)
    public void report() {
        ReportUtils.deliveryNote(this,this,delivery,order_lines);
    }

    private void showPopSignature() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.delivery_update_info, null);
        builder.setView(view);
        TextView title = view.findViewById(R.id.title);
        ImageView back = view.findViewById(R.id.back);
        SignaturePad signature_pad = view.findViewById(R.id.signature_pad);
        ImageView proof_photo = view.findViewById(R.id.photo);
        Button clear = view.findViewById(R.id.clear);
        Button upload_photo = view.findViewById(R.id.upload_photo);
        Button submit = view.findViewById(R.id.submit);
        EditText receiver_name = view.findViewById(R.id.receiver_name_ed);
        EditText contact_no = view.findViewById(R.id.contact_no_ed);
        View collection_lay = view.findViewById(R.id.collection_lay);
        View amount_lay = view.findViewById(R.id.amount_lay);
        View cheque_number_lay = view.findViewById(R.id.cheque_number_lay);
        EditText amount_ed = view.findViewById(R.id.amount_ed);
        EditText cheque_number_ed = view.findViewById(R.id.cheque_number_ed);
        MaterialButton cheque_date_ed = view.findViewById(R.id.cheque_date);
        Button cancel = view.findViewById(R.id.cancel);
        dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        title.setText(getString(R.string.delivery_info));


        if(!TextUtils.isEmpty(delivery.getCollectionYN())&&delivery.getCollectionYN().equalsIgnoreCase("Y")) {
            collection_lay.setVisibility(View.VISIBLE);
            if (!TextUtils.isEmpty(delivery.getPaymentType()) && delivery.getPaymentType().equalsIgnoreCase("Cheque")) {
                amount_lay.setVisibility(View.VISIBLE);
                cheque_number_lay.setVisibility(View.VISIBLE);
                cheque_date_ed.setVisibility(View.VISIBLE);
            }else if(!TextUtils.isEmpty(delivery.getPaymentType()) && delivery.getPaymentType().equalsIgnoreCase("Cash")){
                amount_lay.setVisibility(View.VISIBLE);
            }
        }

        cheque_date_ed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpinnerDatePickerDialogBuilder builder = new SpinnerDatePickerDialogBuilder();
                builder.context(DeliveryDetailActivity.this)
                        .callback(new com.tsongkha.spinnerdatepicker.DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(com.tsongkha.spinnerdatepicker.DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                long time = CommonUtil.fromDate(year, monthOfYear, dayOfMonth);
                                String d = CommonUtil.format_date.format(time);
                                cheque_date_ed.setText(d);
                                ch_date = CommonUtil.server_format_date.format(time);
                            }
                        })
                        .spinnerTheme(R.style.NumberPickerStyle)
                        .showTitle(true)
                        .showDaySpinner(true)
                        .defaultDate(Calendar.getInstance());
                builder.build().show();
            }
        });


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signature_pad.clear();
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        signature_pad.setOnSignedListener(new SignaturePad.OnSignedListener() {
            @Override
            public void onStartSigning() {
            }

            @Override
            public void onSigned() {
                clear.setEnabled(true);
                Bitmap signatureBitmap = signature_pad.getSignatureBitmap();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                signatureBitmap.compress(Bitmap.CompressFormat.JPEG, 30, byteArrayOutputStream);
                signatureArray = byteArrayOutputStream.toByteArray();;
                signature_image = Base64.encodeToString(signatureArray, Base64.DEFAULT);
                signatureFilePath = ""; // Reset file path so a re-signed signature gets re-uploaded
            }

            @Override
            public void onClear() {
                signature_image = "";
                signatureFilePath = "";
                clear.setEnabled(false);
            }
        });
        upload_photo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showImagePickerDialog();
            }
        });



        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = receiver_name.getText().toString();
                String contact_number = contact_no.getText().toString();
                String amount = amount_ed.getText().toString();
                String c_date = cheque_date_ed.getText().toString();
                String c_num = cheque_number_ed.getText().toString();
                String collection_status = "N";
                if(amount_lay.getVisibility()==View.VISIBLE) {
                    amount_ed.setError(null);
                    double paid = 0, amt_to_be_collect = 0;
                    try {
                        paid = Double.parseDouble(amount);
                        amt_to_be_collect = Double.parseDouble(delivery.getAmountToColect());
                    } catch (Exception e1) {
                        MLog.trace(e1);
                    }
                    if (paid <= 0) {
                        amount_ed.setError(getString(R.string.empty_amount));
                        LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_DELIVER, invoice_number,
                                delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                                LogHelper.STATUS_FAILURE, "Validation failed: collection amount not entered");
                        return;
                    }

                    if (paid < amt_to_be_collect) {
                        amount_ed.setError(getString(R.string.less_amount));
                        LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_DELIVER, invoice_number,
                                delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                                LogHelper.STATUS_FAILURE, "Validation failed: amount entered (" + amount + ") is less than amount due (" + delivery.getAmountToColect() + ")");
                        return;
                    }
                    if(paid>0)
                        collection_status= "Y";
                }

                // Proof image and signature are both mandatory, always - not just for collections
                if(imageArray==null){
                    upload_photo.setError(getString(R.string.image_mandatory));
                    LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_DELIVER, invoice_number,
                            delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: proof image not captured");
                    return;
                }
                if(signatureArray == null || signatureArray.length == 0) {
                    Toast.makeText(DeliveryDetailActivity.this, "Please provide signature", Toast.LENGTH_SHORT).show();
                    LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_DELIVER, invoice_number,
                            delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: signature not captured");
                    return;
                }

                // Signature uploads first, then the proof image, then the DB record
                if(signatureFilePath.isEmpty()) {
                    uploadSignatureToServer(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
                } else if(imageArray != null && imageFilePath.isEmpty()) {
                    uploadImageToServer(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
                } else {
                    updateDeliveryRecord(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
                }
            }
        });
    }

    private void showImagePickerDialog() {
        // Skip the dialog and go straight to the camera
        if (checkCameraPermission()) {
            openCamera();
        } else {
            requestCameraPermission();
        }
    }


    private void openCamera() {
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            // Create a file to save the image
            File photoFile = createImageFile();
            if (photoFile != null) {
                imageUri = FileProvider.getUriForFile(this,
                        getApplicationContext().getPackageName() + ".provider",
                        photoFile);
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                startActivityForResult(cameraIntent, REQUEST_CAMERA);
            }
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, REQUEST_GALLERY);
    }

    // Create a file to store the image
    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File image = File.createTempFile(imageFileName, ".jpg", storageDir);
            return image;
        } catch (IOException e) {
            MLog.trace(e);
        }
        return null;
    }

    // Handle the result from camera or gallery
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                // Process the camera image
                processCapturedImage();
            } else if (requestCode == REQUEST_GALLERY && data != null) {
                // Process the gallery image
                Uri selectedImage = data.getData();
                processGalleryImage(selectedImage);
            }
        }
    }

    private void processCapturedImage() {
        try {
            // Get the bitmap from the camera
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            processImage(bitmap);
        } catch (IOException e) {
            MLog.trace(e);
        }
    }

    private void processGalleryImage(Uri imageUri) {
        try {
            // Get the bitmap from the gallery
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            processImage(bitmap);
        } catch (IOException e) {
            MLog.trace(e);
        }
    }

    private void processImage(Bitmap bitmap) {
        // Resize the bitmap if needed to save memory
        Bitmap resizedBitmap = getResizedBitmap(bitmap, FileUploadHelper.PROOF_IMAGE_MAX_SIZE);

        // Show the image in the ImageView
        ImageView proof_photo = dialog.findViewById(R.id.photo);
        proof_photo.setImageBitmap(resizedBitmap);

        // Convert bitmap to byte array for storage (will be uploaded to Google Drive)
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, FileUploadHelper.PROOF_IMAGE_QUALITY, byteArrayOutputStream);
        imageArray = byteArrayOutputStream.toByteArray();
        proof_image = Base64.encodeToString(imageArray, Base64.DEFAULT);
        imageFilePath = ""; // Reset file path when new image is selected
    }

    private void uploadSignatureToServer(String name, String contact_number, String amount,
                                             String c_date, String c_num, String collection_status,
                                             byte[] signatureArray) {
        if (signatureArray == null || signatureArray.length == 0) {
            Toast.makeText(this, "No signature to upload", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = invoice_number + "_signature_" + timestamp + ".jpg";

        showProgress();
        Toast.makeText(this, "Uploading signature...", Toast.LENGTH_SHORT).show();

        long uploadStartTime = System.currentTimeMillis();
        LogHelper.log(this, LogHelper.ACTION_SIGNATURE_UPLOAD, invoice_number,
                delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading signature... | " + fileUploadHelper.uploadInfo(signatureArray));
        fileUploadHelper.uploadFileFromBytes(signatureArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                signatureFilePath = fileUrl;
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_SIGNATURE_UPLOAD,
                        invoice_number,
                        delivery != null ? delivery.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_SUCCESS,
                        "Signature uploaded: " + fileUrl + " | Duration: " + durationMs + "ms");
                if (imageArray != null && imageFilePath.isEmpty()) {
                    uploadImageToServer(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
                } else {
                    updateDeliveryRecord(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
                }
            }

            @Override
            public void onError(String error) {
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_SIGNATURE_UPLOAD,
                        invoice_number,
                        delivery != null ? delivery.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_FAILURE,
                        "Signature upload failed: " + error + " | Duration: " + durationMs + "ms");
                dismissProgress();
                offerRetry("Signature upload failed", error, () ->
                        uploadSignatureToServer(name, contact_number, amount, c_date, c_num, collection_status, signatureArray),
                        () -> saveForLater(name, contact_number, c_num, collection_status, signatureArray));
            }
        });
    }

    private void uploadImageToServer(String name, String contact_number, String amount,
                                         String c_date, String c_num, String collection_status,
                                         byte[] signatureArray) {
        if (imageArray == null) {
            Toast.makeText(this, "No image to upload", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate file name
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = invoice_number + "_proof_" + timestamp + ".jpg";

        showProgress();
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();

        long uploadStartTime = System.currentTimeMillis();
        LogHelper.log(this, LogHelper.ACTION_IMAGE_UPLOAD, invoice_number,
                delivery != null ? delivery.getCustomerName() : "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading proof image... | " + fileUploadHelper.uploadInfo(imageArray));
        fileUploadHelper.uploadFileFromBytes(imageArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                imageFilePath = fileUrl;
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_IMAGE_UPLOAD,
                        invoice_number,
                        delivery != null ? delivery.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_SUCCESS,
                        "Image uploaded: " + fileUrl + " | Duration: " + durationMs + "ms");
                updateDeliveryRecord(name, contact_number, amount, c_date, c_num, collection_status, signatureArray);
            }

            @Override
            public void onError(String error) {
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(DeliveryDetailActivity.this, LogHelper.ACTION_IMAGE_UPLOAD,
                        invoice_number,
                        delivery != null ? delivery.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_FAILURE,
                        "Image upload failed: " + error + " | Duration: " + durationMs + "ms");
                dismissProgress();
                offerRetry("Photo upload failed", error, () ->
                        uploadImageToServer(name, contact_number, amount, c_date, c_num, collection_status, signatureArray),
                        () -> saveForLater(name, contact_number, c_num, collection_status, signatureArray));
            }
        });
    }

    /**
     * Shows Retry / Send later / Cancel after a failed upload. Retry re-runs the exact same upload
     * call; Send later saves everything on the phone and PendingUploadService finishes it once the
     * connection is back, so the driver can move on to the next stop.
     */
    private void offerRetry(String title, String error, Runnable retryAction, Runnable sendLaterAction) {
        if (isDestroyed() || isFinishing())
            return;
        // Anything already uploaded is remembered, so a later Submit picks up where this left off.
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(FileUploadHelper.userMessage(error)
                        + "\n\nTap Retry to try again now, or Send later to save this delivery on the phone - "
                        + "it will be sent automatically when the connection is back.")
                .setCancelable(false)
                .setPositiveButton("Retry", (d, w) -> retryAction.run())
                .setNeutralButton("Send later", (d, w) -> sendLaterAction.run())
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }

    private void saveForLater(String name, String contact_number, String c_num, String collection_status,
                              byte[] signatureArray) {
        saveForLater(CommonUtil.format_date_time.format(Calendar.getInstance().getTime()), c_num, ch_date,
                collection_status, name, contact_number, currentGeoLocation(), signatureArray);
    }

    private void saveForLater(String date, String c_no, String c_date, String collection_status,
                              String delivered_to, String mob_no, String geoLocation, byte[] signatureArray) {
        PendingUpload job = new PendingUpload();
        job.type = PendingUpload.TYPE_DELIVERY;
        job.key = invoice_number;
        job.docNumber = invoice_number;
        job.customerName = delivery != null ? delivery.getCustomerName() : "";
        job.userName = preference.getUserName();
        job.signatureFileName = PendingUploadStore.uploadFileName(invoice_number, "signature");
        job.imageFileName = PendingUploadStore.uploadFileName(invoice_number, "proof");
        job.signatureUrl = signatureFilePath;
        job.imageUrl = imageFilePath;
        job.fields.put("date", date);
        job.fields.put("c_no", c_no);
        job.fields.put("c_date", c_date);
        job.fields.put("collection_status", collection_status);
        job.fields.put("delivered_to", delivered_to);
        job.fields.put("mob_no", mob_no);
        job.fields.put("geo_location", geoLocation);
        try {
            PendingUploadStore.enqueue(this, job, signatureArray, imageArray);
        } catch (IOException e) {
            Toast.makeText(this, "Could not save on the phone: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        LogHelper.log(this, LogHelper.ACTION_DELIVER, invoice_number, job.customerName, job.userName,
                LogHelper.STATUS_LOADING, "Saved on phone for background sync | Received by: "
                        + (TextUtils.isEmpty(delivered_to) ? "N/A" : delivered_to) + " | " + fileUploadHelper.networkInfo());
        if (dialog != null && dialog.isShowing())
            dialog.dismiss();
        showSavedForLaterInfo();
    }

    private void showSavedForLaterInfo() {
        if (isDestroyed() || isFinishing())
            return;
        new AlertDialog.Builder(this)
                .setTitle("Saved on this phone")
                .setMessage("This delivery is saved and will be sent automatically as soon as the connection is back. "
                        + "You'll get a notification when it's done. You can carry on with your next delivery.")
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }

    private String currentGeoLocation() {
        if (mLocation == null)
            return "";
        return String.format(Locale.ENGLISH, "https://www.google.com/maps/search/?api=1&query=%.7f,%.7f",
                mLocation.getLatitude(), mLocation.getLongitude());
    }


    private void updateDeliveryRecord(String name, String contact_number, String amount, 
                                     String c_date, String c_num, String collection_status, 
                                     byte[] signatureArray) {
        // Capture current location and format as Google Maps URL
        String geoLocation = currentGeoLocation();

        UpdateRecordTask updateTask = new UpdateRecordTask(invoice_number, "delivered", signatureFilePath,
                CommonUtil.format_date_time.format(Calendar.getInstance().getTime()), imageFilePath,
                ch_date, c_num, collection_status, name, contact_number, geoLocation);
        updateTask.execute();
        dialog.dismiss();
        showProgress();
    }

    // Utility method to resize bitmap
    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    // Permission handling methods
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
    }

    // Update your onRequestPermissionsResult to handle these new permissions
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to upload a photo", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_GALLERY) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Storage permission is required to pick a photo", Toast.LENGTH_SHORT).show();
            }
        }
    }




    private class UpdateRecordTask extends AsyncTask<Void, Void, Void> {
        private String invoice_no;
        private String status;
        private String signaturePath; // Google Drive URL
        private String date;
        private String imagePath; // Changed from byte[] to String for Google Drive URL
        private String c_date;
        private String c_no;
        private String collection_status;
        private String delivered_to;
        private String mob_no;
        private String geoLocation;

        public UpdateRecordTask(String invoice_no, String status, String signaturePath,
                                String date, String imagePath, String c_date, String c_no,
                                String collection_status, String delivered_to, String mob_no, String geoLocation) {
            this.invoice_no = invoice_no;
            this.status = status;
            this.signaturePath = signaturePath;
            this.date = date;
            this.imagePath = imagePath; // Google Drive URL
            this.c_date = c_date;
            this.c_no = c_no;
            this.collection_status = collection_status;
            this.delivered_to = delivered_to;
            this.mob_no = mob_no;
            this.geoLocation = geoLocation;
        }

        @Override
        protected Void doInBackground(Void... params) {
            int count  =  updateRecord(invoice_no, status, signaturePath, date, imagePath, c_no, c_date,
                    collection_status, delivered_to, mob_no, geoLocation);
            if(count>0) {
                viewModel.loadDelivery();
            } else {
                dismissProgress();
                // The photo and signature are already uploaded; only the record write failed (usually
                // the network). Save it so it isn't lost - background sync writes it once online.
                if (count < 0 && "delivered".equalsIgnoreCase(status))
                    runOnUiThread(() -> saveForLater(date, c_no, c_date, collection_status, delivered_to,
                            mob_no, geoLocation, null));
                else
                    runOnUiThread(() -> Toast.makeText(DeliveryDetailActivity.this,
                            "Could not update the delivery. Please check your connection and try again.",
                            Toast.LENGTH_LONG).show());
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
        }
    }

    public int updateRecord(String inv_no, String status, String signaturePath, String date,
                            String imagePath, String c_no, String c_date, String collection_status,
                            String delivered_to, String mob_no, String geoLocation) {
        int rowsUpdated = 0;
        long dbStartTime = System.currentTimeMillis();
        try {
            rowsUpdated = RecordUpdateRepository.updateDelivery(inv_no, status, signaturePath, date, imagePath,
                    c_no, c_date, collection_status, delivered_to, mob_no, geoLocation);
        } catch (IOException e) {
            MLog.trace(e);
            long errorDurationMs = System.currentTimeMillis() - dbStartTime;
            String actionType = "delivered".equalsIgnoreCase(status) ? LogHelper.ACTION_DELIVER : LogHelper.ACTION_PICK_DELIVERY;
            LogHelper.log(this, actionType, inv_no,
                    delivery != null ? delivery.getCustomerName() : "",
                    preference.getUserName(),
                    LogHelper.STATUS_ERROR,
                    "DB update error: " + e.getMessage() + " | Duration: " + errorDurationMs + "ms");
            // -1 tells the caller the write failed (vs. 0 = no matching row)
            return -1;
        }

        long durationMs = System.currentTimeMillis() - dbStartTime;
        String actionType = "delivered".equalsIgnoreCase(status) ? LogHelper.ACTION_DELIVER : LogHelper.ACTION_PICK_DELIVERY;
        String logStatus = rowsUpdated > 0 ? LogHelper.STATUS_SUCCESS : LogHelper.STATUS_FAILURE;
        StringBuilder logMsg = new StringBuilder();
        if (rowsUpdated > 0) {
            logMsg.append("Status updated to '").append(status).append("'");
            if ("delivered".equalsIgnoreCase(status)) {
                logMsg.append(" | Received by: ").append(TextUtils.isEmpty(delivered_to) ? "N/A" : delivered_to);
                logMsg.append(" | Signature: ").append(!TextUtils.isEmpty(signaturePath) ? signaturePath : "missing");
                logMsg.append(" | Image: ").append(!TextUtils.isEmpty(imagePath) ? imagePath : "none");
            }
        } else {
            logMsg.append("No rows updated for invoice ").append(inv_no);
        }
        logMsg.append(" | Duration: ").append(durationMs).append("ms");
        LogHelper.log(this, actionType, inv_no,
                delivery != null ? delivery.getCustomerName() : "",
                preference.getUserName(),
                logStatus, logMsg.toString());

        return rowsUpdated;
    }


    @Override
    protected void dispose() {
        if (unbinder != null)
            unbinder.unbind();
        if (viewModel != null)
            viewModel.dispose();
    }

    @Override
    protected void print() {

    }

    @Override
    public void liveDataLoaded() {

    }

    @Override
    public void showAlert(String msg) {

    }

    @Override
    public void somethingWrong() {

    }

    @Override
    public void showProgress() {
        if (progressDialog != null)
            progressDialog.show();
    }

    @Override
    public void dismissProgress() {
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
            }
        });
    }

    @Override
    public void success(String msg) {
        if (isDestroyed())
            return;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissProgress();
                finish();
//                Intent intent = new Intent(DeliveryDetailActivity.this, DeliveryDetailActivity.class);
//                intent.putExtra("invoice_no", invoice_number);
//                finish();
//                overridePendingTransition( 0, 0);
//                startActivity(intent);
//                overridePendingTransition( 0, 0);

            }
        });
    }

    @SuppressLint("MissingPermission")
    private void getLocation() {
        initLocation(new LocationListener() {
                @Override
                public void locationFound(Location loc) {
                    mLocation = loc;
                    if (googleMap == null)
                        return;

                    googleMap.setMyLocationEnabled(true);

                    // Zoom the camera to the device's current location
                    LatLng currentLatLng = new LatLng(mLocation.getLatitude(), mLocation.getLongitude());
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                    int padding = 200; // Adjust the padding as needed
                    googleMap.setPadding(0, padding, 0, 0);

                    googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                        @Override
                        public boolean onMarkerClick(Marker marker) {
                            // When the marker is clicked, launch Google Maps for navigation
                            openGoogleMapsNavigation(customerMapsUrl);
                            return true;
                        }
                    });

                    resolveCustomerLocation();
                }

                @Override
                public void error(String err) {
                    // Handle error if needed
                }
            });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        getLocation();
    }

    private static final String MAPS_LOG_TAG = "DeliveryMap";

    /**
     * The "longitude" field holds a full Google Maps URL (e.g. .../maps/search/?api=1&query=lat,lng).
     * The marker position is parsed out of that same URL used for navigation.
     */
    private void resolveCustomerLocation() {
        customerMapsUrl = delivery != null && !TextUtils.isEmpty(delivery.getLongitude()) ? delivery.getLongitude() : null;

        double[] latLng = CommonUtil.parseLatLngFromMapsUrl(customerMapsUrl);
        MLog.d(MAPS_LOG_TAG, "[" + invoice_number + "] parsed lat/lng from longitude URL: " + (latLng != null ? latLng[0] + "," + latLng[1] : "null"));
        if (latLng == null)
            return;

        placeCustomerMarker(latLng[0], latLng[1]);
    }

    private void placeCustomerMarker(double lat, double lng) {
        MLog.d(MAPS_LOG_TAG, "[" + invoice_number + "] placeCustomerMarker called with lat=" + lat + " lng=" + lng + " googleMap=" + googleMap);
        if (googleMap == null) {
            MLog.e(MAPS_LOG_TAG, "[" + invoice_number + "] placeCustomerMarker: googleMap is null, aborting");
            return;
        }
        if (customerMarker != null)
            customerMarker.remove();
        LatLng position = new LatLng(lat, lng);
        customerMarker = googleMap.addMarker(new MarkerOptions()
                .position(position)
                .title(delivery != null ? delivery.getCustomerName() : ""));
        MLog.d(MAPS_LOG_TAG, "[" + invoice_number + "] addMarker returned: " + customerMarker);
        if (customerMarker == null) {
            MLog.e(MAPS_LOG_TAG, "[" + invoice_number + "] addMarker returned null - map not ready to accept markers yet");
            return;
        }
        customerMarker.showInfoWindow();

        // Fit both current location and the customer marker on screen - a tight zoom on just
        // the current location would leave a distant customer marker off-screen and invisible.
        if (mLocation != null) {
            LatLng current = new LatLng(mLocation.getLatitude(), mLocation.getLongitude());
            LatLngBounds bounds = new LatLngBounds.Builder()
                    .include(current)
                    .include(position)
                    .build();
            try {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150));
                MLog.d(MAPS_LOG_TAG, "[" + invoice_number + "] Camera animated to bounds: " + bounds);
            } catch (Exception e) {
                // Map may not be laid out yet; fall back to a simple zoom on the marker.
                MLog.e(MAPS_LOG_TAG, "[" + invoice_number + "] newLatLngBounds failed, falling back to zoom on marker", e);
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
            }
        } else {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
        }
    }

    private void openGoogleMapsNavigation(String mapsUrl) {
        MLog.d(MAPS_LOG_TAG, "[" + invoice_number + "] Navigate tapped, opening URL: " + mapsUrl);
        if (TextUtils.isEmpty(mapsUrl)) {
            Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Google Maps app not installed", Toast.LENGTH_SHORT).show();
        }
    }
}