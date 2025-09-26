package com.edurole.ibuy.Input;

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
import android.widget.LinearLayout;
import android.widget.TextView;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Grower;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.List;

public class InputViewFragment extends Fragment {
    private RecyclerView recyclerView;
    private InputAdapter inputAdapter;
    private List<Input> inputList;
    DataSync dataSync;
    Utility utility;
    Context context;
    NavListener navListener;
    TextView add_input;

    private LinearLayout noData;
    public InputViewFragment() {
        // Required empty public constructor
    }

    public static InputViewFragment newInstance() {
        return new InputViewFragment();

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_input_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        User grower = Utility.selectedGrower;

        noData = view.findViewById(R.id.input_no_data);
        add_input = view.findViewById(R.id.add_input);


        if (grower != null){
            String sid = grower.uid;
            inputList = dataSync.getInput(sid);

            // if we did not find item by grower id, we attempt to find it by nrc. in this case, it is most likely that is a local data.
            if (inputList == null || inputList.isEmpty()){
                inputList = dataSync.getInput(grower.nrc);
            }
        }
        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (inputList != null && !inputList.isEmpty()){
            // Set up adapter
            inputAdapter = new InputAdapter(inputList, new InputSelectListener() {
                @Override
                public void onItemClicked(Input item) {
                    if (navListener != null){
                        Utility.selectedInput = item;
                        navListener.onButtonClicked(R.id.nav_input_edit);
                    }
                }
            });
            recyclerView.setAdapter(inputAdapter);
            noData.setVisibility(View.GONE);
        }else {
            noData.setVisibility(View.VISIBLE);
        }

        add_input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (navListener != null){
                    Utility.selectedInput = null;
                    navListener.onButtonClicked(R.id.nav_inventories);
                }
            }
        });

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            utility.dialog(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}