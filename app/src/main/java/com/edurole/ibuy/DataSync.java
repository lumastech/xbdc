package com.edurole.ibuy;

import android.content.Context;

import androidx.annotation.NonNull;

import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Contract_;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Crop_;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.User_;

import java.util.List;
import java.util.Objects;

import io.objectbox.Box;
import io.objectbox.BoxStore;
import io.objectbox.query.Query;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DataSync {

    Utility utility;
    Context context;

    List<User> growers;
    List<Crop> crops;
    List<Contract> contracts;
    private static BoxStore boxStore;
    Box<User> userBox;
    Box<Crop> cropBox;
    Box<Contract> contractBox;

    public DataSync(Context context) {
        this.context = context;
        this.utility = new Utility(context);
        ObjectBox.init(context);
    }

    public void syncData() {
        syncGrowers();
        syncCrops();
        syncContracts();
    }

    public void syncGrowers() {
        try {
            ObjectBox.init(context);
            boxStore = ObjectBox.get();
            userBox = boxStore.boxFor(User.class);
//            growers = userBox.getAll();

            Query<User> query = userBox.query(User_.sync_status.equal("Local")).build();
            growers = query.find();
            query.close();

            if (!growers.isEmpty()) {
                for (User usr : growers) {
                    registerUser(usr);
                }
            }
        } catch (Exception ignored) {}
    }

    public void syncCrops() {
        try {
            boxStore = ObjectBox.get();
            cropBox = boxStore.boxFor(Crop.class);
//            crops = cropBox.getAll();

            Query<Crop> query = cropBox.query(Crop_.sync_status.equal("Local")).build();
            crops = query.find();
            query.close();

            if (!crops.isEmpty()) {
                for (Crop cp : crops) {
                    postCrop(cp);
                }
            }
        } catch (Exception ignored) { }
    }

    public void syncContracts() {
        try {
            boxStore = ObjectBox.get();
            contractBox = boxStore.boxFor(Contract.class);
//            contracts = contractBox.getAll();
            Query<Contract> query = contractBox.query(Contract_.sync_status.equal("Local")).build();
            contracts = query.find();
            query.close();

            if (!contracts.isEmpty()) {
                for (Contract cp : contracts) {
                    postContract(cp);
                }
            }
        } catch (Exception ignored) {}
    }




    public void registerUser(User request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().register(request, utility.token());

            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {


                    if (response.isSuccessful()){
                        if (response.body() != null) {
                            request.sync_status = "Synced";  // Change sync status
                            userBox.put(request);  // Save updated user
                        }
//                        dialog.dismiss();
                    }

                    if (response.code() == 401){
                        utility.logout();
                    }

                    if (response.code() == 404){

                    }

                    if (response.code() == 400 || response.code() == 500){
                    }

                    if (response.code() == 403){

                    }

                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                }
            });
        } catch (Exception ignored) {

        }

    }

    public void postCrop(Crop request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postCrop(request, utility.token());

            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {


                    if (response.isSuccessful()){
                        if (response.body() != null) {
                            // on success, update local data status to online
                            request.sync_status = "Synced";  // Change sync status
                            cropBox.put(request);

                        }
//                        dialog.dismiss();
                    }

                    if (response.code() == 401){
                        utility.logout();
                    }

                    if (response.code() == 404){

                    }

                    if (response.code() == 400 || response.code() == 500){
                    }

                    if (response.code() == 403){

                    }

                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                }
            });
        } catch (Exception ignored) {

        }

    }

    public void postContract(Contract request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postContract(request, utility.token());

            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {


                    if (response.isSuccessful()){
                        if (response.body() != null) {
                            // on success, update local data status to online
                            request.sync_status = "Synced";  // Change sync status
                            contractBox.put(request);

                        }
//                        dialog.dismiss();
                    }

                    if (response.code() == 401){
                        utility.logout();
                    }

                    if (response.code() == 404){

                    }

                    if (response.code() == 400 || response.code() == 500){
                    }

                    if (response.code() == 403){

                    }

                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                }
            });
        } catch (Exception ignored) {

        }

    }

    // POST FILES
    public void fileUpload(){

    }
}
