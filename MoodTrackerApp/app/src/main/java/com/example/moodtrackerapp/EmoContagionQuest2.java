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

public class EmoContagionQuest2 extends Fragment {

    private RadioGroup radioGroup6, radioGroup7, radioGroup8, radioGroup9, radioGroup10;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.emocontagionquest2, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        // retrieve radioGroups
        radioGroup6 = v.findViewById(R.id.emoConQuest6_RadioGroup);
        radioGroup7 = v.findViewById(R.id.emoConQuest7_RadioGroup);
        radioGroup8 = v.findViewById(R.id.emoConQuest8_RadioGroup);
        radioGroup9 = v.findViewById(R.id.emoConQuest9_RadioGroup);
        radioGroup10 = v.findViewById(R.id.emoConQuest10_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.emo2BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(EmoContagionQuest2Directions
                                .actionEmoContagionQuest2ToEmoContagionQuest1(answers));

            }
        });

        Button nextButton = v.findViewById(R.id.emo2NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(EmoContagionQuest2Directions
                                    .actionEmoContagionQuest2ToEmoContagionQuest3(answers));
                }
            }
        });

        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup6.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup7.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup8.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup9.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup10.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup6.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[11] = checkedButton1.getText().toString();

        selectedID = radioGroup7.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[12] = checkedButton2.getText().toString();

        selectedID = radioGroup8.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[13] = checkedButton3.getText().toString();

        selectedID = radioGroup9.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[14] = checkedButton4.getText().toString();

        selectedID = radioGroup10.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[15] = checkedButton5.getText().toString();

        return true;
    }

}
