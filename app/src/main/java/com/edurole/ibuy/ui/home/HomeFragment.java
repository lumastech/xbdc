package com.edurole.ibuy.ui.home;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.Api;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Bank_;
import com.edurole.ibuy.Models.Club;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Contract_;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Crop_;
import com.edurole.ibuy.Models.Grower;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.Input_;
import com.edurole.ibuy.Models.ResponseData;
import com.edurole.ibuy.Models.SortCode;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.User_;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import io.objectbox.query.Query;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    View growersBtn, bookingsBtn, baleWarehouseReclassifyBtn;
    View cropsSyncBtn, contractSyncBtn, banksSyncBtn, dispatchBtn, dispatchReceiveBtn;
//    View addBaleTagBtn, baleTagsBtn;
    TextView growerCount, bookingCount;
    TextView cropSyncCount, contractSyncCount, bankSyncCount, tvGrowerCount, tvLocalCount, appVersion;
    View moistureCheckBtn, ntrmCheckBtn, baleGradingBtn, baleArbitrationBtn;
    View addBookingBtn, registerBtn;

    Utility utility;
    Context context;
    DataSync dataSync;
    View rowOne, rowTwo;
    ProgressDialog dialog;
    private Button refreshBtn;
    private NavListener listener;
    private TextView fileCount;
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);

        growersBtn = view.findViewById(R.id.growers);

        bookingsBtn = view.findViewById(R.id.bookings_icon);
        baleWarehouseReclassifyBtn = view.findViewById(R.id.warehouse_reclassification_btn);
        addBookingBtn = view.findViewById(R.id.add_booking_icon);

        cropsSyncBtn = view.findViewById(R.id.crops_sync);
        contractSyncBtn = view.findViewById(R.id.contracts_sync);
        banksSyncBtn = view.findViewById(R.id.banks_sync);
        dispatchBtn = view.findViewById(R.id.dispatch_btn);
        dispatchReceiveBtn = view.findViewById(R.id.dispatch_receive_btn);
//        addBaleTagBtn = view.findViewById(R.id.add_bale_tag);
//        baleTagsBtn = view.findViewById(R.id.bale_tags_btn);
        rowOne = view.findViewById(R.id.row_one);
        rowTwo = view.findViewById(R.id.row_two);

        tvGrowerCount = view.findViewById(R.id.tv_grower_count);
        tvLocalCount = view.findViewById(R.id.tv_local_grower_count);
        appVersion = view.findViewById(R.id.app_version);
        refreshBtn = view.findViewById(R.id.btn_refresh);
        fileCount = view.findViewById(R.id.file_count);


//        fileCount.setText("Pending Files: "+dataSync.fileCount());

        fileCount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listener != null){
                    listener.onNavigate(R.id.nav_files);
                }
            }
        });


        // get app version
        String packageName = context.getPackageName(); // This gets your app's package name
        PackageInfo packageInfo = null;
        try {
            PackageManager pm = context.getPackageManager();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageInfo = pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
            } else {
                packageInfo = pm.getPackageInfo(packageName, 0);
            }
            appVersion.setText("V"+ packageInfo.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }




        /*
         *  statistics tet views
         */
        growerCount = view.findViewById(R.id.grower_count);
        registerBtn = view.findViewById(R.id.add_grower);

        cropSyncCount = view.findViewById(R.id.crop_count_sync);
        contractSyncCount = view.findViewById(R.id.contract_count_sync);
        bankSyncCount = view.findViewById(R.id.bank_count_sync);
        bookingCount = view.findViewById(R.id.floor_booking_count);

        moistureCheckBtn = view.findViewById(R.id.moisture_check_btn);
        ntrmCheckBtn = view.findViewById(R.id.ntrm_check_btn);
        baleGradingBtn = view.findViewById(R.id.bale_grading_btn);
        baleArbitrationBtn = view.findViewById(R.id.bale_arbitration_btn);

        List<String> allowRoles = Arrays.asList(getResources().getStringArray(R.array.allow_roles));

        if (allowRoles.contains(utility.readFile("role"))){
            rowOne.setVisibility(View.VISIBLE);
            rowTwo.setVisibility(View.VISIBLE);
            rowOne.setVisibility(View.VISIBLE);
            rowTwo.setVisibility(View.VISIBLE);
        } else {
            rowOne.setVisibility(View.GONE);
            rowTwo.setVisibility(View.GONE);
        }

        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                refresh();
            }
        });

        setViews();

        TextView role = view.findViewById(R.id.user_role);
        TextView uname = view.findViewById(R.id.username);
        ImageView dpImage = view.findViewById(R.id.dp_image);

        uname.setText(utility.readFile("username"));
        role.setText(utility.readFile("role"));
        String initial =  (utility.readFile("username") != null && !utility.readFile("username").isEmpty())? utility.readFile("username").replace(" ", "+") : "User Name".replace(" ", "+");
        initial = initial.replace("++", "+");
        Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(dpImage);

        /*
        local data btn
         */

        growersBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onNavigate(R.id.nav_growers);
                }
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onNavigate(R.id.nav_register);
                }
            }
        });

        baleWarehouseReclassifyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onNavigate(R.id.nav_bale_warehouse_reclassify);
                }
            }
        });


        dispatchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    Utility.DISPATCH_MODE = "Dispatch";
                    listener.onNavigate(R.id.nav_dispatch);
                }
            }
        });

        dispatchReceiveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    Utility.DISPATCH_MODE = "receiving";
                    listener.onNavigate(R.id.nav_dispatch);
                }
            }
        });

        moistureCheckBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onNavigate(R.id.nav_moisture_check);
                }
            }
        });

        ntrmCheckBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onNavigate(R.id.nav_ntrm_check);
                }
            }
        });

        baleGradingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onNavigate(R.id.nav_bale_grading);
                }
            }
        });

        baleArbitrationBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNavigate(R.id.nav_arbitration);
                }
            }
        });

        bookingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNavigate(R.id.nav_bookings);
                }
            }
        });
        addBookingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNavigate(R.id.nav_add_booking);
                }
            }
        });

