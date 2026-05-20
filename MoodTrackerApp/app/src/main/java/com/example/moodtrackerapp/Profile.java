package com.example.moodtrackerapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.io.InputStream;


public class Profile extends Fragment {

    FirebaseUser user;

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

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        final ImageView image = view.findViewById(R.id.profile_image);
        final TextView username = view.findViewById(R.id.username_variable);
        final TextView email = view.findViewById(R.id.e_mail);
        final TextView companionCode = view.findViewById(R.id.companionCode);
        final TextView name = view.findViewById(R.id.fullname);
        Button editProfile= view.findViewById(R.id.edit_profile);


        //Retrieve the userdata displayed in the profile from the database
        user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Users").document(user.getUid());

        //Setting the data to the corresponding TextViews
        docRef.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                if (documentSnapshot.exists()){
                    name.setText(documentSnapshot.getString("FirstName")+ " " + documentSnapshot.getString("LastName"));
                    companionCode.setText(documentSnapshot.getString("Companion_Code"));
                    username.setText(documentSnapshot.getString("Nickname"));
                }
            }
        });
        email.setText(user.getEmail());

        //Retrieving Photo uri from FirebaseStorage and convert it via LoadImage(image) to a bitmap which is then set as profilephoto
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference fileRef = storage.getReferenceFromUrl("gs://moodtrackerdb.appspot.com").child(user.getUid()+".jpg");

        fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                String uriString = uri.toString();
                LoadImage imageLoad = new LoadImage(image);
                imageLoad.execute(uriString);

            }
        });

        //Edit profile button, changing Fragment to EditProfile when Networkconnection is enabled
        editProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                if(connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                        connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                    //we are connected to a network
                    getFragmentManager().beginTransaction().replace(R.id.fragment_container,new EditProfile()).commit();
                } else {
                    Toast.makeText(getActivity(), "For editing your profile you need to enable a network connection",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
        return view;
    }

    //class to cast the image uri to a bitmap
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