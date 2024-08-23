package com.edurole.tbz;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.edurole.tbz.Models.ApiResponse;
import com.edurole.tbz.Models.User;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.gson.Gson;
import com.edurole.tbz.Models.RegisterRequest;
import com.edurole.tbz.Models.RegisterResponse;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    Button BSelectImage;
    Button BSelectImage2;
    ImageView IVPreviewImage;
    ImageView idImage;
    int SELECT_PICTURE = 200;
    private Uri photoURI;
    String imageType = null;
    private String profilePhotoPath ="";
    private String idPhotoPath = "";

    private EditText nrcEdit;
    private EditText vzNumberEdit;
    private EditText buzNumberEdit;
    private EditText growerNameEdit;
    private EditText phoneEdit;
    private EditText emailEdit;
    private EditText addressEdit;
    private EditText townEdit;
    private EditText locationEdit;
    private EditText countryEdit;

    private Spinner provinceSpinner;
    private Spinner districtSpinner;

    private RadioGroup companyGroup;
    private RadioButton company;
    private RadioButton individual;
    private RadioGroup radioGroupGender;
    private RadioButton male;
    private RadioButton female;
    User user = null;

    String gender = "", province = "", district = "", acounttype = "";

    private  Button buttonCapture;
    private  Button registerBtn;
    private FusedLocationProviderClient fusedLocationClient;

    public Spinner rDistrict = null;
    public Spinner rProvince = null;
    Utility utility;
    Context context = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        context = RegisterActivity.this;
        utility  = new Utility(context);
        user = new User();


        nrcEdit = findViewById(R.id.editUID);
        company = findViewById(R.id.company);
        individual = findViewById(R.id.individual);
        vzNumberEdit = findViewById(R.id.editVZ);
        buzNumberEdit = findViewById(R.id.editBUZ);
        growerNameEdit = findViewById(R.id.editName);
        radioGroupGender = findViewById(R.id.genderGroup);
        male = findViewById(R.id.male);
        female = findViewById(R.id.female);
        phoneEdit = findViewById(R.id.editPhoneNumber);
        emailEdit = findViewById(R.id.editEmail);
        addressEdit = findViewById(R.id.editAddress);
        townEdit = findViewById(R.id.editTown);
        provinceSpinner = findViewById(R.id.provinceSpinner);
        districtSpinner = findViewById(R.id.districtSpinner);
        locationEdit = findViewById(R.id.editLocation);
        countryEdit = findViewById(R.id.countryText);

        registerBtn = findViewById(R.id.buttonSubmitRegistration);
        BSelectImage = findViewById(R.id.BSelectImage);
        BSelectImage2 = findViewById(R.id.BSelectImage2);
        IVPreviewImage = findViewById(R.id.IVPreviewImage);
        idImage = findViewById(R.id.id_image_preview);

        // PROVINCE SPINNER
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.provinceArray, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        provinceSpinner.setAdapter(adapter);
        getCoordinates();

        provinceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String[] provinces = getResources().getStringArray(R.array.provinceArray);
                String province = provinces[position];

                getResId(province, R.array.class);

                // DISTRICT SPINNER
                Spinner disSpinner = (Spinner) findViewById(R.id.districtSpinner);

                if(!province.equals("Province")) {
                    ArrayAdapter<CharSequence> dadapter = ArrayAdapter.createFromResource(context, getResId(province, R.array.class), android.R.layout.simple_spinner_item);
                    dadapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    disSpinner.setAdapter(dadapter);
                    user.setProvince(province);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parentView) {

            }
        });

        districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                if (!Objects.equals(getResources().getStringArray(R.array.provinceArray)[pos], "District")){
                    user.setDistrict(getResources().getStringArray(R.array.provinceArray)[pos]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        BSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "PROFILE_";
                imageChooser();
            }
        });

        BSelectImage2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "ID_";
                imageChooser();
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(validateForm()){
                    user.setNrc(nrcEdit.getText().toString());
                    user.setName(growerNameEdit.getText().toString());
                    user.setVZ(vzNumberEdit.getText().toString());
                    user.setBUZ(buzNumberEdit.getText().toString());
                    user.setPhone(phoneEdit.getText().toString());
                    user.setEmail(emailEdit.getText().toString());
                    user.setAddress(addressEdit.getText().toString());
                    user.setTown(townEdit.getText().toString());
                    user.setLocation(locationEdit.getText().toString());
                    user.setCountry(countryEdit.getText().toString());
                    user.setGender(gender);
                    user.setProvince(province);
                    user.setDistrict(district);
                    user.setType(acounttype);
                    registerUser(user);
                }
            }
        });
    }

    public static int getResId(String resName, Class<?> c) {

        try {
            Field idField = c.getDeclaredField(resName);
            return idField.getInt(idField);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private void getCoordinates() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityResultLauncher<String[]> locationPermissionRequest =
                    registerForActivityResult(new ActivityResultContracts
                            .RequestMultiplePermissions(), result -> {
                        Boolean fineLocationGranted = result.getOrDefault(
                                android.Manifest.permission.ACCESS_FINE_LOCATION, false);
                        Boolean coarseLocationGranted = result.getOrDefault(
                                android.Manifest.permission.ACCESS_COARSE_LOCATION,false);
                        if (fineLocationGranted != null && fineLocationGranted) {
                            // Precise location access granted.
                            fusedLocationClient.getLastLocation()
                                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                                        @Override
                                        public void onSuccess(Location location) {
                                            // Got last known location. In some rare situations this can be null.
                                            if (location != null) {
                                                String coord = location.getLongitude() + "," + location.getLatitude();
                                                locationEdit.setText(coord);
                                            }
                                        }
                                    });
                        } else if (coarseLocationGranted != null && coarseLocationGranted) {
                            // Only approximate location access granted.
                        } else {
                            utility.generalDialog("please give the app location permission and enable location");
                        }
                    });

            locationPermissionRequest.launch(new String[] {
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });

            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        // Got last known location. In some rare situations this can be null.
                        if (location != null) {
                            String coord = location.getLatitude() + "," + location.getLongitude();
                            locationEdit.setText(coord);
                        }
                    }
                });

    }

    private boolean validateForm() {
        boolean isValid = true;
        utility.removeError(nrcEdit);
        utility.removeError(vzNumberEdit);
        utility.removeError(buzNumberEdit);
        utility.removeError(growerNameEdit);
        utility.removeError(phoneEdit);
        utility.removeError(emailEdit);
        utility.removeError(addressEdit);
        utility.removeError(townEdit);
        utility.removeError(locationEdit);
        utility.removeError(countryEdit);

        if (nrcEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(nrcEdit);
        }
//        if (vzNumberEdit.getText().toString().isEmpty()){
//            isValid = false;
//            utility.setError(vzNumberEdit);
//        }
//        if (buzNumberEdit.getText().toString().isEmpty()){
//            isValid = false;
//            utility.setError(buzNumberEdit);
//        }
        if (growerNameEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(growerNameEdit);
        }
        if (phoneEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(phoneEdit);
        }
//        if (emailEdit.getText().toString().isEmpty()){
//            isValid = false;
//            utility.setError(emailEdit);
//        }
        if (addressEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(addressEdit);
        }
        if (townEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(townEdit);
        }
//        if (locationEdit.getText().toString().isEmpty()){
//            isValid = false;
//            utility.setError(locationEdit);
//        }
        if (countryEdit.getText().toString().isEmpty()){
            isValid = false;
            utility.setError(countryEdit);
        }

        if (male.isChecked()){
            gender = "male";
        } else {
            gender = "female";
        }

        if (company.isChecked()){
            acounttype = "company";
        } else {
            acounttype = "individual";
        }

        if (user.getProvince().isEmpty()){
            isValid = false;
            utility.setError(provinceSpinner);
        }
        if (user.getDistrict().isEmpty()){
            isValid = false;
            utility.setError(districtSpinner);
        }

        if (profilePhotoPath.isEmpty() || idPhotoPath.isEmpty()){
            isValid = false;
            utility.generalDialog("please capture profile and NRC Image!");
        }
        return isValid;
    }

    public void registerUser(User request){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        File file = new File(profilePhotoPath);
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), file);
        MultipartBody.Part profileImg = MultipartBody.Part.createFormData("userprofile", file.getName(), requestFile);

        File idFile = new File(idPhotoPath);
        RequestBody requestFileID = RequestBody.create(MediaType.parse("image/jpeg"), file);
        MultipartBody.Part idImg = MultipartBody.Part.createFormData("idimage", idFile.getName(), requestFileID);

        Gson gson = new Gson();
        String userJson = gson.toJson(request);
        RequestBody userRequestBody = RequestBody.create(MediaType.parse("application/json"), userJson);

        // Description
