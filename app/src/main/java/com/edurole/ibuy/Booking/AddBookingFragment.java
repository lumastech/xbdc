package com.edurole.ibuy.Booking;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.DatePickerDialog;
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
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.Models.QuotaData;
import com.edurole.ibuy.Models.ResponseData;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import android.widget.TextView;

import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddBookingFragment extends Fragment {
    private EditText etGrowerID, etBales, etSaleDate, etNrc;
    private MaterialAutoCompleteTextView etSalesFloor;
    private TextView tvGrower, tvQuota, tvQuotaUsed;
    private CardView quotaCard;
    private ProgressDialog quotaDialog;
    private boolean quotaExceeded = false;
    Utility utility;
    Context context;
    DataSync dataSync;
    FloorBooking floorBooking;
    Button btnSubmit;
    User user;
    NavListener NavListener;
    ArrayAdapter<String> listAdapter;
    ArrayList<String> floorsList = new ArrayList<>(Arrays.asList(
            "CHI", // BuyLeaf Chipata
            "CHO", // BuyLeaf Choma
            "LUN", // BuyLeaf Lundazi
            "MUL", // BuyLeaf Mulilima
            "NKE", // BuyLeaf Nkeyema
            "TAZ" // TAZ Lusaka
    ));

    public AddBookingFragment() {
        // Required empty public constructor
    }

    public static AddBookingFragment newInstance(String param1, String param2) {
        return new AddBookingFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        user = Utility.selectedGrower;


        etBales = view.findViewById(R.id.etBales);
        etSaleDate = view.findViewById(R.id.etSaleDate);
        etSalesFloor = view.findViewById(R.id.etSalesFloor);
        etNrc = view.findViewById(R.id.etNrc);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        tvGrower = view.findViewById(R.id.grower);
        tvQuota = view.findViewById(R.id.quota);
        tvQuotaUsed = view.findViewById(R.id.quota_used);
        quotaCard = view.findViewById(R.id.quota_card);

        listAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, floorsList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        etSalesFloor.setAdapter(listAdapter);
        etSalesFloor.setOnClickListener(v -> etSalesFloor.showDropDown());

        etSalesFloor.setOnItemClickListener((parent, iView, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            floorBooking.setSalesFloor(selectedItem);
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(etSalesFloor.getWindowToken(), 0);
        });

        // Set up DatePickerDialog for Sale Date
        etSaleDate.setOnClickListener(v -> {
            utility.showDatePickerDialog(etSaleDate);
        });

        // Initialize EditText fields
        floorBooking = Utility.selectedBooking;
        preFill(floorBooking);
        if (floorBooking == null) {
            floorBooking = new FloorBooking();
        }
        Utility.selectedBooking = null;

        // Submit button click handler
        btnSubmit.setOnClickListener(v -> {
            if (validate()) {
                // Retrieve data from fields
                floorBooking.setBales(etBales.getText().toString());
                floorBooking.setSaleDate(etSaleDate.getText().toString());
                floorBooking.setNrc(etNrc.getText().toString());
                post(floorBooking);
            }
        });

        etNrc.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String nrc = etNrc.getText().toString().trim();
                if (!nrc.isEmpty()) {
                    fetchQuota(nrc);
                }
            }
        });

        // Determine the grower ID to fetch quota for on create
        String quotaTarget = null;
        if (user != null) {
            etNrc.setText(user.nrc);
//            etNrc.setEnabled(false);
            quotaTarget = user.nrc;
        } else if (floorBooking.getGrowerID() != null && !floorBooking.getGrowerID().isEmpty()) {
            quotaTarget = floorBooking.getGrowerID();
        }
        if (quotaTarget != null) {
            fetchQuota(quotaTarget);
        }
    }

    private boolean validate() {
        boolean valid = true;

        if (etNrc.getText().toString().trim().isEmpty() && floorBooking.getGrowerID() == null) {
            valid = false;
            etNrc.setError("NRC is required!");
        }

        if (etBales.getText().toString().trim().isEmpty()) {
            valid = false;
            etBales.setError("Number of Bales is required!");
        }

        if (etSalesFloor.getText().toString().trim().isEmpty()) {
            valid = false;
            etSalesFloor.setError("Please select Sales Floor");
        }

        if (quotaExceeded) {
            valid = false;
            utility.dialog("Quota exceeded. This grower cannot make further bookings.");
        }

        return valid;
    }

    private void post(FloorBooking data) {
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
            Call<ApiResponse> registerResponseCall = Api.apiCall().postBooking(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        if (response.body().isSuccess()) {
                            popBack(R.id.nav_add_booking);
                            Toast.makeText(context, "Booking saved!", Toast.LENGTH_SHORT).show();
                        } else {
                            if (response.body().getStatus() != null) {
                                utility.dialog(response.body().getStatus());
                            } else {
                                utility.dialog("We received Unexpected response! Please try again");
                            }
                        }
                        dialog.dismiss();
                    } else {
                        dialog.dismiss();
                        utility.dialog("We received Unexpected response! Please try again");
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

    // Method to show DatePickerDialog
    private void showDatePickerDialog() {
        // Get current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create and show DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format the selected date as YYYY-MM-DD
                    String formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1,
                            selectedDay);
                    etSaleDate.setText(formattedDate); // Set the selected date to the EditText
                },
                year, month, day);
        datePickerDialog.show();
    }

    private void fetchQuota(String growerId) {
        quotaDialog = ProgressDialog.show(context, "", "Checking quota...", true, false);
        btnSubmit.setEnabled(false);

        BaleTagsRequest body = new BaleTagsRequest();
        body.setGrowerID(growerId);
        Call<ResponseData<QuotaData>> call = Api.apiCall().getQuota(body, utility.token());
        call.enqueue(new Callback<ResponseData<QuotaData>>() {
            @Override
            public void onResponse(@NonNull Call<ResponseData<QuotaData>> call,
                                   @NonNull Response<ResponseData<QuotaData>> response) {
                if (!isAdded()) return;
                dismissQuotaDialog();
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    QuotaData data = response.body().data;
                    tvGrower.setText(growerId);
                    tvQuota.setText(String.valueOf((int) data.quota));
                    tvQuotaUsed.setText(String.valueOf((int) data.sold));

                    quotaExceeded = data.sold >= data.quota;
                    if (quotaExceeded) {
                        quotaCard.setCardBackgroundColor(
                                requireContext().getResources().getColor(R.color.red, null));
                    } else {
                        quotaCard.setCardBackgroundColor(
                                requireContext().getResources().getColor(R.color.white, null));
                        btnSubmit.setEnabled(true);
                    }
                } else {
                    btnSubmit.setEnabled(true);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseData<QuotaData>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                dismissQuotaDialog();
                btnSubmit.setEnabled(true);
            }
        });
    }

    private void dismissQuotaDialog() {
        if (quotaDialog != null && quotaDialog.isShowing()) {
            quotaDialog.dismiss();
        }
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }

    private void preFill(FloorBooking floorBooking) {
        if (floorBooking != null) {
            etBales.setText(floorBooking.getBales());
            etSaleDate.setText(floorBooking.getSaleDate());
            etSalesFloor.setText(floorBooking.getSalesFloor());
            etNrc.setText(floorBooking.getGrowerID());
            if (!etNrc.getText().toString().trim().isEmpty()) {
//                etNrc.setEnabled(false);
            }
            btnSubmit.setText("UPDATE");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        Utility.selectedGrower = null;
    }
}