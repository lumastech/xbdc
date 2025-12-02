package com.edurole.ibuy.visitation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.os.Parcelable;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.LocationHelper;
import com.edurole.ibuy.Models.Inspection;
import com.edurole.ibuy.Models.Question;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InspectionFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InspectionFragment extends Fragment implements LocationHelper.LocationListener {

    private static final String ARG_GROWER = "grower";
    private User grower;
    private LayoutInflater layoutInflater;
    private List<Question> questions;
    private Utility utility;
    private Context context;
    private DataSync dataSync;
    private List<String> inspectionTypes = new ArrayList<>();
    private EditText editInspectionDate, locationEdit, editRemarks;

    private CardView inspectionCard;

    private NavListener listener;
    private LocationHelper locationHelper;
    private Inspection inspection;
    private String growerId;
    private String selectedType = "";
    private String date = "", curreYear = "";
    private Button submitButton;
    private  String inspectionTypeID = "";




    public InspectionFragment() {
        // Required empty public constructor
    }

    /**
     * @param grower Parameter 1.
     * @return A new instance of fragment InspectionFragment.
     */
    public static InspectionFragment newInstance(Parcelable grower) {
        InspectionFragment fragment = new InspectionFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_GROWER, grower);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            grower = getArguments().getParcelable(ARG_GROWER);
            if (grower.uid != null) {
                growerId = grower.uid;
            }else if (grower.nrc != null) {
                growerId = grower.nrc;
            }
        }else {
            popBack();
        }
        context = requireContext();
        utility = new Utility(context);
        dataSync =  new DataSync(context);
        try {
            inspectionTypes = dataSync.getQuestionsTypes();
        } catch (Exception e) {
            utility.dialog(e.getMessage());
        }


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Store the inflater for later use
        this.layoutInflater = inflater;
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_inspection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        inspectionCard = view.findViewById(R.id.inspection_card);
        editInspectionDate = view.findViewById(R.id.editInspectionDate);
        locationEdit = view.findViewById(R.id.editInspectionLocation);
        editRemarks = view.findViewById(R.id.editRemarks);
        submitButton = view.findViewById(R.id.submit_button);
        submitButton.setVisibility(View.GONE);


        try{
            @SuppressLint("SimpleDateFormat")
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            date = sdf.format(new Date());
        } catch (Exception ignored) {}

        try{
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                curreYear  = String.valueOf(Year.now().getValue());
            }
        } catch (Exception ignored) {}

        inspectionCard.setVisibility(View.GONE);
        // Initialize LocationHelper
        locationHelper = new LocationHelper();
        locationHelper.initialize(this, this, context);
        setupInspectionTypeSpinner(view); // Initialize inspection type spinner
        loadQuestions(questions, view); // For now, you can test with sample questions
        Button updateLocation = view.findViewById(R.id.update_location);
        updateLocation.setOnClickListener(v -> {
            locationHelper.getCoordinates();
        });

        editInspectionDate.setText(date);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                collectAnswers(view);
            }
        });

    }

    private void setupInspectionTypeSpinner(View view) {
        AutoCompleteTextView inspectionTypeSpinner = view.findViewById(R.id.inspection_type_spinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                inspectionTypes
        );
        inspectionTypeSpinner.setAdapter(adapter);

        // Add listener to load questions when inspection type is selected
        inspectionTypeSpinner.setOnItemClickListener((parent, view1, position, id) -> {
            questions = dataSync.getQuestions(inspectionTypes.get(position));
            selectedType = inspectionTypes.get(position);
            loadQuestions(questions, requireView());
        });
    }

    // Method to load and display questions
    private void loadQuestions(List<Question> questions, View view) {
        LinearLayout container = view.findViewById(R.id.questions_container);
        container.removeAllViews();
        if (questions != null && !questions.isEmpty()) {

            for (Question question : questions) {
                View questionView = null;

                switch (question.Type) {
                    case "YESNO":
                        questionView = layoutInflater.inflate(R.layout.yesno_question, container, false);
                        setupYesNoQuestion(questionView, question);
                        break;

                    case "OPENBOX":
                        questionView = layoutInflater.inflate(R.layout.openbox_question, container, false);
                        setupOpenBoxQuestion(questionView, question);
                        break;

                    case "MULTIPLECHOICE":
                        questionView = layoutInflater.inflate(R.layout.multiplechoice_question, container, false);
                        setupMultipleChoiceQuestion(questionView, question);
                        break;
                }

                if (questionView != null) {
                    container.addView(questionView);
                }
            }
            locationHelper.getCoordinates();
            inspectionCard.setVisibility(View.VISIBLE);
            submitButton.setVisibility(View.VISIBLE);
        }else {
            inspectionCard.setVisibility(View.GONE);
            submitButton.setVisibility(View.GONE);
        }
    }

    private void setupYesNoQuestion(View view, Question question) {
        TextView questionText = view.findViewById(R.id.question_text);
        TextView mandatoryIndicator = view.findViewById(R.id.mandatory_indicator);
        TextView questionId = view.findViewById(R.id.question_id);

        questionText.setText(question.Question);
        questionId.setText(question.ID);


        if (question.getMandatory()) {
            mandatoryIndicator.setVisibility(View.VISIBLE);
        }
    }

    private void setupOpenBoxQuestion(View view, Question question) {
        TextView questionText = view.findViewById(R.id.question_text);
        TextView mandatoryIndicator = view.findViewById(R.id.mandatory_indicator);
        TextInputEditText input = view.findViewById(R.id.openbox_input);
        TextView questionId = view.findViewById(R.id.question_id);

        questionText.setText(question.Question);
        questionId.setText(question.ID);


        if (question.getMandatory()) {
            mandatoryIndicator.setVisibility(View.VISIBLE);
        }

        // Set appropriate input type based on question content
        if (question.Question.toLowerCase().contains("date")) {
            input.setInputType(InputType.TYPE_CLASS_DATETIME);
        } else if (question.Question.toLowerCase().contains("percentage") ||
                question.Question.toLowerCase().contains("amount") ||
                question.Question.toLowerCase().contains("count")) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        }
    }

    private void setupMultipleChoiceQuestion(View view, Question question) {
        TextView questionText = view.findViewById(R.id.question_text);
        TextView mandatoryIndicator = view.findViewById(R.id.mandatory_indicator);
        AutoCompleteTextView dropdown = view.findViewById(R.id.multiplechoice_dropdown);
        TextView questionId = view.findViewById(R.id.question_id);

        String fullText = question.Question;
        questionId.setText(question.ID);
        String actualQuestion = fullText;
        List<String> choices = new ArrayList<>();

        // Parse question text and choices using "||" as separator
        if (fullText.contains("||")) {
            String[] parts = fullText.split("\\|\\|", 2);
            actualQuestion = parts[0].trim();

            if (parts.length > 1 && !parts[1].isEmpty()) {
                // Split choices by "|" and filter out empty strings
                String[] choiceArray = parts[1].split("\\|");
                for (String choice : choiceArray) {
                    if (!choice.trim().isEmpty()) {
                        choices.add(choice.trim());
                    }
                }
            }
        }

        // Set the parsed question text
        questionText.setText(actualQuestion);


        if (question.getMandatory()) {
            mandatoryIndicator.setVisibility(View.VISIBLE);
        }

        // Handle cases with no choices
        if (choices.isEmpty()) {
            choices.add("No options available");
            dropdown.setEnabled(false);
        }

        // Setup dropdown adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                choices
        );
        dropdown.setAdapter(adapter);

        // Set hint based on number of choices
        String hintText = "Select an option";
        dropdown.setHint(hintText);
    }

    // Method to collect all answers when submit button is clicked
    private void collectAnswers(View view) {
        LinearLayout container = view.findViewById(R.id.questions_container);
        List<Question> answers = new ArrayList<>();

        for (int i = 0; i < container.getChildCount(); i++) {
            View questionView = container.getChildAt(i);
            TextView questionIdView = questionView.findViewById(R.id.question_id);
            TextView questionTextView = questionView.findViewById(R.id.question_text);


            if (questionIdView != null && questionTextView != null) {
                String questionId = questionIdView.getText().toString();
                String questionText = questionTextView.getText().toString();
                String answer = "";

                // Determine the answer based on question type
                TextInputEditText openBoxInput = questionView.findViewById(R.id.openbox_input);
                AutoCompleteTextView multipleChoiceInput = questionView.findViewById(R.id.multiplechoice_dropdown);
                RadioGroup yesNoRadioGroup = questionView.findViewById(R.id.yesno_radio_group);
                RadioButton radioYes = questionView.findViewById(R.id.radio_yes);
                RadioButton radioNo = questionView.findViewById(R.id.radio_no);

                if (openBoxInput != null && openBoxInput.getText() != null) {
                    answer = openBoxInput.getText().toString();
                } else if (multipleChoiceInput != null && multipleChoiceInput.getText() != null) {
                    answer = multipleChoiceInput.getText().toString();
                } else if (radioYes != null && radioYes.isChecked()) {
                    answer = "Yes";
                } else if(radioNo != null && radioNo.isChecked()) {
                    answer = "No";
                }

                if (!answer.isEmpty()) {
                    Question qs = dataSync.getQuestion(questionId);
                    qs.answer = answer;
                    answers.add(qs);
                    if (qs.inspectionType != null) {
                        inspectionTypeID = qs.inspectionType;
                    }
                }
            }
        }

        inspection = dataSync.getInspection(growerId, selectedType, curreYear);
        inspection.InspectionDate = date;
        inspection.InspectionLocation = locationEdit.getText().toString();
        inspection.Remarks = editRemarks.getText().toString();
        inspection.InspectionType = inspectionTypeID;
        inspection.setQuestionData(answers);
        inspection.sync_status = "Local";
        dataSync.putData(inspection);
        popBack();
    }

    // Helper class to store question answers
    private static class QuestionAnswer {
        String questionId;
        String questionText;
        String answer;

        QuestionAnswer(String questionId, String questionText, String answer) {
            this.questionId = questionId;
            this.questionText = questionText;
            this.answer = answer;
        }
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

    @Override
    public void onLocationReceived(Location location) {
        // Handle the received location
        String coord = location.getLatitude() + "," + location.getLongitude();
        locationEdit.setText(coord);
    }

    @Override
    public void onLocationError(String message) {
        // Handle location errors
        new Utility(requireContext()).dialog(message);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationHelper != null) {
            locationHelper.cleanup();
        }
    }

    private void popBack() {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(R.id.nav_inspection, true);
    }
}