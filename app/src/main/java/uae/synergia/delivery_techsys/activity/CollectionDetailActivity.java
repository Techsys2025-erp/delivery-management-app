package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

//import com.aminography.choosephotohelper.ChoosePhotoHelper;
//import com.aminography.choosephotohelper.callback.ChoosePhotoCallback;
import com.bumptech.glide.Glide;
import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.android.material.button.MaterialButton;
import com.tsongkha.spinnerdatepicker.SpinnerDatePickerDialogBuilder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import io.reactivex.disposables.Disposable;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.interfaces.viewhelper.BaseViewHelper;
import uae.synergia.delivery_techsys.repository.RecordUpdateRepository;
import uae.synergia.delivery_techsys.sync.PendingUpload;
import uae.synergia.delivery_techsys.sync.PendingUploadStore;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.FileUploadHelper;
import uae.synergia.delivery_techsys.utils.LogHelper;
import uae.synergia.delivery_techsys.utils.RunTaskInBackground;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;
import uae.synergia.delivery_techsys.viewmodel.DeliveryViewModel;
import android.widget.Toast;

public class CollectionDetailActivity extends BaseActivity implements BaseViewHelper {

    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.doc_number)
    TextView doc_number;
    @BindView(R.id.doc_date)
    TextView doc_date;
    @BindView(R.id.customer_name)
    TextView customer_name;
    @BindView(R.id.collection_type)
    TextView collection_type;
    @BindView(R.id.status)
    TextView status;
    @BindView(R.id.amount)
    TextView amount;
    @BindView(R.id.collection_date)
    TextView collection_date;
    @BindView(R.id.cheque_number)
    TextView cheque_number;
    @BindView(R.id.cheque_date)
    TextView cheque_date;
    @BindView(R.id.remark)
    TextView remark;
    @BindView(R.id.collect)
    MaterialButton collect;

    private Dialog dialog;
    private Unbinder unbinder;
    private Collection collection;
    private DeliveryViewModel viewModel;
    private MPreference preference;
    private MProgressDialog progressDialog;
    private String signature_image = "";
    private String proof_image;
    private byte[] imageArray,signatureArray;
    private String ch_date = "";
    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 200;
    private Uri imageUri;
    private FileUploadHelper fileUploadHelper;
    private String imageFilePath = "";
    private String signatureFilePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection_detail);
        unbinder = ButterKnife.bind(this);
        initUI();
    }
    private void initUI() {
        title.setText(getString(R.string.collection_detail));
        viewModel = new ViewModelProvider(this).get(DeliveryViewModel.class);
        viewModel.setViewHelper(this);
        progressDialog = new MProgressDialog(this);
        preference = new AccountPreference(this);
        fileUploadHelper = new FileUploadHelper(this);
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("collection")) {
                collection = intent.getParcelableExtra("collection");
                if(collection!=null){
                    if(!TextUtils.isEmpty(collection.getCustomerName()))
                        customer_name.setText(collection.getCustomerName());
                    if(!TextUtils.isEmpty(collection.getDocNumber()))
                        doc_number.setText(collection.getDocNumber());
                    if(!TextUtils.isEmpty(collection.getDocDate())) {
                        try {
                            Date d = CommonUtil.server_format_date.parse(collection.getDocDate());

                            doc_date.setText(CommonUtil.format_date.format(d));
                        }catch (Exception e){
                            MLog.trace(e);
                        }
                    }
                    if(!TextUtils.isEmpty(collection.getCollectionDate())) {
                        try {
                            Date d = CommonUtil.server_format_date.parse(collection.getCollectionDate());
                            collection_date.setText(CommonUtil.format_date.format(d));
                        }catch (Exception e){
                            MLog.trace(e);
                        }
                    }
                    if(!TextUtils.isEmpty(collection.getCtype())) {
                        if(collection.getCtype().equalsIgnoreCase("C"))
                            collection_type.setText("Cash");
                        else if(collection.getCtype().equalsIgnoreCase("Q"))
                            collection_type.setText("Cheque");
                    }
                    if(!TextUtils.isEmpty(collection.getChequeNo()))
                        cheque_number.setText(collection.getChequeNo());
                    if(!TextUtils.isEmpty(collection.getChequeDate())) {
                        try {
                            Date d = CommonUtil.server_format_date.parse(collection.getChequeDate());
                            cheque_date.setText(CommonUtil.format_date.format(d));
                        }catch (Exception e){
                            MLog.trace(e);
                        }
                    }
                    if(!TextUtils.isEmpty(collection.getAmount()))
                        amount.setText(CommonUtil.convert_decimal(collection.getAmount()));
                    if(!TextUtils.isEmpty(collection.getRemarks()))
                        remark.setText(collection.getRemarks());
                    if(!TextUtils.isEmpty(collection.getCStatus())) {
                        if (collection.getCStatus().equalsIgnoreCase("Y")) {
                            collect.setVisibility(View.GONE);
                            status.setText("Collected");
                        }
                    }

                }
            }
        }
    }

    @OnClick(R.id.collect)
    public void collect() {
        if (collection != null && PendingUploadStore.isPending(this, PendingUpload.TYPE_COLLECTION, pendingKey(
                collection.getDocNumber(), collection.getCustomerCode(), collection.getSno()))) {
            showSavedForLaterInfo();
            return;
        }
        showCollectionPopup();
    }

    private void showCollectionPopup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.collection_update_info, null);
        builder.setView(view);
        TextView title = view.findViewById(R.id.title);
        ImageView back = view.findViewById(R.id.back);
        EditText amount_ed = view.findViewById(R.id.amount_ed);
        EditText cheque_number_ed = view.findViewById(R.id.cheque_number_ed);
        SignaturePad signature_pad = view.findViewById(R.id.signature_pad);
        ImageView proof_photo = view.findViewById(R.id.photo);
        Button clear = view.findViewById(R.id.clear);
        View cheque_number_lay = view.findViewById(R.id.cheque_number_lay);
        MaterialButton cheque_date_ed = view.findViewById(R.id.cheque_date);
        View cheque_img_lay = view.findViewById(R.id.cheque_img_lay);
        Button upload_photo = view.findViewById(R.id.upload_photo);
        Button submit = view.findViewById(R.id.submit);
        Button cancel = view.findViewById(R.id.cancel);
        dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        title.setText(getString(R.string.collect));
        // The proof photo is mandatory for every collection (see Submit), so its section is always shown;
        // before, it only appeared for cheques and a cash collection could never be submitted.
        cheque_img_lay.setVisibility(View.VISIBLE);
        if(!TextUtils.isEmpty(collection.getCtype())&&collection.getCtype().equalsIgnoreCase("Q")) {
            cheque_number_lay.setVisibility(View.VISIBLE);
            cheque_date_ed.setVisibility(View.VISIBLE);
        }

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

        cheque_date_ed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpinnerDatePickerDialogBuilder builder = new SpinnerDatePickerDialogBuilder();
                builder.context(CollectionDetailActivity.this)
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
                String amount = amount_ed.getText().toString();
                String c_date = cheque_date_ed.getText().toString();
                String c_num = cheque_number_ed.getText().toString();
                amount_ed.setError(null);
                double paid = 0,amt_to_be_collect = 0;
                try {
                    paid = Double.valueOf(amount);
                    amt_to_be_collect = Double.parseDouble(collection.getAmount());
                } catch (Exception e1) {
                    MLog.trace(e1);
                }
                if (paid <= 0) {
                    amount_ed.setError(getString(R.string.empty_amount));
                    LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_COLLECT, collection.getDocNumber(),
                            collection.getCustomerName(), preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: collection amount not entered");
                    return;
                }

                if(paid < amt_to_be_collect){
                    amount_ed.setError(getString(R.string.less_amount));
                    LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_COLLECT, collection.getDocNumber(),
                            collection.getCustomerName(), preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: amount entered (" + amount + ") is less than amount due (" + collection.getAmount() + ")");
                    return;
                }
                // Proof image and signature are both mandatory, always - not just for cheque collections
                if(imageArray==null){
                    upload_photo.setError(getString(R.string.image_mandatory));
                    Toast.makeText(CollectionDetailActivity.this, getString(R.string.image_mandatory), Toast.LENGTH_SHORT).show();
                    LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_COLLECT, collection.getDocNumber(),
                            collection.getCustomerName(), preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: proof image not captured");
                    return;
                }
                if(signatureArray == null || signatureArray.length == 0) {
                    Toast.makeText(CollectionDetailActivity.this, "Please provide signature", Toast.LENGTH_SHORT).show();
                    LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_COLLECT, collection.getDocNumber(),
                            collection.getCustomerName(), preference.getUserName(),
                            LogHelper.STATUS_FAILURE, "Validation failed: signature not captured");
                    return;
                }

                String date =  CommonUtil.format_date_time.format(Calendar.getInstance().getTime());
                String time =  CommonUtil.format_time_only.format(Calendar.getInstance().getTime());

                // Signature uploads first, then the proof image, then the DB record - both are mandatory now
                if(signatureFilePath.isEmpty()) {
                    uploadSignatureToServer(paid, "Y", signatureArray, date, time, ch_date, c_num,
                            collection.getCustomerCode(), collection.getDocNumber(), collection.getSno());
                } else if(imageFilePath.isEmpty()) {
                    uploadImageToServer(paid, "Y", signatureArray, date, time, ch_date, c_num,
                            collection.getCustomerCode(), collection.getDocNumber(), collection.getSno());
                } else {
                    updateCollectionRecord(paid, "Y", signatureFilePath, date, time, ch_date, c_num,
                            collection.getCustomerCode(), collection.getDocNumber(), collection.getSno(), imageFilePath);
                }
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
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

    // Permission handling methods
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
    }

    private class UpdateRecordTask extends AsyncTask<Void, Void, Void> {
        private double amount;
        private String collection_status;
        private String signaturePath; // Google Drive URL
        private String date;
        private String time;
        private String imagePath; // Changed from byte[] to String for Google Drive URL
        private String c_date;
        private String c_no;
        private String cust_code;
        private String doc_no;
        private int sl_no;

        public UpdateRecordTask(double amount, String collection_status, String signaturePath,
                                String date, String time, String imagePath, String c_date, String c_no,
                                String cust_code, String doc_no, int sl_no) {
            this.amount = amount;
            this.collection_status = collection_status;
            this.signaturePath = signaturePath;
            this.date = date;
            this.time = time;
            this.imagePath = imagePath; // Google Drive URL
            this.c_date = c_date;
            this.c_no = c_no;
            this.cust_code = cust_code;
            this.doc_no = doc_no;
            this.sl_no = sl_no;
        }

        @Override
        protected Void doInBackground(Void... params) {
            int count  =  updateRecord(amount, collection_status, signaturePath, date, time, imagePath,
                    c_date, c_no, cust_code, doc_no, sl_no);
            if(count > 0) {
                viewModel.loadCollection();
            } else {
                dismissProgress();
                // Files are already uploaded; only the record write failed (usually the network).
                // Save it so it isn't lost - background sync writes it once online.
                if (count < 0)
                    runOnUiThread(() -> saveForLater(amount, collection_status, null, date, time,
                            c_date, c_no, cust_code, doc_no, sl_no));
                else
                    runOnUiThread(() -> Toast.makeText(CollectionDetailActivity.this,
                            "Could not update the collection. Please check your connection and try again.",
                            Toast.LENGTH_LONG).show());
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
        }
    }
    public int updateRecord(double amount, String status, String signaturePath, String date,
                            String time, String imagePath, String c_date, String c_no,
                            String cust_code, String doc_no, int sl_no) {
        int rowsUpdated = 0;
        long dbStartTime = System.currentTimeMillis();
        try {
            rowsUpdated = RecordUpdateRepository.updateCollection(amount, status, signaturePath, date, time,
                    imagePath, c_date, c_no, cust_code, doc_no, sl_no);
        } catch (IOException e) {
            MLog.trace(e);
            long errorDurationMs = System.currentTimeMillis() - dbStartTime;
            LogHelper.log(this, LogHelper.ACTION_COLLECT, doc_no,
                    collection != null ? collection.getCustomerName() : "",
                    preference.getUserName(),
                    LogHelper.STATUS_ERROR,
                    "DB update error: " + e.getMessage() + " | Duration: " + errorDurationMs + "ms");
            // -1 tells the caller the write failed (vs. 0 = no matching row)
            return -1;
        }

        long durationMs = System.currentTimeMillis() - dbStartTime;
        String logStatus = rowsUpdated > 0 ? LogHelper.STATUS_SUCCESS : LogHelper.STATUS_FAILURE;
        StringBuilder logMsg = new StringBuilder();
        if (rowsUpdated > 0) {
            logMsg.append("Collection recorded. Amount: ").append(amount);
            logMsg.append(" | Signature: ").append(!TextUtils.isEmpty(signaturePath) ? signaturePath : "missing");
            logMsg.append(" | Image: ").append(imagePath != null && !imagePath.isEmpty() ? imagePath : "none");
            if (!TextUtils.isEmpty(c_no))
                logMsg.append(" | Cheque No: ").append(c_no);
        } else {
            logMsg.append("No rows updated for doc ").append(doc_no);
        }
        logMsg.append(" | Duration: ").append(durationMs).append("ms");
        LogHelper.log(this, LogHelper.ACTION_COLLECT, doc_no,
                collection != null ? collection.getCustomerName() : "",
                preference.getUserName(),
                logStatus, logMsg.toString());

        return rowsUpdated;
    }



    @OnClick(R.id.back)
    public void back() {
        finish();
    }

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
    
    private void uploadSignatureToServer(double amount, String collectionStatus, byte[] signatureArray,
                                             String date, String time, String c_date, String c_no,
                                             String cust_code, String doc_no, int sl_no) {
        if (signatureArray == null || signatureArray.length == 0) {
            Toast.makeText(this, "No signature to upload", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = doc_no + "_signature_" + timestamp + ".jpg";

        showProgress();
        Toast.makeText(this, "Uploading signature...", Toast.LENGTH_SHORT).show();

        long uploadStartTime = System.currentTimeMillis();
        LogHelper.log(this, LogHelper.ACTION_SIGNATURE_UPLOAD, doc_no,
                collection != null ? collection.getCustomerName() : "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading signature... | " + fileUploadHelper.uploadInfo(signatureArray));
        fileUploadHelper.uploadFileFromBytes(signatureArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                signatureFilePath = fileUrl;
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_SIGNATURE_UPLOAD,
                        doc_no,
                        collection != null ? collection.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_SUCCESS,
                        "Signature uploaded: " + fileUrl + " | Duration: " + durationMs + "ms");
                if (imageFilePath.isEmpty()) {
                    uploadImageToServer(amount, collectionStatus, signatureArray, date, time, c_date, c_no, cust_code, doc_no, sl_no);
                } else {
                    updateCollectionRecord(amount, collectionStatus, signatureFilePath, date, time, c_date, c_no, cust_code, doc_no, sl_no, imageFilePath);
                }
            }

            @Override
            public void onError(String error) {
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_SIGNATURE_UPLOAD,
                        doc_no,
                        collection != null ? collection.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_FAILURE,
                        "Signature upload failed: " + error + " | Duration: " + durationMs + "ms");
                dismissProgress();
                offerRetry("Signature upload failed", error, () ->
                        uploadSignatureToServer(amount, collectionStatus, signatureArray, date, time, c_date, c_no, cust_code, doc_no, sl_no),
                        () -> saveForLater(amount, collectionStatus, signatureArray, date, time, c_date, c_no, cust_code, doc_no, sl_no));
            }
        });
    }

    private void uploadImageToServer(double amount, String collectionStatus, byte[] signatureArray,
                                         String date, String time, String c_date, String c_no,
                                         String cust_code, String doc_no, int sl_no) {
        if (imageArray == null) {
            Toast.makeText(this, "No image to upload", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate file name
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = doc_no + "_collection_" + timestamp + ".jpg";

        showProgress();
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();

        long uploadStartTime = System.currentTimeMillis();
        LogHelper.log(this, LogHelper.ACTION_IMAGE_UPLOAD, doc_no,
                collection != null ? collection.getCustomerName() : "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading proof image... | " + fileUploadHelper.uploadInfo(imageArray));
        fileUploadHelper.uploadFileFromBytes(imageArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                imageFilePath = fileUrl;
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_IMAGE_UPLOAD,
                        doc_no,
                        collection != null ? collection.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_SUCCESS,
                        "Image uploaded: " + fileUrl + " | Duration: " + durationMs + "ms");
                updateCollectionRecord(amount, collectionStatus, signatureFilePath, date, time, c_date, c_no, cust_code, doc_no, sl_no, fileUrl);
            }

            @Override
            public void onError(String error) {
                long durationMs = System.currentTimeMillis() - uploadStartTime;
                LogHelper.log(CollectionDetailActivity.this, LogHelper.ACTION_IMAGE_UPLOAD,
                        doc_no,
                        collection != null ? collection.getCustomerName() : "",
                        preference.getUserName(),
                        LogHelper.STATUS_FAILURE,
                        "Image upload failed: " + error + " | Duration: " + durationMs + "ms");
                dismissProgress();
                offerRetry("Photo upload failed", error, () ->
                        uploadImageToServer(amount, collectionStatus, signatureArray, date, time, c_date, c_no, cust_code, doc_no, sl_no),
                        () -> saveForLater(amount, collectionStatus, signatureArray, date, time, c_date, c_no, cust_code, doc_no, sl_no));
            }
        });
    }

    /**
     * Shows Retry / Send later / Cancel after a failed upload. Retry re-runs the exact same upload
     * call; Send later saves everything on the phone and PendingUploadService finishes it once the
     * connection is back.
     */
    private void offerRetry(String title, String error, Runnable retryAction, Runnable sendLaterAction) {
        if (isDestroyed() || isFinishing())
            return;
        // Anything already uploaded is remembered, so a later Submit picks up where this left off.
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(FileUploadHelper.userMessage(error)
                        + "\n\nTap Retry to try again now, or Send later to save this collection on the phone - "
                        + "it will be sent automatically when the connection is back.")
                .setCancelable(false)
                .setPositiveButton("Retry", (d, w) -> retryAction.run())
                .setNeutralButton("Send later", (d, w) -> sendLaterAction.run())
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }

    private static String pendingKey(String doc_no, String cust_code, int sl_no) {
        return doc_no + "|" + cust_code + "|" + sl_no;
    }

    private void saveForLater(double amount, String collectionStatus, byte[] signatureArray,
                              String date, String time, String c_date, String c_no,
                              String cust_code, String doc_no, int sl_no) {
        PendingUpload job = new PendingUpload();
        job.type = PendingUpload.TYPE_COLLECTION;
        job.key = pendingKey(doc_no, cust_code, sl_no);
        job.docNumber = doc_no;
        job.customerName = collection != null ? collection.getCustomerName() : "";
        job.userName = preference.getUserName();
        job.signatureFileName = PendingUploadStore.uploadFileName(doc_no, "signature");
        job.imageFileName = PendingUploadStore.uploadFileName(doc_no, "collection");
        job.signatureUrl = signatureFilePath;
        job.imageUrl = imageFilePath;
        job.fields.put("amount", String.valueOf(amount));
        job.fields.put("status", collectionStatus);
        job.fields.put("date", date);
        job.fields.put("time", time);
        job.fields.put("c_date", c_date);
        job.fields.put("c_no", c_no);
        job.fields.put("cust_code", cust_code);
        job.fields.put("sl_no", String.valueOf(sl_no));
        try {
            PendingUploadStore.enqueue(this, job, signatureArray, imageArray);
        } catch (IOException e) {
            Toast.makeText(this, "Could not save on the phone: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        LogHelper.log(this, LogHelper.ACTION_COLLECT, doc_no, job.customerName, job.userName,
                LogHelper.STATUS_LOADING, "Saved on phone for background sync | Amount: " + amount
                        + " | " + fileUploadHelper.networkInfo());
        if (dialog != null && dialog.isShowing())
            dialog.dismiss();
        showSavedForLaterInfo();
    }

    private void showSavedForLaterInfo() {
        if (isDestroyed() || isFinishing())
            return;
        new AlertDialog.Builder(this)
                .setTitle("Saved on this phone")
                .setMessage("This collection is saved and will be sent automatically as soon as the connection is back. "
                        + "You'll get a notification when it's done. You can carry on with your next stop.")
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }

    private void updateCollectionRecord(double amount, String collectionStatus, String signaturePath,
                                       String date, String time, String c_date, String c_no,
                                       String cust_code, String doc_no, int sl_no, String imagePath) {
        UpdateRecordTask updateTask = new UpdateRecordTask(amount, collectionStatus, signaturePath,
                date, time, imagePath, c_date, c_no, cust_code, doc_no, sl_no);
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




    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to upload a photo", Toast.LENGTH_SHORT).show();
            }
        }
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
//                collection = viewModel.getCollectionData(collection.getDocNumber(),collection.getSno(),collection.getCustomerCode());
//                Intent intent = new Intent(CollectionDetailActivity.this, CollectionDetailActivity.class);
//                intent.putExtra("collection", collection);
//                finish();
//                overridePendingTransition( 0, 0);
//                startActivity(intent);
//                overridePendingTransition( 0, 0);
                finish();
            }
        });
    }
}