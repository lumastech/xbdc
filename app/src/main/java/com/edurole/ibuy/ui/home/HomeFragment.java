package com.edurole.ibuy.ui.home;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {
    View growersBtn, bookingsBtn, baleWarehouseReclassifyBtn;
    View cropsSyncBtn, contractSyncBtn, banksSyncBtn, dispatchBtn, dispatchReceiveBtn;
    TextView growerCount, bookingCount;
    TextView cropSyncCount, contractSyncCount, bankSyncCount;
    View moistureCheckBtn, ntrmCheckBtn, baleGradingBtn, baleArbitrationBtn;
    View addBookingBtn, registerBtn;

    Utility utility;
    Context context;
    DataSync dataSync;
    View rowOne, rowTwo;
    private NavListener listener;
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);

        growersBtn = view.findViewById(R.id.growers);

        bookingsBtn = view.findViewById(R.id.bookings_icon);
        baleWarehouseReclassifyBtn = view.findViewById(R.id.warehouse_reclassification_btn);
        addBookingBtn = view.findViewById(R.id.add_booking_icon);

        cropsSyncBtn = view.findViewById(R.id.crops_sync);
        contractSyncBtn = view.findViewById(R.id.contracts_sync);
        banksSyncBtn = view.findViewById(R.id.banks_sync);
        dispatchBtn = view.findViewById(R.id.dispatch_btn);
        dispatchReceiveBtn = view.findViewById(R.id.dispatch_receive_btn);
        rowOne = view.findViewById(R.id.row_one);
        rowTwo = view.findViewById(R.id.row_two);

        /*
         *  statistics tet views
         */
        growerCount = view.findViewById(R.id.grower_count);
        registerBtn = view.findViewById(R.id.add_grower);

        cropSyncCount = view.findViewById(R.id.crop_count_sync);
        contractSyncCount = view.findViewById(R.id.contract_count_sync);
        bankSyncCount = view.findViewById(R.id.bank_count_sync);
        bookingCount = view.findViewById(R.id.floor_booking_count);

        moistureCheckBtn = view.findViewById(R.id.moisture_check_btn);
        ntrmCheckBtn = view.findViewById(R.id.ntrm_check_btn);
        baleGradingBtn = view.findViewById(R.id.bale_grading_btn);
        baleArbitrationBtn = view.findViewById(R.id.bale_arbitration_btn);

        List<String> allowRoles = Arrays.asList(getResources().getStringArray(R.array.allow_roles));

        if (allowRoles.contains(utility.readFile("role"))){
            rowOne.setVisibility(View.VISIBLE);
            rowTwo.setVisibility(View.VISIBLE);
            rowOne.setVisibility(View.VISIBLE);
            rowTwo.setVisibility(View.VISIBLE);
        } else {
            rowOne.setVisibility(View.GONE);
            rowTwo.setVisibility(View.GONE);
        }

        setViews();

        TextView role = view.findViewById(R.id.user_role);
        TextView uname = view.findViewById(R.id.username);
        ImageView dpImage = view.findViewById(R.id.dp_image);

        uname.setText(utility.readFile("username"));
        role.setText(utility.readFile("role"));
        String initial =  (utility.readFile("username") != null && !utility.readFile("username").isEmpty())? utility.readFile("username").replace(" ", "+") : "User Name".replace(" ", "+");
        initial = initial.replace("++", "+");
        Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(dpImage);

        /*
        local data btn
         */

        growersBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_growers);
                }
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_register);
                }
            }
        });

        baleWarehouseReclassifyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_bale_warehouse_reclassify);
                }
            }
        });


        dispatchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    Utility.DISPATCH_MODE = "Dispatch";
                    listener.onButtonClicked(R.id.nav_dispatch);
                }
            }
        });

        dispatchReceiveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    Utility.DISPATCH_MODE = "receiving";
                    listener.onButtonClicked(R.id.nav_dispatch);
                }
            }
        });

        moistureCheckBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onButtonClicked(R.id.nav_moisture_check);
                }
            }
        });

        ntrmCheckBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onButtonClicked(R.id.nav_ntrm_check);
                }
            }
        });

        baleGradingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null){
                    listener.onButtonClicked(R.id.nav_bale_grading);
                }
            }
        });

        baleArbitrationBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onButtonClicked(R.id.nav_arbitration);
                }
            }
        });

        bookingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onButtonClicked(R.id.nav_bookings);
                }
            }
        });
        addBookingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onButtonClicked(R.id.nav_add_booking);
                }
            }
        });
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

    private void setViews(){
        growerCount.setText(String.valueOf(dataSync.countGrowers(null)));

        cropSyncCount.setText(String.valueOf(dataSync.countCrops("Synced")));
        contractSyncCount.setText(String.valueOf(dataSync.countContracts("Synced")));
        bankSyncCount.setText(String.valueOf(dataSync.countBanks("Synced")));
    }
}