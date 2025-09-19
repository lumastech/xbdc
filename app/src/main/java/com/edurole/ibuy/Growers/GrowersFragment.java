package com.edurole.ibuy.Growers;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.edurole.ibuy.ObjectBox;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class GrowersFragment extends Fragment {

    User user = null;
    List<User> users;

    RecyclerView usersListView;
    EditText searchEdit;
    Context context;
    Utility utility;
    TextView noData;
    Button addGrowertBtn;
    NavListener navListener;
    DataSync dataSync;
    String curreYear = "2025";
    private Button newCaseBtn,  updatedCaseBtn, allCaseBtn;

    public GrowersFragment() {
        // Required empty public constructor
    }


    public static GrowersFragment newInstance(String param1, String param2) {
        return new GrowersFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_growers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        ObjectBox.init(context);
        ColorStateList colorStateList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green));
        usersListView = view.findViewById(R.id.growers_recycler_view);
        searchEdit = view.findViewById(R.id.searchEdit);
        noData = view.findViewById(R.id.no_data);
        addGrowertBtn = view.findViewById(R.id.add_contract_btn);

        newCaseBtn = view.findViewById(R.id.new_case_btn);
        updatedCaseBtn = view.findViewById(R.id.updated_case_btn);
        allCaseBtn = view.findViewById(R.id.all_case_btn);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        newCaseBtn.setText("Local " + dataSync.countGrowers("Local"));
        updatedCaseBtn.setText("Synced " + dataSync.countGrowers("Synced"));
        allCaseBtn.setText("All " + dataSync.countGrowersCurrent(curreYear));

        if (utility.readFile("utab") != null && utility.readFile("utab").equals("Local")){
            updateBtnColor(newCaseBtn);
        }

        if (utility.readFile("utab") != null && utility.readFile("utab").equals("Synced")){
            updateBtnColor(updatedCaseBtn);
        }

        if (utility.readFile("utab") != null && utility.readFile("utab").equals(curreYear)){
            updateBtnColor(allCaseBtn);
        }


        updateGrowerList(dataSync.getGrowers(utility.readFile("utab")));
        dataSync.syncGrowers();

        addGrowertBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(navListener != null){
                    navListener.onButtonClicked(R.id.nav_register);
                }
            }
        });

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String filter = s.toString().trim();
                if (!filter.isEmpty()){
                    users = dataSync.getGrowers(filter);
                }else {
                    users = dataSync.getGrowers(utility.readFile("utab"));
                }
                noData.setText("No grower matches your search term!");
                noData.setTextSize(16);
                updateGrowerList(users);
            }
        });

        newCaseBtn.setOnClickListener(v->{
            updateBtnColor(newCaseBtn);
            users = dataSync.getGrowers("Local");
            noData.setText("No growers pending for uploading");
            noData.setTextSize(16);
            updateGrowerList(users);
            utility.writeToFile("utab", "Local");
        });
        updatedCaseBtn.setOnClickListener(v->{
            updateBtnColor(updatedCaseBtn);
            users = dataSync.getGrowers("Synced");
            noData.setText("No data yet!");
            noData.setTextSize(16);
            updateGrowerList(users);
            utility.writeToFile("utab", "Synced");
        });
        allCaseBtn.setOnClickListener(v->{
            updateBtnColor(allCaseBtn);
            users = dataSync.getGrowers(curreYear);
            noData.setText("No grower currently saved locally");
            noData.setTextSize(16);
            updateGrowerList(users);
            utility.writeToFile("utab", curreYear);
        });
    }

    public void updateGrowerList(List<User> users){
        if (!users.isEmpty()){
            noData.setVisibility(View.GONE);
        }else {
            noData.setVisibility(View.VISIBLE);
            users = new ArrayList<>();
        }
        newCaseBtn.setText("Local " + dataSync.countGrowers("Local"));
        updatedCaseBtn.setText("Synced " + dataSync.countGrowers("Synced"));
        allCaseBtn.setText("Updated " + dataSync.countGrowersCurrent(curreYear));

        usersListView.setLayoutManager(new LinearLayoutManager(context));
        usersListView.setAdapter(new UserAdapter(context, users, new SelectGrowerInterface() {
            @Override
            public void onItemClicked(User user) {
                if(navListener != null){
                    Utility.selectedGrower = user;
                    navListener.onButtonClicked(R.id.nav_grower);
                }
            }
        }));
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

    private void updateBtnColor(View view){
        newCaseBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorAccent)));
        updatedCaseBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorAccent)));
        allCaseBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorAccent)));
        view.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green)));
    }
}