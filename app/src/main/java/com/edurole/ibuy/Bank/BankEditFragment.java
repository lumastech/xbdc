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
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;


public class BankEditFragment extends Fragment {
    private Bank bank;
    DataSync dataSync;
    Utility utility;
    Context context;
    private EditText nrcField, bankNameField, branchCodeField, accountNoField, accountBeneficiaryField;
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

        // Pre-fill data
        if (bank != null) {
            nrcField.setText(bank.nrc);
            bankNameField.setText(bank.BankName);
            branchCodeField.setText(bank.BranchCode);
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
        bank.BankName = bankNameField.getText().toString();
        bank.BranchCode = branchCodeField.getText().toString();
        bank.AccountNo = accountNoField.getText().toString();
        bank.AccountBeneficiary = accountBeneficiaryField.getText().toString();

        // Update sync status
        bank.sync_status = "Local";
        dataSync.putData(bank);
        Toast.makeText(getContext(), "Bank details saved!", Toast.LENGTH_SHORT).show();
        popBack(R.id.nav_bank_edit);
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}