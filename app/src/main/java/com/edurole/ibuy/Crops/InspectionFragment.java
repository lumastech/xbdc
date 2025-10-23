package com.edurole.ibuy.Crops;

import static android.app.Activity.RESULT_OK;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.LocationHelper;
import com.edurole.ibuy.Models.Inspection;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class InspectionFragment extends Fragment implements LocationHelper.LocationListener {

    // UI Components
    private EditText editInspectionDate, editInspectionLocation;
    private EditText editHectarage, editTransplanted;
    private EditText editListChemicals, editDiseases, editRemarks;
    private Spinner spinnerStage, spinnerCrop, spinnerIrrigation, spinnerWeeds, spinnerChemicals;
    private Button btnSubmitInspection;
    int SELECT_PICTURE = 200;
    private Uri photoURI;
    String imageType = null;
    private Button pictureOne, pictureTwo, pictureThree;
    private ImageView picturePreviewOne, picturePreviewTwo, picturePreviewThree;
    private String pictureOnePath = "", pictureTwoPath = "", pictureThreePath = "";
    TextView btnGetLocation;
    private FusedLocationProviderClient fusedLocationClient;
    Context context;
    Utility utility;
    DataSync dataSync;
    User grower;
    Inspection inspection;
    private LocationHelper locationHelper;

    public InspectionFragment() {
        // Required empty public constructor
    }

    public static InspectionFragment newInstance() {
        return new InspectionFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inspection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        grower = Utility.selectedGrower;
        inspection = new Inspection();
        // Initialize LocationHelper
        locationHelper = new LocationHelper();
        locationHelper.initialize(this, this, context);

        // Initialize all views
        initViews(view);

        // Setup spinners with appropriate options
        setupSpinners();

        editInspectionDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        editInspectionLocation.setText("Loading...");


        // Set click listeners
        btnSubmitInspection.setOnClickListener(v -> submitInspection());
        btnGetLocation.setOnClickListener(v -> locationHelper.getCoordinates());
        locationHelper.getCoordinates();

        pictureOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "inspection-picture1";
                imageChooser();
            }
        });

        pictureTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "inspection-picture2";
                imageChooser();
            }
        });

        pictureThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageType = "inspection-picture3";
                imageChooser();
            }
        });
    }

    private void initViews(View view) {
        editInspectionDate = view.findViewById(R.id.editInspectionDate);
        editInspectionLocation = view.findViewById(R.id.editInspectionLocation);
        editHectarage = view.findViewById(R.id.editHectarage);
        editTransplanted = view.findViewById(R.id.editTransplanted);
        editListChemicals = view.findViewById(R.id.editListChemicals);
        editDiseases = view.findViewById(R.id.editDiseases);
        editRemarks = view.findViewById(R.id.editRemarks);

        spinnerStage = view.findViewById(R.id.spinnerStage);
        spinnerCrop = view.findViewById(R.id.spinnerCrop);
        spinnerIrrigation = view.findViewById(R.id.spinnerIrrigation);
        spinnerWeeds = view.findViewById(R.id.spinnerWeeds);
        spinnerChemicals = view.findViewById(R.id.spinnerChemicals);

        btnSubmitInspection = view.findViewById(R.id.btn_submit_inspection);
        btnGetLocation = view.findViewById(R.id.btn_get_location);

        pictureOne = view.findViewById(R.id.picture_1);
        pictureTwo = view.findViewById(R.id.picture_2);
        pictureThree = view.findViewById(R.id.picture_3);

        picturePreviewOne = view.findViewById(R.id.picture_preview_1);
        picturePreviewTwo = view.findViewById(R.id.picture_preview_2);
        picturePreviewThree = view.findViewById(R.id.picture_preview_3);
    }

    private void setupSpinners() {
        // Stage options
        ArrayAdapter<CharSequence> stageAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.inspection_stages,
                android.R.layout.simple_spinner_item
        );
        stageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStage.setAdapter(stageAdapter);

        // Crop options
        ArrayAdapter<CharSequence> cropAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.tobaccoTypes,
                android.R.layout.simple_spinner_item
        );
        cropAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCrop.setAdapter(cropAdapter);

        // Irrigation options
        ArrayAdapter<CharSequence> irrigationAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.yes_no_options,
                android.R.layout.simple_spinner_item
        );
        irrigationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIrrigation.setAdapter(irrigationAdapter);

        // Weeds options
        ArrayAdapter<CharSequence> weedsAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.weeds_status_options,
                android.R.layout.simple_spinner_item
        );
        weedsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWeeds.setAdapter(weedsAdapter);

        // Chemicals options
        ArrayAdapter<CharSequence> chemicalsAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.chemicals_used_options,
                android.R.layout.simple_spinner_item
        );
        chemicalsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerChemicals.setAdapter(chemicalsAdapter);
    }

    private void getCurrentLocation() {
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
                                                String coord = location.getLatitude() + "," + location.getLongitude();
                                                editInspectionLocation.setText(coord);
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
                            editInspectionLocation.setText(coord);
                        }
                    }
                });
    }

    private void submitInspection() {
        // Validate required fields
        if (spinnerStage.getSelectedItem() == null ||
                spinnerCrop.getSelectedItem() == null) {
            Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // update inspection object
        inspection.nrc = grower.nrc;
        inspection.InspectionDate = (new Date()).toString(); // Using current date for now
        inspection.InspectionLocation = editInspectionLocation.getText().toString();
        inspection.Stage = spinnerStage.getSelectedItem().toString();
        inspection.Crop = spinnerCrop.getSelectedItem().toString();
        inspection.Hectarage = editHectarage.getText().toString();
        inspection.Irrigation = spinnerIrrigation.getSelectedItem().toString();
        inspection.Transplanted = (new Date()).toString(); // Should parse from editTransplanted
        inspection.Weeds = spinnerWeeds.getSelectedItem().toString();
        inspection.Chemicals = spinnerChemicals.getSelectedItem().toString();
        inspection.ListChemicals = editListChemicals.getText().toString();
        inspection.Diseases = editDiseases.getText().toString();
        inspection.Remarks = editRemarks.getText().toString();
        inspection.Status = 1; // Assuming 1 means active

        (new DataSync(getContext())).putData(inspection);
        dataSync.updateGrowerStatus(grower.nrc);
        Toast.makeText(requireContext(), "Inspection submitted successfully", Toast.LENGTH_SHORT).show();

        // Clear form after submission
        clearForm();
    }

    private void clearForm() {
        editInspectionLocation.setText("");
        editHectarage.setText("");
        editTransplanted.setText("");
        editListChemicals.setText("");
        editDiseases.setText("");
        editRemarks.setText("");

        // Reset spinners to first position
        spinnerStage.setSelection(0);
        spinnerCrop.setSelection(0);
        spinnerIrrigation.setSelection(0);
        spinnerWeeds.setSelection(0);
        spinnerChemicals.setSelection(0);
    }



    private void imageChooser() {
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
        String xnr = grower.nrc.replace("/", "-");
        String imageFileName = xnr + '-' + imageType + ".jpg";
        File storageDir = context.getFilesDir();
        File image = new File(storageDir, imageFileName);

        // If file already exists, overwrite when writing later
        if (!image.exists()) {
            image.createNewFile();
        }

        // Save path for later use
        if (Objects.equals(imageType, "picture_1")) {
            pictureOnePath = image.getAbsolutePath();
        } else if (Objects.equals(imageType, "picture_2")) {
            pictureTwoPath = image.getAbsolutePath();
        }else if (Objects.equals(imageType, "picture_3")) {
            pictureThreePath = image.getAbsolutePath();
        }
        return image;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_PICTURE) {
                if (Objects.equals(imageType, "inspection-picture1")) {
                    picturePreviewOne.setImageURI(photoURI);
                }
                if (Objects.equals(imageType, "inspection-picture2")) {
                    picturePreviewTwo.setImageURI(photoURI);
                }
                if (Objects.equals(imageType, "inspection-picture3")) {
                    picturePreviewThree.setImageURI(photoURI);
                }
            }
        }
    }

    @Override
    public void onLocationReceived(Location location) {
        // Handle the received location
        String coord = location.getLatitude() + "," + location.getLongitude();
        editInspectionLocation.setText(coord);
    }

    @Override
    public void onLocationError(String message) {
        // Handle location errors
        new Utility(requireContext()).dialog(message);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationHelper != null) {
            locationHelper.cleanup();
        }
    }
}