package com.edurole.ibuy.Growers;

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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.ArrayList;


public class EditGrowerFragment extends Fragment {

    private EditText firstNameField, middleNameField, surnameField, roleField, statusField,
            townField, typeField, phoneField, locationField, emailField, genderField, addressField,
            districtField, provinceField, countryField, usernameField, uidField, nrcField, dobField;
    private Spinner clubField;
    ArrayList<CharSequence> clubs;
    ArrayAdapter<CharSequence> adapter;

    private User user;
    DataSync dataSync;
    Utility utility;
    Context context;

    public EditGrowerFragment() {
        // Required empty public constructor
    }


    public static EditGrowerFragment newInstance(String param1, String param2) {
        return new EditGrowerFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_grower, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);

        // Initialize fields
        firstNameField = view.findViewById(R.id.firstNameField);
        middleNameField = view.findViewById(R.id.middleNameField);
        surnameField = view.findViewById(R.id.surnameField);
        roleField = view.findViewById(R.id.roleField);
        statusField = view.findViewById(R.id.statusField);
        townField = view.findViewById(R.id.townField);
        typeField = view.findViewById(R.id.typeField);
        phoneField = view.findViewById(R.id.phoneField);
        locationField = view.findViewById(R.id.locationField);
        emailField = view.findViewById(R.id.emailField);
        genderField = view.findViewById(R.id.genderField);
        addressField = view.findViewById(R.id.addressField);
        districtField = view.findViewById(R.id.districtField);
        provinceField = view.findViewById(R.id.provinceField);
        countryField = view.findViewById(R.id.countryField);
        usernameField = view.findViewById(R.id.usernameField);
        uidField = view.findViewById(R.id.uidField);
        nrcField = view.findViewById(R.id.nrcField);
        dobField = view.findViewById(R.id.dobField);
        clubField = view.findViewById(R.id.clubField);

        // Handle submit button click
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            updateUserObject();
            Utility.selectedGrower = user;
            popBack(R.id.nav_grower_edit);
        });

        preFillInfo();

        // clubs SPINNER
        clubs = dataSync.getClubs();
        adapter = new ArrayAdapter<>(context,  android.R.layout.simple_spinner_item, clubs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        clubField.setAdapter(adapter);

        clubField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                if (!clubs.isEmpty()){
                    user.club = clubs.get(pos).toString();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        dobField.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    utility.showDatePickerDialog(dobField);
                }
            }
        });

        dobField.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                utility.showDatePickerDialog(dobField);
            }
        });
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }


    public void preFillInfo(){
        user = Utility.selectedGrower;
        // Pre-fill the EditText fields with the User object data
        if (user != null) {
            firstNameField.setText(user.getFirstName());
            middleNameField.setText(user.getMiddleName());
            surnameField.setText(user.getSurname());
//            roleField.setText(user.getRole());
            statusField.setText(user.getStatus());
            townField.setText(user.getTown());
            typeField.setText(user.getType());
            phoneField.setText(user.getPhone());
            locationField.setText(user.getLocation());
            emailField.setText(user.getEmail());
            genderField.setText(user.getGender());
            addressField.setText(user.getAddress());
            districtField.setText(user.getDistrict());
            provinceField.setText(user.getProvince());
            countryField.setText(user.getCountry());
//            usernameField.setText(user.getUsername());
//            uidField.setText(user.getUid());
            nrcField.setText(user.getNrc());
            dobField.setText(user.getDob());
            if (clubs != null) {
                clubField.setSelection(clubs.indexOf(user.getClub()));
            }
        }
    }

    // Method to update the User object with the data from the fields
    private void updateUserObject() {
        user.setFirstName(firstNameField.getText().toString());
        user.setMiddleName(middleNameField.getText().toString());
        user.setSurname(surnameField.getText().toString());
        user.setRole(roleField.getText().toString());
        user.setStatus(statusField.getText().toString());
        user.setTown(townField.getText().toString());
        user.setType(typeField.getText().toString());
        user.setPhone(phoneField.getText().toString());
        user.setLocation(locationField.getText().toString());
        user.setEmail(emailField.getText().toString());
        user.setGender(genderField.getText().toString());
        user.setAddress(addressField.getText().toString());
        user.setDistrict(districtField.getText().toString());
        user.setProvince(provinceField.getText().toString());
        user.setCountry(countryField.getText().toString());
        user.setUsername(usernameField.getText().toString());
        user.setUid(uidField.getText().toString());
        user.setNrc(nrcField.getText().toString());
        user.setDob(dobField.getText().toString());
        user.setSync_status("Local");

        dataSync.putData(user);
    }
}