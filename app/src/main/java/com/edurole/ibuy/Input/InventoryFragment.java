package com.edurole.ibuy.Input;

import android.content.Context;
import android.icu.util.LocaleData;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.InputType;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class InventoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private InventoryAdapter adapter;
    private List<InputType> inventoryList = new ArrayList<>();
    Utility utility;
    DataSync dataSync;
    Context context;

    Button btnSubmit;
    User grower;

    public InventoryFragment() {
        // Required empty public constructor
    }


    public static InventoryFragment newInstance() {
        return new InventoryFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_inventory, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
        grower = Utility.selectedGrower;
        recyclerView = view.findViewById(R.id.recyclerView);
        btnSubmit = view.findViewById(R.id.btnSubmit);

        setupRecyclerView();
        loadInventoryData();

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dataSync.removeInput(grower.nrc);
                boolean updated = false;
                for (InputType item : inventoryList) {
                    if(item.quantity > 0){
                        Input input = new Input();
                        input.nrc = grower.nrc;
                        input.Quantity = item.quantity;
                        input.InventoryCode = item.InventoryCode;
                        input.SellingPrice = item.SellingPrice;
                        input.Unit = item.Unit;
                        input.sync_status = "Local";
                        input.InputName = item.InventoryName;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            input.Season = String.valueOf(Year.now().getValue());
                        }

                        updated = true;
                        dataSync.putData(input);
                    }
                }
                if (updated){
                    Log.w("dwdwd", "grower nrc : " + grower.nrc);
                    User user = Utility.selectedGrower;
                    if (user != null){
                        user.sync_status = "Local";
                        dataSync.putData(user);
                    }
                }
                popBack(R.id.nav_inventories);
            }
        });
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        adapter = new InventoryAdapter(context, inventoryList, new InvSelector() {
            @Override
            public void updateQty(int value, int pos) {
                if (pos < 0 || pos >= inventoryList.size()) return;
                inventoryList.get(pos).quantity = value;
                recyclerView.post(() -> adapter.notifyItemChanged(pos));
            }
        });
        recyclerView.setAdapter(adapter);

        // Add divider between items
        DividerItemDecoration divider = new DividerItemDecoration(context, DividerItemDecoration.VERTICAL);
        recyclerView.addItemDecoration(divider);
    }

    private void loadInventoryData() {
        List<InputType> itemList = dataSync.getInventory();
        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int month = LocalDate.now().getMonthValue();
            curreYear  = (month < 7) ? String.valueOf(Year.now().getValue() - 1): String.valueOf(Year.now().getValue());
        }

        for (InputType item : itemList) {
            Input input = (new DataSync(context)).getInputByName(grower.uid, item.InventoryName);
            if (input == null) {
                input = (new DataSync(context)).getInputByName(grower.nrc, item.InventoryName);
            }

            if (input != null && input.Season != null && input.Season.equals(curreYear)) {
                item.quantity = input.Quantity;
            }
            inventoryList.add(item);
        }
        adapter.updateList(inventoryList);
    }

    private void popBack(int id) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
    }
}