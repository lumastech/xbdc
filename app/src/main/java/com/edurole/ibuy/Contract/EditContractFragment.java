package com.edurole.ibuy.Contract;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;


public class EditContractFragment extends Fragment {

    private EditText nrcField, hectarageField, tbzNumberField, tpinField, EditReason;
    public EditContractFragment() {
        // Required empty public constructor
    }

    Contract contract;
    DataSync dataSync;
    Utility utility;
    Context context;

    private Spinner cropTypeEdit, yearSpinner;
    String[] cropTypeList;
    ArrayAdapter<String> listAdapter;
    ArrayList<String> seasonsList;

    public static EditContractFragment newInstance() {
        return new EditContractFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_contract, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        contract = Utility.selectedContract;

        if (contract == null){
            contract = new Contract();
        }

        // when we navigate directly from contracts list, the user wont be available. therefore we should get the nrc from contract object
        if (contract.nrc == null){
            contract.nrc = (Utility.selectedGrower != null ? Utility.selectedGrower.nrc : "");
        }

        // Initialize fields
        nrcField = view.findViewById(R.id.nrcField);
        hectarageField = view.findViewById(R.id.hectarageField);
        tbzNumberField = view.findViewById(R.id.tbzNumberField);
        tpinField = view.findViewById(R.id.tpinField);

        String curreYear = "select year";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        seasonsList = new ArrayList<>(Arrays.asList(curreYear, "2024", "2025", "2026", "2027", "2028", "2029", "2030", "2031"));
        yearSpinner = view.findViewById(R.id.yearSpinner);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, seasonsList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        yearSpinner.setAdapter(listAdapter);
        contract.Season = seasonsList.get(0);

        // Handle submit button click
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            if (validateForm()) {
                updateContractObject();
            }
        });

        cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
        cropTypeEdit = view.findViewById(R.id.cropField);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);

        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos != 0){
                    String[] cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
                    contract.Crop = cropTypeList[pos];
                    utility.removeError(cropTypeEdit);
                }else {
                    utility.setError(cropTypeEdit);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                contract.Season = seasonsList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        // Pre-fill fields with Contract data
        if (contract != null) {
            nrcField.setText(contract.nrc);
            hectarageField.setText(contract.Hectarage);
            tbzNumberField.setText(contract.tbznumber);
            tpinField.setText(contract.tpin);
        }
    }

    private void updateContractObject() {
        contract.nrc = nrcField.getText().toString();
        contract.Hectarage = hectarageField.getText().toString();
        contract.tbznumber = tbzNumberField.getText().toString();
        contract.tpin = tpinField.getText().toString();

        // Update sync status if needed
        contract.sync_status = "Local";
        dataSync.putData(contract);
        dataSync.updateGrowerStatus(contract.nrc);
        popBack(R.id.nav_contract_edit);
    }

    private boolean validateForm() {
        boolean valid = true;

        // Check if nrcField is empty
        if (nrcField.getText().toString().trim().isEmpty()) {
            nrcField.setError("Grower ID is required");
            valid = false;
        } else {
            nrcField.setError(null);
        }

        // Check if hectarage is empty
        if (hectarageField.getText().toString().trim().isEmpty()) {
            hectarageField.setError("Hectarage is required");
            valid = false;
        } else {
            hectarageField.setError(null);
        }

        if (contract.Crop == null || cropTypeEdit.getSelectedItemPosition() == 0) {
            utility.setError(cropTypeEdit);
            valid = false;
        } else {
            utility.removeError(cropTypeEdit);
        }

        return valid;
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}