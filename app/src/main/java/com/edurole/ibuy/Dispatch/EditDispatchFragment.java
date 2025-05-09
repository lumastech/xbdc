package com.edurole.ibuy.Dispatch;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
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
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditDispatchFragment extends Fragment {

    private EditText etFrom, etTo, etTransporter, etDriverName, etDriverNRC, etHorsePlateNum, etTrailerPlateNum,
            etTruckWeight;
    private Spinner etDispatchType, etMaterialType, actvStatus;
    private Button btnSubmit;
    Context context;
    Utility utility;
    private Dispatch dispatch;
    ArrayAdapter<String> statusAdapter;
    private static final String[] STATUS_OPTIONS = { "Pending", "In Transit", "Delivered", "Cancelled" };
    private static final String[] dispatch_type_OPTIONS = { "Local Movements", "3rd Party", "Shipments" }; // 'Local
                                                                                                           // Movements','',''
    private static final String[] material_type_OPTIONS = { "Select Option", "FCV", "BLY", "Cases", "All" };

    public EditDispatchFragment() {
        // Required empty public constructor
    }

    public static EditDispatchFragment newInstance() {
        return new EditDispatchFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_dispatch, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dispatch = new Dispatch();

        // Initialize all views
        etDispatchType = view.findViewById(R.id.etDispatchType);
        etMaterialType = view.findViewById(R.id.etMaterialType);
        etFrom = view.findViewById(R.id.etFrom);
        etTo = view.findViewById(R.id.etTo);
        etTransporter = view.findViewById(R.id.etTransporter);
        actvStatus = view.findViewById(R.id.actvStatus);
        etDriverName = view.findViewById(R.id.etDriverName);
        etDriverNRC = view.findViewById(R.id.etDriverNRC);
        etHorsePlateNum = view.findViewById(R.id.etHorsePlateNum);
        etTrailerPlateNum = view.findViewById(R.id.etTrailerPlateNum);
        etTruckWeight = view.findViewById(R.id.etTruckWeight);
        btnSubmit = view.findViewById(R.id.btnSubmit);

        // Setup status dropdown
        statusAdapter = new ArrayAdapter<>(context, R.layout.dropdown_item, STATUS_OPTIONS);
        actvStatus.setAdapter(statusAdapter);
        actvStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                dispatch.Status = STATUS_OPTIONS[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // Setup etDispatchType dropdown
        statusAdapter = new ArrayAdapter<>(context, R.layout.dropdown_item, dispatch_type_OPTIONS);
        etDispatchType.setAdapter(statusAdapter);
        etDispatchType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                dispatch.DispatchType = dispatch_type_OPTIONS[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // Setup status dropdown
        statusAdapter = new ArrayAdapter<>(context, R.layout.dropdown_item, material_type_OPTIONS);
        etMaterialType.setAdapter(statusAdapter);
        etMaterialType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                dispatch.MaterialType = material_type_OPTIONS[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // Handle form submission
        btnSubmit.setOnClickListener(v -> {
            if (validate()) {
                dispatch = createDispatchFromInput();
                post(dispatch);
            }
        });
    }

    private boolean validate() {
        boolean valid = true;

        if (dispatch.DispatchType == null) {
            valid = false;
            utility.setError(etDispatchType);
        }

        if (dispatch.MaterialType == null) {
            valid = false;
            utility.setError(etMaterialType);
        }

        if (etFrom.getText().toString().trim().isEmpty()) {
            valid = false;
            etFrom.setError("From location is required!");
        }

        if (etTo.getText().toString().trim().isEmpty()) {
            valid = false;
            etTo.setError("To location is required!");
        }

        if (etTransporter.getText().toString().trim().isEmpty()) {
            valid = false;
            etTransporter.setError("Transporter is required!");
        }

        if (etDriverName.getText().toString().trim().isEmpty()) {
            valid = false;
            etDriverName.setError("Driver Name is required!");
        }

        if (etDriverNRC.getText().toString().trim().isEmpty()) {
            valid = false;
            etDriverNRC.setError("Driver NRC is required!");
        }

        if (etHorsePlateNum.getText().toString().trim().isEmpty()) {
            valid = false;
            etHorsePlateNum.setError("Horse Plate Number is required!");
        }

        if (etTrailerPlateNum.getText().toString().trim().isEmpty()) {
            valid = false;
            etTrailerPlateNum.setError("Trailer Plate Number is required!");
        }

        return valid;
    }

    private Dispatch createDispatchFromInput() {
        dispatch.From = etFrom.getText().toString();
        dispatch.To = etTo.getText().toString();
        dispatch.Transporter = etTransporter.getText().toString();
        dispatch.DriverName = etDriverName.getText().toString().trim();
        dispatch.DriverNRC = etDriverNRC.getText().toString().trim();
        dispatch.HorsePlateNum = etHorsePlateNum.getText().toString().trim();
        dispatch.TrailerPlateNum = etTrailerPlateNum.getText().toString().trim();
        dispatch.TruckWeight = etTruckWeight.getText().toString().trim();

        return dispatch;
    }

    private void post(Dispatch data) {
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
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            Call<ApiResponse> registerResponseCall = Api.apiCall().postDispatch(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        if (response.body().isSuccess()) {
                            popBack();
                            Toast.makeText(context, "DISPATCH saved!", Toast.LENGTH_SHORT).show();
                        } else {
                            utility.generalDialog("We received Unexpected response! Please try again");
                        }
                        dialog.dismiss();
                    } else {
                        dialog.dismiss();
                        utility.generalDialog("We received Unexpected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : " + t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")) {
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        } else {
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    private void popBack() {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(R.id.nav_dispatch_edit, true);
    }
}