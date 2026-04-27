package com.edurole.ibuy;

import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.QuotaData;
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
    @GET("v5/tokenverify")
    Call<ApiResponse> tokenVerify(@Header("Authorization") String token);

    // SEARCH GROWER
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/search")
    Call<ApiResponse> searchGrower(@Body User user, @Header("Authorization") String token);

    // LOGOUT will not be used
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("logout")
    Call<ApiResponse> logout(@Header("Authorization") String token);

    // USER REGISTER
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/register")
    Call<ResponseData<Grower>> register(@Body Grower userData, @Header("Authorization") String token);

    @POST("v5/image")
    @Multipart
    Call<ResponseData> uploadImage(@Part MultipartBody.Part file, @Header("Authorization") String token);

    // UPDATE PROFILE
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/cropcreate")
    Call<ApiResponse> postCrop(@Body Crop data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/contractcreate")
    Call<ApiResponse> postContract(@Body Contract data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/postbank")
    Call<ApiResponse> postBank(@Body Bank data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/postinput")
    Call<ApiResponse> postInput(@Body Input data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/postbooking")
    Call<ApiResponse> postBooking(@Body FloorBooking data, @Header("Authorization") String token);
    // bale classification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/classification")
    Call<ApiResponse> baleClassify(@Body Bale data, @Header("Authorization") String token);

    // bale Re-classification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/reclassification")
    Call<ApiResponse> baleReclassify(@Body Bale data, @Header("Authorization") String token);

    // bale whclassification
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/whclassification")
    Call<ApiResponse> baleWarehouseReclassify(@Body Bale data, @Header("Authorization") String token);

    // bale Arbitration
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/arbitration")
    Call<ApiResponse> baleArbitration(@Body Bale data, @Header("Authorization") String token);

    // bale ntrm check
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/ntrmcheck")
    Call<ApiResponse> baleNtmr(@Body Bale data, @Header("Authorization") String token);

    // bale moisture check
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/moisturecheck")
    Call<ApiResponse> baleMoisture(@Body Bale data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/postdispatch")
    Call<ApiResponse> postDispatch(@Body Dispatch data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/baledispatch")
    Call<ApiResponse> postBaleDispatch(@Body BaleDispatch data, @Header("Authorization") String token);

    // GET PROFILE -- use search route instead
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/profile")
    Call<ApiResponse> profile(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/clubs")
    Call<ApiResponse> getClubs(@Header("Authorization") String token);


    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/data")
    Call<ApiResponse> getData(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/grades")
    Call<ApiResponse> getGrades(@Query("bale") String bale, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/bookings")
    Call<ApiResponse> getBookings(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/dispatches")
    Call<ApiResponse> getDispatches(@Body Dispatch dispatch, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/baledispatches")
    Call<ApiResponse> getBaleDispatches(@Body Dispatch data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/inputtypes")
    Call<ResponseData<List<InputType>>> getInputTypes(@Header("Authorization") String token);


    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/questions")
    Call<ResponseData<List<Question>>> getQuestions(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/inspection")
    Call<ResponseData<Inspection>> postInspection(@Body Inspection inspection, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/postbaletag")
    Call<ApiResponse> postBaleTagRequest(@Body BaleTagsRequest data, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("v5/baletags")
    Call<ApiResponse> getBaleTagRequests(@Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("v5/quota")
    Call<ResponseData<QuotaData>> getQuota(@Body BaleTagsRequest body, @Header("Authorization") String token);
}