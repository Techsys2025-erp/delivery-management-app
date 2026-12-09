# Migration Guide: Preserving Location & File Upload Functionality

This guide helps you preserve the **Location Change** and **File Upload** functionalities when replacing the app folder with another project's app folder.

## 📋 Files to Preserve

### 1. Location Functionality Files

#### Core Location Files:
- `app/src/main/java/uae/synergia/delivery_techsys/utils/SingleShotLocationProvider.java`
- `app/src/main/java/uae/synergia/delivery_techsys/utils/GpsUtils.java`
- `app/src/main/java/uae/synergia/delivery_techsys/interfaces/LocationListener.java`

#### Base Classes with Location Methods:
- `app/src/main/java/uae/synergia/delivery_techsys/BaseActivity.java` (contains `initLocation()`, `fetchLocation()`, `getDistance()`, etc.)
- `app/src/main/java/uae/synergia/delivery_techsys/BaseFragment.java` (contains location methods for fragments)

### 2. File Upload Functionality Files

Signature/proof-of-delivery photos are uploaded to a self-hosted REST server (`server/` at the repo root, a FastAPI app), not Google Drive. There is no OAuth/sign-in step.

#### Core Upload File:
- `app/src/main/java/uae/synergia/delivery_techsys/utils/FileUploadHelper.java`

#### Activities Using File Upload:
- `app/src/main/java/uae/synergia/delivery_techsys/activity/CollectionDetailActivity.java`
  - Look for: `fileUploadHelper`, `uploadImageToServer()`, `uploadSignatureToServer()`
- `app/src/main/java/uae/synergia/delivery_techsys/activity/DeliveryDetailActivity.java`
  - Look for: `fileUploadHelper`, `uploadImageToServer()`, `uploadSignatureToServer()`

#### Server:
- `server/` (FastAPI app - `main.py`, `requirements.txt`, `README.md`). Not part of the Android app, but needed to receive the uploads; see `server/README.md` for setup/run instructions.

## 🔧 Dependencies to Add (build.gradle)

Add these dependencies to the new project's `app/build.gradle`:

```gradle
// Location Services
implementation 'com.google.android.gms:play-services-location:20.0.0'
implementation 'com.google.android.gms:play-services-base:18.1.0'

// File upload (FileUploadHelper uses OkHttp directly - no Drive/auth libraries needed)
implementation 'com.squareup.okhttp3:okhttp:4.9.1'
```

Also add the upload server's base URL as a build config field in `defaultConfig`:

```gradle
buildConfigField "String", "UPLOAD_BASE_URL", "\"http://<server-host>:8000/\""
```

(and `buildFeatures { buildConfig true }` if not already set).

## 📱 AndroidManifest.xml Permissions

Ensure these permissions are in `app/src/main/AndroidManifest.xml`:

```xml
<!-- Location Permissions -->
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

<!-- Internet for the upload server -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

If the upload server is plain HTTP (not HTTPS) during local development, also check `network_security_config.xml` allows cleartext traffic to that host.

## 🔄 Integration Steps

### Step 1: Backup Current Files
1. Copy all files listed in section 1 and 2 to a backup location
2. Note the package structure: `uae.synergia.delivery_techsys.*`

### Step 2: Replace App Folder
1. Replace the entire `app/` folder with the new project's app folder
2. Ensure the package name matches or update package references

### Step 3: Restore Location Files
1. Copy back the location-related files:
   - `SingleShotLocationProvider.java`
   - `GpsUtils.java`
   - `LocationListener.java`
   - Update `BaseActivity.java` and `BaseFragment.java` with location methods

### Step 4: Restore File Upload Files
1. Copy back `FileUploadHelper.java` and the `server/` folder
2. Integrate upload calls into the new project's activities:
   - Find equivalent activities to `CollectionDetailActivity` and `DeliveryDetailActivity`
   - Add `fileUploadHelper.uploadFileFromBytes(...)` calls where signature/photo capture completes

### Step 5: Update Dependencies
1. Add the dependencies and `UPLOAD_BASE_URL` build config field listed above to `app/build.gradle`
2. Sync Gradle

### Step 6: Update Manifest
1. Add required permissions to `AndroidManifest.xml`
2. Ensure FileProvider is configured (for camera images)

### Step 7: Update Package Names
If the new project has a different package name:
1. Update package declarations in all copied files
2. Update imports in activities using these utilities

## 🔍 Key Code Patterns to Look For

### Location Usage Pattern:
```java
// In Activity/Fragment
initLocation(new LocationListener() {
    @Override
    public void locationFound(Location loc) {
        mLocation = loc;
        // Use location
    }
});
```

### File Upload Usage Pattern:
```java
// Initialize
fileUploadHelper = new FileUploadHelper(this);

// Upload image
fileUploadHelper.uploadFileFromBytes(imageArray, fileName, new FileUploadHelper.UploadCallback() {
    @Override
    public void onSuccess(String fileUrl) {
        // Handle success - fileUrl points at the file on the upload server
    }

    @Override
    public void onError(String error) {
        // Handle error
    }
});
```

## ⚠️ Important Notes

1. **Package Name**: Ensure the package name in the new project matches or update all references
2. **BaseActivity/BaseFragment**: If the new project has different base classes, you may need to merge the location methods
3. **FileProvider**: Photo capture uses the camera, ensure FileProvider is configured in AndroidManifest.xml
4. **Google Services**: Ensure `google-services.json` is present if using Firebase (Crashlytics/Messaging/Analytics - unrelated to file upload)
5. **Upload server must be running and reachable**: `UPLOAD_BASE_URL` must point at a live instance of `server/main.py`, and the folder it uploads into (see `FileUploadHelper.UPLOAD_FOLDER`) must already exist on that server

## 🧪 Testing Checklist

After integration, test:
- [ ] Location permission request works
- [ ] GPS location is retrieved correctly
- [ ] Image upload to the server works
- [ ] Database updates with the returned upload URLs
- [ ] Location is captured and stored correctly

## 📞 Support

If you encounter issues:
1. Check package name consistency
2. Verify all dependencies are added
3. Check AndroidManifest permissions
4. Review logcat for specific errors
