package com.example.moodtrackerapp;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import org.w3c.dom.Text;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;


public class CompanionRequest extends Fragment {

    private RecyclerView recyclerView;
    private CompanionRequestAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseUser user;
    String companions;
    String[] companion;
    ArrayList<Companion> companionList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CalendarView()).commit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getActivity(), callback);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_companion_request, container, false);

        user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Users").document(user.getUid());


        docRef.get().addOnSuccessListener(getActivity(), new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                companions = documentSnapshot.getString("Companions");
                String companionString = savePreferences.getString(getActivity(), "Companions", "");
                if (!companionString.equals(companions)) {
                    savePreferences.saveString(getActivity(), "Companions", companions);
                }
            }
        });

        //Load the Companions out of the internal Storage and check if there is already a Relationship, if not it's an open Request and written to the list
        String companions = savePreferences.getString(getActivity(), "Companions", "");
        if(!companions.equals("")) {
            companion = companions.split("\\;");

            for (int i = 0; i < companion.length; i++) {
                String[] companionParam = companion[i].split("\\,");
                if (companionParam[7].equals("null")) {
                    companionList.add(new Companion(R.drawable.ic_android_black_24dp, companionParam[4], companionParam[5], companionParam[6], companionParam[7], companionParam[0]));
                }
            }
        }
        recyclerView = view.findViewById(R.id.compReqList);
        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new CompanionRequestAdapter(companionList);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);


        //Accepting or Deleting the Companion Request only possible when the user has a network connection
        adapter.setOnClickListener(new CompanionRequestAdapter.OnItemClickListener() {
            @Override
            public void onCheckClick(String uID, String name) {
                ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                        connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                    //we are connected to a network
                    acceptCompReq(uID,name);

                } else {
                    Toast.makeText(getActivity(), "For accepting your companions you need to enable internet",
                            Toast.LENGTH_LONG).show();
                }

            }

            @Override
            public void onDeleteClick(String uID) {
                ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                        connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                    //we are connected to a network
                    deleteCompReq(uID);
                } else {
                    Toast.makeText(getActivity(), "For deleting your companions you need to enable internet",
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        return view;
    }

    private void deleteCompReq(final String uID) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        user = FirebaseAuth.getInstance().getCurrentUser();
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        final DocumentReference docRef = db.collection("Users").document(user.getUid());
        builder.setTitle("Delete")
                .setMessage("Are you sure you want to delete this companion? You want be able to access any of the previous Companiondata")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        //closes the Dialog without anything happening
                    }
                })
                .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        //Deletes all the data corresponding to the CompanionRequest
                        String companions = savePreferences.getString(getActivity(), "Companions", "");
                        final String[] companion = companions.split("\\;");
                        companions = "";
                        for (int i = 0; i < companion.length; i++) {
                            String[] companionParam = companion[i].split("\\,");
                            if (companionParam[0].equals(uID) && companionParam[7].equals("null")) {
                                companion[i] = "";
                            }
                            if (!companion[i].equals("")) {
                                companions += companion[i] + ";";
                            }
                        }
                        //Saves Changes to the database
                        savePreferences.saveString(getActivity(), "Companions", companions);
                        Map<String, String> userData = new HashMap<>();
                        userData.put("Companions", companions);
                        docRef.set(userData, SetOptions.merge());

                        //Same thing with the data from the person who has requested a relationship
                        db.collection("Users").document(uID).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                if (documentSnapshot.exists()) {
                                    String companionString = documentSnapshot.getString("Companions");
                                    String[] companionStr = companionString.split("\\;");
                                    companionString = "";
                                    for (int i = 0; i < companionStr.length; i++) {
                                        String[] compParam = companionStr[i].split("\\,");
                                        if (compParam[0].equals(user.getUid()) && compParam[2].equals("false")) {
                                            companionStr[i] = "";
                                        }
                                        if (!companionStr[i].equals("")) {
                                            companionString += companionStr[i] + ";";
                                        }
                                    }
                                    Map<String, String> userData = new HashMap<>();
                                    userData.put("Companions", companionString);
                                    db.collection("Users").document(uID).set(userData, SetOptions.merge());

                                }
                                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CompanionRequest()).commit();

                            }
                        });
                    }
                });
        builder.create();
        builder.show();
    }

    private void acceptCompReq(final String uID, String name) {

        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();

        final View view = inflater.inflate(R.layout.dialog_edit_companion, null);
        final Spinner dropdown = view.findViewById(R.id.edit_relationship);
        final EditText username = view.findViewById(R.id.edit_username);
        TextView relation = view.findViewById(R.id.text_relation);
        username.setText(name);
        final TextView test = view.findViewById(R.id.companionReq);
        relation.setText("Choose a relation to your new companion.");


        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getActivity(), R.array.relationship, android.R.layout.simple_spinner_item);
        dropdown.setAdapter(adapter);

        user = FirebaseAuth.getInstance().getCurrentUser();
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        final DocumentReference docRef = db.collection("Users").document(user.getUid());
        builder.setView(view);
        builder.setTitle("Edit Companion");
        builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //Dialog closes without anything happening
            }
        });
        builder.setPositiveButton("save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String companions = savePreferences.getString(getActivity(), "Companions", "");
                if (!companions.equals("")) {

                    //Checking if a Relationship has been set, accepting the Companion will only be possible if a relationship is selected
                    String dropdownSelected = (String) dropdown.getSelectedItem();
                    if (dropdownSelected.equals("")) {
                        Toast.makeText(getActivity(), "Please select a relationship for your new Companion", Toast.LENGTH_LONG).show();

                    } else {
                        //Save the Relationship and the Relationship as well as the given Nickname to the Companiondata
                        companion = companions.split("\\;");
                        for (int i = 0; i < companion.length; i++) {
                            String[] companionParam = companion[i].split("\\,");
                            if (companionParam[0].equals(uID) && companionParam[3].equals("null")) {
                                companionParam[1] = "true";
                                companionParam[4] = username.getText().toString();
                                companionParam[7] = dropdownSelected;
                                Calendar calendar = Calendar.getInstance();
                                companionParam[2] = DateFormat.getDateInstance().format(calendar.getTime());
                                companion[i] = "";
                                for (int a = 0; a < 8; a++) {
                                    companion[i] += companionParam[a] + ",";
                                }
                                companion[i] += companionParam[8];
                            }
                        }
                        companions = "";
                        for (int i = 0; i < companion.length; i++) {
                            companions += companion[i] + ";";
                        }
                        //Save those changes in the database
                        savePreferences.saveString(getActivity(), "Companions", companions);
                        Map<String, String> userData = new HashMap<>();
                        userData.put("Companions", companions);
                        docRef.set(userData, SetOptions.merge());


                        final DocumentReference compRef = db.collection("Users").document(uID);
                        compRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                if (documentSnapshot.exists()) {
                                    //Update the Companionsdata with the acceptance date and setting the Companionship Exists status to true
                                    final String senderToken = documentSnapshot.getString("TokenId");
                                    String companionString = documentSnapshot.getString("Companions");
                                    String[] compString = companionString.split("\\;");
                                    for (int i = 0; i < compString.length; i++) {
                                        String[] compStrParam = compString[i].split("\\,");
                                        if (compStrParam[0].equals(user.getUid())&& compStrParam[3].equals("null")) {
                                            compStrParam[1] = "true";
                                            Calendar calendar = Calendar.getInstance();
                                            compStrParam[2] = DateFormat.getDateInstance().format(calendar.getTime());
                                            compString[i] = "";
                                            for (int a = 0; a < 8; a++) {
                                                compString[i] += compStrParam[a] + ",";
                                            }
                                            compString[i] += compStrParam[8];
                                        }
                                    }
                                    companionString = "";
                                    for (int i = 0; i < compString.length; i++) {
                                        companionString += compString[i] + ";";
                                    }
                                    //updating the database
                                    Map<String, String> userData = new HashMap<>();
                                    userData.put("Companions", companionString);
                                    compRef.set(userData, SetOptions.merge());


                                    //Creating a document in the Relations with the UserIds of the 2 Companions and their Tokens
                                    //and calculating the next date when the Companiondata will be accessible
                                    docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                        @Override
                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                            if (documentSnapshot.exists()) {
                                                final String tokenId2 = documentSnapshot.getString("TokenId");
                                                db.collection("Experiment_Settings").document("Settings").get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                        if (documentSnapshot.exists()) {
                                                            final int nextCycle = Integer.parseInt(documentSnapshot.getString("Next_Experiment_Cycle"));
                                                            Calendar c = Calendar.getInstance();
                                                            c.add(Calendar.DATE, nextCycle);
                                                            Date cycleEnd = c.getTime();

                                                            Map<String, Object> data = new HashMap<>();
                                                            data.put("uID1", user.getUid());
                                                            data.put("uID2", uID);
                                                            data.put("nextNotificationDate", cycleEnd);
                                                            data.put("senderToken", tokenId2);
                                                            data.put("recipientTokenID", senderToken);

                                                            db.collection("Relations")
                                                                    .add(data);
                                                        }
                                                    }
                                                });
                                            }
                                        }
                                    });
                                }
                            }
                        });
                        getFragmentManager().beginTransaction().replace(R.id.fragment_container,new CompanionRequest()).commit();
                    }
                }
            }
        });
        builder.create();
        builder.show();
    }
}