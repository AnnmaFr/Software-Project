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

public class EmoContagionQuest1 extends Fragment {

    private RadioGroup radioGroup1, radioGroup2, radioGroup3, radioGroup4, radioGroup5;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View v = inflater.inflate(R.layout.emocontagionquest1, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        // retrieve radioGroups
        radioGroup1 = v.findViewById(R.id.emoConQuest1_RadioGroup);
        radioGroup2 = v.findViewById(R.id.emoConQuest2_RadioGroup);
        radioGroup3 = v.findViewById(R.id.emoConQuest3_RadioGroup);
        radioGroup4 = v.findViewById(R.id.emoConQuest4_RadioGroup);
        radioGroup5 = v.findViewById(R.id.emoConQuest5_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.emo1BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(EmoContagionQuest1Directions
                                .actionEmoContagionQuest1ToDemographicQuestFragment(answers));

            }
        });
        // The android back button (triangle from navigation bar) is already implemented in the
        // androidx.Navigation

        // Set up next Button functionality
        Button nextButton = v.findViewById(R.id.emo1NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(EmoContagionQuest1Directions
                                    .actionEmoContagionQuest1ToEmoContagionQuest2(answers));
                }
            }
        });

        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup1.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup2.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup3.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup4.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup5.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup1.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[6] = checkedButton1.getText().toString();

        selectedID = radioGroup2.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[7] = checkedButton2.getText().toString();

        selectedID = radioGroup3.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[8] = checkedButton3.getText().toString();

        selectedID = radioGroup4.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[9] = checkedButton4.getText().toString();

        selectedID = radioGroup5.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[10] = checkedButton5.getText().toString();

        return true;
    }
}
