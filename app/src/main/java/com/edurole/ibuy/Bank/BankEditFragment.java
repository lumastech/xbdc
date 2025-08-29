package com.edurole.ibuy.Bank;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.SortCode;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class BankEditFragment extends Fragment {
    private Bank bank;
    DataSync dataSync;
    Utility utility;
    Context context;
    private EditText nrcField, accountNoField, accountBeneficiaryField;
    Spinner bankNameField;
    Spinner branchCodeField;
    ArrayAdapter<String> bankListAdapter;
    ArrayAdapter<String> branchListAdapter;
    public List<String> branchNames = new ArrayList<>(Collections.singleton("Select Bank First"));
    public List<String> bankNames = new ArrayList<>(Collections.singleton("Select Bank"));
    public BankEditFragment() {
        // Required empty public constructor
    }

    public static BankEditFragment newInstance() {
        return new BankEditFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bank_edit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        bank = Utility.selectedBank;
        bankNames = dataSync.getBankList();


        if (bank == null){
            bank = new Bank();
        }
        bank.nrc = Utility.selectedGrower.nrc;

        // Initialize fields
        nrcField = view.findViewById(R.id.nrcField);
        bankNameField = view.findViewById(R.id.bankNameField);
        branchCodeField = view.findViewById(R.id.branchCodeField);
        accountNoField = view.findViewById(R.id.accountNoField);
        accountBeneficiaryField = view.findViewById(R.id.accountBeneficiaryField);

        branchListAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, branchNames);
        branchListAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);

        bankListAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, bankNames);
        bankListAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        bankNameField.setAdapter(bankListAdapter);

        bankNameField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos != 0) {
                    bank.BankName = bankNames.get(pos);
                    branchNames = dataSync.getBranchList(bankNames.get(pos));
                    branchListAdapter.clear();
                    branchListAdapter.addAll(branchNames);
                    branchListAdapter.notifyDataSetChanged();
                    branchCodeField.setSelection(0, true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });


        branchCodeField.setAdapter(branchListAdapter);
        branchCodeField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos != 0) {
                    bank.Branch = branchNames.get(pos);
                    SortCode st = dataSync.getSortCode(bank.BankName, bank.Branch);
                    if (st != null) {
                        bank.BankCodeID = st.ID;
                        bank.BranchCode = st.Sort;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        // Pre-fill data
        if (bank != null) {
            nrcField.setText(bank.nrc);
            if (bank.BankName != null && bankNames.indexOf(bank.BankName) != 0){
                bankNameField.setSelection(bankNames.indexOf(bank.BankName));
                branchNames = dataSync.getBranchList(bank.BankName);
                branchListAdapter.clear();
                branchListAdapter.addAll(branchNames);
                branchListAdapter.notifyDataSetChanged();
                branchCodeField.setSelection(branchNames.indexOf(bank.Branch));
            }
            accountNoField.setText(bank.AccountNo);
            accountBeneficiaryField.setText(bank.AccountBeneficiary);
        }

        // Submit button handler
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            updateBankObject();
        });
    }

    private void updateBankObject() {
        bank.nrc = nrcField.getText().toString();
        bank.AccountNo = accountNoField.getText().toString();
        bank.AccountBeneficiary = accountBeneficiaryField.getText().toString();

        // Update sync status
        bank.sync_status = "Local";
        dataSync.putData(bank);
        dataSync.updateGrowerStatus(bank.nrc);
        Toast.makeText(getContext(), "Bank details saved!", Toast.LENGTH_SHORT).show();
        popBack(R.id.nav_bank_edit);
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}