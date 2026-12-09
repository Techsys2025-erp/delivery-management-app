package uae.synergia.delivery_techsys.activity;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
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
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.github.gcacace.signaturepad.views.SignaturePad;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.data.AccountPreference;
import uae.synergia.delivery_techsys.interfaces.MPreference;
import uae.synergia.delivery_techsys.model.Rma;
import uae.synergia.delivery_techsys.sync.PendingUpload;
import uae.synergia.delivery_techsys.sync.PendingUploadStore;
import uae.synergia.delivery_techsys.repository.RmaRepository;
import uae.synergia.delivery_techsys.utils.CommonUtil;
import uae.synergia.delivery_techsys.utils.FileUploadHelper;
import uae.synergia.delivery_techsys.utils.LogHelper;
import uae.synergia.delivery_techsys.utils.ui.MProgressDialog;

public class RmaDetailActivity extends BaseActivity {

    private static final int REQUEST_CAMERA = 100;

    private TextView customer_name;
    private TextView doc_no;
    private TextView doc_date;
    private TextView contact_person;
    private TextView mobile_no;
    private TextView address;
    private TextView item_name;
    private TextView item_code;
    private TextView qty_issued;
    private TextView serial_no;
    private TextView remarks;
    private android.widget.Button btn_pick;
    private android.widget.Button btn_deliver;

