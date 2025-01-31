package com.edurole.ibuy.Crops;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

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

    NavListener navListener;
    DataSync dataSync;
    List<String> seasonsList;
    
    Crop crop;
    User user;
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

                    dataSync.putData(crop);
                    Toast.makeText(context, "Crop updated added.", Toast.LENGTH_SHORT).show();
                    popBack(R.id.nav_crop_update);
                }
            }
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