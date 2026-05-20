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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class PersonalityQuest3 extends Fragment {

    private RadioGroup radioGroup26, radioGroup27, radioGroup28, radioGroup29, radioGroup30;
    private String[] answers = new String[36];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.personalityquest3, container, false);

        //fetch the answers array via safeargs
        answers = getArguments().getStringArray("answers");

        // retrieve radioGroups
        radioGroup26 = v.findViewById(R.id.personQuest11_RadioGroup);
        radioGroup27 = v.findViewById(R.id.personQuest12_RadioGroup);
        radioGroup28 = v.findViewById(R.id.personQuest13_RadioGroup);
        radioGroup29 = v.findViewById(R.id.personQuest14_RadioGroup);
        radioGroup30 = v.findViewById(R.id.personQuest15_RadioGroup);

        // Set up back Button functionality
        Button backButton = v.findViewById(R.id.person3BackButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(PersonalityQuest3Directions
                                .actionPersonalityQuest3ToPersonalityQuest2(answers));

            }
        });
        // The android back button (triangle from navigation bar) is already implemented in the
        // androidx.Navigation


        // Set up next Button functionality
        Button nextButton = v.findViewById(R.id.person3NextButton);

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkInputs()) {

                    StringBuilder questionnaireData = new StringBuilder();

                    for (String answer : answers) {
                        questionnaireData.append(answer).append(",");
                    }

                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                    FirebaseAuth mAuth = FirebaseAuth.getInstance();

                    // call function to add the version-number to the user save
                    RegisterActivity.setConsentFormVersion(db, mAuth);

                    // call function to add a timestamp
                    RegisterActivity.setJoinTimeStamp(db, mAuth);

                    //creating a map to consistently add values to the fields in Firebase
                    Map<String, String> userData = new HashMap<>();
                    userData.put("RegisterQuestionnaireData", questionnaireData.toString());

                    db.collection("Users").document(mAuth.getUid())
                            .set(userData, SetOptions.merge());
                    // Merge with data that is possibly there as Firebase calls are async

                    Navigation.findNavController(view).navigate(
                            R.id.action_personalityQuest3_to_registerInstructions);
                }
            }
        });

        return v.getRootView();
    }

    private boolean checkInputs() {

        // Check if a radioGroup doesn't have any of its options selected

        if (radioGroup26.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the first Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup27.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the second Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }


        if (radioGroup28.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the third Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup29.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fourth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        if (radioGroup30.getCheckedRadioButtonId() == -1) {
            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                    "You must answer the fifth Question", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP |
                    Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.show();
            return false;
        }

        // set the values in answers so they can get transferred to the next or previous fragment

        int selectedID = radioGroup26.getCheckedRadioButtonId();
        RadioButton checkedButton1 = (RadioButton) getView().findViewById(selectedID);
        answers[31] = checkedButton1.getText().toString();

        selectedID = radioGroup27.getCheckedRadioButtonId();
        RadioButton checkedButton2 = (RadioButton) getView().findViewById(selectedID);
        answers[32] = checkedButton2.getText().toString();

        selectedID = radioGroup28.getCheckedRadioButtonId();
        RadioButton checkedButton3 = (RadioButton) getView().findViewById(selectedID);
        answers[33] = checkedButton3.getText().toString();

        selectedID = radioGroup29.getCheckedRadioButtonId();
        RadioButton checkedButton4 = (RadioButton) getView().findViewById(selectedID);
        answers[34] = checkedButton4.getText().toString();

        selectedID = radioGroup30.getCheckedRadioButtonId();
        RadioButton checkedButton5 = (RadioButton) getView().findViewById(selectedID);
        answers[35] = checkedButton5.getText().toString();

        return true;
    }
}
