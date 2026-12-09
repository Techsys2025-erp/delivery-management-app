# App → Odoo 17 (posmea)

The app now talks to Odoo (module `driver_delivery`) instead of the FastAPI/SQL Server backend.
Screens, Room tables, PDFs, logs, the offline queue and the photo upload server are **unchanged**.

## What changed (8 files)

| File | Change |
|---|---|
| `data/remote/ApiService.java` | Odoo endpoints `api/driver/v1/...` |
| `data/remote/ApiClient.java` | Sends `Authorization: Bearer <token>`; reads Odoo's `{"error": {...}}`; `ApiException` with HTTP status + code |
| `data/remote/OdooLegacyApi.java` | **New.** Reads Odoo jobs and returns them as the old `delivery_data` / `CollectionDetailA` / `RMA_Data` rows; turns the old updates into Odoo job actions |
| `repository/HomeRepository.java`, `viewmodel/DeliveryViewModel.java` | Reads go through `OdooLegacyApi` |
| `repository/RecordUpdateRepository.java`, `repository/RmaRepository.java` | Writes go through `OdooLegacyApi` |
| `repository/LoginRepository.java` | Odoo login, saves the token |
| `activity/LoginActivity.java` | Password is no longer stored on the phone |
| `activity/MainDashboardActivity.java` | Logout revokes the token in Odoo |
| `interfaces/MPreference.java`, `data/AccountPreference.java`, `utils/Constants.java` | `api_token` preference |
| `app/build.gradle` | Comment only; **set `API_BASE_URL` to the posmea https URL** |

## How records are matched

| App | Odoo |
|---|---|
| Delivery `InvNumber` | invoice number (or delivery order number when the job has no invoice) |
| Collection `Sno` | driver job id |
| RMA `CmpyCode` | driver job id; `DocType` = PICKUP / RETURN |
| Admin | Odoo user in group *Driver Delivery / Delivery Manager* |
| `EmpCode` / `user_name` | Odoo login of the driver (e.g. `E015`) |

- Photos and signatures still go to the upload server; the URLs are sent to Odoo, which also copies the
  images into Odoo when the host is listed in the system parameter `driver_delivery.proof_url_hosts`
  (default `document.itunlockd.com`).
- Phone times (`yyyy-MM-dd HH:mm:ss`, local) are sent as UTC ISO; Odoo times come back as local strings.
- A retried completion (offline queue) is recognised by Odoo and not applied twice.
- Delivery with *Collection = Y*: the collected amount is the job's amount to collect (as the old app),
  cheque if a cheque number was entered. The invoice copy is recorded as submitted (Submit DateTime).
- `rows_updated` semantics are kept: 1 = saved, 0 = job no longer exists / not yours (the app drops it).

## Testing before release

1. Build as usual (`./gradlew assembleDebug`). Set *API Base URL* in the login screen's settings dialog to
   the Odoo server, e.g. `https://erp.example.com/`.
2. Log in with a driver user created in Odoo (group *Driver*). Wrong password → "Invalid credentials";
   a user without the Driver group → "This user is not set up as a driver in Odoo."
3. Check: delivery list, deliver with cash / cheque, collection, RMA pick then deliver, delivered report,
   collected report, admin (Delivery Manager) user picker, offline save + background sync, logout.

The network layer was run against a live Odoo 17 with this module (30 checks: login, lists, deliver,
collect, RMA pick/deliver, retries, reports, manager, logout). The Android build itself (Room, UI) was
not compiled here; build and run it on a device.

## Known gaps

- If a token is revoked (logout elsewhere, user archived), list refresh shows the server error; the
  driver has to log out and in again.
- The app has no "failed delivery" button; failed visits are handled in Odoo by the office.
