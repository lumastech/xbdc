package com.edurole.ibuy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Club;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Grade;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.InputType;
import com.edurole.ibuy.Models.Inspection;
import com.edurole.ibuy.Models.SortCode;
import com.edurole.ibuy.Models.User;


public class SettingsFragment extends Fragment {
    Context context;
    Utility utility;
    DataSync dataSync;
    Button clearAllBtn,logoutBtn;
    private TextView clearLabel, userName, userEmail, userRole, userNrc, userPhone;
    private User user;



    public SettingsFragment() {
        // Required empty public constructor
    }

    public static SettingsFragment newInstance() {
        return new SettingsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getActivity();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        user = utility.getProfile();

        clearAllBtn = view.findViewById(R.id.clear_data);
        logoutBtn = view.findViewById(R.id.logout_btn);

        clearLabel = view.findViewById(R.id.clear_label);
        userName = view.findViewById(R.id.user_name);
        userEmail = view.findViewById(R.id.user_email);
        userRole = view.findViewById(R.id.user_role);
        userNrc = view.findViewById(R.id.user_nrc);
        userPhone = view.findViewById(R.id.user_phone);

        updateCounts();

        if (user != null) {
            userName.setText(user.getUsername());
            userEmail.setText("");
            userRole.setText(user.role);
            userNrc.setText(user.nrc);
            userPhone.setText("");
        } else {
            userName.setText("Default User");
            userEmail.setText("default.user@example.com");
            userRole.setText("Default Role");
            userNrc.setText("123456/78/9");
            userPhone.setText("123-456-7890");
        }

        clearAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Clear all local data")
                        .setMessage("Are you sure you want to clear all local data? \nThis action cannot be undone! If you have grower on local tab will be lost and all data related to them. \nMake sure you refresh before you clear.")
                        .setPositiveButton("Yes clear all", (dialog, which) -> {
                            dataSync.userBox.removeAll();
                            dataSync.inputBox.removeAll();
                            dataSync.bankBox.removeAll();
                            dataSync.cropBox.removeAll();
                            dataSync.contractBox.removeAll();
                            dataSync.clubBox.removeAll();
                            dataSync.gradeBox.removeAll();
                            dataSync.inputTypeBox.removeAll();
                            dataSync.sortCodeBox.removeAll();
                            dataSync.inspectionBox.removeAll();
                            dataSync.questionBox.removeAll();
                            updateCounts();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });


    }

    private void updateCounts() {
        clearLabel.setText("Clear Data: " + dataSync.countGrowers(null));
    }
}