package com.edurole.ibuy.Crops;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;


public class EditCropFragment extends Fragment {

    private EditText hectarageField, yieldField,
            seasonField, gpsField, nrcField;
    Crop crop;
    DataSync dataSync;
    Utility utility;
    Context context;
    private Spinner cropTypeEdit;
    List<CharSequence> cropTypeList;
    ArrayAdapter<CharSequence> listAdapter;
    TextView updateLocation;
    private FusedLocationProviderClient fusedLocationClient;


    public EditCropFragment() {
        // Required empty public constructor
    }


    public static EditCropFragment newInstance() {
        return new EditCropFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_crop, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        crop = Utility.selectedCrop;

        if (crop == null){
            crop = new Crop();
        }

        // when we navigate directly from crop list, the user wont be available. therefore we should get the nrc from crop object
        if (crop.nrc == null){
            crop.nrc = (Utility.selectedGrower != null ? Utility.selectedGrower.nrc : "");
        }

        // Initialize fields
        hectarageField = view.findViewById(R.id.hectarageField);
        yieldField = view.findViewById(R.id.yieldField);
        seasonField = view.findViewById(R.id.seasonField);
        gpsField = view.findViewById(R.id.gpsField);
        nrcField = view.findViewById(R.id.nrcField);
        updateLocation = view.findViewById(R.id.update_location);

        cropTypeList = new ArrayList<CharSequence>(Arrays.asList(context.getResources().getStringArray(R.array.tobaccoTypes)));
        cropTypeEdit = view.findViewById(R.id.cropField);
        listAdapter = new ArrayAdapter<CharSequence>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);

        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos != 0){
                    String[] cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
                    crop.Seed = cropTypeList[pos];
                    crop.Crop = cropTypeList[pos];
                    utility.removeError(cropTypeEdit);
                }else {
                    utility.setError(cropTypeEdit);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        // Handle submit button click
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            if (validate()) {
                updateCropObject();
            }
        });

        // Pre-fill the fields with Crop data
        if (crop != null) {
            hectarageField.setText(crop.Hectarage);
            yieldField.setText(crop.Yield);
            seasonField.setText(crop.Season);
            gpsField.setText(crop.GPS);
            nrcField.setText(crop.nrc != null ? crop.nrc : (Utility.selectedGrower != null ? Utility.selectedGrower.nrc : ""));
            cropTypeEdit.setSelection(cropTypeList.indexOf(crop.Crop));
        }

        if (gpsField.getText().toString().isEmpty()){
            getCoordinates();
        }

        updateLocation.setOnClickListener(v -> {
            getCoordinates();
        });
    }

    private void updateCropObject() {
        crop.Hectarage = hectarageField.getText().toString();
        crop.Yield = yieldField.getText().toString();
        crop.Season = seasonField.getText().toString();
        crop.GPS = gpsField.getText().toString();
        crop.nrc = nrcField.getText().toString();
        crop.GPS = gpsField.getText().toString();
        crop.sync_status = "Local";

        dataSync.putData(crop);
        dataSync.updateGrowerStatus(crop.nrc);

        popBack(R.id.nav_crop_edit);
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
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
                                                String coord = location.getLatitude() + "," + location.getLongitude();
                                                gpsField.setText(coord);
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
                            gpsField.setText(coord);
                        }
                    }
                });
    }

    private boolean validate(){
        boolean valid = true;
        // Check if nrcEdit is empty
        if (nrcField.getText().toString().trim().isEmpty()) {
            nrcField.setError("NRC is required");
            valid = false;
        } else {
            nrcField.setError(null);
        }

        // Check if hectarageField is empty
        if (hectarageField.getText().toString().trim().isEmpty()) {
            hectarageField.setError("Hectarage is required");
            valid = false;
        } else {
            hectarageField.setError(null);
        }

        if (crop.Crop == null || cropTypeEdit.getSelectedItemPosition() == 0) {
            utility.setError(cropTypeEdit);
            valid = false;
        } else {
            utility.removeError(cropTypeEdit);
        }

        return valid;
    }


}