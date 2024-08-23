package com.edurole.tbz;

import android.provider.ContactsContract;

import com.edurole.tbz.Models.ApiResponse;
import com.edurole.tbz.Models.Crop;
import com.edurole.tbz.Models.RegisterRequest;
import com.edurole.tbz.Models.RegisterResponse;
import com.edurole.tbz.Models.User;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiInterface {
    // LOG IN
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("apilogin")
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
    Call<ApiResponse> register(@Body User userData, @Header("Authorization") String token);

    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/imageUpload")
    @Multipart
    Call<ApiResponse> uploadImage(@Part MultipartBody.Part profileImage, @Part MultipartBody.Part idImage, @Header("Authorization") String token);

    // UPDATE PROFILE
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @POST("mobileapi/cropcreate")
    Call<ApiResponse> cropUpdate(@Body Crop data, @Header("Authorization") String token);

    // GET PROFILE -- use search route instead
    @Headers({"Content-Type: application/json", "accept: application/json"})
    @GET("mobileapi/profile")
    Call<ApiResponse> profile(@Header("Authorization") String token);
}