//        addBaleTagBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (listener != null) {
//                    listener.onNavigate(R.id.nav_add_bale_tag);
//                }
//            }
//        });
//
//        baleTagsBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (listener != null) {
//                    listener.onNavigate(R.id.nav_bale_tags);
//                }
//            }
//        });
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            listener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    private void setViews(){
        growerCount.setText(String.valueOf(dataSync.countGrowers(null)));
        cropSyncCount.setText(String.valueOf(dataSync.countCrops("Synced")));
        contractSyncCount.setText(String.valueOf(dataSync.countContracts("Synced")));
        bankSyncCount.setText(String.valueOf(dataSync.countBanks("Synced")));
        tvGrowerCount.setText(String.valueOf(dataSync.countGrowers(null)));
        tvLocalCount.setText(String.valueOf(dataSync.countGrowers("Local")));
    }

    private  void refresh(){
        syncGrowers();
        dataSync.syncInputType();
        dataSync.syncGrades();
        dataSync.fileUpload();
        dataSync.syncQuestions();
        dataSync.syncInspections();
    }

    public void syncGrowers() {
        try {
            ConnectivityManager cm = getSystemService(context, ConnectivityManager.class);
            assert cm != null;
            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                Query<User> query = dataSync.userBox.query(User_.sync_status.equal("Local")).build();
                User grower = query.findFirst();
                query.close();

                if (grower != null) {
                    registerUser(grower);
                    setViews();
                }else {
                    getData();
                    setViews();
                }
            }
        } catch (Exception ignored) {}
    }

    public void registerUser(User request){
        try {
            showProgress("Uploading Data", "Uploading grower data to server. Please wait...");
            Grower grower = new Grower(request);
            grower.contracts = dataSync.getContracts(request.nrc);
            grower.inputs = dataSync.getInput(request.nrc);
            grower.banks = dataSync.getBank(request.nrc);
            grower.crops = dataSync.getAllCrops(request.nrc);
            grower.inspections = dataSync.getInspections(request.nrc);

            Call<ResponseData<Grower>> ticketResponseCall = Api.apiCall().register(grower, utility.token());

            ticketResponseCall.enqueue(new Callback<ResponseData<Grower>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<Grower>> call, @NonNull Response<ResponseData<Grower>> response) {
                    hideProgressBar();
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().message, "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            if(response.body().errors != null && !response.body().errors.isEmpty()) {
                                if (!response.body().errors.contains("Contract")) {
                                    for (Contract c: grower.contracts){
                                        c.sync_status = "Synced";
                                        dataSync.contractBox.put(c);
                                    }
                                }

                                if (!response.body().errors.contains("Input")) {
                                    for (Input i: grower.inputs){
                                        i.sync_status = "Synced";
                                        dataSync.inputBox.put(i);
                                    }
                                }

                                if (!response.body().errors.contains("Crop")) {
                                    for (Crop c: grower.crops){
                                        c.sync_status = "Synced";
                                        dataSync.cropBox.put(c);
                                    }
                                }

                                if (!response.body().errors.contains("Bank")) {
                                    if (grower.banks != null){
                                        grower.banks.sync_status = "Synced";
                                        dataSync.bankBox.put(grower.banks);
                                    }
                                }
                            } else {
                                String s = "Synced";
                                // on success, update local data status to online
                                request.sync_status = s;  // Update sync status
                                dataSync.userBox.put(request);  // Save updated user

                                for (Contract c: grower.contracts){
                                    c.sync_status = s;
                                    dataSync.contractBox.put(c);
                                }

                                for (Input i: grower.inputs){
                                    i.sync_status = s;
                                    dataSync.inputBox.put(i);
                                }

                                for (Crop c: grower.crops){
                                    c.sync_status = s;
                                    dataSync.cropBox.put(c);
                                }

                                if (grower.banks != null){
                                    grower.banks.sync_status = s;
                                    dataSync.bankBox.put(grower.banks);
                                }
                            }
                            syncGrowers();
                            setViews();
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData<Grower>> call, @NonNull Throwable t) {
                    hideProgressBar();
                    utility.dialog(t.getMessage());
                }
            });
        } catch (Exception e) {
            hideProgressBar();
            utility.dialog(e.getMessage());
        }
    }

    public void getData(){
        try {
            showProgress("Getting data...", "Now let's get fresh data from server...");
            Call<ApiResponse> ticketResponseCall2 = Api.apiCall().getData(utility.token());
            ticketResponseCall2.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    hideProgressBar();
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }

                        // update local crops
                        if (response.body() != null && response.body().getCrops() !=null && !response.body().getCrops().isEmpty()){
                            try {
                                Query<Crop> query = dataSync.cropBox.query(Crop_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}
                            for (Crop crop: response.body().getCrops()){
                                crop.sync_status = "Synced";
                                dataSync.putData(crop);
                            }
                        }

                        //update local Contracts
                        if (response.body() != null && response.body().getContracts() !=null && !response.body().getContracts().isEmpty()){
                            try {
                                Query<Contract> query = dataSync.contractBox.query(Contract_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Contract contract: response.body().getContracts()){
                                contract.sync_status = "Synced";
                                dataSync.putData(contract);
                            }
                        }

                        //update local banks
                        if (response.body() != null && response.body().getBanks() !=null && !response.body().getBanks().isEmpty()){
                            try {
                                Query<Bank> query = dataSync.bankBox.query(Bank_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Bank bank: response.body().getBanks()){
                                bank.sync_status = "Synced";
                                dataSync.putData(bank);
                            }
                        }

                        //update local inputs
                        if (response.body() != null && response.body().getInputs() !=null && !response.body().getInputs().isEmpty()){
                            try {
                                Query<Input> query = dataSync.inputBox.query(Input_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Input input: response.body().getInputs()){
                                input.sync_status = "Synced";
                                dataSync.putData(input);
                            }
                        }

                        //update local inputs
                        if (response.body() != null && response.body().sortCodes !=null && !response.body().sortCodes.isEmpty()){
                            dataSync.sortCodeBox.removeAll(); // remove all Banks local data so that we don't have duplicates
                            for (SortCode code: response.body().sortCodes){
                                dataSync.putData(code);
                            }
                        }

                        if (response.body() != null && response.body().getClubs() !=null && !response.body().getClubs().isEmpty()) {
                            dataSync.clubBox.removeAll();
                            for (Club club: response.body().getClubs()){
                                dataSync.putData(club);
                            }
                        }

                        if (response.body() != null && response.body().getGrowers() !=null && !response.body().getGrowers().isEmpty()) {
                            try {
                                Query<User> query = dataSync.userBox.query(User_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Grower grower: response.body().getGrowers()){
                                User query = dataSync.userBox.query(User_.nrc.equal(grower.GovernmentID)).build().findFirst();
                                if (query == null) {  // Skill local data pending update.
                                    User user = new User(grower);
                                    user.sync_status = "Synced";
                                    dataSync.putData(user);
                                }
                            }
                        }
                    }
                    setViews();
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                    utility.dialog(t.getMessage());
                }
            });
        } catch (Exception e) {
            hideProgressBar();
            utility.dialog(e.getMessage());
        }
    }

    public void showProgress(String title,String message) {
        dialog = ProgressDialog.show(context, title,message, true);
    }

    public void hideProgressBar(){
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}