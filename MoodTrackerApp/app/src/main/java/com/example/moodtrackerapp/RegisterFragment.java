package com.example.moodtrackerapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.iid.FirebaseInstanceId;

import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

public class RegisterFragment extends Fragment {

    private EditText fullNameField, nicknameField, emailField, passwordField, confirmPasswordField;
    private CheckBox checkBox;
    private ProgressBar progressbar;
    private FirebaseAuth mAuth;
    private String[] registerChanges = new String[5];


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_register, container, false);

        // set Theme for titleBar
        getActivity().setTheme(android.R.style.ThemeOverlay_Material_ActionBar);

        // set up toolbar
        Toolbar toolbar = v.findViewById(R.id.toolbar);
        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);

        // now add back arrow to toolbar
        if (((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
            ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
            ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("Reset Your Password");
            toolbar.setTitleTextColor(0xFFFFFFFF); //set Title-color white (arrow is in styles!)
        }

        // set up Firebase instance to use authentication
        mAuth = FirebaseAuth.getInstance();

        // get input field values
        fullNameField = v.findViewById(R.id.fullName);
        nicknameField = v.findViewById(R.id.nickName);
        emailField = v.findViewById(R.id.email);
        passwordField = v.findViewById(R.id.password);
        confirmPasswordField = v.findViewById(R.id.confirmPassword);
        checkBox = v.findViewById(R.id.checkBox);
        final Button registerButton = v.findViewById(R.id.registerButton);
        Button consentFormButton = v.findViewById(R.id.ConsentFormButton);
        progressbar = v.findViewById(R.id.progressbar);

        // fetch the registerChanges array via safeargs
        registerChanges = getArguments().getStringArray("registerChanges");

        // prevent resetting of values in register
        if (registerChanges == null) {
            registerChanges = new String[]{"", "", "", "", ""};
        }

        // get input fields
        fullNameField.setText(registerChanges[0], TextView.BufferType.EDITABLE);
        nicknameField.setText(registerChanges[1], TextView.BufferType.EDITABLE);
        emailField.setText(registerChanges[2], TextView.BufferType.EDITABLE);
        passwordField.setText(registerChanges[3], TextView.BufferType.EDITABLE);
        confirmPasswordField.setText(registerChanges[4], TextView.BufferType.EDITABLE);

        // set registerButton functionality
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerNewUser(view);
            }
        });

        // set consent form button behaviour
        consentFormButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                // set values that are in the fields at this point in time to not lose them
                registerChanges[0] = fullNameField.getText().toString();
                registerChanges[1] = nicknameField.getText().toString();
                registerChanges[2] = emailField.getText().toString();
                registerChanges[3] = passwordField.getText().toString();
                registerChanges[4] = confirmPasswordField.getText().toString();

                //navigate to the consent form with data
                Navigation.findNavController(view)
                        .navigate(RegisterFragmentDirections
                                .actionRegisterFragmentToConsentFormFragment(registerChanges));
            }
        });

        // set behaviour if the navigate back button is pressed (triangle)
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                getActivity().startActivity(intent);
                getActivity().finish();
            }
        };
        requireActivity().getOnBackPressedDispatcher()
                .addCallback(getViewLifecycleOwner(), callback);

        return v.getRootView();
    }

    /**
     * registerNewUser
     * Method used to check input fields and if everything is valid to register User to Firebase
     * and create a Firestore entry for the personalized data
     */
    private void registerNewUser(final View view) {
        // activate progressbar as feedback that something is happening
        progressbar.setVisibility(View.VISIBLE);

        // converting text-fields to string for validation
        String fullNameString;
        final String firstNameString, lastNameString, nickNameString, emailString,
                passwordString, confirmPasswordString;
        fullNameString = fullNameField.getText().toString();
        String nickNameStringField = nicknameField.getText().toString();
        emailString = emailField.getText().toString();
        passwordString = passwordField.getText().toString();
        confirmPasswordString = confirmPasswordField.getText().toString();

        // validate input-fields
        if (RegisterActivity.isEmpty(fullNameString)) {
            fullNameField.setError("You must enter Your full name");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.checkForIllegalCharacter(fullNameString)) {
            fullNameField.setError("Your Name cannot contain illegal characters");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // excluding leading and trailing whitespaces, also cut in-between whitespaces down to one
        fullNameString = StringUtils.normalizeSpace(fullNameString);

        // check if there is a first and last name separated by a whitespace
        int lastIndexOfWhiteSpace = fullNameString.lastIndexOf(" ");
        if (lastIndexOfWhiteSpace == -1) {
            fullNameField.setError("You must enter Your First and Last name");
            progressbar.setVisibility(View.GONE);
            return;
        }
        // separating the first from the last name:
        firstNameString = fullNameString.substring(0, lastIndexOfWhiteSpace);
        // firstName includes all intermediate names while the last name only consists of one word
        lastNameString = fullNameString.substring(lastIndexOfWhiteSpace + 1);

        if (RegisterActivity.isEmpty(lastNameString)) {
            fullNameField.setError("You must enter Your Last name");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // as stated in requirements nickName should be just the firstName if nothing was specified
        if (RegisterActivity.isEmpty(nickNameStringField)) {
            nickNameString = firstNameString;
        } else {
            if (RegisterActivity.checkForIllegalCharacter(nickNameStringField)) {
                nicknameField.setError("Your nickName cannot contain illegal characters");
                progressbar.setVisibility(View.GONE);
                return;
            } else {
                nickNameString = nickNameStringField;
            }
        }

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

        // check password
        if (RegisterActivity.isEmpty(passwordString)) {
            passwordField.setError("You must enter a Password");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.checkForIllegalCharacter(passwordString)) {
            passwordField.setError("Your Password cannot contain illegal characters");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.checkPasswordTooShort(passwordString)) {
            passwordField.setError("Your Password needs at least 6 characters");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // check 2nd (confirm) password
        if (RegisterActivity.isEmpty(confirmPasswordString)) {
            confirmPasswordField.setError("You must confirm Your Password");
            progressbar.setVisibility(View.GONE);
            return;
        }

        if (RegisterActivity.checkForIllegalCharacter(confirmPasswordString)) {
            confirmPasswordField.setError("Your Password cannot contain illegal characters");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // check both passwords
        if (!RegisterActivity.passwordMatch(passwordString, confirmPasswordString)) {
            confirmPasswordField.setError("Your Passwords must Match!");
            progressbar.setVisibility(View.GONE);
            return;
            //TODO create a red box around password fields for Match-failure
        }

        // check for Consent Form
        if (!checkBox.isChecked()) {
            checkBox.setError("You must accept the Consent Form");
            progressbar.setVisibility(View.GONE);
            return;
        }

        // register new user and add information to Firebase
        mAuth
                .createUserWithEmailAndPassword(emailString, passwordString)
                .addOnCompleteListener(getActivity(), new OnCompleteListener<AuthResult>() {

                    @SuppressLint("ShowToast")
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Display Toast Success Message at top of Screen
                            Toast toast = Toast.makeText(getActivity().getApplicationContext(),
                                    "Registration Successful", Toast.LENGTH_LONG);
                            toast.setGravity(Gravity.TOP |
                                    Gravity.CENTER_HORIZONTAL, 0, 0);
                            toast.show();

                            //calling the firebase instance to later add data and fields
                            String tokenId = FirebaseInstanceId.getInstance().getId();

                            FirebaseFirestore db = FirebaseFirestore.getInstance();

                            // call function to add the version-number to the user save
                            RegisterActivity.setConsentFormVersion(db, mAuth);

                            // call function to add a timestamp
                            RegisterActivity.setJoinTimeStamp(db, mAuth);

                            // call function to add CompanionCode
                            RegisterActivity.setCompanionCode(db, mAuth,
                                    firstNameString.toLowerCase(), lastNameString.toLowerCase());

                            //creating a map to consistently add values to the fields in Firebase
                            Map<String, String> userData = new HashMap<>();
                            userData.put("FirstName", firstNameString);
                            userData.put("LastName", lastNameString);
                            userData.put("Nickname", nickNameString);
                            userData.put("TokenId", tokenId);
                            userData.put("Exit_Date", null);

                            db.collection("Users").document(mAuth.getUid())
                                    .set(userData, SetOptions.merge());
                            // Merge with data that is possibly there as Firebase calls are async

                            // hide the progress bar
                            progressbar.setVisibility(View.GONE);

                            // navigate to the demographic questionnaire
                            Navigation.findNavController(view).navigate(
                                    R.id.action_registerFragment_to_demographicQuestFragment);

                        } else {
                            // Registration failed
                            Toast toast;
                            if (task.getException().getMessage() == null) {
                                // just state that the registration failed
                                toast = Toast.makeText(getActivity().getApplicationContext(),
                                        "Registration Failed " + "Please Try Again",
                                        Toast.LENGTH_LONG);
                            } else {
                                // display toast with additional information about what went wrong
                                toast = Toast.makeText(getActivity().getApplicationContext(),
                                        "Registration Failed: \n"
                                                + task.getException().getMessage()
                                                + "\nPlease Try Again",
                                        Toast.LENGTH_LONG);
                            }
                            toast.setGravity(Gravity.TOP |
                                    Gravity.CENTER_HORIZONTAL, 0, 0);
                            toast.show();

                            // hide the progress bar
                            progressbar.setVisibility(View.GONE);
                        }
                    }
                });
    }
}
