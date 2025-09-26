package com.edurole.ibuy;

import static androidx.core.content.ContextCompat.getSystemService;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;

import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Bank_;
import com.edurole.ibuy.Models.Club;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Contract_;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Crop_;
import com.edurole.ibuy.Models.Grade;
import com.edurole.ibuy.Models.Grower;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.InputType;
import com.edurole.ibuy.Models.Input_;
import com.edurole.ibuy.Models.Inspection;
import com.edurole.ibuy.Models.Inspection_;
import com.edurole.ibuy.Models.ResponseData;
import com.edurole.ibuy.Models.SortCode;
import com.edurole.ibuy.Models.SortCode_;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.User_;

import java.io.File;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.objectbox.Box;
import io.objectbox.BoxStore;
import io.objectbox.query.Query;
import io.objectbox.query.QueryBuilder;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DataSync {

    Utility utility;
    Context context;

    List<User> growers;
    List<Crop> crops;
    List<Contract> contracts;
    List<Bank> banks;
    List<InputType> inputTypesList;
    List<Input> inputs;
    private static BoxStore boxStore;
    Box<User> userBox;
    Box<Crop> cropBox;
    Box<Contract> contractBox;
    Box<Club> clubBox;
    Box<Bank> bankBox;
    Box<Input> inputBox;
    Box<Grade> gradeBox;
    Box<InputType> inputTypeBox;
    Box<SortCode> sortCodeBox;
    Box<Inspection> inspectionBox;

    public void refresh() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        assert cm != null;
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            utility.progressBar(true);
            syncGrowers();
            syncClubs();
            getData();
//            syncInputType();
            syncGrades();
            fileUpload();
            utility.progressBar(false);
        }else {
//            utility.dialog("You have no internet connection!");
        }
    }

    public void syncData() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        assert cm != null;
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            syncGrowers();
            if (clubBox.isEmpty()) {
                syncClubs();
            }
