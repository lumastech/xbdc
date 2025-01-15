package com.edurole.ibuy.Contract;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import io.objectbox.Box;
import io.objectbox.BoxStore;


public class AddContractFragment extends Fragment {
    EditText growerId, yearEdit, hectaresEdit, cropEdit;

    Button confirmBtn;
    Context context;
    Utility utility;
    DataSync dataSync;
    private static BoxStore boxStore;
    Box<Contract> itemBox;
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
        dataSync = new DataSync(context);

        boxStore = ObjectBox.get();
        itemBox = boxStore.boxFor(Contract.class);

        growerId = view.findViewById(R.id.grower);
        yearEdit = view.findViewById(R.id.farming_season);
        hectaresEdit = view.findViewById(R.id.hectarage);
        cropEdit = view.findViewById(R.id.cropType);
        confirmBtn = view.findViewById(R.id.confirm_btn);

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()){
                    Contract contract = new Contract();
                    contract.nrc = growerId.getText().toString().trim();
                    contract.year = yearEdit.getText().toString().trim();
                    contract.hectares = hectaresEdit.getText().toString().trim();
                    contract.crop = cropEdit.getText().toString().trim();

                    itemBox.put(contract);

                    growerId.setText("");
                    yearEdit = view.findViewById(R.id.farming_season);
                    hectaresEdit.setText("");
                    cropEdit.setText("");


                    Toast.makeText(context, "Contract added.", Toast.LENGTH_SHORT).show();
                    dataSync.syncContracts();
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

        // Check if farmingSeason is empty
        if (yearEdit.getText().toString().trim().isEmpty()) {
            yearEdit.setError("Farming season is required");
            valid = false;
        } else {
            yearEdit.setError(null);
        }

        // Check if hectarage is empty
        if (hectaresEdit.getText().toString().trim().isEmpty()) {
            hectaresEdit.setError("Hectarage is required");
            valid = false;
        } else {
            hectaresEdit.setError(null);
        }

        // Check if cropType is empty
        if (cropEdit.getText().toString().trim().isEmpty()) {
            cropEdit.setError("Crop type is required");
            valid = false;
        } else {
            cropEdit.setError(null);
        }

        return valid;
    }
}