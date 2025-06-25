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

public class HomeFragment extends Fragment {
    View growersBtn, cropsBtn, contractBtn, banksBtn, bookingsBtn, baleReclassifyBtn, baleWarehouseReclassifyBtn;
    View growersSyncBtn, cropsSyncBtn, contractSyncBtn, banksSyncBtn, dispatchBtn, dispatchReceiveBtn;
    View addGrowersBtn, addCropsBtn, addContractBtn, addBanksBtn, addBookingBtn, addInputBtn;
    TextView growerCount, cropCount, contractCount, bankCount, bookingCount;
    TextView growerSyncCount, cropSyncCount, contractSyncCount, bankSyncCount;
    View moistureCheckBtn, ntrmCheckBtn, baleGradingBtn, baleArbitrationBtn;
    Utility utility;
    Context context;
    DataSync dataSync;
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

        addGrowersBtn = view.findViewById(R.id.add_grower);
        addCropsBtn = view.findViewById(R.id.add_crop);
        addContractBtn = view.findViewById(R.id.add_contract_btn);
        addBanksBtn = view.findViewById(R.id.add_bank_btn);
        addBookingBtn = view.findViewById(R.id.add_booking_icon);
        addInputBtn = view.findViewById(R.id.add_input_btn);

        growersBtn = view.findViewById(R.id.growers);
        cropsBtn = view.findViewById(R.id.crops);
        contractBtn = view.findViewById(R.id.contracts);
        banksBtn = view.findViewById(R.id.banks);
        bookingsBtn = view.findViewById(R.id.bookings_icon);
        baleReclassifyBtn = view.findViewById(R.id.bale_reclassify_btn);
        baleWarehouseReclassifyBtn = view.findViewById(R.id.warehouse_reclassification_btn);

        growersSyncBtn = view.findViewById(R.id.growers_sync);
        cropsSyncBtn = view.findViewById(R.id.crops_sync);
        contractSyncBtn = view.findViewById(R.id.contracts_sync);
        banksSyncBtn = view.findViewById(R.id.banks_sync);
        dispatchBtn = view.findViewById(R.id.dispatch_btn);
        dispatchReceiveBtn = view.findViewById(R.id.dispatch_receive_btn);

        /*
         *  statistics tet views
         */
        growerCount = view.findViewById(R.id.grower_count);
        cropCount = view.findViewById(R.id.crop_count);
        contractCount = view.findViewById(R.id.contract_count);
        bankCount = view.findViewById(R.id.bank_count);

        growerSyncCount = view.findViewById(R.id.grower_count_sync);
        cropSyncCount = view.findViewById(R.id.crop_count_sync);
        contractSyncCount = view.findViewById(R.id.contract_count_sync);
        bankSyncCount = view.findViewById(R.id.bank_count_sync);
        bookingCount = view.findViewById(R.id.floor_booking_count);

        moistureCheckBtn = view.findViewById(R.id.moisture_check_btn);
        ntrmCheckBtn = view.findViewById(R.id.ntrm_check_btn);
        baleGradingBtn = view.findViewById(R.id.bale_grading_btn);
        baleArbitrationBtn = view.findViewById(R.id.bale_arbitration_btn);

        setViews();

        TextView role = view.findViewById(R.id.user_role);
        TextView uname = view.findViewById(R.id.username);
        ImageView dpImage = view.findViewById(R.id.dp_image);

        uname.setText(utility.readFile("username"));
        String initial =  (utility.readFile("username") != null && !utility.readFile("username").isEmpty())? utility.readFile("username").replace(" ", "+") : "User Name".replace(" ", "+");
        initial = initial.replace("++", "+");
        Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(dpImage);

        addGrowersBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_register);
                }
            }
        });

        addCropsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_crop_update);
                }
            }
        });

        addContractBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_add_contract);
                }
            }
        });

        addBanksBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
//                    listener.onButtonClicked(R.id.nav_add_contract);
                    Toast.makeText(getContext(), "Choose grower from growers list then add bank details", Toast.LENGTH_LONG).show();
                }
            }
        });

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

        cropsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_crops);
                }
            }
        });

        contractBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_contract);
                }
            }
        });

        banksBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    Toast.makeText(getContext(), "Choose grower from growers list then add bank details", Toast.LENGTH_LONG).show();
//                    listener.onButtonClicked(R.id.nav_bank_edit);
                }
            }
        });

        bookingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_bookings);
                }
            }
        });

        baleReclassifyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_bale_reclasify);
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

        addBookingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_add_booking);
                }
            }
        });

        addInputBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_input_edit);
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
        growerCount.setText(String.valueOf(dataSync.countGrowers("Local")));
        cropCount.setText(String.valueOf(dataSync.countCrops("Local")));
        contractCount.setText(String.valueOf(dataSync.countContracts("Local")));
        bankCount.setText(String.valueOf(dataSync.countBanks("Local")));

        growerSyncCount.setText(String.valueOf(dataSync.countGrowers("Synced")));
        cropSyncCount.setText(String.valueOf(dataSync.countCrops("Synced")));
        contractSyncCount.setText(String.valueOf(dataSync.countContracts("Synced")));
        bankSyncCount.setText(String.valueOf(dataSync.countBanks("Synced")));
    }
}