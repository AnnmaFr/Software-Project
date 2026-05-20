package com.example.moodtrackerapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    /**
     * isInvalidEmail
     * Method to check if the Email address is valid and not if it is empty!
     * also prevent illegal characters through use of regex
     *
     * @param email from input fields converted to string
     * @return true for valid email and false invalid email string
     */
    public static boolean isInvalidEmail(String email) {
        return (!Patterns.EMAIL_ADDRESS.matcher(email).matches());
    }

    /**
     * isEmail
     * Method to check if a string from a text-field is empty
     *
     * @param text from input fields converted to string
     * @return true for valid email and false for invalid/empty email string
     */
    public static boolean isEmpty(String text) {
        return TextUtils.isEmpty(text);
    }

    /**
     * passwordMatch
     * Method to check if the provided password from the field matches the confirm password field
     *
     * @param password        first password field converted to string
     * @param confirmPassword second password field converted to string
     * @return true for matching passwords
     */
    public static boolean passwordMatch(String password, String confirmPassword) {
        return TextUtils.equals(password, confirmPassword);
    }

    /**
     * checkPasswordTooShort
     * Method to check length of the given password as firebase doesn't allow less than 6 characters
     *
     * @param password field converted to String
     * @return true if the password is too short
     */
    public static boolean checkPasswordTooShort(String password) {
        return password.length() < 5;
    }


    /**
     * checkForIllegalCharacters
     * Method to check if strings contain characters that would break our backend csv structure
     *
     * @param string a normal string to be checked
     * @return true if a character was found
     */
    public static boolean checkForIllegalCharacter(String string) {
        return string.contains(",") || string.contains(";")
                || string.contains("'") || string.contains("´")
                || string.contains("`") || string.contains("\"");
    }


    /**
     * getRandomDigit
     * Method to get a random int value with min and max inclusive
     *
     * @param min lower bound for the range in which the number can lie
     * @param max upper bound for the range in which the number can lie
     * @return the random integer from inside the range
     */
    private static int getRandomDigit(int min, int max) {
        if (min > max) {
            return 0;
        }
        int range = (max - min) + 1;
        return (int) (Math.random() * range) + min;
    }


    /**
     * setCompanionCode
     * Method to set the companionCode/UserCode for Companions and upload it to the firestore
     * unfortunately we couldn't get it to work that there are no collisions with the numbers
     * The onComplete/onSuccess and onFailure/onCanceled calls didn't work as expected
     *
     * @param db        a firebase instance
     * @param mAuth     the firebase authentication instance
     * @param firstName string with firstName of the user to use in his UserCode
     * @param lastName  string with lastName of the user to use in his UserCode
     */
    public static void setCompanionCode(FirebaseFirestore db, FirebaseAuth mAuth,
                                        String firstName, String lastName) {

        // setup stringBuilder and random digits
        StringBuilder NumberCode = new StringBuilder();
        int[] digits = new int[4];
        digits[0] = getRandomDigit(0, 9);
        digits[1] = getRandomDigit(0, 9);
        digits[2] = getRandomDigit(0, 9);
        digits[3] = getRandomDigit(0, 9);

        // append integers to make a String containing the four digits
        for (int digit : digits) {
            NumberCode.append(digit);
        }

        // combining the Strings to get the final UserCode
        String companionCodeNew = firstName + "." + lastName + NumberCode;

        Map<String, String> userData = new HashMap<>();
        userData.put("Companion_Code", companionCodeNew);

        //upload to firebase
        db.collection("Users").document(mAuth.getUid())
                .set(userData, SetOptions.merge());
    }

    /**
     * setConsentFromVersion
     * Method to call the experiment_settings collection in the firestore to retrieve the most
     * recent consent form version the user accepted by clicking the checkbox
     *
     * @param db the FireStore instance retrieved after the successful registration
     *           As all firebase related calls happen asynchronous we cannot check if it succeeded,
     *           as java doesn't have a wait-for functionality.
     */
    public static void setConsentFormVersion(final FirebaseFirestore db, final FirebaseAuth mAuth) {

        // call to the Firestore to retrieve the newest version
        DocumentReference docRef = db.collection("Experiment_Settings")
                .document("Consent_Forms");
        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {

                        Long version = document.getLong("Most_Recent");

                        //after fetching the number we set it in the users fields and upload
                        Map<String, Long> userData = new HashMap<>();
                        userData.put("Consent_Form_Version", version);

                        db.collection("Users").document(mAuth.getUid())
                                .set(userData, SetOptions.merge());
                    }
                }
            }
        });
    }

    /**
     * setJoinTimeStamp
     * Method which creates a Timestamp formatted in unix-time (seconds)
     */
    public static void setJoinTimeStamp(final FirebaseFirestore db, FirebaseAuth mAuth) {

        //add a current timestamp in the firebase date format
        Map<String, Timestamp> userData = new HashMap<>();
        userData.put("Join_Date", Timestamp.now());

        //upload it to the database
        db.collection("Users").document(mAuth.getUid())
                .set(userData, SetOptions.merge());
    }

    // override back button in toolbar to navigate back to Login
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        // add toolbar back button/arrow functionality
        if (item.getItemId() == android.R.id.home) {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    // set up register
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

    }
}