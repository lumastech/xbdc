package com.edurole.ibuy.Crops;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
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
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CropUpdateFragment extends Fragment {

    Button confirmBtn;
    Context context;
    Utility utility;
    String[] cropTypeList;
    ArrayAdapter<String> listAdapter;

    private EditText nrcEdit;
    private EditText yieldsEdit;
    private Spinner seasonSpinner;
    private EditText editHectarageEdit;
    private EditText editVarietyEdit;

    private Spinner cropTypeEdit;
    private FusedLocationProviderClient fusedLocationClient;
    private EditText locationEdit;

    NavListener navListener;
    DataSync dataSync;
    List<String> seasonsList;
    
    Crop crop;
    User user;
    TextView updateLocation;
    public CropUpdateFragment() {
        // Required empty public constructor
    }

    public static CropUpdateFragment newInstance() {
        return new CropUpdateFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_crop_update, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        ObjectBox.init(context);
        dataSync = new DataSync(context);
        crop = new Crop();
        user = Utility.selectedGrower;

        nrcEdit = view.findViewById(R.id.editUID);
        yieldsEdit = view.findViewById(R.id.editYield1);
        editHectarageEdit = view.findViewById(R.id.editHectarage1);
        editVarietyEdit = view.findViewById(R.id.editVariety1);
        locationEdit = view.findViewById(R.id.gpsField);
        updateLocation = view.findViewById(R.id.update_location);

        cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
        cropTypeEdit = view.findViewById(R.id.cropType1);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);

        if (user != null){
            nrcEdit.setText(user.nrc);
        }
        confirmBtn = view.findViewById(R.id.buttonSubmit);

        String curreYear = "select year";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        seasonsList = new ArrayList<>(Arrays.asList(curreYear, "2024", "2025", "2026", "2027", "2028", "2029", "2030", "2031"));
        seasonSpinner = view.findViewById(R.id.seasonSpinner);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, seasonsList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        seasonSpinner.setAdapter(listAdapter);

        seasonSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                crop.Season = seasonsList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                String[] cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
                crop.Seed = cropTypeList[pos];
                crop.Crop = cropTypeList[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()){
                    crop.nrc = nrcEdit.getText().toString().trim();
                    crop.Yield = yieldsEdit.getText().toString().trim();
                    crop.Hectarage = editHectarageEdit.getText().toString().trim();
                    crop.Variety = editVarietyEdit.getText().toString().trim();
                    crop.GPS = locationEdit.getText().toString();

                    dataSync.putData(crop);
                    Toast.makeText(context, "Crop updated added.", Toast.LENGTH_SHORT).show();
                    popBack(R.id.nav_crop_update);
                }
            }
        });

        if (locationEdit.getText().toString().isEmpty()){
            getCoordinates();
        }

        updateLocation.setOnClickListener(v -> {
            getCoordinates();
        });
    }

    private boolean validateForm() {
        boolean valid = true;

        // Check if nrcEdit is empty
        if (nrcEdit.getText().toString().trim().isEmpty()) {
            nrcEdit.setError("NRC is required");
            valid = false;
        } else {
            nrcEdit.setError(null);
        }

        // Check if yieldsEdit is empty
        if (yieldsEdit.getText().toString().trim().isEmpty()) {
            yieldsEdit.setError("Yield is required");
            valid = false;
        } else {
            yieldsEdit.setError(null);
        }

        // Check if editHectarageEdit is empty
        if (editHectarageEdit.getText().toString().trim().isEmpty()) {
            editHectarageEdit.setError("Hectarage is required");
            valid = false;
        } else {
            editHectarageEdit.setError(null);
        }

        // Check if editVarietyEdit is empty
        if (editVarietyEdit.getText().toString().trim().isEmpty()) {
            editVarietyEdit.setError("Variety is required");
            valid = false;
        } else {
            editVarietyEdit.setError(null);
        }

        return valid;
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
                            utility.generalDialog("please give the app location permission and enable location");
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
        this.context = context;
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}