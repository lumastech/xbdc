package com.edurole.ibuy.Growers;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;

import java.time.Year;
import java.util.List;

public class ViewGrowerFragment extends Fragment {

    private TextView tvUid, phone2, email2, tvStatus, tvName, tvTown, tvType,
            tvLocation, tvGender, tvAddress, tvDistrict, tvProvince, tvCountry,
            tvNrc, tvSyncStatus, tvDob, tvClub, accountBeneficiary ;

    private View contractContainer, cropContainer, bankContainer;

    private View uGrower, cropCont, bankCont, contractCont, aCrop, aContract,
            aBank, cropNodata, bankNodata, contactNodata, updateCrop, updateContract, updateBank, vbooking, uInspection;
    private MaterialButton uCrop, uContract, uBank, vInput;

    // Declare TextView variables
    private TextView cropYear;
    private TextView tvHectarage;
    private TextView tvYield;
    private TextView tvCrop;
    private TextView tvVariety;

    // Declare TextView variables
    private TextView contractYear;
    private TextView tvContHectarage;
    private TextView tvContCrop;
    private TextView tvContTpin;
    private TextView tvContStatus;
    private TextView tvContSyncStatus;

    // Declare TextView variables
    private TextView tvBankName;
    private TextView tvBranchCode;
    private TextView tvAccountNo;
    private TextView tvBtvsyncStatus;

    ImageView tvProfileImage;
    private User user;
    public Bank bank;
    public Crop crop;
    public Contract contract;
    private List<Input> inputList;
    private Input input;
    private Utility utility;
    private DataSync dataSync;
    Context context;
    String userid;
    String curreYear = "2025";

    NavListener NavListener;
    private GoogleMap mMap;

    public ViewGrowerFragment() {
        // Required empty public constructor
    }

    public static ViewGrowerFragment newInstance() {
        return new ViewGrowerFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_view_grower, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);

        user = dataSync.getGrower(Utility.selectedGrower.nrc);
        if (user == null){
            user = Utility.selectedGrower;
        }else {
            Utility.selectedGrower = user;
        }

        contractCont = view.findViewById(R.id.contract_content);
        cropCont = view.findViewById(R.id.crop_content);
        bankCont = view.findViewById(R.id.bank_content);
        cropNodata  = view.findViewById(R.id.crop_no_data);
        bankNodata = view.findViewById(R.id.bank_no_data);
        contactNodata = view.findViewById(R.id.contact_no_data);;

        contractContainer = view.findViewById(R.id.contract_container);
        cropContainer = view.findViewById(R.id.crop_container);
        bankContainer = view.findViewById(R.id.bank_container);

        updateCrop = view.findViewById(R.id.updateCrop);
        updateContract = view.findViewById(R.id.updateContract);
        updateBank = view.findViewById(R.id.updateBank);
        vbooking = view.findViewById(R.id.vbooking);
        uInspection = view.findViewById(R.id.uInspection);

        contractCont.setVisibility(View.GONE);
        cropCont.setVisibility(View.GONE);
        bankCont.setVisibility(View.GONE);

        if (user != null){
            String sid = user.uid == null ? user.nrc : user.uid;

            bank = dataSync.getBank(sid);
            crop = dataSync.getCrop(sid);
            contract = dataSync.getContract(sid);
            inputList = dataSync.getInput(sid);

            if (inputList != null && !inputList.isEmpty()){
                input = inputList.get(0);
            }

            // if we did not find item by grower id, we attempt to find it by nrc. in this case, it is most likely that is a local data.
            if (bank == null){
                bank = dataSync.getBank(user.nrc);
            }

            // if we did not find item by grower id, we attempt to find it by nrc. in this case, it is most likely that is a local data.
            if (crop == null){
                crop = dataSync.getCrop(user.nrc);
            }

            // if we did not find item by grower id, we attempt to find it by nrc. in this case, it is most likely that is a local data.
            if (contract == null){
                contract = dataSync.getContract(user.nrc);
            }

            // if we did not find item by grower id, we attempt to find it by nrc. in this case, it is most likely that is a local data.
            if (inputList == null){
                inputList = dataSync.getInput(user.nrc);
            }
        }

