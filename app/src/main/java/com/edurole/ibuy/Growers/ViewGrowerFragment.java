package com.edurole.ibuy.Growers;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import java.util.ArrayList;
import java.util.List;

public class ViewGrowerFragment extends Fragment {

    private TextView tvUid, phone2, email2, tvStatus, tvName, tvTown, tvType,
            tvLocation, tvGender, tvAddress, tvDistrict, tvProvince, tvCountry,
            tvNrc, tvSyncStatus, tvDob, tvClub, accountBeneficiary ;

    private View uGrower, uCrop, uContract, uBank, cropCont, bankCont, contractCont, aCrop, aContract,
            aBank, cropNodata, bankNodata, contactNodata;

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
    private TextView tvContTbznumber;
    private TextView tvContTpin;
    private TextView tvContStatus;
    private TextView tvContSyncStatus;

    // Declare TextView variables
    private TextView tvBankName;
    private TextView tvBranchCode;
    private TextView tvAccountNo;
    private TextView tvBtvsyncStatus;

    // Declare views
    private LinearLayout inputNoData, inputContent;
    private TextView tvSeason, tvInputName, tvQuantity, tvUnit, tvAssignedBy, tvDateAssigned, add_input;
    View vInput;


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

    NavListener navListener;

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
        user = Utility.selectedGrower;

        contractCont = view.findViewById(R.id.contract_content);
        cropCont = view.findViewById(R.id.crop_content);
        bankCont = view.findViewById(R.id.bank_content);
        cropNodata  = view.findViewById(R.id.crop_no_data);
        bankNodata = view.findViewById(R.id.bank_no_data);
        contactNodata = view.findViewById(R.id.contact_no_data);;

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
        tvContTbznumber = view.findViewById(R.id.tvContTbznumber);
        tvContTpin = view.findViewById(R.id.tvContTpin);
        tvContStatus = view.findViewById(R.id.tvContStatus);
        tvContSyncStatus = view.findViewById(R.id.tvContSyncStatus);

        // Initialize BANK TextView variables
        tvBankName = view.findViewById(R.id.tvBankName);
        tvBranchCode = view.findViewById(R.id.tvBranchCode);
        tvAccountNo = view.findViewById(R.id.tvAccountNo);
        tvBtvsyncStatus = view.findViewById(R.id.tvBtvsync_status);
        accountBeneficiary = view.findViewById(R.id.tvAccountBeneficiary);

        // Initialize views
        inputNoData = view.findViewById(R.id.input_no_data);
        inputContent = view.findViewById(R.id.input_content);
        tvSeason = view.findViewById(R.id.tvSeason);
        tvInputName = view.findViewById(R.id.tvInputName);
        tvQuantity = view.findViewById(R.id.tvQuantity);
        tvUnit = view.findViewById(R.id.tvUnit);
        tvAssignedBy = view.findViewById(R.id.tvAssignedBy);
        tvDateAssigned = view.findViewById(R.id.tvDateAssigned);

        setViews(user);

        setCropView();
        setContractView();
        setBankView();
        setInputView();

        uGrower = view.findViewById(R.id.ugrower);
        uCrop = view.findViewById(R.id.ucrop);
        uContract = view.findViewById(R.id.ucontract);
        uBank = view.findViewById(R.id.ubank);

        // textview buttons to add new record
        aCrop = view.findViewById(R.id.acrop);
        aContract = view.findViewById(R.id.acontract);
        aBank = view.findViewById(R.id.abank);
        add_input = view.findViewById(R.id.add_input);
        vInput = view.findViewById(R.id.vinput);

        uCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedCrop = crop;
                    Utility.selectedGrower = user;

