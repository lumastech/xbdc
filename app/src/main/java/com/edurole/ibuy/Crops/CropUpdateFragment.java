package com.edurole.ibuy.Crops;

import android.content.Context;
import android.net.Uri;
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
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.edurole.ibuy.Contract.AddContractFragment;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import io.objectbox.Box;
import io.objectbox.BoxStore;

public class CropUpdateFragment extends Fragment {

    EditText growerId, yearEdit, hectaresEdit, cropEdit;

    Button confirmBtn;
    Context context;
    Utility utility;
    private static BoxStore boxStore;
    Box<Crop> itemBox;
    String[] cropTypeList = getResources().getStringArray(R.array.tobaccoTypes);
    ArrayAdapter<String> listAdapter;

    Button BSelectImage;
    Button cropSearchBtn;
    ImageView IVPreviewImage;
    int SELECT_PICTURE = 200;
    private Uri photoURI;
    private String currentPhotoPath;

    private View cont_0, cont_1, cont_2;
    TextView tbxNumber, growerName, nrcView;

    private EditText nrcEdit;
    private EditText barnsEdit;
    private EditText barnsizeEdit;
    private EditText shedEdit;
    private EditText yieldsEdit;
    private EditText editHectarageEdit;
    private EditText editVarietyEdit;
    private EditText editSeedEdit;

    private Spinner cropTypeEdit;
    private Spinner sponsorEdit;

    private String cropType = "";
    private String sponsor = "";

    private Button submitCropBtn;
    
    Crop crop;
    public CropUpdateFragment() {
        // Required empty public constructor
    }

    public static CropUpdateFragment newInstance(String param1, String param2) {
        return new CropUpdateFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_crop_update, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        ObjectBox.init(context);

        boxStore = ObjectBox.get();
        itemBox = boxStore.boxFor(Crop.class);

        nrcEdit = view.findViewById(R.id.editUID);
        barnsEdit = view.findViewById(R.id.barns);
        barnsizeEdit = view.findViewById(R.id.barnsize);
        shedEdit = view.findViewById(R.id.shed);
        yieldsEdit = view.findViewById(R.id.editYield1);
        editHectarageEdit = view.findViewById(R.id.editHectarage1);
        editVarietyEdit = view.findViewById(R.id.editVariety1);
        editSeedEdit = view.findViewById(R.id.editSeed1);

        cropTypeEdit = view.findViewById(R.id.cropType1);
        listAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cropTypeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        cropTypeEdit.setAdapter(listAdapter);
        
        confirmBtn = view.findViewById(R.id.buttonSubmit);

        cropTypeEdit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                String[] cropTypeList = getResources().getStringArray(R.array.tobaccoTypes);
                crop.setCroptype(cropTypeList[pos]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()){
                    Crop crop = new Crop();
                    crop.nrc = nrcEdit.getText().toString().trim();
                    crop.grower_id = growerId.getText().toString().trim();
                    crop.barn = barnsEdit.getText().toString().trim();
                    crop.barnSize = barnsizeEdit.getText().toString().trim();
                    crop.sheds = shedEdit.getText().toString().trim();
                    crop.yield = yieldsEdit.getText().toString().trim();
                    crop.hectarage = editHectarageEdit.getText().toString().trim();
                    crop.variety = editVarietyEdit.getText().toString().trim();
                    crop.seed = editSeedEdit.getText().toString().trim();

                    itemBox.put(crop);

                    growerId.setText("");
                    yearEdit = view.findViewById(R.id.farming_season);
                    hectaresEdit.setText("");
                    cropEdit.setText("");

                    Toast.makeText(context, "Crop updated added.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean validateForm() {
        boolean valid = true;

        // Check if nrcEdit is empty
        if (nrcEdit.getText().toString().trim().isEmpty()) {
            nrcEdit.setError("NRC is required");
            valid = false;
        } else {
            nrcEdit.setError(null);
        }

        // Check if barnsEdit is empty
        if (barnsEdit.getText().toString().trim().isEmpty()) {
            barnsEdit.setError("Number of barns is required");
            valid = false;
        } else {
            barnsEdit.setError(null);
        }

        // Check if barnsizeEdit is empty
        if (barnsizeEdit.getText().toString().trim().isEmpty()) {
            barnsizeEdit.setError("Barn size is required");
            valid = false;
        } else {
            barnsizeEdit.setError(null);
        }

        // Check if shedEdit is empty
        if (shedEdit.getText().toString().trim().isEmpty()) {
            shedEdit.setError("Shed size is required");
            valid = false;
        } else {
            shedEdit.setError(null);
        }

        // Check if yieldsEdit is empty
        if (yieldsEdit.getText().toString().trim().isEmpty()) {
            yieldsEdit.setError("Yield is required");
            valid = false;
        } else {
            yieldsEdit.setError(null);
        }

        // Check if editHectarageEdit is empty
        if (editHectarageEdit.getText().toString().trim().isEmpty()) {
            editHectarageEdit.setError("Hectarage is required");
            valid = false;
        } else {
            editHectarageEdit.setError(null);
        }

        // Check if editVarietyEdit is empty
        if (editVarietyEdit.getText().toString().trim().isEmpty()) {
            editVarietyEdit.setError("Variety is required");
            valid = false;
        } else {
            editVarietyEdit.setError(null);
        }

        // Check if editSeedEdit is empty
        if (editSeedEdit.getText().toString().trim().isEmpty()) {
            editSeedEdit.setError("Seed type is required");
            valid = false;
        } else {
            editSeedEdit.setError(null);
        }

        return valid;
    }
}