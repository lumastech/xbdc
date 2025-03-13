package com.edurole.ibuy.Bales;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;


public class BaleWeightFragment extends Fragment {
    private EditText baleWeight;
    private EditText baleID;
    private Button saveBtn;

    public BaleWeightFragment() {
        // Required empty public constructor
    }

    public static BaleWeightFragment newInstance(String param1, String param2) {
        return new BaleWeightFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bale_weight, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        baleWeight = view.findViewById(R.id.etBaleWeight);
        baleID = view.findViewById(R.id.etBale);
        baleID.setText(Utility.BALE_SCAN);
        saveBtn = view.findViewById(R.id.confirm_btn);

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }


}