        tvUid = view.findViewById(R.id.tvUid);
        tvStatus = view.findViewById(R.id.tvStatus);
        tvName = view.findViewById(R.id.tvName);
        tvTown = view.findViewById(R.id.tvTown);
        tvType = view.findViewById(R.id.tvType);
        tvLocation = view.findViewById(R.id.tvLocation);
        tvGender = view.findViewById(R.id.tvGender);
        tvAddress = view.findViewById(R.id.tvAddress);
        tvDistrict = view.findViewById(R.id.tvDistrict);
        tvProvince = view.findViewById(R.id.tvProvince);
        tvCountry = view.findViewById(R.id.tvCountry);
        tvNrc = view.findViewById(R.id.tvNrc);
        tvSyncStatus = view.findViewById(R.id.tvSyncStatus);
        tvProfileImage = view.findViewById(R.id.pImage);
        tvDob = view.findViewById(R.id.tvDob);
        tvClub = view.findViewById(R.id.tvClub);
        phone2 = view.findViewById(R.id.tvPhones);
        email2 = view.findViewById(R.id.tvEmails);

        // Initialize TextView variables
        cropYear = view.findViewById(R.id.cropyear);
        tvHectarage = view.findViewById(R.id.tvHectarage);
        tvYield = view.findViewById(R.id.tvYield);
        tvCrop = view.findViewById(R.id.tvCrop);
        tvVariety = view.findViewById(R.id.tvVariety);

        // Initialize TextView variables
        contractYear = view.findViewById(R.id.contract_year);
        tvContHectarage = view.findViewById(R.id.tvContHectarage);
        tvContCrop = view.findViewById(R.id.tvContCrop);
        tvContTpin = view.findViewById(R.id.tvContTpin);
        tvContStatus = view.findViewById(R.id.tvContStatus);
        tvContSyncStatus = view.findViewById(R.id.tvContSyncStatus);

        // Initialize BANK TextView variables
        tvBankName = view.findViewById(R.id.tvBankName);
        tvBranchCode = view.findViewById(R.id.tvBranchCode);
        tvAccountNo = view.findViewById(R.id.tvAccountNo);
        tvBtvsyncStatus = view.findViewById(R.id.tvBtvsync_status);
        accountBeneficiary = view.findViewById(R.id.tvAccountBeneficiary);

        setViews(user);

        setCropView();
        setContractView();
        setBankView();

        uGrower = view.findViewById(R.id.ugrower);
        uCrop = view.findViewById(R.id.ucrop);
        uContract = view.findViewById(R.id.ucontract);
        uBank = view.findViewById(R.id.ubank);

