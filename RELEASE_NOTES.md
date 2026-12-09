# Release Notes

## v1.1 (versionCode 9) — 2026-09-08

### Google Drive uploads
- Replaced the old Google Sign-In based upload flow with a **service account**, so proof-of-delivery/collection photos upload to Drive without asking the delivery user to sign in.

### Activity logging (new)
- Every delivery and collection completion now writes a structured log entry (`SUCCESS` / `FAILURE` / `ERROR`) covering:
  - Client-side validation failures (empty/insufficient amount, missing proof image).
  - The Google Drive image upload step — logs the **file path only**, never the image data — with duration in ms.
  - The final database post — includes who received the delivery, whether a signature was captured, the image path, and duration in ms.
- Logs are stored locally in the app's Room database (`activity_log` table).

### Daily log files + Telegram support upload (new)
- Every log entry is also appended to a per-day file, `delivery_management_yyyy-MM-dd.log`, alongside the DB record.
- New **Log Files** screen (drawer → *Logs*, available to all users):
  - Lists daily log files, newest first.
  - **View** — opens that day's entries in-app in a color-coded, prettified card view (see below).
  - **Upload** — asks *"Do you want to send this log to the application support?"*, then lets the user choose to send either the raw **Log File (.txt)** or a generated **Excel (.xls)** of that day's records, uploaded straight to the support Telegram bot.
- Admins get an additional **Detailed Logs** shortcut to the full, all-time log browser with the existing Excel export.
- Unexpected errors (Google Drive upload failures, background location-fetch failures) are also reported live to the support Telegram bot via a new `TelegramLogger` utility.

### In-app log viewer — prettified
- Log cards now use a color-coded left accent bar and status badge (green = success, red = failure, orange = error, blue = in progress).
- The message/details field is set apart in its own callout box in a monospace font for easy reading.

### Navigation & UX fixes
- Added a proper navigation drawer to the Home screen (**Logs**, **Logout**), replacing the old 3-dot popup menu.
- Fixed the header "back" button doing nothing on the Delivery list and Collection list screens.
- Added an exit confirmation ("Do you want to exit the app?") on the Home screen back button, to prevent accidental app exits.

### Under the hood
- Fixed several buttons rendering with invisible text due to Material Components auto-inflating plain `<Button>` as `MaterialButton` (which ignores `android:background`); all affected buttons now use proper `MaterialButton` styling with explicit tint/icon.
