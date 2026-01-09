package com.edurole.ibuy;

import static androidx.core.content.ContextCompat.getSystemService;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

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
import com.edurole.ibuy.Models.Question;
import com.edurole.ibuy.Models.Question_;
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
    public Box<User> userBox;
    public Box<Crop> cropBox;
    public Box<Contract> contractBox;
    public Box<Club> clubBox;
    public Box<Bank> bankBox;
    public Box<Input> inputBox;
    public Box<Question> questionBox;
    Box<Grade> gradeBox;
    Box<InputType> inputTypeBox;
    public Box<SortCode> sortCodeBox;
    Box<Inspection> inspectionBox;
    public static CardView progressBarCard;
    public static TextView progressBarText;

    public void refresh() {
        ConnectivityManager cm = getSystemService(context, ConnectivityManager.class);
        assert cm != null;
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            showProgressBar("Loading data...");
            syncGrowers();
            syncClubs();
            getData();
            syncInputType();
            syncGrades();
            syncQuestions();
            syncInspections();
            fileUpload();
        }else {
//            utility.dialog("You have no internet connection!");
        }
    }

    public void syncData() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm != null && cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            showProgressBar("Loading data...");
            syncGrowers();
            if (clubBox.isEmpty()) {
                syncClubs();
            }
            if (inputTypeBox.isEmpty()) {
                syncInputType();
            }

            if (gradeBox.isEmpty()) {
                syncGrades();
            }

            if (userBox.isEmpty()) {
                getData();
            }

            if (questionBox.isEmpty()) {
                syncQuestions();
            }
            syncInspections();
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
        questionBox = boxStore.boxFor(Question.class);
    }

    public void syncGrowers() {
        try {
            ConnectivityManager cm = getSystemService(context, ConnectivityManager.class);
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

    public void syncInspections() {
        try {
            ConnectivityManager cm = getSystemService(context, ConnectivityManager.class);
            assert cm != null;
            if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                Query<Inspection> query = inspectionBox.query(Inspection_.sync_status.equal("Local")).build();
                Inspection inspection = query.findFirst();
                query.close();

                if (inspection != null) {
                    postInspection(inspection);
                }
            }
        } catch (Exception ignored) {}
    }

    private void showProgressBar(String message) {
        if (progressBarCard == null || progressBarText == null) return;
        progressBarText.setText(message);
        progressBarCard.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar() {
        if (progressBarCard == null || progressBarText == null) return;
        progressBarCard.setVisibility(View.GONE);
        progressBarText.setText("Looding...");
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
            showProgressBar("Updating Grower Register...");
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
                public void onFailure(@NonNull Call<ResponseData<Grower>> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void postCrop(Crop request){
        try {
            showProgressBar("Updating Grower Crops...");
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postCrop(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    hideProgressBar();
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
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void postContract(Contract request){
        try {
            showProgressBar("Updating Contract...");
            Call<ApiResponse> ticketResponseCall = Api.apiCall().postContract(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    hideProgressBar();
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
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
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

                showProgressBar("Uploading " + file.getName());
                Call<ResponseData> call = Api.apiCall().uploadImage(imagePart, utility.token());
                call.enqueue(new Callback<ResponseData>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseData> call, @NonNull Response<ResponseData> response) {
                        hideProgressBar();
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
                        hideProgressBar();
                    }
                });
            }

        } catch (Exception e) {
            utility.showToast("Error: " + e.getMessage());
            hideProgressBar();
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
                                .or(Inspection_.InspectionBy.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Inspection_.Status.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .or(Inspection_.Remarks.contains(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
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

    public Inspection getInspection(String growerId, String type, String year){
        Inspection inspection = null;
        Query<Inspection> query = null;
        try {
            if (growerId != null && !growerId.isEmpty()) {
                String nrc = growerId.replace("/", "-");
                query = inspectionBox.query(
                        Inspection_.nrc.equal(nrc)
                                .and(Inspection_.InspectionDate.contains(year, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                                .and(Inspection_.InspectionType.equal(type, QueryBuilder.StringOrder.CASE_INSENSITIVE))
                ).build();
                inspection = query.findFirst();
                query.close();

            }
        } catch (Exception e) {
            Log.e("DB", "Error querying user", e);
        }

        if (inspection == null) inspection = new Inspection();
        inspection.GrowerID = growerId;
        return inspection;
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
                        Input_.nrc.equal(nrc).or(Input_.GrowerID.equal(nrc)).and(Input_.InputName.equal(filter, QueryBuilder.StringOrder.CASE_INSENSITIVE))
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
        String nrc = item.replace("/", "-");;
        if(user != null && user.uid != null){
            item = user.uid;
        }

        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue() - 1);
        }

        Input list = null;
        Query<Input> query = null;
        try {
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
        list = inputTypeBox.getAll();
        Log.e("tag", String.valueOf(inputTypeBox.count()));
        return list;
    }

    // store user
    public void putData(User item){

        String nrc = item.uid;
        boolean valid = true;
        if (nrc == null){
            nrc = item.nrc;
        }

        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        Crop crop = getCrop(nrc);
        if (!(crop != null && crop.Season != null && crop.Season.equals(curreYear))){
            valid = false;
        }

        if (validateInput(nrc) == null){
            valid = false;
        }

        Contract contract = getContract(nrc);
        if (!(contract != null && contract.Season != null && contract.Season.equals(curreYear))){
            valid = false;
        }

        Bank bank = getBank(nrc);
        if (bank == null){
            valid = false;
        }

        if (item.profile == null){
            valid = false;
        }

        if (item.nrcImage == null || item.nrcBackImage == null){
            valid = false;
        }

        if (valid){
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

    public void putData(Question item) {
        questionBox.put(item);
    }


    public void syncClubs(){
        try {
            showProgressBar("Getting clubs...");
            Call<ApiResponse> ticketResponseCall = Api.apiCall().getClubs(utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    hideProgressBar();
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
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }
    public void syncQuestions(){
        try {
            showProgressBar("Getting Questions...");
            Call<ResponseData<List<Question>>> ticketResponseCall = Api.apiCall().getQuestions(utility.token());
            ticketResponseCall.enqueue(new Callback<ResponseData<List<Question>>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<List<Question>>> call, @NonNull Response<ResponseData<List<Question>>> response) {
                    hideProgressBar();
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().message, "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null && response.body().data != null && !response.body().data.isEmpty()) {
                            questionBox.removeAll();
                            for (Question item: response.body().data){
                                putData(item);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData<List<Question>>> call, @NonNull Throwable t) {
                    hideProgressBar();
                    Log.w("TAG", "onFailure: " + t.getMessage());
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void postInspection(Inspection request){
        try {
            showProgressBar("Posting Inspection...");
            Call<ResponseData<Inspection>> ticketResponseCall = Api.apiCall().postInspection(request, utility.token());
            ticketResponseCall.enqueue(new Callback<ResponseData<Inspection>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<Inspection>> call, @NonNull Response<ResponseData<Inspection>> response) {
                    hideProgressBar();
                    if (response.isSuccessful()){
                        if (response.body() != null && Objects.equals(response.body().message, "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null) {
                            String s = "Synced";
                            if (response.body().message != null){
                                s = response.body().message;
                            }
                            // on success, update local data status to online
                            request.sync_status = s;  // Update sync status
                            inspectionBox.put(request);
                        }
                    }
                    syncInspections();
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData<Inspection>> call, @NonNull Throwable t) {
                    hideProgressBar();
                    Log.w("TAG", "onFailure: " + t.getMessage());
                    syncInspections();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void syncGrades(){
        try {
            showProgressBar("Getting grades...");
            Call<ApiResponse> ticketResponseCall = Api.apiCall().getGrades(null, utility.token());
            ticketResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    hideProgressBar();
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
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void syncInputType(){
        try {
            showProgressBar("Getting input types...");
            Call<ResponseData<List<InputType>>> ticketResponseCall = Api.apiCall().getInputTypes(utility.token());
            ticketResponseCall.enqueue(new Callback<ResponseData<List<InputType>>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData<List<InputType>>> call, @NonNull Response<ResponseData<List<InputType>>> response) {
                    hideProgressBar();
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
                public void onFailure(@NonNull Call<ResponseData<List<InputType>>> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public void getData(){
        try {
            showProgressBar("Getting data...");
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
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    hideProgressBar();
                }
            });
        } catch (Exception ignored) {
            hideProgressBar();
        }
    }

    public ArrayList<String> getGrades(){
        return utility.gradeToList(gradeBox.getAll());
    }


    public Crop getCrop(String item) {
        String nrc = item.replace("/", "-");

        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }

        Crop res = null;
        try {
            // Query for the Crop with the specified ID
            Query<Crop> query = cropBox.query(Crop_.nrc.equal(item).or(Crop_.nrc.equal(nrc)).or(Crop_.UID.equal(item))).build();
            List<Crop> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                res = results.get(0);  // Get the first result
//                Log.d("DB", "Crop found: "+item);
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
        String nrc = item.replace("/", "-");

        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }

        Contract res = null;
        try {
            // Query for the Contract with the specified ID
            Query<Contract> query = contractBox.query(Contract_.nrc.equal(item).or(Contract_.nrc.equal(nrc)).or(Contract_.GrowerID.equal(item))).build();
            List<Contract> results = query.find();
            query.close();

            if (!results.isEmpty()) {
                res = results.get(0);  // Get the first result
//                Log.d("DB", "Contract found: "+item);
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
        String nrc = item.replace("/", "-");
        User user = getGrower(item);
        if(user != null && user.uid != null){
            item = user.uid;
        }


        Bank res = null;
        try {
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


    public List<Bank> getBanks() {
        try {
            return  bankBox.getAll();
        } catch (Exception e) {
            Log.e("DB", "Error querying Bank", e);
        }
        return null;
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
        return userBox.query(User_.nrc.equal(nrc).or(User_.nrc.equal(str)).or(User_.uid.equal(nrc))).build().findFirst();
    }

    public List<Question>getQuestions(String type) {
        List<Question> res = null;
        try {
            if (type != null){
                Query<Question> query = questionBox.query(Question_.inspectionTypeName.equal(type)).build();
                res = query.find();
                query.close();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying Contract", e);
        }

        return res;
    }

    public Question getQuestion(String type) {
        Question res = new Question();
        try {
            if (type != null){
                Query<Question> query = questionBox.query(Question_.ID.equal(type)).build();
                res = query.findFirst();
                query.close();
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying Contract", e);
        }

        return res;
    }

    public List<String> getQuestionsTypes() {
        List<String> res = new ArrayList<>();
        try {
            List<Question> questions = questionBox.getAll();
            for (Question q: questions){
                if (res.contains(q.inspectionTypeName)){
                    continue;
                }
                res.add(q.inspectionTypeName);
            }
        } catch (Exception e) {
            Log.e("DB", "Error querying Questions Types", e);
        }

        return res;
    }

    public int fileCount(){
        File appDir = new File(context.getFilesDir().toURI());

        if (!appDir.exists() || !appDir.isDirectory()) {
            utility.showToast("Directory not found");
            return 0;
        }
        File[] jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));

        return (jpgFiles != null) ? jpgFiles.length : 0;
    }
}
