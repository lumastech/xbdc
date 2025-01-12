package com.edurole.ibuy.Crops;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.edurole.ibuy.Contract.ContractAdapter;
import com.edurole.ibuy.Contract.ContractFragment;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.ObjectBox;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.List;

import io.objectbox.Box;
import io.objectbox.BoxStore;


public class CropsFragment extends Fragment {

    private static BoxStore boxStore;
    Box<Contract> itemBox;
    List<Contract> list;

    RecyclerView usersListView;
    EditText searchEdit;
    ImageButton searchBtn;
    Context context;
    Utility utility;
    TextView noData;
    NavListener navListener;

    TextView addContractBtn;

    public CropsFragment() {
        // Required empty public constructor
    }


    public static CropsFragment newInstance(String param1, String param2) {
        return new CropsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_crops, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        ObjectBox.init(context);
        usersListView = view.findViewById(R.id.growers_recycler_view);
        searchBtn = view.findViewById(R.id.search_btn);
        searchEdit = view.findViewById(R.id.searchEdit);
        noData = view.findViewById(R.id.no_data);
        addContractBtn = view.findViewById(R.id.add_contract_btn);

        getContracts();

        addContractBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(navListener != null){
                    navListener.onButtonClicked(R.id.nav_add_contract);
                }
            }
        });

    }

    public void getContracts(){

        boxStore = ObjectBox.get();
        itemBox = boxStore.boxFor(Contract.class);
        list = itemBox.getAll();

        if (!list.isEmpty()){
            noData.setVisibility(View.GONE);
            usersListView.setLayoutManager(new LinearLayoutManager(context));
            usersListView.setAdapter(new ContractAdapter(context, list));
        }
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}