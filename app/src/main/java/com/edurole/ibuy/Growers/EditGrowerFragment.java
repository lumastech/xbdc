package com.edurole.ibuy.Growers;

import static android.app.Activity.RESULT_OK;

import static androidx.camera.core.impl.utils.ContextUtil.getApplicationContext;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;


public class EditGrowerFragment extends Fragment {

    Button BSelectImage;
    Button BSelectImage2;
    Button BSelectImage3;
    ImageView IVPreviewImage;
    ImageView idImage;
    ImageView idImageFront;
    int SELECT_PICTURE = 200;
    private Uri photoURI;
    String imageType = null;
    private String profilePhotoPath = "";
    private String idBackPhotoPath = "";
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
    private Spinner clubSpinner;
    private EditText dobEdit;

    private Spinner provinceSpinner;
    private Spinner districtSpinner;

    private RadioGroup companyGroup;
    private RadioButton company;
    private RadioButton individual;
    private RadioGroup radioGroupGender;
    private RadioButton male;
    private RadioButton female;
    User user = null;
    ArrayList<CharSequence> clubs;
    String gender = "", province = "", district = "", acounttype = "";

    private Button buttonCapture;
    private Button registerBtn;
    private FusedLocationProviderClient fusedLocationClient;

    public Spinner rDistrict = null;
    public Spinner rProvince = null;
    Utility utility;
    Context context = null;
    private NavListener listener;
    private DataSync dataSync;
    ArrayAdapter<CharSequence> provinceAdapter;
    ArrayAdapter<CharSequence> districtAdapter;
    ArrayAdapter<CharSequence> clubsAdapter;
    List<String> districtList;

    public EditGrowerFragment() {
        // Required empty public constructor
    }

