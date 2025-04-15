package com.edurole.ibuy.Bales;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.BluetoothHelper;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Bale;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class BaleCheckFragment extends Fragment {
    private EditText baleMoisture;
    Spinner baleComment, baleNtrm;
    MaterialAutoCompleteTextView baleClass;
    CheckBox baleStatus;
    private EditText baleID;
    private Button saveBtn, moistureBtn, classBtn, ntrmBtn;
    NavListener listener;

    View moistureCont, classCont, ntrmCont, mainCont, commentCont;
    ArrayAdapter<String> listAdapter;
    ArrayList<String> baleStatusList; // = new ArrayList<>(Arrays.asList("c100", "c200", "c300"));
    ArrayList<String> gradesList; // = new ArrayList<>(Arrays.asList("c100", "c200", "c300"));
    ArrayList<String> baleCommentList = new ArrayList<>(
            Arrays.asList("Moldy", "Mixed TFA", "Dry", "Wet", "Underweight", "Overweight", "NTRM", "Price dispute")
    );
    Bale bale;
    Utility utility;
    DataSync dataSync;
    Context context;
    String scanType;
    BluetoothHelper bluetoothHelper;
    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 100;

    public BaleCheckFragment() {
        // Required empty public constructor
    }

    public static BaleCheckFragment newInstance(String param1, String param2) {
        return new BaleCheckFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bale_check, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        scanType = Utility.BALE_SCAN_TYPE;
        Utility.BALE_SCAN_TYPE = null;
        bale = new Bale();
        bluetoothHelper = new BluetoothHelper(context);

        gradesList = dataSync.getGrades();

        baleMoisture = view.findViewById(R.id.etBaleMoisture);
        baleStatus = view.findViewById(R.id.etBaleStatus);
//        baleNtrm = view.findViewById(R.id.etBaleNTRM);
        baleID = view.findViewById(R.id.etBale);
        baleComment = view.findViewById(R.id.etComment);

        saveBtn = view.findViewById(R.id.confirm_btn);
        classBtn = view.findViewById(R.id.btClass);
        ntrmBtn = view.findViewById(R.id.btNtrm);
        moistureBtn = view.findViewById(R.id.btMoisture);

        mainCont = view.findViewById(R.id.main_cont);
        moistureCont = view.findViewById(R.id.moisture_cont);
        ntrmCont = view.findViewById(R.id.ntrm_cont);
        classCont = view.findViewById(R.id.class_cont);
        commentCont = view.findViewById(R.id.comment_cont);

        mainCont.setVisibility(View.GONE);
        moistureCont.setVisibility(View.GONE);
        ntrmCont.setVisibility(View.GONE);
        classCont.setVisibility(View.GONE);
        commentCont.setVisibility(View.GONE);

        baleID.setText(Utility.BALE_SCAN);

        baleClass = view.findViewById(R.id.etClass);


        listAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, gradesList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        baleClass.setAdapter(listAdapter);
        baleClass.setOnClickListener(v -> baleClass.showDropDown());

        baleClass.setOnItemClickListener((parent, iView, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            bale.setBaleClass(selectedItem);
        });

        listAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, baleCommentList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        baleComment.setAdapter(listAdapter);

        baleComment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                bale.setComment(baleCommentList.get(pos));
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        baleStatus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (baleStatus.isChecked()){
                    commentCont.setVisibility(View.VISIBLE);
                }else {
                    commentCont.setVisibility(View.GONE);
                }
            }
        });

        if (scanType != null){
            switch (scanType) {
                case "classify":
                    classCont.setVisibility(View.VISIBLE);
                    break;
                case "ntrm":
                    ntrmCont.setVisibility(View.VISIBLE);
                    break;
                case "moisture":
                    moistureCont.setVisibility(View.VISIBLE);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        bluetoothHelper.startDiscovery();
                    }
                    break;
            }
            mainCont.setVisibility(View.VISIBLE);
        }

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (baleStatus.isChecked()){
                    bale.setBaleStatus("Rejected");
                    if (scanType == "ntrm"){
                        bale.setNtrm("Rejected");
                    }
                }else {
                    bale.setBaleStatus(null);
                    if (scanType == "ntrm"){
                        bale.setNtrm("Accepted");
                    }
                }

//                if (!baleNtrm.getText().toString().trim().isEmpty()){
//                    bale.setNtrm(Float.parseFloat(baleNtrm.getText().toString().trim()));
//                }

                if (!baleMoisture.getText().toString().trim().isEmpty()){
                    bale.setMoisture(Float.parseFloat(baleMoisture.getText().toString().trim()));
                }

                if (!baleID.getText().toString().trim().isEmpty()){
                    bale.setId(Integer.parseInt(baleID.getText().toString().trim()));
                }else {
                    baleID.setError("Bale ID is required");
                    return;
                }
                post(bale);
            }
        });

        classBtn.setOnClickListener(v -> {
            Utility.BALE_SCAN_TYPE = "classify";
            if(listener != null){
                popBack();
                listener.onButtonClicked(R.id.nav_barcode_scanner);
            }
        });
        ntrmBtn.setOnClickListener(v -> {
            Utility.BALE_SCAN_TYPE = "ntrm";
            if(listener != null){
                popBack();
                listener.onButtonClicked(R.id.nav_barcode_scanner);
            }
        });
        moistureBtn.setOnClickListener(v -> {
            Utility.BALE_SCAN_TYPE = "moisture";
            if(listener != null){
                popBack();
                listener.onButtonClicked(R.id.nav_barcode_scanner);
            }
//            moistureCont.setVisibility(View.VISIBLE);
//            mainCont.setVisibility(View.VISIBLE);
//            bluetoothHelper.startDiscovery();
//            BThelper.connectToDevice("617032240004");
        });


    }

    private void post(Bale data){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().postBale(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()){
                        assert response.body() != null;
                        if (response.body().isSuccess()){
                            if (response.body().getMessage() != null){
                                Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Bale saved!", Toast.LENGTH_SHORT).show();
                            }
                            Utility.BALE_SCAN_TYPE = scanType;
                            if(listener != null){
                                popBack();
                                listener.onButtonClicked(R.id.nav_barcode_scanner);
                            }
                        }else{
                            if (response.body().getMessage() != null){
                                utility.generalDialog(response.body().getMessage());
                            } else {
                                utility.generalDialog("We received an expected response! Please try again");
                            }
                        }
                        dialog.dismiss();
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    private void popBack() {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(R.id.nav_bale_scanner, true);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            listener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(context, "Bluetooth permissions granted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Bluetooth permissions denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        bluetoothHelper.cleanup();
    }

}