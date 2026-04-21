package com.edurole.ibuy;

import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Bale;
import com.edurole.ibuy.Models.BaleDispatch;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.Models.Grower;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.InputType;
import com.edurole.ibuy.Models.Inspection;
import com.edurole.ibuy.Models.Question;
import com.edurole.ibuy.Models.RegisterRequest;
import com.edurole.ibuy.Models.RegisterResponse;
import com.edurole.ibuy.Models.ResponseData;
import com.edurole.ibuy.Models.User;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiInterface {
    // LOG IN
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("apilogin/login")
    Call<RegisterResponse> token(@Body RegisterRequest data);


    // VERIFY TOKEN
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/tokenverify")
    Call<ApiResponse> tokenVerify(@Header("Authorization") String token);

    // SEARCH GROWER
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/search")
    Call<ApiResponse> searchGrower(@Body User user, @Header("Authorization") String token);

    // LOGOUT will not be used
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("logout")
    Call<ApiResponse> logout(@Header("Authorization") String token);

    // USER REGISTER
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/register")
    Call<ResponseData<Grower>> register(@Body Grower userData, @Header("Authorization") String token);

    @POST("mobileapi/image")
    @Multipart
    Call<ResponseData> uploadImage(@Part MultipartBody.Part file, @Header("Authorization") String token);

    // UPDATE PROFILE
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/cropcreate")
    Call<ApiResponse> postCrop(@Body Crop data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/contractcreate")
    Call<ApiResponse> postContract(@Body Contract data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/postbank")
    Call<ApiResponse> postBank(@Body Bank data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/postinput")
    Call<ApiResponse> postInput(@Body Input data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/postbooking")
    Call<ApiResponse> postBooking(@Body FloorBooking data, @Header("Authorization") String token);
    // bale classification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/classification")
    Call<ApiResponse> baleClassify(@Body Bale data, @Header("Authorization") String token);

    // bale Re-classification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/reclassification")
    Call<ApiResponse> baleReclassify(@Body Bale data, @Header("Authorization") String token);

    // bale warehousereclassification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/warehousereclassification")
    Call<ApiResponse> baleWarehouseReclassify(@Body Bale data, @Header("Authorization") String token);

    // bale Arbitration
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/arbitration")
    Call<ApiResponse> baleArbitration(@Body Bale data, @Header("Authorization") String token);

    // bale ntrm check
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/ntrm-check")
    Call<ApiResponse> baleNtmr(@Body Bale data, @Header("Authorization") String token);

    // bale moisture check
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/moisture-check")
    Call<ApiResponse> baleMoisture(@Body Bale data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/postdispatch")
    Call<ApiResponse> postDispatch(@Body Dispatch data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/post-bale-dispatch")
    Call<ApiResponse> postBaleDispatch(@Body BaleDispatch data, @Header("Authorization") String token);

    // GET PROFILE -- use search route instead
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/profile")
    Call<ApiResponse> profile(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/clubs")
    Call<ApiResponse> getClubs(@Header("Authorization") String token);


    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/data")
    Call<ApiResponse> getData(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/grades")
    Call<ApiResponse> getGrades(@Query("bale") String bale, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/bookings")
    Call<ApiResponse> getBookings(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/dispatches")
    Call<ApiResponse> getDispatches(@Body Dispatch dispatch, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/baledispatches")
    Call<ApiResponse> getBaleDispatches(@Body Dispatch data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/inputtypes")
    Call<ResponseData<List<InputType>>> getInputTypes(@Header("Authorization") String token);


    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/questions")
    Call<ResponseData<List<Question>>> getQuestions(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/inspection")
    Call<ResponseData<Inspection>> postInspection(@Body Inspection inspection, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/post-bale-tag")
    Call<ApiResponse> postBaleTagRequest(@Body BaleTagsRequest data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/bale-tags")
    Call<ApiResponse> getBaleTagRequests(@Header("Authorization") String token);
}