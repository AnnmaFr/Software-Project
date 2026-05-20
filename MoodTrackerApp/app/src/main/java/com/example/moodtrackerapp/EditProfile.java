package com.example.moodtrackerapp;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.EmailAuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import static android.content.ContentValues.TAG;


public class EditProfile extends Fragment {

    FirebaseUser user;
    EditText changeEmail;
    EditText changeUsername;
    EditText currentPW;
    EditText newPW1;
    EditText newPW2;
    ImageView profilePhoto;
    Button saveChanges;
    Button cancel;
    ImageButton image;
    Uri imageUri;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container,new CalendarView()).commit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getActivity(), callback);

        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);

        changeEmail = view.findViewById(R.id.edit_email);
        changeUsername = view.findViewById(R.id.edit_username);
        currentPW = view.findViewById(R.id.currentPasswordString);
        newPW1 = view.findViewById(R.id.newPW1String);
        newPW2 = view.findViewById(R.id.newPW2String);
        profilePhoto = view.findViewById(R.id.profile_image);
        saveChanges = view.findViewById(R.id.save);
        cancel = view.findViewById(R.id.cancel);
        image = view.findViewById(R.id.edit_photo);

        user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Users").document(user.getUid());

        docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if (documentSnapshot.exists()){
                    changeUsername.setText(documentSnapshot.getString("Nickname"));
                }
            }
        });
        final String curUsername = changeUsername.getText().toString();

        changeEmail.setText(user.getEmail());
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference fileRef = storage.getReferenceFromUrl("gs://moodtrackerdb.appspot.com").child(user.getUid()+".jpg");

        fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                String uriString = uri.toString();
                LoadImage imageLoad = new LoadImage(profilePhoto);
                imageLoad.execute(uriString);

            }
        });


        //uploading new image
        image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        //Saving the changes
        saveChanges.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FirebaseFirestore db = FirebaseFirestore.getInstance();
                final DocumentReference docRef = db.collection("Users").document(user.getUid());
                Boolean usernameChanged = false;
                Boolean emailChanged = false;
                Boolean passwordChanged = false;
                Boolean imageChanged = false;

                String userString = changeUsername.getText().toString();

                final String email = changeEmail.getText().toString();
                String password = currentPW.getText().toString();

                if (RegisterActivity.isEmpty(email)) {
                    changeEmail.setError("You must enter Your Email address");
                    return;
                }
                if (RegisterActivity.isInvalidEmail(email)) {
                    changeEmail.setError("You must enter a Valid Email address");
                    return;
                }

                //Change Password
                final String password1 = newPW1.getText().toString();
                final String password2 = newPW2.getText().toString();
                if (password1.length() != 0) {
                    if (RegisterActivity.isEmpty(password)) {
                        currentPW.setError("Please enter your current password to change your password");
                        return;
                    } else {
                        if (password1.length() < 6) {
                            newPW1.setError("Your password must have at least 6 characters");
                        } else {
                            if (RegisterActivity.isEmpty(password2)) {
                                newPW2.setError("You must confirm your current password");
                                return;
                            } else {
                                if (!password1.equals(password2)) {
                                    newPW2.setError("Must mach New Password");
                                } else {
                                    //Reauthentication
                                    passwordChanged = true;
                                    AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
                                    user.reauthenticate(credential)
                                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> task) {
                                                    if (task.isSuccessful()) {
                                                        user.updatePassword(password1);
                                                    } else {
                                                        currentPW.setError(("You've entered a false password"));
                                                    }
                                                }
                                            });
                                }
                            }
                        }
                    }
                } else {
                    passwordChanged = true;
                }


                //Change Email
                if (email.compareTo(user.getEmail()) != 0) {
                    if (RegisterActivity.isEmpty(password)) {
                        currentPW.setError("Please enter your current password to change your email");
                        return;
                    } else {
                        //Reauthentication
                        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
                        emailChanged = true;
                        user.reauthenticate(credential)
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            user.updateEmail(email);
                                        } else {
                                            currentPW.setError(("You've entered a false password"));
                                        }
                                    }
                                });
                    }
                } else {
                    emailChanged = true;
                }

                //Change Username
                if (userString.compareTo(curUsername) != 0) {
                    if (RegisterActivity.isEmpty(userString)) {
                        usernameChanged = true;
                        docRef.addSnapshotListener(new EventListener<DocumentSnapshot>() {
                            @Override
                            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                                if (documentSnapshot.exists()) {
                                    String username = documentSnapshot.getString("FirstName");
                                    Map<String, String> userData = new HashMap<>();
                                    userData.put("Nickname", username);
                                    docRef.set(userData, SetOptions.merge());
                                }
                            }
                        });
                    } else {
                        String username = changeUsername.getText().toString();
                        Map<String, String> userData = new HashMap<>();
                        userData.put("Nickname", username);
                        docRef.set(userData, SetOptions.merge());

                        usernameChanged = true;
                    }
                } else {
                    usernameChanged = true;
                }


                //uploading the new profile photo
                if (imageUri != null) {
                    uploadImageToFirebase(imageUri);
                    imageChanged = true;
                } else {
                    imageChanged = true;
                }

                if (usernameChanged && emailChanged && passwordChanged && imageChanged) {
                    Toast toast = Toast.makeText(getActivity().getApplicationContext(), "changes saved", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.BOTTOM |
                            Gravity.CENTER_HORIZONTAL, 0, 0);
                    toast.show();
                }
            }


        });

        //Button click on Cancel
        cancel.setOnClickListener(new View.OnClickListener() {
                                      @Override
                                      public void onClick(View v) {
                                          openDialog();
                                      }
                                  }
        );
        return view;
    }

    public void openDialog() {
        CancelDialog cancelDialog = new CancelDialog();
        cancelDialog.show(getFragmentManager(), "cancel dialog");
    }

    private void openGallery() {
        Intent openGallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(openGallery, 1000);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000 && resultCode == Activity.RESULT_OK
                && data != null && data.getData() != null) {
            imageUri = data.getData();
            profilePhoto.setImageURI(imageUri);
        }
    }

    private void uploadImageToFirebase(Uri imageUri) {
        //upload Image to Firebase Storage

        FirebaseStorage storage = FirebaseStorage.getInstance();

        StorageReference fileRef = storage.getReferenceFromUrl("gs://moodtrackerdb.appspot.com");
        StorageReference imgRef = fileRef.child(user.getUid() + ".jpg");
        imgRef.putFile(imageUri);

    }

    private class LoadImage extends AsyncTask<String, Void, Bitmap> {
        ImageView imageView;
        public LoadImage(ImageView image){
            this.imageView=image;
        }

        @Override
        protected Bitmap doInBackground(String... strings) {
            String uriString = strings[0];
            Bitmap bitmap = null;
            try {
                InputStream inputStream = new java.net.URL(uriString).openStream();
                bitmap = BitmapFactory.decodeStream(inputStream);

            } catch (IOException e) {
                e.printStackTrace();
            }
            return bitmap;
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            imageView.setImageBitmap(bitmap);
        }
    }
}