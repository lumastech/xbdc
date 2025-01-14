package com.edurole.ibuy;

import static android.provider.CalendarContract.Reminders.query;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;

import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Contract_;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Crop_;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.User_;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.edurole.ibuy.databinding.ActivityMainBinding;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.objectbox.Box;
import io.objectbox.BoxStore;
import io.objectbox.Property;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements NavListener {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    NavController navController;
    Utility utility;
    Context context;

    List<User> growers;
    List<Crop> crops;
    List<Contract> contracts;
    private static BoxStore boxStore;
    Box<User> userBox;
    Box<Crop> cropBox;
    Box<Contract> contractBox;
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        context = getApplicationContext();
        utility = new Utility(context);

        ObjectBox.init(context);

        setSupportActionBar(binding.appBarMain.toolbar);
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_register, R.id.nav_update, R.id.nav_contract, R.id.nav_growers)
                .setOpenableLayout(drawer)
                .build();
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        syncData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    public void onButtonClicked(int id) {
        navController.navigate(id);
    }

    // should be call in background
//    public void synData() {
//        executorService.execute(() -> {
//
//            // Background thread for querying and updating database
//            ConnectivityManager cm = getSystemService(ConnectivityManager.class);
//            assert cm != null;
//            // check for network
//            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnectedOrConnecting()){
//                if (getGrowers()){
//                    for (User usr: growers){
//                        registerUser(usr);
//                    }
//                }
//
//                // sync crops
//                if (getCrops()){
//                    for (Crop cp: crops){
//                        postCrop(cp);
//                    }
//                }
//
//                // sync crops
//
//                if (getContracts()){
//                    for (Contract cp: contracts){
//                        postContract(cp);
//                    }
//                }
//            }else {
//                Log.e("loke", "wewewe");
//            }
//        });
//
//    }

    public void syncData() {
        syncGrowers();
        syncCrops();
        syncContracts();
    }

    private void syncGrowers() {
        if (getGrowers()) {
            for (User usr : growers) {
                registerUser(usr);
            }
        }
    }

    private void syncCrops() {
        if (getCrops()) {
            for (Crop cp : crops) {
                postCrop(cp);
            }
        }
    }

    private void syncContracts() {
        if (getContracts()) {
            for (Contract cp : contracts) {
                postContract(cp);
            }
        }
    }



    // get from local json database
    public boolean getGrowers(){
        boolean pass = true;
        ObjectBox.init(context);
        boxStore = ObjectBox.get();
        userBox = boxStore.boxFor(User.class);
        growers = userBox.getAll();
//        growers = userBox.query().equal(User_.sync_status, "Local".getBytes()).build().find();
        if (growers.isEmpty()) pass=false;
        return  pass;
    }
    public boolean getCrops(){
        boolean pass = true;
        boxStore = ObjectBox.get();
        cropBox = boxStore.boxFor(Crop.class);
        crops = cropBox.getAll();
//        crops = cropBox.query().equal(Crop_.sync_status, "Local".getBytes()).build().find();
        if (crops.isEmpty()) pass=false;
        return  pass;
    }
    public boolean getContracts(){
        boolean pass = true;
        boxStore = ObjectBox.get();
        contractBox = boxStore.boxFor(Contract.class);
        contracts = contractBox.getAll();
//        contracts = contractBox.query().equal(Contract_.sync_status, "Local".getBytes()).build().find();
        if (contracts.isEmpty()) pass=false;
        return  pass;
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
}