//            if (inputTypeBox.isEmpty()) {
//                syncInputType();
//            }

            if (gradeBox.isEmpty()) {
                syncGrades();
            }

            if (userBox.isEmpty()) {
                getData();
            }
            fileUpload();
        }
    }

    // CONSTRUCTOR
    public DataSync(Context context) {
        this.context = context;
        this.utility = new Utility(context);
        ObjectBox.init(context);
        boxStore = ObjectBox.get();

        // boxes
        userBox = boxStore.boxFor(User.class);
        cropBox = boxStore.boxFor(Crop.class);
        contractBox = boxStore.boxFor(Contract.class);
        clubBox = boxStore.boxFor(Club.class);
        bankBox = boxStore.boxFor(Bank.class);
        inputBox = boxStore.boxFor(Input.class);
        gradeBox = boxStore.boxFor(Grade.class);
        inputTypeBox = boxStore.boxFor(InputType.class);
        sortCodeBox = boxStore.boxFor(SortCode.class);
        inspectionBox = boxStore.boxFor(Inspection.class);
    }

    public void syncGrowers() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
            assert cm != null;
            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                Query<User> query = userBox.query(User_.sync_status.equal("Local")).build();
                growers = query.find();
                query.close();

                if (!growers.isEmpty()) {
                    for (User usr : growers) {
                        registerUser(usr);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    public void syncCrops() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
            assert cm != null;
            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                Query<Crop> query = cropBox.query(Crop_.sync_status.equal("Local")).build();
                crops = query.find();
                query.close();

                if (!crops.isEmpty()) {
                    for (Crop cp : crops) {
                        postCrop(cp);
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    public void syncContracts() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
            assert cm != null;
            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                Query<Contract> query = contractBox.query(Contract_.sync_status.equal("Local")).build();
                contracts = query.find();
                query.close();

                if (!contracts.isEmpty()) {
                    for (Contract cp : contracts) {
                        postContract(cp);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    public void registerUser(User request){
        try {
            Grower grower = new Grower(request);
            grower.contracts = getContracts(request.nrc);
            grower.inputs = getInput(request.nrc);
            grower.banks = getBank(request.nrc);
            grower.crops = getAllCrops(request.nrc);
            grower.inspections = getInspections(request.nrc);

            Call<ResponseData<Grower>> ticketResponseCall = Api.apiCall().register(grower, utility.token());

            ticketResponseCall.enqueue(new Callback<ResponseData<Grower>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<Grower>> call, @NonNull Response<ResponseData<Grower>> response) {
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
                                        contractBox.put(c);
                                    }
                                }

                                if (!response.body().errors.contains("Input")) {
                                    for (Input i: grower.inputs){
                                        i.sync_status = "Synced";
                                        inputBox.put(i);
                                    }
                                }

                                if (!response.body().errors.contains("Crop")) {
                                    for (Crop c: grower.crops){
                                        c.sync_status = "Synced";
                                        cropBox.put(c);
                                    }
                                }

                                if (!response.body().errors.contains("Bank")) {
                                    if (grower.banks != null){
                                        grower.banks.sync_status = "Synced";
                                        bankBox.put(grower.banks);
                                    }
                                }
                            } else {
                                String s = "Synced";
//                                if (response.body().success){
//                                    s = response.body().message;
//                                }
                                // on success, update local data status to online
                                request.sync_status = s;  // Update sync status
                                userBox.put(request);  // Save updated user

                                for (Contract c: grower.contracts){
                                    c.sync_status = s;
                                    contractBox.put(c);
                                }

                                for (Input i: grower.inputs){
                                    i.sync_status = s;
                                    inputBox.put(i);
                                }

                                for (Crop c: grower.crops){
                                    c.sync_status = s;
                                    cropBox.put(c);
                                }

                                if (grower.banks != null){
                                    grower.banks.sync_status = s;
                                    bankBox.put(grower.banks);
                                }
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData<Grower>> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void postCrop(Crop request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postCrop(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            String s = "Synced";
                            if (response.body().getStatus() != null){
                                s = response.body().getStatus();
                            }
                            // on success, update local data status to online
                            request.sync_status = s;  // Update sync status
                            cropBox.put(request);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void postContract(Contract request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postContract(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            String s = "Synced";
                            if (response.body().getStatus() != null){
                                s = response.body().getStatus();
                            }
                            // on success, update local data status to online
                            request.sync_status = s;  // Update sync status
                            contractBox.put(request);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void postBank(Bank request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postBank(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            String s = "Synced";
                            if (response.body().getStatus() != null){
                                s = response.body().getStatus();
                            }
                            // on success, update local data status to online
                            request.sync_status = s;  // Update sync status
                            bankBox.put(request);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void postInput(Input request){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postInput(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            String s = "Synced";
                            if (response.body().getStatus() != null){
                                s = response.body().getStatus();
                            }
                            // on success, update local data status to online
                            request.sync_status = s;  // Update sync status
                            inputBox.put(request);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    // POST FILES
    public void fileUpload(){
        try {
            File appDir = new File(context.getFilesDir().toURI());

            if (!appDir.exists() || !appDir.isDirectory()) {
                utility.showToast("Directory not found");
                return;
            }

            File[] jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));
            if (jpgFiles == null || jpgFiles.length == 0) {
                return;
            }

            for (File file : jpgFiles) {
                MultipartBody.Part imagePart = prepareFilePart(file);

                Call<ResponseData> call = Api.apiCall().uploadImage(imagePart, utility.token());
                call.enqueue(new Callback<ResponseData>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseData> call, @NonNull Response<ResponseData> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().success) {
                            utility.showToast("Uploaded: " + file.getName());
                            file.delete();
                        } else {
                            utility.showToast("Upload failed: " + file.getName());
                            if (response.code() == 401) utility.logout();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseData> call, @NonNull Throwable t) {
                        utility.showToast("Error uploading " + file.getName() + ": " + t.getMessage());
                    }
                });
            }

        } catch (Exception e) {
            utility.showToast("Error: " + e.getMessage());
        }
    }

    private MultipartBody.Part prepareFilePart(File file) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        return MultipartBody.Part.createFormData("image", file.getName(), requestFile);
    }

    public List<User> getGrowers(String filter) {
        List<User> list = new ArrayList<>();
        Query<User> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");

                query = userBox.query(
                        User_.nrc.equal(nrc)
                                .or(User_.uid.equal(filter))
                                .or(User_.Name.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(User_.FirstName.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(User_.Surname.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(User_.MiddleName.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(User_.sync_status.equal(filter))
                                .or(User_.Phone.equal(filter))
                                .or(User_.updated.equal(filter))
                ).build();
                list = query.find();
                query.close();
            }else {
                list = userBox.getAll();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    // get all crops
    public List<Crop> getAllCrops(String filter){
        List<Crop> list = new ArrayList<>();
        Query<Crop> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");
                query = cropBox.query(
                        Crop_.nrc.equal(nrc)
                                .or(Crop_.UID.equal(filter))
                                .or(Crop_.Crop.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Crop_.Hectarage.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Crop_.Variety.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Crop_.Season.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Crop_.RegistrationDate.contains(filter))
                ).build();

            } else {
                query = cropBox.query(Crop_.sync_status.equal("Local")).build();
            }
            assert query != null;
            list = query.find();
            query.close();
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    // GET ALL INSPECTIONS
    public List<Inspection> getInspections(String filter){
        List<Inspection> list = new ArrayList<>();
        Query<Inspection> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");
                query = inspectionBox.query(
                        Inspection_.nrc.equal(nrc)
                                .or(Inspection_.InspectionDate.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Inspection_.Hectarage.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Inspection_.Stage.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Inspection_.Crop.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                ).build();
                list = query.find();
                query.close();

            } else {
                list = inspectionBox.getAll();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    public List<Contract> getContracts(String filter){
        List<Contract> list = new ArrayList<>();
        Query<Contract> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");
                query = contractBox.query(
                        Contract_.nrc.equal(nrc)
                                .or(Contract_.GrowerID.equal(filter))
                                .or(Contract_.Crop.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.Hectarage.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.tbznumber.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.Season.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.tpin.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.Status.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Contract_.CreatedAt.contains(filter))
                ).build();

            } else {
                query = contractBox.query(Contract_.sync_status.equal("Local")).build();
            }
            assert query != null;
            list = query.find();
            query.close();
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    public List<Input> getInput(String filter) {
        List<Input> list = new ArrayList<>();
        Query<Input> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");
                query = inputBox.query(
                        Input_.nrc.equal(nrc)
                                .or(Input_.GrowerID.equal(filter))
                                .or(Input_.InputName.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Input_.Season.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Input_.Unit.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Input_.Status.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Input_.DateAssigned.contains(filter))
                ).build();

            } else {
                query = inputBox.query(Input_.sync_status.equal("Local")).build();
            }

            list = query.find();
            query.close();
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    public Input getInputByName(String nrcFilter, String filter) {
        Input list = new Input();
        Query<Input> query = null;
        try {
            if (filter != null && !filter.isEmpty() && nrcFilter != null && !nrcFilter.isEmpty()) {
                String nrc = nrcFilter.replace("/", "-");
                query = inputBox.query(
                        Input_.nrc.equal(nrc).and(Input_.InputName.equal(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                ).build();

                list = query.findFirst();
                query.close();
            }else {
                list = new Input();
            }

        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
            list = new Input();
        }
        return list;
    }

    public Input validateInput(String item) {
        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }

        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        Input list = null;
        Query<Input> query = null;
        try {
            String nrc = item.replace("/", "-");
            query = inputBox.query(
                    Input_.nrc.equal(nrc).or(Input_.nrc.equal(item).or(Input_.GrowerID.equal(item).and(Input_.Season.equal(curreYear))))
            ).build();

            list = query.findFirst();
            query.close();

        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return list;
    }

    public void removeInput(String filter) {
        Query<Input> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                String nrc = filter.replace("/", "-");
                query = inputBox.query(
                        Input_.nrc.equal(nrc)
                ).build();
                query.remove();
                query.close();
            }

        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
    }

    public ArrayList<CharSequence> getClubs(){
        List<Club> list = new ArrayList<>();
        ArrayList<CharSequence> s = new ArrayList<>();
        list = clubBox.getAll();
        if (!list.isEmpty()){
            for (Club c: list){
                s.add(c.Name);
            }
        }
        return s;
    }

    public ArrayList<String> getInputTypes(){
        List<InputType> list = new ArrayList<>();
        ArrayList<String> s = new ArrayList<>();
        list = inputTypeBox.getAll();
        if (!list.isEmpty()){
            for (InputType c: list){
                s.add(c.InventoryName);
            }
        }
        return s;
    }

    public List<InputType> getInventory(){
        List<InputType> list = new ArrayList<>();
        List<InputType> s = new ArrayList<>();
        list = inputTypeBox.getAll();
        return list;
    }

    // store user
    public void putData(User item){

        String qr = "";
        if (item.uid != null){
            qr = item.uid;
        }else {
            qr = item.nrc;
        }

        Crop crop = getCrop(qr);
        Contract contract = getContract(qr);
        Bank bank = getBank(qr);

        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        if ((crop != null && crop.Season != null && crop.Season.equals(curreYear))
                && (contract != null && contract.Season != null && contract.Season.equals(curreYear))
                && (bank != null)
                && validateInput(qr) != null) {
            item.updated = curreYear;
        }else {
            item.updated = "0";
        }
        userBox.put(item);
        if (item.sync_status.equals("Local")){
            this.syncGrowers();
        }
    }

    // store Contract
    public void putData(Contract item){
        contractBox.put(item);
    }

    // store crop
    public void putData(Crop item){
        cropBox.put(item);
    }

    public void putData(Bank item) {
        bankBox.put(item);
    }

    public void putData(Club item){
        clubBox.put(item);
    }

    public void putData(Input item) {
        inputBox.put(item);
    }

    public void putData(Grade item) {
        gradeBox.put(item);
    }

    public void putData(InputType item) {
        inputTypeBox.put(item);
    }

    public void putData(SortCode item) {
        sortCodeBox.put(item);
    }

    public void putData(Inspection item) {
        inspectionBox.put(item);
    }


    public void syncClubs(){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().getClubs(utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null && response.body().getClubs() != null && !response.body().getClubs().isEmpty()) {
                            clubBox.removeAll();
                            for (Club club: response.body().getClubs()){
                                putData(club);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void syncGrades(){
        try {
            Call<ApiResponse> ticketResponseCall = Api.apiCall().getGrades(null, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null && response.body().getGrades() !=null && !response.body().getGrades().isEmpty()) {
                            gradeBox.removeAll();
                            for (Grade grade: response.body().getGrades()){
                                putData(grade);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void syncInputType(){
        try {
            Call<ResponseData<List<InputType>>> ticketResponseCall = Api.apiCall().getInputTypes(utility.token());
            ticketResponseCall.enqueue(new Callback<ResponseData<List<InputType>>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<List<InputType>>> call, @NonNull Response<ResponseData<List<InputType>>> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().message, "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null && response.body().data !=null && !response.body().data.isEmpty()) {
                            inputTypeBox.removeAll();
                            for (InputType item: response.body().data){
                                putData(item);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData<List<InputType>>> call, @NonNull Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    public void getData(){
        try {
            Call<ApiResponse> ticketResponseCall2 = Api.apiCall().getData(utility.token());
            ticketResponseCall2.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }


                        // update local crops
                        if (response.body() != null && response.body().getCrops() !=null && !response.body().getCrops().isEmpty()){
                            // cropBox.removeAll(); // remove all Crop local data so that we don't have duplicates
                            try {
                                Query<Crop> query = cropBox.query(Crop_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}
                            for (Crop crop: response.body().getCrops()){
                                crop.sync_status = "Synced";
                                putData(crop);
                            }
                        }

                        //update local Contracts
                        if (response.body() != null && response.body().getContracts() !=null && !response.body().getContracts().isEmpty()){
                            // contractBox.removeAll(); // remove all Contracts local data so that we don't have duplicates
                            try {
                                Query<Contract> query = contractBox.query(Contract_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Contract contract: response.body().getContracts()){
                                contract.sync_status = "Synced";
                                putData(contract);
                            }
                        }

                        //update local banks
                        if (response.body() != null && response.body().getBanks() !=null && !response.body().getBanks().isEmpty()){
                            // bankBox.removeAll(); // remove all Banks local data so that we don't have duplicates
                            try {
                                Query<Bank> query = bankBox.query(Bank_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Bank bank: response.body().getBanks()){
                                bank.sync_status = "Synced";
                                putData(bank);
                            }
                        }

                        //update local inputs
                        if (response.body() != null && response.body().getInputs() !=null && !response.body().getInputs().isEmpty()){
                            // inputBox.removeAll(); // remove all Banks local data so that we don't have duplicates
                            try {
                                Query<Input> query = inputBox.query(Input_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Input input: response.body().getInputs()){
                                input.sync_status = "Synced";
                                putData(input);
                            }
                        }

                        //update local inputs
                        if (response.body() != null && response.body().sortCodes !=null && !response.body().sortCodes.isEmpty()){
                             sortCodeBox.removeAll(); // remove all Banks local data so that we don't have duplicates
                            for (SortCode code: response.body().sortCodes){
                                putData(code);
                            }
                        }

                        if (response.body() != null && response.body().getClubs() !=null && !response.body().getClubs().isEmpty()) {
                            clubBox.removeAll();
                            for (Club club: response.body().getClubs()){
                                putData(club);
                            }
                        }

                        if (response.body() != null && response.body().getGrowers() !=null && !response.body().getGrowers().isEmpty()) {
                            // userBox.removeAll(); // remove all growers local data so that we don't have duplicates
                            try {
                                Query<User> query = userBox.query(User_.sync_status.equal("Synced")).build();
                                query.remove();
                                query.close();
                            } catch (Exception ignored){}

                            for (Grower grower: response.body().getGrowers()){
                                User query = userBox.query(User_.nrc.equal(grower.GovernmentID)).build().findFirst();
                                if (query == null) {  // Skill local data pending update.
                                    User user = new User(grower);
                                    user.sync_status = "Synced";
                                    putData(user);
                                }
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        } catch (Exception ed) {
            throw new RuntimeException(ed);
        }
    }

    public ArrayList<String> getGrades(){
        return utility.gradeToList(gradeBox.getAll());
    }


    // ge grade price

    public User getuser(String userid) {
        User user = null;
        try {
            userid = userid.replace("/", "-");
            // Convert userId to long
            long userIdLong = Long.parseLong(userid);

            // Query for the user with the specified ID
            Query<User> query = userBox.query(User_.id.equal(userIdLong).or(User_.nrc.equal(userid)).or(User_.uid.equal(userid))).build();
            List<User> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                user = results.get(0);  // Get the first result
                Log.d("DB", "User found: " + user.getFirstName());
            } else {
                Log.d("DB", "No user found with ID: " + userid);
            }
        } catch (NumberFormatException e) {
            Log.e("DB", "Invalid user ID: " + userid, e);
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }

        return user;
    }

    public Crop getCrop(String item) {

        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }

        Crop res = null;
        try {
            String nrc = item.replace("/", "-");
            // Query for the Crop with the specified ID
            Query<Crop> query = cropBox.query(Crop_.nrc.equal(item).or(Crop_.nrc.equal(nrc)).or(Crop_.UID.equal(item))).build();
            List<Crop> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                res = results.get(0);  // Get the first result
                Log.d("DB", "Crop found: "+item);
            } else {
                Log.d("DB", "No Crop found with ID: "+item);
            }
        } catch (NumberFormatException e) {
            Log.e("DB", "Invalid Crop ID: " + item, e);
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }

        return res;
    }

    public Contract getContract(String item) {

        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }

        Contract res = null;
        try {
            String nrc = item.replace("/", "-");
            // Query for the Contract with the specified ID
            Query<Contract> query = contractBox.query(Contract_.nrc.equal(item).or(Contract_.nrc.equal(nrc)).or(Contract_.GrowerID.equal(item))).build();
            List<Contract> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                res = results.get(0);  // Get the first result
                Log.d("DB", "Contract found: "+item);
            } else {
                Log.d("DB", "No Contract found with ID: "+item);
            }
        } catch (NumberFormatException e) {
            Log.e("DB", "Invalid Contract ID: " + item, e);
        } catch (Exception e) {
            Log.e("DB", "Error querying Contract", e);
        }

        return res;
    }

    public Bank getBank(String item) {
        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }


        Bank res = null;
        try {
            String nrc = item.replace("/", "-");
            // Query for the bank with the specified ID
            Query<Bank> query = bankBox.query(Bank_.GrowerID.equal(item).or(Bank_.nrc.equal(item)).or(Bank_.nrc.equal(nrc))).build();
            List<Bank> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                res = results.get(0);  // Get the first result
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying Bank", e);
        }

        return res;
    }

    public List<String> getBankList() {
        return utility.bankToList(sortCodeBox.getAll());
    }

    public List<String> getBranchList(String filter) {
        List<String> list = new ArrayList<>();
        Query<SortCode> query = null;
        try {
            query = sortCodeBox.query(SortCode_.Bank.equal(filter)).build();

            list = utility.branchToList(query.find());
            query.close();
        } catch (Exception e) {
            Log.e("DB", "Error querying Sort codes", e);
        }
        return list;
    }

    public SortCode getSortCode(String bank, String branch) {
        SortCode list = null;
        Query<SortCode> query = null;
        try {
            query = sortCodeBox.query(SortCode_.Bank.equal(bank).and(SortCode_.Branch.equal(branch))).build();
            list = query.findFirst();
            query.close();
        } catch (Exception e) {
            Log.e("DB", "Error querying Sort codes", e);
        }
        return list;
    }

    // DB UTILITIES
    public long countGrowers(String filter) {
        long count = 0;
        Query<User> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                if (filter.equals("Local")) {
                    query = userBox.query(User_.sync_status.equal(filter)).build();
                }else {
                    query = userBox.query(User_.sync_status.notEqual("Local")).build();
                }
                count = query.count();
                query.close();
            }else {
                count = userBox.count();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return count;
    }

    public long countGrowersCurrent(String filter) {
        long count = 0;
        Query<User> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                query = userBox.query(User_.updated.equal(filter)).build();
                count = query.count();
                query.close();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }
        return count;
    }

    public long countCrops(String filter) {
        long count = 0;
        Query<Crop> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                query = cropBox.query(Crop_.sync_status.equal(filter)).build();
                count = query.count();
                query.close();
            }else {
                count = cropBox.count();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying Crop", e);
        }
        return count;
    }

    public long countContracts(String filter) {
        long count = 0;
        Query<Contract> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                query = contractBox.query(Contract_.sync_status.equal(filter)).build();
                count = query.count();
                query.close();
            }else {
                count = contractBox.count();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying contract", e);
        }
        return count;
    }

    public long countBanks(String filter) {
        long count = 0;
        Query<Bank> query = null;
        try {
            if (filter != null && !filter.isEmpty()) {
                query = bankBox.query(Bank_.sync_status.equal(filter)).build();
                count = query.count();
                query.close();
            }else {
                count = bankBox.count();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying bank", e);
        }
        return count;
    }

    public void updateGrowerStatus(String nrc) {
        User user = userBox.query(User_.nrc.equal(nrc)).build().findFirst();
        if (user != null && !user.sync_status.equals("Local")) {
            user.sync_status = "Local";
            userBox.put(user);
        }
    }

    public User getGrower(String nrc) {
        String str = nrc.replace("/", "-");
        if (nrc == null) return null;
        return userBox.query(User_.nrc.equal(nrc).or(User_.nrc.equal(str)).or(User_.uid.equal(nrc))).build().findFirst();
    }


}
