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

public class EmoContagionQuest3 extends Fragment {

    private RadioGroup radioGroup11, radioGroup12, radioGroup13, radioGroup14, radioGroup15;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.emocontagionquest3, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        radioGroup11 = v.findViewById(R.id.emoConQuest11_RadioGroup);
        radioGroup12 = v.findViewById(R.id.emoConQuest12_RadioGroup);
        radioGroup13 = v.findViewById(R.id.emoConQuest13_RadioGroup);
        radioGroup14 = v.findViewById(R.id.emoConQuest14_RadioGroup);
        radioGroup15 = v.findViewById(R.id.emoConQuest15_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.emo3BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(EmoContagionQuest3Directions
                                .actionEmoContagionQuest3ToEmoContagionQuest2(answers));

            }
        });

        // Set up next Button functionality
        Button nextButton = v.findViewById(R.id.emo3NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {
                    Navigation.findNavController(view)
                            .navigate(EmoContagionQuest3Directions
                                    .actionEmoContagionQuest3ToPersonalityQuest1(answers));
                }
            }
        });

        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup11.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup12.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup13.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup14.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup15.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup11.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[16] = checkedButton1.getText().toString();

        selectedID = radioGroup12.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[17] = checkedButton2.getText().toString();

        selectedID = radioGroup13.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[18] = checkedButton3.getText().toString();

        selectedID = radioGroup14.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[19] = checkedButton4.getText().toString();

        selectedID = radioGroup15.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[20] = checkedButton5.getText().toString();

        return true;
    }
}
