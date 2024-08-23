package com.edurole.tbz;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.content.FileProvider;
import androidx.navigation.ui.AppBarConfiguration;

import com.edurole.tbz.Models.ApiResponse;
import com.edurole.tbz.Models.Crop;
import com.edurole.tbz.Models.User;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CropActivity extends AppCompatActivity {
    Button BSelectImage;
    Button cropSearchBtn;
    ImageView IVPreviewImage;
    int SELECT_PICTURE = 200;
    private Uri photoURI;
    private String currentPhotoPath;

    private View cont_0, cont_1, cont_2;
    TextView tbxNumber, growerName, nrcView;

    private EditText nrcEdit;
    private EditText barnsEdit;
    private EditText barnsizeEdit;
    private EditText shedEdit;
    private EditText yieldsEdit;
    private EditText editHectarageEdit;
    private EditText editVarietyEdit;
    private EditText editSeedEdit;

    private Spinner cropTypeEdit;
    private Spinner sponsorEdit;

    private String cropType = "";
    private String sponsor = "";

    private Button submitCropBtn;

    Utility utility;
    Context context;
    Crop crop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop);
        context = CropActivity.this;
        utility = new Utility(context);
        crop = new Crop();

        Intent intent = getIntent();
        String message = intent.getStringExtra("EXTRA_MESSAGE");
        String nrc = intent.getStringExtra("nrc");

        if (message != null){
            utility.generalDialog(message);
        }


        nrcEdit = findViewById(R.id.editUID);
        barnsEdit = findViewById(R.id.barns);
        barnsizeEdit = findViewById(R.id.barnsize);
        shedEdit = findViewById(R.id.shed);
        yieldsEdit = findViewById(R.id.editYield1);
        editHectarageEdit = findViewById(R.id.editHectarage1);
        editVarietyEdit = findViewById(R.id.editVariety1);
        editSeedEdit = findViewById(R.id.editSeed1);

        tbxNumber = findViewById(R.id.tbznumber);
        growerName = findViewById(R.id.grower_name);
        nrcView = findViewById(R.id.nrc_view);

        cont_0 = findViewById(R.id.cont_0);
        cont_1 = findViewById(R.id.cont_1);
        cont_2 = findViewById(R.id.cont_2);
        cropSearchBtn = findViewById(R.id.search_grower);

        cropTypeEdit = findViewById(R.id.cropType1);
        sponsorEdit = findViewById(R.id.sponsor1);

        submitCropBtn = findViewById(R.id.buttonSubmit);

        showViews(false);
        if (nrc != null){
            nrcEdit.setText(nrc);
        }

        ArrayAdapter<CharSequence> cropAdapter = ArrayAdapter.createFromResource(this, R.array.tobaccoTypes, android.R.layout.simple_spinner_item);
        cropAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cropTypeEdit.setAdapter(cropAdapter);

        ArrayAdapter<CharSequence> sponsorAdapter = ArrayAdapter.createFromResource(this, R.array.sponsors, android.R.layout.simple_spinner_item);
        sponsorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sponsorEdit.setAdapter(sponsorAdapter);

        cropSearchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (nrcEdit.getVisibility() == View.VISIBLE){
                    utility.removeError(nrcEdit);
                    if (!nrcEdit.getText().toString().isEmpty()){
                        searchGrover(nrcEdit.getText().toString());
                    }else  {
                        utility.setError(nrcEdit);
                    }
                } else {
                    showViews(false);
                }
            }
        });

        sponsorEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                String[] sponsorsList = getResources().getStringArray(R.array.sponsors);
                crop.setSponsor(sponsorsList[pos]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                String[] cropTypeList = getResources().getStringArray(R.array.tobaccoTypes);
                crop.setCroptype(cropTypeList[pos]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        submitCropBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validateForm()){
                    crop.setNrc(nrcEdit.getText().toString());
                    crop.setBarn(barnsEdit.getText().toString());
                    crop.setBarnSize(barnsizeEdit.getText().toString());
                    crop.setSheds(shedEdit.getText().toString());
                    crop.setHectarage(editHectarageEdit.getText().toString());
                    crop.setVariety(editVarietyEdit.getText().toString());
                    crop.setSeed(editSeedEdit.getText().toString());
                    crop.setYield(yieldsEdit.getText().toString());
                    postCrop(crop);
                }
            }
        });
    }



    private void showViews(boolean show) {
        if (show){
            cropSearchBtn.setText("Change NRC");
            nrcEdit.setVisibility(View.GONE);
            cont_0.setVisibility(View.VISIBLE);
            cont_1.setVisibility(View.VISIBLE);
            cont_2.setVisibility(View.VISIBLE);
            submitCropBtn.setVisibility(View.VISIBLE);
        } else {
            cropSearchBtn.setText("Search Grower");
            nrcEdit.setVisibility(View.VISIBLE);
            cont_0.setVisibility(View.GONE);
            cont_1.setVisibility(View.GONE);
            cont_2.setVisibility(View.GONE);
            submitCropBtn.setVisibility(View.GONE);
        }
    }

    private void searchGrover(String nrc) {
        User user = new User();
        user.setNrc(nrc.trim());
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().searchGrower(user, utility.readFile("token"));
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    crop.setNrc(null);
                    crop.setGrower_id(null);
                    if (response.isSuccessful()){
                        assert response.body() != null;
                        ApiResponse res = response.body();
                        if (response.body().isSuccess()){
                            crop.setGrower_id(response.body().getUser().getId());
                            crop.setNrc(response.body().getUser().getNrc());
                            crop.setGrower_id(response.body().getUser().getId());
                            growerName.setText(response.body().getUser().getName());
                            tbxNumber.setText("TBZ"+response.body().getUser().getId());
                            nrcView.setText(response.body().getUser().getNrc());
                            showViews(true);
                        }else{
                            String message = "";
                            if (res.getMessage() != null){
                                message = res.getMessage();
                            }
                            if (message.contains("nrc") || message.contains("passport") || message.contains("pacra")){
                                utility.setError(nrcEdit);
                            }

                            if (!message.isEmpty()){
                                utility.generalDialog(message);
                            }
                        }
                        dialog.dismiss();
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }


    public void postCrop(Crop request){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().cropUpdate(request, utility.readFile("token"));
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()){
                        assert response.body() != null;
                        ApiResponse res = response.body();
                        if (response.body().isSuccess()){
//                            utility.generalDialog();
//                            showViews(false);
//                            nrcEdit.setText("");
                            Intent intent = getIntent();
                            intent.putExtra("EXTRA_MESSAGE", "information saved successfully");
                            finish();
                            startActivity(intent);
                        }else{
                            String message = "";
                            if (res.getMessage() != null){
                                message = res.getMessage();
                            }
                            if (message.contains("barns")){
                                utility.setError(barnsEdit);
                            }
                            if (message.contains("nrc") || message.contains("passport") || message.contains("pacra")){
                                utility.setError(nrcEdit);
                            }
                            if (message.contains("barnsize")){
                                utility.setError(barnsizeEdit);
                            }
                            if (message.contains("shed")){
                                utility.setError(shedEdit);
                            }
                            if (message.contains("Hectarage")){
                                utility.setError(editHectarageEdit);
                            }
                            if (message.contains("Variety")){
                                utility.setError(editVarietyEdit);
                            }
                            if (message.contains("Seed")){
                                utility.setError(editSeedEdit);
                            }
                            if (message.contains("cropType")){
                                utility.setError(cropTypeEdit);
                            }
                            if (message.contains("sponsor")){
                                utility.setError(sponsorEdit);
                            }

                            if (!message.isEmpty()){
                                utility.generalDialog(message);
                            }
                        }
//
                        dialog.dismiss();
//                        finish();

                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    private boolean validateForm() {
        boolean isValid = true;
        utility.removeError(nrcEdit);
        utility.removeError(barnsEdit);
        utility.removeError(barnsizeEdit);
        utility.removeError(shedEdit);
        utility.removeError(editHectarageEdit);
        utility.removeError(editVarietyEdit);
        utility.removeError(editSeedEdit);
        utility.removeError(cropTypeEdit);
        utility.removeError(sponsorEdit);

        if (nrcEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(nrcEdit);
        }
        if (barnsEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(barnsEdit);
        }
        if (barnsizeEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(barnsizeEdit);
        }
        if (shedEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(shedEdit);
        }
        if (editHectarageEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(editHectarageEdit);
        }
        if (editVarietyEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(editVarietyEdit);
        }
        if (editSeedEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(editSeedEdit);
        }
        if (crop.getCroptype().isEmpty()){
            isValid = false;
            utility.setError(cropTypeEdit);
        }
        if (crop.getSponsor().isEmpty()){
            isValid = false;
            utility.setError(sponsorEdit);
        }
        return isValid;
    }
}