        // textview buttons to add new record
        aCrop = view.findViewById(R.id.acrop);
        aBank = view.findViewById(R.id.abank);
        aContract = view.findViewById(R.id.acontract);
        vInput = view.findViewById(R.id.vinput);
//        add_input = view.findViewById(R.id.add_input);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue() -1 );
        }

        ColorStateList colorStateList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green));

        // if crop is not empty and crop.Season=2025, set ucrop button outline and icon green
        if (crop != null && crop.Season != null && crop.Season.equals(curreYear)) {
            uCrop.setIconTint(colorStateList);
            uCrop.setStrokeColor(colorStateList);
        }

        if (contract != null && contract.Season != null && contract.Season.equals(curreYear)) {
            uContract.setIconTint(colorStateList);
            uContract.setStrokeColor(colorStateList);
        }

        if (bank != null) {
            uBank.setIconTint(colorStateList);
            uBank.setStrokeColor(colorStateList);
        }

        if (dataSync.validateInput(user.uid == null ? user.nrc : user.uid) != null) {
            vInput.setIconTint(colorStateList);
            vInput.setStrokeColor(colorStateList);
        }

        if (user.status != null && user.status.equals("Suspended")) {
            uContract.setVisibility(View.GONE);
//            uBank.setVisibility(View.GONE);
            vInput.setVisibility(View.GONE);
            uInspection.setVisibility(View.GONE);
            contractContainer.setVisibility(View.GONE);
            bankContainer.setVisibility(View.GONE);
        }

        uCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedCrop = crop;
                    Utility.selectedGrower = user;

                    if (crop == null){
                        NavListener.onNavigate(R.id.nav_crop_update);
                    }else {
                        NavListener.onNavigate(R.id.nav_crop_edit);
                    }
                }
            }
        });

        updateCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedCrop = crop;
                    Utility.selectedGrower = user;

                    if (crop == null){
                        NavListener.onNavigate(R.id.nav_crop_update);
                    }else {
                        NavListener.onNavigate(R.id.nav_crop_edit);
                    }
                }
            }
        });

        uContract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedContract = contract;
                    if (contract == null){
                        NavListener.onNavigate(R.id.nav_add_contract);
                    }else {
                        NavListener.onNavigate(R.id.nav_contract_edit);
                    }
                }
            }
        });

        updateContract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedContract = contract;
                    if (contract == null){
                        NavListener.onNavigate(R.id.nav_add_contract);
                    }else {
                        NavListener.onNavigate(R.id.nav_contract_edit);
                    }
                }
            }
        });

        uBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedBank = bank;
                    NavListener.onNavigate(R.id.nav_bank_edit);
                }
            }
        });

        updateBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedBank = bank;
                    NavListener.onNavigate(R.id.nav_bank_edit);
                }
            }
        });

        // add
        aCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedCrop = crop;
                    Utility.selectedGrower = user;

                    if (crop == null){
                        NavListener.onNavigate(R.id.nav_crop_update);
                    }else {
                        NavListener.onNavigate(R.id.nav_crop_edit);
                    }
                }
            }
        });

        vbooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    NavListener.onNavigate(R.id.nav_add_booking);
                }
            }
        });

        uInspection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    if (user != null){
                        Bundle bundle = new Bundle();
                        bundle.putParcelable("grower", user);
                        NavListener.onNavigate(R.id.nav_inspection, bundle);
                    }
                }
            }
        });

        aContract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedContract = contract;

                    if (contract == null){
                        NavListener.onNavigate(R.id.nav_add_contract);
                    }else {
                        NavListener.onNavigate(R.id.nav_contract_edit);
                    }
                }
            }
        });

        aBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedBank = bank;
                    NavListener.onNavigate(R.id.nav_bank_edit);
                }
            }
        });

        vInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    NavListener.onNavigate(R.id.nav_input_view);
                }
            }
        });

        uGrower.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NavListener != null){
                    Utility.selectedGrower = user;
                    NavListener.onNavigate(R.id.nav_grower_edit);
                }
            }
        });

        SupportMapFragment mapFrag = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        assert mapFrag != null;
        mapFrag.getMapAsync(callback);
    }

    public void setViews(User user){
        if (user != null) {
            tvStatus.setText((user.getStatus() != null ? user.getStatus() : "-"));
            tvName.setText((user.getName() != null ? user.getName() : "-"));
            tvTown.setText((user.getTown() != null ? user.getTown() : "-"));
            tvType.setText((user.getType() != null ? user.getType() : "-"));
            tvLocation.setText((user.getLocation() != null ? user.getLocation() : "-"));
            tvGender.setText((user.getGender() != null ? user.getGender() : "-"));
            tvAddress.setText((user.getAddress() != null ? user.getAddress() : "-"));
            tvDistrict.setText((user.getDistrict() != null ? user.getDistrict() : "-"));
            tvProvince.setText((user.getProvince() != null ? user.getProvince() : "-"));
            tvCountry.setText((user.getCountry() != null ? user.getCountry() : "-"));
            tvNrc.setText((user.getNrc() != null ? user.getNrc().replace("-", "/") : "-"));
            tvSyncStatus.setText((user.sync_status != null ? user.sync_status : "-"));
            tvDob.setText((user.dob != null ? user.dob : "-"));
            tvClub.setText((user.club != null ? user.club : "-"));
            tvUid.setText((user.getUsername() != null ? user.getUsername() : "-"));

            phone2.setText((user.getPhone() != null ? user.getPhone() : "No phone"));
            email2.setText((user.getEmail() != null ? user.getEmail() : "No email"));

            if(user.profile != null){
                Glide.with(context).load(user.profile).into(tvProfileImage);
            } else {
                String initial = user.getName().replace(" ", "+");
                initial = initial.replace("++", "+");
                Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(tvProfileImage);
            }


        }else {
            Toast.makeText(context, "no user found!", Toast.LENGTH_SHORT).show();
        }
    }


    // set crop view
    public void setCropView(){
        if (crop != null) {
            cropYear.setText(crop.Season);
            tvHectarage.setText(crop.Hectarage);
            tvYield.setText(crop.Yield);
            tvCrop.setText(crop.Crop);
            tvVariety.setText(crop.Variety);
            cropNodata.setVisibility(View.GONE);
            cropCont.setVisibility(View.VISIBLE);
        }
    }

    // setContract view
    public void setContractView(){
        if (contract != null) {
            contractYear.setText(contract.Season);
            tvContHectarage.setText(contract.Hectarage + "Ha");
            tvContCrop.setText(contract.Crop);
            tvContTpin.setText(contract.tpin);
            tvContStatus.setText(contract.Status);
            tvContSyncStatus.setText(contract.sync_status);
            contactNodata.setVisibility(View.GONE);
            contractCont.setVisibility(View.VISIBLE);
        }
    }

    // set bank view
    public void setBankView(){
        if (bank != null) {
            tvBankName.setText(bank.BankName);
            tvBranchCode.setText(bank.BranchCode);
            tvAccountNo.setText(bank.AccountNo);
            accountBeneficiary.setText(bank.AccountBeneficiary);
            tvBtvsyncStatus.setText(bank.sync_status);
            bankNodata.setVisibility(View.GONE);
            bankCont.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            NavListener = (NavListener) context;
        } else {
            utility.dialog(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    private OnMapReadyCallback callback = new OnMapReadyCallback() {
        @SuppressLint("PotentialBehaviorOverride")
        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
            mMap = googleMap;
//            enableMyLocation();
            mMap.setMapType(3);  // 0 TO 4
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(-15.414039823302584, 28.278973953534365), 5)); // lusaka
            addMarkers();
        }
    };

    private void addMarkers() {
        try {
            String loc = user.getLocation();  // -15.414039823302584,28.278973953534365
            double lat = -15.414039823302584; // Default latitude if parsing fails or loc is null
            double lng = 28.278973953534365;  // Default longitude if parsing fails or loc is null

            // split location into lat and lng
            if (loc != null && !loc.isEmpty()) {
                String[] parts = loc.split(",");
                if (parts.length == 2) {
                    try {
                        if (Double.parseDouble(parts[0].trim()) > 0) {
                            lat = Double.parseDouble(parts[1].trim());
                            lng = Double.parseDouble(parts[0].trim());
                        }else {
                            lat = Double.parseDouble(parts[0].trim());
                            lng = Double.parseDouble(parts[1].trim());
                        }
                        Log.w("ViewGrowerFragment", "parsing location string: " + loc);
                    } catch (NumberFormatException e) {
                        Log.e("ViewGrowerFragment", "Error parsing location string: " + loc, e);
                        // Keep default lat/lng values or handle error as appropriate
                    }
                }
                mMap.addMarker(new MarkerOptions().position(new LatLng(lat, lng)).title(user.getName()));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(lat, lng), 11));
            }

        }catch (Exception e){
            utility.dialog(e.getLocalizedMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        user = dataSync.getGrower(Utility.selectedGrower.nrc);
        if (user == null){
            user = Utility.selectedGrower;
        }else {
            Utility.selectedGrower = user;
        }
        setViews(user);
    }

    public static boolean validateLatLng(double latitude, double longitude) {
        return (latitude >= -90.0 && latitude <= 90.0) &&
                (longitude >= -180.0 && longitude <= 180.0);
    }
}