package com.edurole.ibuy.Input;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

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
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;


public class InputEditFragment extends Fragment {
    private Input input;
    DataSync dataSync;
    Utility utility;
    Context context;
    private Spinner yearSpinner, unitField, inputNameField;
    ArrayAdapter<String> listAdapter;
    ArrayList<String> seasonsList, inputNameList, unitList;

    // Declare EditText fields
    private EditText nrcField, quantityField;
    public InputEditFragment() {
        // Required empty public constructor
    }

    public static InputEditFragment newInstance() {
        return new InputEditFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_input_edit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        input = Utility.selectedInput;

        if (input == null){
            input = new Input();
        }

        // when we navigate directly from contracts list, the user wont be available. therefore we should get the nrc from contract object
        if (input.nrc == null){
            input.nrc = (Utility.selectedGrower != null ? Utility.selectedGrower.nrc : "");
        }

        if (input.GrowerID == null){
            input.GrowerID = (Utility.selectedGrower != null ? Utility.selectedGrower.uid : "");
        }
        // Initialize fields
        nrcField = view.findViewById(R.id.nrcField);
        inputNameField = view.findViewById(R.id.inputNameField);
        quantityField = view.findViewById(R.id.quantityField);
        unitField = view.findViewById(R.id.unitField);

        String curreYear = "select year";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        /* ********************************************************************************************
            Season spinner
         */
        seasonsList = new ArrayList<>(Arrays.asList(curreYear, "2024", "2025", "2026", "2027", "2028", "2029", "2030", "2031"));
        yearSpinner = view.findViewById(R.id.yearSpinner);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, seasonsList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        yearSpinner.setAdapter(listAdapter);

        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                input.Season = seasonsList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        /* ********************************************************************************************
            input name spinner
         */
        inputNameList = new ArrayList<>(Arrays.asList("Main Inputs CAN", "Main Inputs NPK", "Nursery Inputs Chem Pack", "Nursery Inputs S Comp"));
        inputNameField = view.findViewById(R.id.inputNameField);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, inputNameList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        inputNameField.setAdapter(listAdapter);

        inputNameField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                input.InputName = inputNameList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        /* ********************************************************************************************
            input unit spinner
         */
        unitList = new ArrayList<>(Arrays.asList("kg", "g", "L"));
        unitField = view.findViewById(R.id.unitField);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, unitList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        unitField.setAdapter(listAdapter);

        unitField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                input.Unit = unitList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        // Pre-fill fields with Input data
        if (input != null) {
            nrcField.setText(input.nrc);
            quantityField.setText(String.valueOf(input.Quantity));
            if (input.Season != null) {
                yearSpinner.setSelection(seasonsList.indexOf(input.Season));
            }

            if (input.InputName != null) {
                inputNameField.setSelection(inputNameList.indexOf(input.InputName));
            }

            if (input.Unit != null) {
                unitField.setSelection(unitList.indexOf(input.Unit));
            }
        }

        // Submit button handler
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            updateInputObject();
        });


    }

    private void updateInputObject() {
        input.nrc = nrcField.getText().toString();
        input.Quantity = Double.parseDouble(quantityField.getText().toString());
        input.sync_status = "Local";

        dataSync.putData(input);
        popBack(R.id.nav_input_edit);
        Toast.makeText(context, "Input saved!", Toast.LENGTH_SHORT).show();
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}