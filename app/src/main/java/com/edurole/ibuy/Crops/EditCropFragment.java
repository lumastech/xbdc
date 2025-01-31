package com.edurole.ibuy.Crops;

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
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;


public class EditCropFragment extends Fragment {

    private EditText hectarageField, varietyField, yieldField,
            seasonField, gpsField, nrcField;
    Crop crop;
    private User user;
    DataSync dataSync;
    Utility utility;
    Context context;
    private Spinner cropTypeEdit;
    String[] cropTypeList;
    ArrayAdapter<String> listAdapter;


    public EditCropFragment() {
        // Required empty public constructor
    }


    public static EditCropFragment newInstance() {
        return new EditCropFragment();

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_crop, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        user = Utility.selectedGrower;
        crop = Utility.selectedCrop;

        // Initialize fields
        hectarageField = view.findViewById(R.id.hectarageField);
        varietyField = view.findViewById(R.id.varietyField);
        yieldField = view.findViewById(R.id.yieldField);
        seasonField = view.findViewById(R.id.seasonField);
        gpsField = view.findViewById(R.id.gpsField);
        nrcField = view.findViewById(R.id.nrcField);

        cropTypeList = context.getResources().getStringArray(R.array.tobaccoTypes);
        cropTypeEdit = view.findViewById(R.id.cropField);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);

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

        // Handle submit button click
        Button submitButton = view.findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> {
            updateCropObject();
        });

        // Pre-fill the fields with Crop data
        if (crop != null) {
            hectarageField.setText(crop.Hectarage);
            varietyField.setText(crop.Variety);
            yieldField.setText(crop.Yield);
            seasonField.setText(crop.Season);
            gpsField.setText(crop.GPS);
            nrcField.setText(user.nrc);
        }
    }

    private void updateCropObject() {
        crop.Hectarage = hectarageField.getText().toString();
        crop.Variety = varietyField.getText().toString();
        crop.Yield = yieldField.getText().toString();
        crop.Season = seasonField.getText().toString();
        crop.GPS = gpsField.getText().toString();
        crop.nrc = nrcField.getText().toString();
        crop.sync_status = "Local";

        dataSync.putData(crop);
        popBack(R.id.nav_crop_edit);
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }

}