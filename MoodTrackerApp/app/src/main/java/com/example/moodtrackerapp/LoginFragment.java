package com.example.moodtrackerapp;

import android.content.Intent;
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
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.HashMap;
import java.util.Map;

public class LoginFragment extends Fragment {

    private EditText emailField, passwordField;
    private ProgressBar progressbar;
    private FirebaseAuth mAuth;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_login, container, false);

        // set up Firebase instance to use authentication
        mAuth = FirebaseAuth.getInstance();

        // get input fields
        emailField = v.findViewById(R.id.email);
        passwordField = v.findViewById(R.id.password);
        Button loginButton = v.findViewById(R.id.loginButton);
        Button forgotPwButton = v.findViewById(R.id.forgotPasswordButton);
        Button registerActButton = v.findViewById(R.id.registerActivityButton);
        progressbar = v.findViewById(R.id.progressbar);

        // set forgotPasswordButton functionality
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loginUserAccount();
            }
        });

        // set forgot password Button functionality
        forgotPwButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Navigation.findNavController(view).navigate(
                        R.id.action_loginFragment_to_forgotPasswordFragment);
            }
        });

        // set loginButton functionality
        registerActButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // switch intent to main activity
                Intent intent
                        = new Intent(getActivity(),
                        RegisterActivity.class);
                getActivity().startActivity(intent);
                getActivity().finish();
            }
        });

        return v.getRootView();
    }

    /**
     * loginUserAccount
     * Method used to check input fields and if everything is valid to log User into the App
     */
    private void loginUserAccount() {

        // activate progressbar
        progressbar.setVisibility(View.VISIBLE);

        // converting text-fields to string for validation
        String emailString, passwordString;
        emailString = emailField.getText().toString();
        passwordString = passwordField.getText().toString();

        //validate credentials
        if (RegisterActivity.isEmpty(emailString)) {
            emailField.setError("You must enter Your Email address");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.isInvalidEmail(emailString)) {
            emailField.setError("You must enter a Valid Email address");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.isEmpty(passwordString)) {
            passwordField.setError("You must enter Your Password");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.checkForIllegalCharacter(passwordString)) {
            passwordField.setError("Your Password cannot contain illegal characters");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // log into existing User account stored in Firebase
        mAuth.signInWithEmailAndPassword(emailString, passwordString)
                .addOnCompleteListener(getActivity(),
                        new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    //set Toast message
                                    Toast toast = Toast.makeText(
                                            getActivity().getApplicationContext(),
                                            "Login Successful", Toast.LENGTH_LONG);
                                    toast.setGravity(Gravity.TOP |
                                            Gravity.CENTER_HORIZONTAL, 0, 0);
                                    toast.show();

                                    final FirebaseFirestore db = FirebaseFirestore.getInstance();

                                    // call to the database to check if the TokenId needs to be updated
                                    DocumentReference docRef = db.collection("Users")
                                            .document(mAuth.getUid());
                                    docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                            if (task.isSuccessful()) {
                                                final DocumentSnapshot document = task.getResult();
                                                if (document.exists()) {
                                                    // fetch the users fields

                                                    FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(
                                                            new OnSuccessListener<InstanceIdResult>() {
                                                                @Override
                                                                public void onSuccess(InstanceIdResult instanceIdResult) {
                                                                    // get tokens
                                                                    String token = instanceIdResult.getToken();
                                                                    String storedToken = document.getString("TokenId");

                                                                    if (!storedToken.equals(token)) {
                                                                        //if they don't match set the current/new one in the field

                                                                        Map<String, String> userData = new HashMap<>();
                                                                        userData.put("TokenId", token);

                                                                        db.collection("Users").document(mAuth.getUid())
                                                                                .set(userData, SetOptions.merge());
                                                                    }
                                                                }
                                                            });
                                                }
                                            }
                                        }
                                    });

                                    // hide the progress bar at the end of the login process
                                    progressbar.setVisibility(View.GONE);

                                    // switch intent to main activity
                                    Intent intent
                                            = new Intent(getActivity(),
                                            MainActivity.class);
                                    getActivity().startActivity(intent);


                                    // start and switch to main-activity
                                    getActivity().finish();
                                    // stop current activity
                                } else {
                                    // login failed

                                    //set Toast message
                                    Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                                            "Login Failed", Toast.LENGTH_LONG);
                                    toast.setGravity(Gravity.TOP |
                                            Gravity.CENTER_HORIZONTAL, 0, 0);
                                    toast.show();

                                    //TODO create a red box around password fields for failure

                                    emailField.setError("You must enter Your Email address");
                                    passwordField.setError("You must enter Your Password");

                                    // hide the progress bar
                                    progressbar.setVisibility(View.GONE);
                                }
                            }
                        });
    }
}
