package uae.synergia.delivery_techsys.data.remote;

import com.google.gson.JsonObject;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.QueryMap;

/**
 * Odoo 17 driver API (module driver_delivery, see its API.md). Base URL = the Odoo server,
 * e.g. https://erp.example.com/. Every answer is {"data": ...} or {"error": {"code", "message"}}.
 * The app does not use these directly: {@link OdooLegacyApi} turns them into the old row format.
 */
public interface ApiService {

    String BASE = "api/driver/v1/";

    /** Body {"login", "password", "device_name"} -> data {token, user{..., is_manager}}. No token needed. */
    @POST(BASE + "auth/login")
    Call<JsonObject> login(@Body JsonObject body);

    @POST(BASE + "auth/logout")
    Call<JsonObject> logout(@Body JsonObject body);

    /** Params: type, state, search, date, date_from, date_to, updated_since, detail, limit, offset, driver_id. */
    @GET(BASE + "jobs")
    Call<JsonObject> jobs(@QueryMap Map<String, String> params);

    @GET(BASE + "jobs/{id}")
    Call<JsonObject> job(@Path("id") long id);

    /** Optional pick-up leg: picked_from, picked_at, photo_url, signature_url, latitude, longitude. */
    @POST(BASE + "jobs/{id}/start")
    Call<JsonObject> startJob(@Path("id") long id, @Body JsonObject body);

    @POST(BASE + "jobs/{id}/complete")
    Call<JsonObject> completeJob(@Path("id") long id, @Body JsonObject body);

    @POST(BASE + "jobs/{id}/fail")
    Call<JsonObject> failJob(@Path("id") long id, @Body JsonObject body);

    @POST(BASE + "jobs/{id}/invoice-submitted")
    Call<JsonObject> invoiceSubmitted(@Path("id") long id, @Body JsonObject body);

    /** Params: date (yyyy-MM-dd), type, customer_code, detail. */
    @GET(BASE + "reports/completed")
    Call<JsonObject> completedReport(@QueryMap Map<String, String> params);

    @GET(BASE + "customers")
    Call<JsonObject> customers();

    /** Delivery managers only. */
    @GET(BASE + "drivers")
    Call<JsonObject> drivers();

    @GET(BASE + "dashboard")
    Call<JsonObject> dashboard();
}