//            RequestBody description = RequestBody.create(MediaType.parse("text/plain"), "Image description");
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().register(request, utility.readFile("token"));
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()){
                        assert response.body() != null;
                        ApiResponse res = response.body();
                        if (response.body().isSuccess()){
                            Intent intent = new Intent(RegisterActivity.this, CropActivity.class);
                            intent.putExtra("EXTRA_MESSAGE", "Grower Registered successfully");
                            finish();
                            startActivity(intent);
                        }else{
                            String message = "";
                            if (res.getMessage() != null){
                                message = res.getMessage();
                            }
                            if (message.contains("email")){
                                utility.setError(emailEdit);
                            }
                            if (message.contains("nrc") || message.contains("passport") || message.contains("pacra")){
                                utility.setError(nrcEdit);
                            }
                            if (message.contains("vznumber")){
                                utility.setError(vzNumberEdit);
                            }
                            if (message.contains("buzNumber")){
                                utility.setError(buzNumberEdit);
                            }
                            if (message.contains("grower Name")){
                                utility.setError(growerNameEdit);
                            }
                            if (message.contains("phone")){
                                utility.setError(phoneEdit);
                            }
                            if (message.contains("address")){
                                utility.setError(addressEdit);
                            }
                            if (message.contains("town")){
                                utility.setError(townEdit);
                            }
                            if (message.contains("location")){
                                utility.setError(locationEdit);
                            }
                            if (message.contains("country")){
                                utility.setError(countryEdit);
                            }

                            if (message.contains("gender")){
                                utility.setError(radioGroupGender);
                            }

                            if (message.contains("province")){
                                utility.setError(provinceSpinner);
                            }
                            if (message.contains("district")){
                                utility.setError(districtSpinner);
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

    private void imageChooser() {

        if (nrcEdit.getText().toString().isEmpty()){
            utility.generalDialog("Enter (NRC or Passport Number or PACRA Number) first!");
            return;
        }
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            Log.e("Debug", "debug");
            File photoFile = null;
            try {
                photoFile = createImageFile();
                photoFile.getAbsolutePath();
            } catch (IOException ex) {
                utility.generalDialog(ex.getLocalizedMessage());
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(this,
                        "com.edurole.tbz.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, SELECT_PICTURE);
            }
        }else {
            Toast.makeText(this, "Failed to open camera", Toast.LENGTH_SHORT).show();
        }
    }

//     Create an image file
    private File createImageFile() throws IOException {
        // Create an image file name
        String xnr =nrcEdit.getText().toString().trim().replace("/", "");
        String imageFileName = imageType + xnr + "_";
        File storageDir = getFilesDir();
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        // Save a file: path for use with ACTION_VIEW intents
        if(Objects.equals(imageType, "PROFILE_")){
            profilePhotoPath = image.getAbsolutePath();
        }
        if(Objects.equals(imageType, "ID_")){
            idPhotoPath = image.getAbsolutePath();
        }
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_PICTURE) {
                if(Objects.equals(imageType, "PROFILE_")){
                    IVPreviewImage.setImageURI(photoURI);
                }
                if(Objects.equals(imageType, "ID_")){
                    idImage.setImageURI(photoURI);
                }
            }
        }
    }
}