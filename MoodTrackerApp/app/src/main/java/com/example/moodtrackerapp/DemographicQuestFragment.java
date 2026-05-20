package com.example.moodtrackerapp;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import org.apache.commons.lang3.ArrayUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DemographicQuestFragment extends Fragment {

    private EditText birthDateField, occupationField;
    private Spinner countrySpinner, languageSpinner, livingSituationSpinner;
    private RadioGroup radiogroup;
    private String[] answers = new String[36];

    /**
     * setUpSpinner
     * Method used to generate the drop down menus
     *
     * @param data    String array with values that should be displayed
     * @param spinner a Spinner object which gets parameters set to it
     */
    private void setUpSpinner(Spinner spinner, String[] data) {

        ArrayAdapter<String> LTRAdapter = new ArrayAdapter<>(
                this.getActivity(), android.R.layout.simple_spinner_item, data);
        LTRAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        spinner.setAdapter(LTRAdapter);
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.demographicquest, container, false);

        // get input fields
        birthDateField = v.findViewById(R.id.demoQuest1);
        occupationField = v.findViewById(R.id.demoQuest5);
        radiogroup = v.findViewById(R.id.demoQuestRadioGroup);
        Button nextButton = v.findViewById(R.id.demoNextButton);


        // get the countries from the strings.xml
        Resources res = getResources();
        String[] countries_array = res.getStringArray(R.array.countries_array);

        // set the fist option to be a hint which cannot be selected (see in checkInputs)
        String[] countries = ArrayUtils.add(
                countries_array, 0, "Select Your Nationality");

        // get the languages from the strings.xml
        String[] languages_array = res.getStringArray(R.array.languages);

        String[] languages = ArrayUtils.add(
                languages_array, 0, "Select your Language");


        // get the living situation list from the strings.xml
        String[] living_situations_array = res.getStringArray(R.array.living_situations);

        String[] living_situations = ArrayUtils.add(
                living_situations_array, 0, "Select your Living Situation");

        // set up spinner (aka drop down menu) for the prepared string arrays
        countrySpinner = v.findViewById(R.id.demoQuest3_spinner);
        setUpSpinner(countrySpinner, countries);

        languageSpinner = v.findViewById(R.id.demoQuest4_spinner);
        setUpSpinner(languageSpinner, languages);

        livingSituationSpinner = v.findViewById(R.id.demoQuest6_spinner);
        setUpSpinner(livingSituationSpinner, living_situations);


        // set nextButton Behaviour
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(DemographicQuestFragmentDirections
                                    .actionDemographicQuestFragmentToEmoContagionQuest1(answers));
                    // navigate to the next questionnaire with data attached
                    // see navigation/nav_graph_register for overview
                }
            }
        });

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Do nothing to prevent going too far back as the registration is finished
                // at this point in time
            }
        };
        requireActivity().getOnBackPressedDispatcher()
                .addCallback(getViewLifecycleOwner(), callback);


        return v.getRootView();
    }

    private boolean checkInputs() {

        Pattern pattern = Pattern.compile(
                "\\d{2}(.|-|\\s|/|\\\\)\\d{2}(.|-|\\s|/|\\\\)(\\d{2}|\\d{4})");
        /* Explanation: two digits for the day
                        two digits for the month
                        and two or four digits for the year
                        the delimiter can be '.' or ',' or '/' or '\' or any whitespace
         */

        String birthDateString = birthDateField.getText().toString();
        String occupationString = occupationField.getText().toString();

        if (RegisterActivity.isEmpty(birthDateString)) {
            birthDateField.setError("You must enter a valid Birthday");
            return false;
        }

        // create a matcher to check the pattern of the input value
        Matcher m = pattern.matcher(birthDateString);

        if (!m.matches()) {
            birthDateField.setError("You must enter a valid Birthday");
            return false;
        }

        // check if no radio button option was selected

        if (radiogroup.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must enter a Gender", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // check if the spinner option is still on the first position which is no legal input

        if (countrySpinner.getSelectedItemId() == 0) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must enter a Language", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (languageSpinner.getSelectedItemId() == 0) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must enter a Living Situation", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        //check occupation input
        if (RegisterActivity.isEmpty(occupationString)) {
            occupationField.setError("You must enter a Occupation");
            return false;
        }

        if (RegisterActivity.checkForIllegalCharacter(occupationString)) {
            occupationField.setError("Your Occupation cannot contain illegal characters");
            return false;
        }

        // check the living situation spinner
        if (livingSituationSpinner.getSelectedItemId() == 0) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must enter a Country", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // fetch selected options of the spinners
        String countryString = countrySpinner.getSelectedItem().toString();
        String languageString = languageSpinner.getSelectedItem().toString();
        String livingSituationString = livingSituationSpinner.getSelectedItem().toString();

        int selectedID = radiogroup.getCheckedRadioButtonId();
        RadioButton radiobutton = (RadioButton) getView().findViewById(selectedID);

        // save results in answers so they can get transferred to the next or previous fragment
        answers[0] = birthDateString;
        answers[1] = radiobutton.getText().toString();
        answers[2] = countryString;
        answers[3] = languageString;
        answers[4] = occupationString;
        answers[5] = livingSituationString;

        return true;
    }
}
