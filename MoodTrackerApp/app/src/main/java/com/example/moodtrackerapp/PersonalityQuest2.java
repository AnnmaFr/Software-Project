package com.example.moodtrackerapp;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class PersonalityQuest2 extends Fragment {

    private RadioGroup radioGroup21, radioGroup22, radioGroup23, radioGroup24, radioGroup25;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.personalityquest2, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        // retrieve radioGroups
        radioGroup21 = v.findViewById(R.id.personQuest6_RadioGroup);
        radioGroup22 = v.findViewById(R.id.personQuest7_RadioGroup);
        radioGroup23 = v.findViewById(R.id.personQuest8_RadioGroup);
        radioGroup24 = v.findViewById(R.id.personQuest9_RadioGroup);
        radioGroup25 = v.findViewById(R.id.personQuest10_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.person2BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(PersonalityQuest2Directions
                                .actionPersonalityQuest2ToPersonalityQuest1(answers));

            }
        });
        // The android back button (triangle from navigation bar) is already implemented in the
        // androidx.Navigation

        // Set up next Button functionality
        Button nextButton = v.findViewById(R.id.person2NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(PersonalityQuest2Directions
                                    .actionPersonalityQuest2ToPersonalityQuest3(answers));
                }
            }
        });
        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup21.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup22.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup23.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup24.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup25.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup21.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[26] = checkedButton1.getText().toString();

        selectedID = radioGroup22.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[27] = checkedButton2.getText().toString();

        selectedID = radioGroup23.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[28] = checkedButton3.getText().toString();

        selectedID = radioGroup24.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[29] = checkedButton4.getText().toString();

        selectedID = radioGroup25.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[30] = checkedButton5.getText().toString();

        return true;
    }
}
