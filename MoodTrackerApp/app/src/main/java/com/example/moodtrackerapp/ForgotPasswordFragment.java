package com.example.moodtrackerapp;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;


public class ForgotPasswordFragment extends Fragment {

    private EditText emailField;
    private ProgressBar progressbar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.forgotpassword, container, false);

        // set Theme for titleBar
        getActivity().setTheme(android.R.style.ThemeOverlay_Material_ActionBar);

        // set up toolbar
        Toolbar toolbar = v.findViewById(R.id.toolbar);
        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);

        // now add title to toolbar
        if (((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
            ((AppCompatActivity) getActivity()).getSupportActionBar()
                    .setTitle("Reset Your Password");
            toolbar.setTitleTextColor(0xFFFFFFFF); //set Title-color white (arrow is in styles!)
        }

        // get input fields

        emailField = v.findViewById(R.id.email);
        progressbar = v.findViewById(R.id.progressbar);
        Button backButton = v.findViewById(R.id.backButton);
        Button resetPwButton = v.findViewById(R.id.resetPwButton);

        // set behaviour for the reset button
        resetPwButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkInputs(view);
            }
        });


        // set behaviour for the back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view).navigate(
                        R.id.action_forgotPasswordFragment_to_loginFragment);
            }
        });

        return v.getRootView();
    }

    private void checkInputs(final View view) {

        progressbar.setVisibility(View.VISIBLE);

        String emailString = emailField.getText().toString();
        // check email input
        if (RegisterActivity.isEmpty(emailString)) {
            emailField.setError("You must enter a Email address");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.isInvalidEmail(emailString)) {
            emailField.setError("You must enter a valid Email address");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // let firebase send a recovery mail
        FirebaseAuth.getInstance().sendPasswordResetEmail(emailString)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Display Toast Message at top of Screen
                            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                                    "Recovery Mail \nsent successfully", Toast.LENGTH_LONG);
                            toast.setGravity(Gravity.TOP |
                                    Gravity.CENTER_HORIZONTAL, 0, 0);
                            toast.show();

                            // navigate back to the login
                            Navigation.findNavController(view).navigate(
                                    R.id.action_forgotPasswordFragment_to_loginFragment);

                        } else {
                            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                                    "Recovery Mail couldn't be sent! \n " +
                                            task.getException().getMessage(), Toast.LENGTH_LONG);
                            toast.setGravity(Gravity.TOP |
                                    Gravity.CENTER_HORIZONTAL, 0, 0);
                            toast.show();
                        }
                    }
                });
    }
}
