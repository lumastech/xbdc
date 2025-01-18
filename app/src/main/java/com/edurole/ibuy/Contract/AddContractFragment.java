package com.edurole.ibuy.Contract;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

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
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.objectbox.Box;
import io.objectbox.BoxStore;


public class AddContractFragment extends Fragment {
    EditText growerId, hectaresEdit, tpinEdit, dobEdit, tbzidEdit, clubEdit;

    Button confirmBtn;
    Contract contract;
    Context context;
    Utility utility;
    DataSync dataSync;
    private static BoxStore boxStore;
    Box<Contract> itemBox;
    String[] cropTypeList;

    private Spinner cropTypeEdit;
    private Spinner yearSpinner;
    List<String> seasonsList;
    ArrayAdapter<String> listAdapter;
    public AddContractFragment() {
        // Required empty public constructor
    }

    public static AddContractFragment newInstance(String param1, String param2) {
        return new AddContractFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_contract, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        ObjectBox.init(context);
        contract = new Contract();

        dataSync = new DataSync(context);

        boxStore = ObjectBox.get();
        itemBox = boxStore.boxFor(Contract.class);

        growerId = view.findViewById(R.id.grower);
        hectaresEdit = view.findViewById(R.id.hectarage);
//        cropEdit = view.findViewById(R.id.cropType);
        confirmBtn = view.findViewById(R.id.confirm_btn);

        cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
        cropTypeEdit = view.findViewById(R.id.cropType1);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);

        String curreYear = "select year";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        seasonsList = new ArrayList<>(Arrays.asList(curreYear, "2024", "2025", "2026", "2027", "2028", "2029", "2030", "2031"));
        yearSpinner = view.findViewById(R.id.yearSpinner);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, seasonsList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        yearSpinner.setAdapter(listAdapter);

        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                String[] cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
                contract.crop = cropTypeList[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                contract.year = seasonsList.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()){
                    contract = new Contract();
                    contract.nrc = growerId.getText().toString().trim();
                    contract.hectares = hectaresEdit.getText().toString().trim();
                    contract.tbznumber = tbzidEdit.getText().toString().trim();
                    contract.dob = dobEdit.getText().toString().trim();
                    contract.tpin = tpinEdit.getText().toString().trim();
                    contract.club = clubEdit.getText().toString().trim();
                    itemBox.put(contract);
                    dataSync.syncContracts();
                    growerId.setText("");
                    hectaresEdit.setText("");
                    Toast.makeText(context, "Contract added.", Toast.LENGTH_SHORT).show();

                }
            }
        });
    }

    private boolean validateForm() {
        boolean valid = true;

        // Check if growerId is empty
        if (growerId.getText().toString().trim().isEmpty()) {
            growerId.setError("Grower ID is required");
            valid = false;
        } else {
            growerId.setError(null);
        }

        // Check if hectarage is empty
        if (hectaresEdit.getText().toString().trim().isEmpty()) {
            hectaresEdit.setError("Hectarage is required");
            valid = false;
        } else {
            hectaresEdit.setError(null);
        }

        // Check if tbs number is empty
        if (tbzidEdit.getText().toString().trim().isEmpty()) {
            tbzidEdit.setError("TBZ Number is required");
            valid = false;
        } else {
            tbzidEdit.setError(null);
        }

        // Check if T-PIN is empty
        if (tpinEdit.getText().toString().trim().isEmpty()) {
            tpinEdit.setError("T-PIN is required");
            valid = false;
        } else {
            tpinEdit.setError(null);
        }

        // Check if date of birth is empty
        if (dobEdit.getText().toString().trim().isEmpty()) {
            dobEdit.setError("Date of birth is required");
            valid = false;
        } else {
            dobEdit.setError(null);
        }

        // Check if Club name is empty
        if (clubEdit.getText().toString().trim().isEmpty()) {
            clubEdit.setError("Club name is required");
            valid = false;
        } else {
            clubEdit.setError(null);
        }

        return valid;
    }
}