    public static RegisterFragment newInstance(String param1, String param2) {
        return new RegisterFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ObjectBox.init(getContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_grower, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        user = Utility.selectedGrower;

        nrcEdit = view.findViewById(R.id.editUID);
        nrcEdit.setEnabled(false);
        company = view.findViewById(R.id.company);
        individual = view.findViewById(R.id.individual);
        growerNameEdit = view.findViewById(R.id.editName);
        radioGroupGender = view.findViewById(R.id.genderGroup);
        male = view.findViewById(R.id.male);
        female = view.findViewById(R.id.female);
        phoneEdit = view.findViewById(R.id.editPhoneNumber);
        emailEdit = view.findViewById(R.id.editEmail);
        addressEdit = view.findViewById(R.id.editAddress);
        townEdit = view.findViewById(R.id.editTown);
        provinceSpinner = view.findViewById(R.id.provinceSpinner);
        districtSpinner = view.findViewById(R.id.districtSpinner);
        locationEdit = view.findViewById(R.id.editLocation);
        countryEdit = view.findViewById(R.id.countryText);
        dobEdit = view.findViewById(R.id.dob);
        clubSpinner = view.findViewById(R.id.club);

        registerBtn = view.findViewById(R.id.buttonSubmitRegistration);
        BSelectImage = view.findViewById(R.id.BSelectImage);
        BSelectImage2 = view.findViewById(R.id.BSelectImage2);
        BSelectImage3 = view.findViewById(R.id.BSelectImageCard);
        IVPreviewImage = view.findViewById(R.id.IVPreviewImage);
        idImage = view.findViewById(R.id.id_image_preview);
        idImageFront = view.findViewById(R.id.IVPreviewImageCard);

        // PROVINCE SPINNER
        provinceAdapter = ArrayAdapter.createFromResource(context, R.array.provinceArray,
                android.R.layout.simple_spinner_item);
        provinceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        provinceSpinner.setAdapter(provinceAdapter);
        getCoordinates();

        dobEdit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    utility.showDatePickerDialog(dobEdit);
                }
            }
        });

        dobEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                utility.showDatePickerDialog(dobEdit);
            }
        });

        // clubs SPINNER
        clubs = dataSync.getClubs();
        clubsAdapter = new ArrayAdapter<>(context,  android.R.layout.simple_spinner_item, clubs);
        clubsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        clubSpinner.setAdapter(clubsAdapter);


        provinceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String[] provinces = getResources().getStringArray(R.array.provinceArray);
                String province = provinces[position];

                if (!province.equals("Province")) {
                    getResId(province, R.array.class);
                    Resources res = context.getResources();
                    districtList = new ArrayList<>(Arrays.asList(res.getStringArray(getResId(province, R.array.class))));
                }

                // DISTRICT SPINNER
                districtSpinner = view.findViewById(R.id.districtSpinner);

                if (!province.equals("Province")) {
                    districtAdapter = ArrayAdapter.createFromResource(context,
                            getResId(province, R.array.class), android.R.layout.simple_spinner_item);
                    districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    districtSpinner.setAdapter(districtAdapter);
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
                if (districtList != null && !districtList.isEmpty() && !Objects.equals(districtList.get(pos), "District")) {
                    user.setDistrict(districtList.get(pos));
                    Log.e("DIS", "DISTRICT" + user.getDistrict());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        clubSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                if (!clubs.isEmpty()){
                    user.club = clubs.get(pos).toString();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        BSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "profile";
                imageChooser();
            }
        });

        BSelectImage2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "nrc-back";
                imageChooser();
            }
        });

        BSelectImage3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "nrc";
                imageChooser();
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (validateForm()) {
                        String[] part = growerNameEdit.getText().toString().trim().split(" ");
                        user.setNrc(nrcEdit.getText().toString().replace("/", "-"));
                        user.setName(growerNameEdit.getText().toString());
                        user.FirstName = part[0];
                        user.MiddleName = part.length > 2? part[1] : "";
                        user.Surname = part[part.length - 1];
                        user.setPhone(phoneEdit.getText().toString());
                        user.setEmail(emailEdit.getText().toString());
                        user.setAddress(addressEdit.getText().toString());
                        user.setTown(townEdit.getText().toString());
                        user.setLocation(locationEdit.getText().toString());
                        user.setCountry(countryEdit.getText().toString());
                        user.setGender(gender);
                        user.setType(acounttype);
                        user.dob = dobEdit.getText().toString();
                        user.club = clubSpinner.getSelectedItem().toString();
                        user.sync_status = "Local";

                        dataSync.putData(user);
                        utility.writeToFile("updateid", user.nrc);
                        dataSync.fileUpload();
                        popBack(R.id.nav_grower);
                    }
                }else {
                    utility.dialog("Your device does not support date format! Supported: "+Build.VERSION_CODES.O);
                }
            }
        });

        if (user != null) {
            nrcEdit.setText(user.getNrc());
            growerNameEdit.setText(user.getName());
            phoneEdit.setText(user.getPhone());
            emailEdit.setText(user.getEmail());
            addressEdit.setText(user.getAddress());
            townEdit.setText(user.getTown());
            locationEdit.setText(user.getLocation());
            countryEdit.setText(user.getCountry());
            dobEdit.setText(user.dob);
            if (user.getGender().equals("Male")) {
                male.setChecked(true);
            } else {
                female.setChecked(true);
            }
            if (user.getType().equals("company")) {
                company.setChecked(true);
            } else {
                individual.setChecked(true);
            }
            if (user.getProvince() != null && !user.getProvince().isEmpty()) {
                provinceSpinner.setSelection(provinceAdapter.getPosition(user.getProvince()));
            }else {
                provinceSpinner.setSelection(0);
            }
//            if (user.getDistrict() != null && user.getProvince() != null && !user.getProvince().isEmpty()) {
//                districtAdapter = ArrayAdapter.createFromResource(context, getResId(user.getProvince(), R.array.class), android.R.layout.simple_spinner_item);
//                districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//                districtSpinner.setAdapter(districtAdapter);
//                districtSpinner.setSelection(districtAdapter.getPosition(user.getDistrict()));
//            }
            if (user.club != null) {
                clubSpinner.setSelection(clubsAdapter.getPosition(user.club));
            }

//            if (user.profile != null){
//                Glide.with(context).load(user.profile).into(IVPreviewImage);
//            }
//
//            if (user.nrcBackImage != null){
//                Glide.with(context).load(user.nrcBackImage).into(idImage);
//            }
//
//            if (user.nrcImage != null){
//                Glide.with(context).load(user.nrcImage).into(idImageFront);
//            }

            loadUserImages();
        }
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

    @RequiresApi(api = Build.VERSION_CODES.O)
    private boolean validateForm() {
        boolean isValid = true;
        utility.removeError(nrcEdit);
        utility.removeError(growerNameEdit);
        utility.removeError(phoneEdit);
        utility.removeError(emailEdit);
        utility.removeError(addressEdit);
        utility.removeError(townEdit);
        utility.removeError(locationEdit);
        utility.removeError(countryEdit);

        if (nrcEdit.getText().toString().isEmpty()) {
            isValid = false;
            utility.setError(nrcEdit);
        }

        if (growerNameEdit.getText().toString().isEmpty() && growerNameEdit.getText().toString().split(" ").length > 1) {
            isValid = false;
            growerNameEdit.setError("Enter grower full name!");
            utility.setError(growerNameEdit);
        }
        if (phoneEdit.getText().toString().isEmpty() && phoneEdit.getText().toString().trim().length() == 10) {
            isValid = false;
            phoneEdit.setError("Please enter a valid phone number");
            phoneEdit.requestFocus();
            utility.setError(phoneEdit);
        }

        if (addressEdit.getText().toString().isEmpty()) {
            isValid = false;
            utility.setError(addressEdit);
        }
        if (townEdit.getText().toString().isEmpty()) {
            isValid = false;
            utility.setError(townEdit);
        }

        if (countryEdit.getText().toString().isEmpty()) {
            isValid = false;
            utility.setError(countryEdit);
        }

        if (male.isChecked()) {
            gender = "male";
        } else {
            gender = "female";
        }

        if (company.isChecked()) {
            acounttype = "company";
        } else {
            acounttype = "individual";
        }

        if (user.getProvince() == null) {
            isValid = false;
            utility.setError(provinceSpinner);
        }
        if (user.getDistrict() == null) {
            isValid = false;
            utility.setError(districtSpinner);
        }


        if (dobEdit.getText().toString().isEmpty()) {
            isValid = false;
            utility.setError(dobEdit);
            dobEdit.setError("Date of birth is required");
        }else {
            // if age is < 18 from dobEdit field, show error
            try {
                // Parse the date string (adjust the format based on your input)
                DateTimeFormatter formatter = null; // Adjust pattern
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate birthDate = LocalDate.parse(dobEdit.getText().toString(), formatter);
                    LocalDate today = LocalDate.now();

                    // Calculate age
                    Period age = Period.between(birthDate, today);

                    if (age.getYears() < 18) {
                        dobEdit.setError("You must be at least 18 years old");
                        isValid = false;
                    }
                }

            } catch (DateTimeParseException e) {
                dobEdit.setError("Invalid date format");
                isValid =  false;
            }
        }
        return isValid;
    }

    private void imageChooser() {
        if (nrcEdit.getText().toString().isEmpty()) {
            nrcEdit.setError("Enter (NRC or Passport Number or PACRA Number) first!");
            utility.dialog("Enter (NRC or Passport Number or PACRA Number) first!");
            return;
        }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CAMERA}, 100);
        }else {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            if (takePictureIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                // Create the File where the photo should go
                Log.e("Debug", "debug");
                File photoFile = null;
                try {
                    photoFile = createImageFile();
                    photoFile.getAbsolutePath();
                } catch (IOException ex) {
                    utility.dialog(ex.getLocalizedMessage());
                }
                // Continue only if the File was successfully created
                if (photoFile != null) {
                    photoURI = FileProvider.getUriForFile(context,
                            "com.edurole.ibuy.fileprovider",
                            photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    startActivityForResult(takePictureIntent, SELECT_PICTURE);
                }
            } else {
                Toast.makeText(context, "Failed to open camera", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Create an image file
    private File createImageFile() throws IOException {
        // Create an image file name
        String xnr = nrcEdit.getText().toString().trim().replace("/", "-");
        String imageFileName = xnr + '-' + imageType + ".jpg";
        File storageDir = context.getFilesDir();
        File image = new File(storageDir, imageFileName);

        // If file already exists, overwrite when writing later
        if (!image.exists()) {
            image.createNewFile();
        }

        // Save path for later use
        if (Objects.equals(imageType, "profile")) {
            profilePhotoPath = image.getAbsolutePath();
        } else if (Objects.equals(imageType, "nrc")) {
            idPhotoPath = image.getAbsolutePath();
        }else if (Objects.equals(imageType, "nrc-back")) {
            idBackPhotoPath = image.getAbsolutePath();
        }
        return image;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_PICTURE) {
                if (Objects.equals(imageType, "profile")) {
                    IVPreviewImage.setImageURI(photoURI);
                }
                if (Objects.equals(imageType, "nrc")) {
                    idImageFront.setImageURI(photoURI);
                }
                if (Objects.equals(imageType, "nrc-back")) {
                    idImage.setImageURI(photoURI);
                }
            }
        }
    }

    private void getCoordinates() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
        if (ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityResultLauncher<String[]> locationPermissionRequest = registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                        Boolean fineLocationGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_FINE_LOCATION, false);
                        Boolean coarseLocationGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_COARSE_LOCATION, false);
                        if (fineLocationGranted != null && fineLocationGranted) {
                            // Precise location access granted.
                            fusedLocationClient.getLastLocation()
                                    .addOnSuccessListener((Activity) context, new OnSuccessListener<Location>() {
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
                            utility.dialog("please give the app location permission and enable location");
                        }
                    });

            locationPermissionRequest.launch(new String[] {
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });

            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener((Activity) context, new OnSuccessListener<Location>() {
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

    private void loadUserImages() {
        try {
            // Get app directory
            File appDirectory = context.getFilesDir();

            // Get NRC from user object - replace with your actual user object
            String userNrc = user.getNrc();
            if (userNrc == null || userNrc.isEmpty()) {
                Log.e("ImageLoader", "User NRC is null or empty");
                return;
            }

//            // Profile photo
//            loadImage(userNrc + "-profile.jpg", IVPreviewImage, R.drawable.default_profile);
//
//            // NRC front photo
//            loadImage(userNrc + "-nrc.jpg", idImageFront, R.drawable.default_id_front);
//
//            // NRC back photo
//            loadImage(userNrc + "-nrc-back.jpg", idImage, R.drawable.default_id_back);

        } catch (Exception e) {
            Log.e("ImageLoader", "Error loading user images: " + e.getMessage());
        }
    }

    private void loadImage(String fileName, ImageView imageView, int defaultDrawable) {
        try {
            File file = new File(context.getFilesDir(), fileName);
            if (file.exists()) {
                Uri uri = FileProvider.getUriForFile(context,
                        context.getPackageName() + ".provider", file);
                imageView.setImageURI(uri);
            } else {
                imageView.setImageResource(defaultDrawable);
            }
        } catch (Exception e) {
            Log.e("ImageLoader", "Error loading image: " + fileName, e);
            imageView.setImageResource(defaultDrawable);
        }
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
        if (listener != null) {
            listener.onButtonClicked(id);
        }
    }
}