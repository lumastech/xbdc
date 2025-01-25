package com.edurole.ibuy.Growers;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import com.edurole.ibuy.Contract.ContractAdapter;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BankFragment extends Fragment {
    public Spinner BankName;
    public EditText BranchCode;
    public EditText AccountNo;
    public EditText AccountBeneficiary;
    Bank bank;
    Utility utility;
    Context context;
    Button confirmBtm;
    DataSync dataSync;

    NavListener navListener;
    ArrayAdapter<String> listAdapter;
    List<String> banklist;

    public BankFragment() {
        // Required empty public constructor
    }


    public static com.edurole.ibuy.Contract.ContractFragment newInstance(String param1, String param2) {
        return new com.edurole.ibuy.Contract.ContractFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bank, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        dataSync = new DataSync(context);
        BankName = view.findViewById(R.id.bank_name);
        BranchCode = view.findViewById(R.id.branch_code);
        AccountNo = view.findViewById(R.id.account_number);
        AccountBeneficiary = view.findViewById(R.id.AccountBeneficiary);
        confirmBtm = view.findViewById(R.id.confirm_btn);

        bank = new Bank();

        banklist = new ArrayList<>(Arrays.asList("Select Bank", "ZANACO", "FNB", "ZICB"));
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, banklist);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        BankName.setAdapter(listAdapter);



        BankName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                bank.BankName = banklist.get(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        confirmBtm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (formValidator()){
                    dataSync.putData(bank);
                }
            }
        });
    }

    public boolean formValidator(){
        boolean validate = true;
        if (bank.BankName == null || bank.BankName.equals("Select Bank")){
            validate = false;
            Toast.makeText(context, "Please Select a Bank", Toast.LENGTH_SHORT).show();
        }

        if (BranchCode.getText().toString().trim().isEmpty()){
            validate = false;
            BranchCode.setError("Branch Code is required");
        } else {
            BranchCode.setError(null);
        }

        if (AccountNo.getText().toString().trim().isEmpty()){
            validate = false;
            AccountNo.setError("Account Number is required");
        } else {
            AccountNo.setError(null);
        }

        if (AccountBeneficiary.getText().toString().trim().isEmpty()){
            validate = false;
            AccountBeneficiary.setError("Account Beneficiary is required");
        } else {
            AccountBeneficiary.setError(null);
        }
        return validate;
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}