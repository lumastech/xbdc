package com.edurole.ibuy.visitation;

import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.Visitation;
import com.edurole.ibuy.R;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link VisitationFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class VisitationFragment extends Fragment {

    private static final String GROWER = "grower";

    private User grower;
    private Visitation visitation;

    // UI References
    private AutoCompleteTextView gvSectionDropdown;
    private TextView periodDisplay;
    private Button saveButton;

    // Section layouts
    private Map<String, LinearLayout> sectionLayouts;

    // GV section options
    private final String[] gvSections = {
            "GV1 - JULY", "GV2 - AUGUST", "GV3 - SEPTEMBER", "GV4 - OCTOBER",
            "GV5 - NOV-MID DEC", "GV6 - MID DEC-MID JAN", "GV7 - MID JAN-MID FEB",
            "GV8 - FEB. END - MID MAR", "GV9 - MAR. END - MID APR", "GV10 - APRIL - JUNE"
    };

    private final Map<String, String> periodMap = new HashMap<String, String>() {{
        put("GV1 - JULY", "JULY");
        put("GV2 - AUGUST", "AUGUST");
        put("GV3 - SEPTEMBER", "SEPTEMBER");
        put("GV4 - OCTOBER", "OCTOBER");
        put("GV5 - NOV-MID DEC", "NOV-MID DEC");
        put("GV6 - MID DEC-MID JAN", "MID DEC-MID JAN");
        put("GV7 - MID JAN-MID FEB", "MID JAN-MID FEB");
        put("GV8 - FEB. END - MID MAR", "FEB. END - MID MAR");
        put("GV9 - MAR. END - MID APR", "MAR. END - MID APR");
        put("GV10 - APRIL - JUNE", "APRIL - JUNE");
    }};

    public VisitationFragment() {
        // Required empty public constructor
    }

    /**
     * @param grower Parameter 1.
     * @return A new instance of fragment VisitationFragment.
     */
    public static VisitationFragment newInstance(User grower) {
        VisitationFragment fragment = new VisitationFragment();
        Bundle args = new Bundle();
        args.putParcelable(GROWER, (Parcelable) grower);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            grower = getArguments().getParcelable(GROWER);
        }
        visitation = new Visitation();
        sectionLayouts = new HashMap<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitation, container, false);

        initializeViews(view);
        setupGVDropdown();
        setupSaveButton();

        return view;
    }

    private void initializeViews(View view) {
        gvSectionDropdown = view.findViewById(R.id.gv_section);
        periodDisplay = view.findViewById(R.id.period_display);
        saveButton = view.findViewById(R.id.save_visitation_button);

        // Initialize section layouts
        sectionLayouts.put("GV1 - JULY", view.findViewById(R.id.gv1_section));
        sectionLayouts.put("GV2 - AUGUST", view.findViewById(R.id.gv2_section));
        sectionLayouts.put("GV3 - SEPTEMBER", view.findViewById(R.id.gv3_section));
        sectionLayouts.put("GV4 - OCTOBER", view.findViewById(R.id.gv4_section));
        sectionLayouts.put("GV5 - NOV-MID DEC", view.findViewById(R.id.gv5_section));
        sectionLayouts.put("GV6 - MID DEC-MID JAN", view.findViewById(R.id.gv6_section));
        sectionLayouts.put("GV7 - MID JAN-MID FEB", view.findViewById(R.id.gv7_section));
        sectionLayouts.put("GV8 - FEB. END - MID MAR", view.findViewById(R.id.gv8_section));
        sectionLayouts.put("GV9 - MAR. END - MID APR", view.findViewById(R.id.gv9_section));
        sectionLayouts.put("GV10 - APRIL - JUNE", view.findViewById(R.id.gv10_section));
    }

    private void setupGVDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                gvSections
        );
        gvSectionDropdown.setAdapter(adapter);

        gvSectionDropdown.setOnItemClickListener((parent, view, position, id) -> {
            String selectedSection = gvSections[position];
            showSelectedSection(selectedSection);
        });
    }

    private void showSelectedSection(String selectedSection) {
        // Hide all sections first
        for (LinearLayout layout : sectionLayouts.values()) {
            layout.setVisibility(View.GONE);
        }

        // Show selected section
        LinearLayout selectedLayout = sectionLayouts.get(selectedSection);
        if (selectedLayout != null) {
            selectedLayout.setVisibility(View.VISIBLE);
        }

        // Update period display
        String period = periodMap.get(selectedSection);
        if (period != null) {
            periodDisplay.setText("Period: " + period);
            visitation.period = period;
        }

        visitation.gvSection = selectedSection;
    }

    private void setupSaveButton() {
        saveButton.setOnClickListener(v -> saveVisitationData());
    }

    private void saveVisitationData() {
        // Get the currently visible section
        String currentSection = visitation.gvSection;

        if (currentSection != null) {
            switch (currentSection) {
                case "GV1 - JULY":
                    saveGV1Data();
                    break;
                case "GV2 - AUGUST":
                    saveGV2Data();
                    break;
                case "GV3 - SEPTEMBER":
                    saveGV3Data();
                    break;
                case "GV4 - OCTOBER":
                    saveGV4Data();
                    break;
                case "GV5 - NOV-MID DEC":
                    saveGV5Data();
                    break;
                case "GV6 - MID DEC-MID JAN":
                    saveGV6Data();
                    break;
                case "GV7 - MID JAN-MID FEB":
                    saveGV7Data();
                    break;
                case "GV8 - FEB. END - MID MAR":
                    saveGV8Data();
                    break;
                case "GV9 - MAR. END - MID APR":
                    saveGV9Data();
                    break;
                case "GV10 - APRIL - JUNE":
                    saveGV10Data();
                    break;
            }

            // Here you would typically save to database or send to server
            saveToDatabase();
        }
    }

    private void saveGV1Data() {
        View view = getView();
        if (view == null) return;

        try {
            visitation.loanRecoveryAmount = Double.parseDouble(
                    ((TextInputEditText) view.findViewById(R.id.loan_recovery_amount)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.loanRecoveryAmount = 0;
        }

        try {
            visitation.volumeDelivered = Double.parseDouble(
                    ((TextInputEditText) view.findViewById(R.id.volume_delivered)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.volumeDelivered = 0;
        }

        try {
            visitation.recoveryRate = Double.parseDouble(
                    ((TextInputEditText) view.findViewById(R.id.recovery_rate)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.recoveryRate = 0;
        }

        visitation.contractingCompleted = ((MaterialCheckBox) view.findViewById(R.id.contracting_completed)).isChecked();
    }

    private void saveGV2Data() {
        View view = getView();
        if (view == null) return;

        visitation.growerContracted = ((MaterialCheckBox) view.findViewById(R.id.grower_contracted)).isChecked();
        visitation.clubFormation = ((TextInputEditText) view.findViewById(R.id.club_formation)).getText().toString();
        visitation.motherbedsPrepared = ((MaterialCheckBox) view.findViewById(R.id.motherbeds_prepared)).isChecked();
        visitation.inputsDistributed = ((MaterialCheckBox) view.findViewById(R.id.inputs_distributed)).isChecked();
        visitation.fumigationCompleted = ((MaterialCheckBox) view.findViewById(R.id.fumigation_completed)).isChecked();
        visitation.seedbedSowingDate = ((TextInputEditText) view.findViewById(R.id.seedbed_sowing_date)).getText().toString();
    }

    private void saveGV3Data() {
        View view = getView();
        if (view == null) return;

        try {
            visitation.germinationRate = Double.parseDouble(
                    ((TextInputEditText) view.findViewById(R.id.germination_rate)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.germinationRate = 0;
        }

        visitation.diseaseDetected = ((MaterialCheckBox) view.findViewById(R.id.disease_detected)).isChecked();
        visitation.moistureLevel = ((AutoCompleteTextView) view.findViewById(R.id.moisture_level)).getText().toString();
        visitation.babyBedsReady = ((MaterialCheckBox) view.findViewById(R.id.baby_beds_ready)).isChecked();
        visitation.resettingCompleted = ((MaterialCheckBox) view.findViewById(R.id.resetting_completed)).isChecked();
    }

    // Similar methods for GV4 to GV10...
    private void saveGV4Data() {
        View view = getView();
        if (view == null) return;

        visitation.copperApplication = ((MaterialCheckBox) view.findViewById(R.id.copper_application)).isChecked();
        visitation.seedbedGrowth = ((AutoCompleteTextView) view.findViewById(R.id.seedbed_growth)).getText().toString();
        visitation.seedbedVigor = ((AutoCompleteTextView) view.findViewById(R.id.seedbed_vigor)).getText().toString();
        visitation.barnMaintenance = ((MaterialCheckBox) view.findViewById(R.id.barn_maintenance)).isChecked();

        try {
            visitation.labourCount = Integer.parseInt(
                    ((TextInputEditText) view.findViewById(R.id.labour_count)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.labourCount = 0;
        }

        visitation.ridgeMaking = ((MaterialCheckBox) view.findViewById(R.id.ridge_making)).isChecked();
        visitation.plantingHoles = ((MaterialCheckBox) view.findViewById(R.id.planting_holes)).isChecked();
    }

    private void saveGV5Data() {
        View view = getView();
        if (view == null) return;

        visitation.clippingCompleted = ((MaterialCheckBox) view.findViewById(R.id.clipping_completed)).isChecked();
        visitation.chemicalApplication = ((MaterialCheckBox) view.findViewById(R.id.chemical_application)).isChecked();
        visitation.transplantingDate = ((TextInputEditText) view.findViewById(R.id.transplanting_date)).getText().toString();
        visitation.basalApplication = ((MaterialCheckBox) view.findViewById(R.id.basal_application)).isChecked();
        visitation.pesticideApplied = ((MaterialCheckBox) view.findViewById(R.id.pesticide_applied)).isChecked();

        try {
            visitation.plantPopulation = Integer.parseInt(
                    ((TextInputEditText) view.findViewById(R.id.plant_population)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.plantPopulation = 0;
        }

        try {
            visitation.mortalityRate = Double.parseDouble(
                    ((TextInputEditText) view.findViewById(R.id.mortality_rate)).getText().toString()
            );
        } catch (NumberFormatException e) {
            visitation.mortalityRate = 0;
        }

        visitation.gapFilling = ((MaterialCheckBox) view.findViewById(R.id.gap_filling)).isChecked();
        visitation.barnsReady = ((MaterialCheckBox) view.findViewById(R.id.barns_ready)).isChecked();
    }

    // Additional save methods for GV6-GV10 would follow the same pattern...

    private void saveGV6Data() {
        // Implementation for GV6
    }

    private void saveGV7Data() {
        // Implementation for GV7
    }

    private void saveGV8Data() {
        // Implementation for GV8
    }

    private void saveGV9Data() {
        // Implementation for GV9
    }

    private void saveGV10Data() {
        // Implementation for GV10
    }

    private void saveToDatabase() {
        // TODO: Implement database saving logic
        // This would save the visitation object to your local database or send to server

        // Example:
        // DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        // dbHelper.saveVisitation(visitation, grover.getId());

        // Show success message
        showMessage("Visitation data saved successfully!");
    }

    private void showMessage(String message) {
        // TODO: Implement a Toast or Snackbar to show success message
        // Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}