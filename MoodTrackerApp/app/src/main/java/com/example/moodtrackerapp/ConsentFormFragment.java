package com.example.moodtrackerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ConsentFormFragment extends Fragment {

    private String[] registerChanges = new String[5];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View v =  inflater.inflate(R.layout.consentform, container, false);

        // set Theme for titleBar
        getActivity().setTheme(android.R.style.ThemeOverlay_Material_ActionBar);

        // set up toolbar
        Toolbar toolbar = v.findViewById(R.id.toolbar);
        ((AppCompatActivity)getActivity()).setSupportActionBar(toolbar);

        // now add title to toolbar
        if (((AppCompatActivity)getActivity()).getSupportActionBar() != null) {
            ((AppCompatActivity)getActivity()).getSupportActionBar()
                    .setTitle("Our Consent Form");
            toolbar.setTitleTextColor(0xFFFFFFFF); //set Title-color white (arrow is in styles!)
        }

        //fetch the registerChanges array via safeargs
        registerChanges = new String[]{" ", " ", " ", " ", " "};
        registerChanges = getArguments().getStringArray("registerChanges");

        //get FirebaseInstance to fetch data
        final FirebaseFirestore db = FirebaseFirestore.getInstance();

        final DocumentReference docRef = db.collection("Experiment_Settings")
                .document("Consent_Forms");
        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {

                        // fetch latest version number
                        long version = document.getLong("Most_Recent");

                        //and append it to the String which will get the text with that version
                        String versionNumberString = String.valueOf(version);
                        final String versionString = "FormV" + versionNumberString;


                        docRef.get().addOnCompleteListener(
                                new OnCompleteListener<DocumentSnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                if (task.isSuccessful()) {
                                    DocumentSnapshot document = task.getResult();
                                    if (document.exists()) {

                                        // Now fetch the actual text from the newest version
                                        String consentFormText = document.getString(versionString);

                                        // and set it up as textView
                                        TextView text = v.findViewById(R.id.text);
                                        text.setText(consentFormText);
                                    }
                                }
                            }
                        });
                    }
                }
            }
        });

        // Set up next Button functionality
        Button back = v.findViewById(R.id.backButton);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view)
                        .navigate(ConsentFormFragmentDirections
                                .actionConsentFormFragmentToRegisterFragment(registerChanges));
            }
        });

        return v.getRootView();
    }
}
