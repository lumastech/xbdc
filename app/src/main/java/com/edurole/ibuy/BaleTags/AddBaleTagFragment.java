package com.edurole.ibuy.BaleTags;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.Models.User;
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

public class AddBaleTagFragment extends Fragment {
    private EditText etGrowerID, etBales;
    private MaterialAutoCompleteTextView etType;
    Utility utility;
    Context context;
    BaleTagsRequest baleTagsRequest;
    Button btnSubmit;
    User user;
    NavListener NavListener;
    ArrayAdapter<String> listAdapter;
    ArrayList<String> typeList = new ArrayList<>(Arrays.asList(
            "FCV",  // Flue Cured Virginia
            "BUR",  // Burley
            "ORN",  // Oriental
            "DFC"   // Dark Fired
    ));

    public AddBaleTagFragment() {
        // Required empty public constructor
    }

    public static AddBaleTagFragment newInstance() {
        return new AddBaleTagFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_bale_tag, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        context = getContext();
        utility = new Utility(context);
        user = Utility.selectedGrower;

        etGrowerID = view.findViewById(R.id.etGrowerID);
        etBales = view.findViewById(R.id.etBales);
        etType = view.findViewById(R.id.etType);
        btnSubmit = view.findViewById(R.id.btnSubmit);

        listAdapter = new ArrayAdapter<>(requireContext(), R.layout.dropdown_item, typeList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        etType.setAdapter(listAdapter);
        etType.setOnClickListener(v -> etType.showDropDown());

        etType.setOnItemClickListener((parent, iView, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            baleTagsRequest.setType(selectedItem);
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(etType.getWindowToken(), 0);
        });

        baleTagsRequest = Utility.selectedBaleTagRequest;
        preFill(baleTagsRequest);
        if (baleTagsRequest == null) {
            baleTagsRequest = new BaleTagsRequest();
        }
        Utility.selectedBaleTagRequest = null;

        btnSubmit.setOnClickListener(v -> {
            if (validate()) {
                baleTagsRequest.setGrowerID(etGrowerID.getText().toString());
                baleTagsRequest.setBales(Integer.parseInt(etBales.getText().toString()));
                post(baleTagsRequest);
            }
        });

        if (user != null) {
            etGrowerID.setText(user.nrc);
            etGrowerID.setEnabled(false);
        }
    }

    private boolean validate() {
        boolean valid = true;

        if (etGrowerID.getText().toString().trim().isEmpty() && baleTagsRequest.getGrowerID() == null) {
            valid = false;
            etGrowerID.setError("Grower ID is required!");
        }

        if (etBales.getText().toString().trim().isEmpty()) {
            valid = false;
            etBales.setError("Number of Bales is required!");
        }

        if (etType.getText().toString().trim().isEmpty()) {
            valid = false;
            etType.setError("Please select a Tobacco Type");
        }

        return valid;
    }

    private void post(BaleTagsRequest data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "", "Please wait...", true);

        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            Call<ApiResponse> call = Api.apiCall().postBaleTagRequest(data, utility.token());
            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        if (response.body().isSuccess()) {
                            popBack(R.id.nav_add_bale_tag);
                            Toast.makeText(context, "Bale tag request saved!", Toast.LENGTH_SHORT).show();
                        } else {
                            if (response.body().getStatus() != null) {
                                utility.dialog(response.body().getStatus());
                            } else {
                                utility.dialog("We received an unexpected response! Please try again");
                            }
                        }
                        dialog.dismiss();
                    } else {
                        dialog.dismiss();
                        utility.dialog("We received an unexpected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : " + t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")) {
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.dialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        } else {
            dialog.dismiss();
            utility.dialog("There is no Internet connection!");
        }
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }

    private void preFill(BaleTagsRequest request) {
        if (request != null) {
            etGrowerID.setText(request.getGrowerID());
            etBales.setText(String.valueOf(request.getBales()));
            etType.setText(request.getType());
            if (!etGrowerID.getText().toString().trim().isEmpty()) {
                etGrowerID.setEnabled(false);
            }
            btnSubmit.setText("UPDATE");
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            NavListener = (NavListener) context;
        }
    }
}