    private Rma rma;
    private MPreference preference;
    private FileUploadHelper fileUploadHelper;
    private MProgressDialog progressDialog;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Dialog dialog;
    private Uri imageUri;
    private byte[] signatureArray;
    private byte[] imageArray;
    private String signatureFilePath = "";
    private String imageFilePath = "";
    private boolean pickingAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rma_detail);

        preference = new AccountPreference(this);
        fileUploadHelper = new FileUploadHelper(this);
        progressDialog = new MProgressDialog(this);

        rma = getIntent().getParcelableExtra("rma");

        bindViews();
        setupHeader();
        loadData();
        setupButtons();

        if (checkLocationPermission())
            locationProvider.getLastLocation();
        else
            requestLocationPermission();
    }

    private void bindViews() {
        customer_name = findViewById(R.id.customer_name);
        doc_no = findViewById(R.id.doc_no);
        doc_date = findViewById(R.id.doc_date);
        contact_person = findViewById(R.id.contact_person);
        mobile_no = findViewById(R.id.mobile_no);
        address = findViewById(R.id.address);
        item_name = findViewById(R.id.item_name);
        item_code = findViewById(R.id.item_code);
        qty_issued = findViewById(R.id.qty_issued);
        serial_no = findViewById(R.id.serial_no);
        remarks = findViewById(R.id.remarks);
        btn_pick = findViewById(R.id.btn_pick);
        btn_deliver = findViewById(R.id.btn_deliver);
    }

    private void setupHeader() {
        TextView title = findViewById(R.id.title);
        if (title != null) title.setText(getString(R.string.rma));
        findViewById(R.id.back).setOnClickListener(v -> finish());
    }

    private void loadData() {
        if (rma == null) {
            Toast.makeText(this, "RMA record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        customer_name.setText(orDash(rma.getCustomerName()));
        doc_no.setText(orDash(rma.getDocNumber()));
        doc_date.setText(orDash(rma.getDocDate()));
        contact_person.setText(orDash(rma.getContactPerson()));
        mobile_no.setText(orDash(rma.getMobileNo()));
        address.setText(orDash(rma.getAddress()));
        item_name.setText(orDash(rma.getDescription()));
        item_code.setText(orDash(rma.getItemCode()));
        qty_issued.setText("Qty Issued : " + orDash(rma.getQtyIssue()));
        serial_no.setText("Serial No : " + orDash(rma.getSerialNo()));
        remarks.setText("Remarks : " + orDash(rma.getRemarks()));

        renderButtonState();
    }

    private String orDash(String value) {
        return TextUtils.isEmpty(value) ? "-" : value;
    }

    private void renderButtonState() {
        if (rma.isPicked()) {
            btn_pick.setVisibility(View.GONE);
            btn_deliver.setVisibility(View.VISIBLE);
            if (rma.isDelivered()) {
                btn_deliver.setText(getString(R.string.deliver_btn) + "ED");
                btn_deliver.setEnabled(false);
            } else {
                btn_deliver.setText(getString(R.string.deliver_btn));
                btn_deliver.setEnabled(true);
            }
        } else {
            btn_pick.setVisibility(View.VISIBLE);
            btn_pick.setText(getString(R.string.pick));
            btn_pick.setEnabled(true);
            btn_deliver.setVisibility(View.GONE);
        }
    }

    private void setupButtons() {
        btn_pick.setOnClickListener(v -> showActionDialog(true));
        btn_deliver.setOnClickListener(v -> showActionDialog(false));
    }

    private void showActionDialog(boolean isPick) {
        if (PendingUploadStore.isPending(this, PendingUpload.TYPE_RMA_PICK, pendingKey())
                || PendingUploadStore.isPending(this, PendingUpload.TYPE_RMA_DELIVER, pendingKey())) {
            showSavedForLaterInfo();
            return;
        }
        pickingAction = isPick;
        signatureArray = null;
        imageArray = null;
        signatureFilePath = "";
        imageFilePath = "";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.rma_update_info, null);
        builder.setView(view);
        TextView title = view.findViewById(R.id.title);
        ImageView back = view.findViewById(R.id.back);
        SignaturePad signature_pad = view.findViewById(R.id.signature_pad);
        Button clear = view.findViewById(R.id.clear);
        Button upload_photo = view.findViewById(R.id.upload_photo);
        Button submit = view.findViewById(R.id.submit);
        Button cancel = view.findViewById(R.id.cancel);
        EditText person_name_ed = view.findViewById(R.id.person_name_ed);

        dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();

        title.setText(isPick ? getString(R.string.rma_pick_info) : getString(R.string.rma_deliver_info));
        person_name_ed.setHint(isPick ? getString(R.string.hint_picked_from) : getString(R.string.hint_deliver_to));

        back.setOnClickListener(v -> dialog.dismiss());
        cancel.setOnClickListener(v -> dialog.dismiss());

        clear.setEnabled(false);
        clear.setOnClickListener(v -> signature_pad.clear());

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
                signatureArray = byteArrayOutputStream.toByteArray();
                signatureFilePath = "";
            }

            @Override
            public void onClear() {
                signatureArray = null;
                signatureFilePath = "";
                clear.setEnabled(false);
            }
        });

        upload_photo.setOnClickListener(v -> {
            if (checkCameraPermission())
                openCamera();
            else
                requestCameraPermission();
        });

        submit.setOnClickListener(v -> {
            String name = person_name_ed.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                person_name_ed.setError(getString(R.string.name_mandatory));
                return;
            }
            if (imageArray == null) {
                Toast.makeText(this, R.string.image_mandatory, Toast.LENGTH_SHORT).show();
                return;
            }
            if (signatureArray == null || signatureArray.length == 0) {
                Toast.makeText(this, "Please provide signature", Toast.LENGTH_SHORT).show();
                return;
            }

            if (signatureFilePath.isEmpty()) {
                uploadSignature(name);
            } else if (imageFilePath.isEmpty()) {
                uploadImage(name);
            } else {
                finalizeUpdate(name);
            }
        });
    }

    private void uploadSignature(String name) {
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = rma.getDocNumber() + "_signature_" + timestamp + ".jpg";

        progressDialog.show("Uploading signature...");
        String action = pickingAction ? LogHelper.ACTION_RMA_PICK : LogHelper.ACTION_RMA_DELIVER;
        LogHelper.log(this, action, rma.getDocNumber(), "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading signature... | " + fileUploadHelper.uploadInfo(signatureArray));

        fileUploadHelper.uploadFileFromBytes(signatureArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                signatureFilePath = fileUrl;
                LogHelper.log(RmaDetailActivity.this, action, rma.getDocNumber(), "", preference.getUserName(),
                        LogHelper.STATUS_SUCCESS, "Signature uploaded: " + fileUrl);
                if (imageFilePath.isEmpty())
                    uploadImage(name);
                else
                    finalizeUpdate(name);
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                LogHelper.log(RmaDetailActivity.this, action, rma.getDocNumber(), "", preference.getUserName(),
                        LogHelper.STATUS_FAILURE, "Signature upload failed: " + error);
                offerRetry("Signature upload failed", error, () -> uploadSignature(name), () -> saveForLater(name));
            }
        });
    }

    private void uploadImage(String name) {
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy_hhmmssa", Locale.getDefault()).format(new Date());
        String fileName = rma.getDocNumber() + "_image_" + timestamp + ".jpg";

        progressDialog.show("Uploading photo...");
        String action = pickingAction ? LogHelper.ACTION_RMA_PICK : LogHelper.ACTION_RMA_DELIVER;
        LogHelper.log(this, action, rma.getDocNumber(), "", preference.getUserName(),
                LogHelper.STATUS_LOADING, "Uploading photo... | " + fileUploadHelper.uploadInfo(imageArray));

        fileUploadHelper.uploadFileFromBytes(imageArray, fileName, new FileUploadHelper.UploadCallback() {
            @Override
            public void onSuccess(String fileUrl) {
                imageFilePath = fileUrl;
                LogHelper.log(RmaDetailActivity.this, action, rma.getDocNumber(), "", preference.getUserName(),
                        LogHelper.STATUS_SUCCESS, "Image uploaded: " + fileUrl);
                finalizeUpdate(name);
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                LogHelper.log(RmaDetailActivity.this, action, rma.getDocNumber(), "", preference.getUserName(),
                        LogHelper.STATUS_FAILURE, "Image upload failed: " + error);
                offerRetry("Photo upload failed", error, () -> uploadImage(name), () -> saveForLater(name));
            }
        });
    }

    private void finalizeUpdate(String name) {
        progressDialog.show("Saving...");
        String geoLocation = "";
        if (mLocation != null) {
            geoLocation = String.format(Locale.ENGLISH,
                    "https://www.google.com/maps/search/?api=1&query=%.7f,%.7f",
                    mLocation.getLatitude(), mLocation.getLongitude());
        }
        String dateTime = CommonUtil.format_date_time.format(Calendar.getInstance().getTime());
        String finalGeoLocation = geoLocation;
        boolean isPick = pickingAction;

        executor.execute(() -> {
            int rows = 0;
            String error = null;
            try {
                if (isPick)
                    rows = RmaRepository.updatePick(rma, name, finalGeoLocation, imageFilePath, signatureFilePath, dateTime);
                else
                    rows = RmaRepository.updateDeliver(rma, name, finalGeoLocation, imageFilePath, signatureFilePath, dateTime);
            } catch (IOException e) {
                MLog.trace(e);
                error = e.getMessage();
            }
            int finalRows = rows;
            String finalError = error;
            String action = isPick ? LogHelper.ACTION_RMA_PICK : LogHelper.ACTION_RMA_DELIVER;
            LogHelper.log(this, action, rma.getDocNumber(), "", preference.getUserName(),
                    finalRows > 0 ? LogHelper.STATUS_SUCCESS : LogHelper.STATUS_FAILURE,
                    finalRows > 0 ? (isPick ? "Item picked" : "Item delivered") + " by " + name
                            : "DB update failed: " + finalError);

            runOnUiThread(() -> {
                progressDialog.dismiss();
                if (finalRows > 0) {
                    if (isPick) {
                        rma.setPicked(true);
                        rma.setPickedFrom(name);
                        rma.setPickLocation(finalGeoLocation);
                        rma.setPickingImage(imageFilePath);
                        rma.setPickingSignature(signatureFilePath);
                        rma.setPickingDateTime(dateTime);
                    } else {
                        rma.setDelivered(true);
                        rma.setDeliverto(name);
                        rma.setDeliveryLocation(finalGeoLocation);
                        rma.setDeliveredImage(imageFilePath);
                        rma.setDeliverySignature(signatureFilePath);
                        rma.setDeliveryDateTime(dateTime);
                    }
                    renderButtonState();
                    if (dialog != null && dialog.isShowing())
                        dialog.dismiss();
                    Toast.makeText(RmaDetailActivity.this, isPick ? "Marked as picked" : "Marked as delivered", Toast.LENGTH_SHORT).show();
                } else if (finalError != null) {
                    // Files are already uploaded; only the record write failed (usually the network).
                    saveForLater(name);
                } else {
                    Toast.makeText(RmaDetailActivity.this, "Could not update this RMA. Please contact the office.", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void offerRetry(String title, String error, Runnable retryAction, Runnable sendLaterAction) {
        if (isDestroyed() || isFinishing())
            return;
        // Anything already uploaded is remembered, so a later Submit picks up where this left off.
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(FileUploadHelper.userMessage(error)
                        + "\n\nTap Retry to try again now, or Send later to save this on the phone - "
                        + "it will be sent automatically when the connection is back.")
                .setCancelable(false)
                .setPositiveButton("Retry", (d, w) -> retryAction.run())
                .setNeutralButton("Send later", (d, w) -> sendLaterAction.run())
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }

    private String pendingKey() {
        return rma.getCmpyCode() + "|" + rma.getDocType() + "|" + rma.getDocNumber();
    }

    /** Saves this pick/delivery on the phone; PendingUploadService sends it once the connection is back. */
    private void saveForLater(String name) {
        PendingUpload job = new PendingUpload();
        job.type = pickingAction ? PendingUpload.TYPE_RMA_PICK : PendingUpload.TYPE_RMA_DELIVER;
        job.key = pendingKey();
        job.docNumber = rma.getDocNumber();
        job.customerName = "";
        job.userName = preference.getUserName();
        job.signatureFileName = PendingUploadStore.uploadFileName(rma.getDocNumber(), "signature");
        job.imageFileName = PendingUploadStore.uploadFileName(rma.getDocNumber(), "image");
        job.signatureUrl = signatureFilePath;
        job.imageUrl = imageFilePath;
        job.fields.put("cmpy_code", rma.getCmpyCode());
        job.fields.put("doc_type", rma.getDocType());
        job.fields.put("name", name);
        job.fields.put("geo_location", mLocation == null ? "" : String.format(Locale.ENGLISH,
                "https://www.google.com/maps/search/?api=1&query=%.7f,%.7f",
                mLocation.getLatitude(), mLocation.getLongitude()));
        job.fields.put("date", CommonUtil.format_date_time.format(Calendar.getInstance().getTime()));
        try {
            PendingUploadStore.enqueue(this, job, signatureArray, imageArray);
        } catch (IOException e) {
            Toast.makeText(this, "Could not save on the phone: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        LogHelper.log(this, pickingAction ? LogHelper.ACTION_RMA_PICK : LogHelper.ACTION_RMA_DELIVER,
                rma.getDocNumber(), "", preference.getUserName(), LogHelper.STATUS_LOADING,
                "Saved on phone for background sync by " + name + " | " + fileUploadHelper.networkInfo());
        if (dialog != null && dialog.isShowing())
            dialog.dismiss();
        showSavedForLaterInfo();
    }

    private void showSavedForLaterInfo() {
        if (isDestroyed() || isFinishing())
            return;
        new AlertDialog.Builder(this)
                .setTitle("Saved on this phone")
                .setMessage("This RMA update is saved and will be sent automatically as soon as the connection is back. "
                        + "You'll get a notification when it's done.")
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }

    // --- Camera capture ---

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @androidx.annotation.NonNull String[] permissions, @androidx.annotation.NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                openCamera();
            else
                Toast.makeText(this, "Camera permission is required to upload a photo", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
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
        File storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
        try {
            return File.createTempFile(imageFileName, ".jpg", storageDir);
        } catch (IOException e) {
            MLog.trace(e);
        }
        return null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == REQUEST_CAMERA) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                processImage(bitmap);
            } catch (IOException e) {
                MLog.trace(e);
            }
        }
    }

    private void processImage(Bitmap bitmap) {
        Bitmap resizedBitmap = getResizedBitmap(bitmap, FileUploadHelper.PROOF_IMAGE_MAX_SIZE);
        if (dialog != null) {
            ImageView proof_photo = dialog.findViewById(R.id.photo);
            if (proof_photo != null)
                proof_photo.setImageBitmap(resizedBitmap);
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, FileUploadHelper.PROOF_IMAGE_QUALITY, byteArrayOutputStream);
        imageArray = byteArrayOutputStream.toByteArray();
        imageFilePath = "";
    }

    private Bitmap getResizedBitmap(Bitmap image, int maxSize) {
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
    protected void dispose() {
        executor.shutdown();
    }

    @Override
    protected void print() {}
}
