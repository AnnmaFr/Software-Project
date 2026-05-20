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

public class PersonalityQuest1 extends Fragment {

    private RadioGroup radioGroup16, radioGroup17, radioGroup18, radioGroup19, radioGroup20;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.personalityquest1, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        // retrieve radioGroups
        radioGroup16 = v.findViewById(R.id.personQuest1_RadioGroup);
        radioGroup17 = v.findViewById(R.id.personQuest2_RadioGroup);
        radioGroup18 = v.findViewById(R.id.personQuest3_RadioGroup);
        radioGroup19 = v.findViewById(R.id.personQuest4_RadioGroup);
        radioGroup20 = v.findViewById(R.id.personQuest5_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.person1BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(PersonalityQuest1Directions
                                .actionPersonalityQuest1ToEmoContagionQuest3(answers));

            }
        });
        // The android back button (triangle from navigation bar) is already implemented in the
        // androidx.Navigation

        // Set up next Button functionality
        Button nextButton = v.findViewById(R.id.person1NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(PersonalityQuest1Directions
                                    .actionPersonalityQuest1ToPersonalityQuest2(answers));
                }
            }
        });
        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup16.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup17.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup18.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup19.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup20.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup16.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[21] = checkedButton1.getText().toString();

        selectedID = radioGroup17.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[22] = checkedButton2.getText().toString();

        selectedID = radioGroup18.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[23] = checkedButton3.getText().toString();

        selectedID = radioGroup19.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[24] = checkedButton4.getText().toString();

        selectedID = radioGroup20.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[25] = checkedButton5.getText().toString();

        return true;
    }
}