                    if (crop == null){
                        navListener.onButtonClicked(R.id.nav_crop_update);
                    }else {
                        navListener.onButtonClicked(R.id.nav_crop_edit);
                    }
                }
            }
        });

        uContract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedContract = contract;
                    if (contract == null){
                        navListener.onButtonClicked(R.id.nav_add_contract);
                    }else {
                        navListener.onButtonClicked(R.id.nav_contract_edit);
                    }
                }
            }
        });

        uBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedBank = bank;
                    navListener.onButtonClicked(R.id.nav_bank_edit);
                }
            }
        });

        // add
        aCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedCrop = crop;
                    Utility.selectedGrower = user;

                    if (crop == null){
                        navListener.onButtonClicked(R.id.nav_crop_update);
                    }else {
                        navListener.onButtonClicked(R.id.nav_crop_edit);
                    }
                }
            }
        });

        aContract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedContract = contract;

                    if (contract == null){
                        navListener.onButtonClicked(R.id.nav_add_contract);
                    }else {
                        navListener.onButtonClicked(R.id.nav_contract_edit);
                    }
                }
            }
        });

        aBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedBank = bank;
                    navListener.onButtonClicked(R.id.nav_bank_edit);
                }
            }
        });

        add_input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    Utility.selectedInput = input;
                    navListener.onButtonClicked(R.id.nav_input_edit);
                }
            }
        });

        vInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    navListener.onButtonClicked(R.id.nav_input_view);
                }
            }
        });

        uGrower.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedGrower = user;
                    navListener.onButtonClicked(R.id.nav_grower_edit);
                }
            }
        });
    }

    public void setViews(User user){
        if (user != null) {
            tvStatus.setText((user.getStatus() != null ? user.getStatus() : "N/A"));
            tvName.setText((user.getName() != null ? user.getName() : "N/A"));
            tvTown.setText((user.getTown() != null ? user.getTown() : "N/A"));
            tvType.setText((user.getType() != null ? user.getType() : "N/A"));
            tvLocation.setText((user.getLocation() != null ? user.getLocation() : "N/A"));
            tvGender.setText((user.getGender() != null ? user.getGender() : "N/A"));
            tvAddress.setText((user.getAddress() != null ? user.getAddress() : "N/A"));
            tvDistrict.setText((user.getDistrict() != null ? user.getDistrict() : "N/A"));
            tvProvince.setText((user.getProvince() != null ? user.getProvince() : "N/A"));
            tvCountry.setText((user.getCountry() != null ? user.getCountry() : "N/A"));
            tvNrc.setText((user.getNrc() != null ? user.getNrc().replace("-", "/") : "N/A"));
            tvSyncStatus.setText((user.sync_status != null ? user.sync_status : "N/A"));
            tvDob.setText((user.dob != null ? user.dob : "N/A"));
            tvClub.setText((user.club != null ? user.club : "N/A"));
            tvUid.setText((user.getUsername() != null ? user.getUsername() : "N/A"));

            phone2.setText((user.getPhone() != null ? user.getPhone() : "No phone"));
            email2.setText((user.getEmail() != null ? user.getEmail() : "No email"));

            String initial = user.getName().replace(" ", "+");
            initial = initial.replace("++", "+");
            Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(tvProfileImage);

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
            tvContHectarage.setText(contract.Hectarage + "H");
            tvContCrop.setText(contract.Crop);
            tvContTbznumber.setText(contract.tbznumber);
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

    // set Input view
    public void setInputView(){
        // Populate the Input section
        if (input != null) {
            // Hide "No Data" section and show content
            inputNoData.setVisibility(View.GONE);
            inputContent.setVisibility(View.VISIBLE);

            // Set data to TextViews
            tvSeason.setText(input.Season);
            tvInputName.setText(input.InputName);
            tvQuantity.setText(String.valueOf(input.Quantity));
            tvUnit.setText(input.Unit);
            tvAssignedBy.setText(input.AssignedBy);
            tvDateAssigned.setText(input.DateAssigned);
        } else {
            // Show "No Data" section
            inputNoData.setVisibility(View.VISIBLE);
            inputContent.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            utility.generalDialog(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}