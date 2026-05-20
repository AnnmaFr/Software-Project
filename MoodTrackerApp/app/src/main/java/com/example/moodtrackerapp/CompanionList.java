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

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;


public class CompanionList extends Fragment {

    private RecyclerView recyclerView;
    private CompanionAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseUser user;
    String companions;
    String[] companion;
    TextView test;
    ArrayList<Companion> companionList = new ArrayList<>();
    Button btn;
    Button compReq;

    @Override
    public View onCreateView(LayoutInflater inflater, final ViewGroup container,
                             Bundle savedInstanceState) {

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CalendarView()).commit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getActivity(), callback);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_companion_list, container, false);

        btn = (Button) view.findViewById(R.id.addCompanion);

        //Opening AddCompanion Activity by clicking on the Button
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), AddCompanion.class);
                startActivity(intent);
            }
        });

        test = view.findViewById(R.id.test);


        //Only display the companions that have accepted a CompanionRequest or you have accepted their CompanionRequest
        String companions = savePreferences.getString(getActivity(), "Companions", "");
        if (!companions.equals("")) {
            companion = companions.split("\\;");
            companions = "";

            for (int i = 0; i < companion.length; i++) {
                String[] companionParam = companion[i].split("\\,");
                if (companionParam[1].equals("true")) {
                    companions = companions + companion[i] + ";";
                    companionList.add(new Companion(R.drawable.ic_android_black_24dp, companionParam[4], companionParam[5], companionParam[6], companionParam[7], companionParam[0]));
                }
            }
        }

        //Displaying the Companions in a RecyclerView
        recyclerView = view.findViewById(R.id.companionList);
        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new CompanionAdapter(companionList);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        //When Clicking on the EditButton an Dialog for Editing the Companion is opened only if the user has a network connection
        adapter.setOnClickListener(new CompanionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String uID) {
                ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                        connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                    //we are connected to a network
                    openEditDialog(uID);
                } else {
                    Toast.makeText(getActivity(), "For editing your companions you need to enable a network connection",
                            Toast.LENGTH_LONG).show();
                }
            }

            //Delete Dialog is opend when user has a network connection
            @Override
            public void onDeleteClick(String uID) {
                ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                        connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                    //we are connected to a network
                    openDeleteDialog(uID);
                } else {
                    Toast.makeText(getActivity(), "For deleting your companions you need to enable internet",
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        //Opening a Fragment where a user can see all his open CompanionRequests
        compReq = view.findViewById(R.id.acceptCompanion);
        compReq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CompanionRequest()).commit();
            }
        });
        return view;
    }


    //Delete Dialog here a user can Delete a Companion he has.
    private void openDeleteDialog(final String uID) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Delete")
                .setMessage("Are you sure you want to delete this companion? You won't be able to access any of the previous Companiondata")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        //user sees normal CompanionList Screen again
                    }
                })
                .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        //User deletes a Companion
                        String companions = savePreferences.getString(getActivity(), "Companions", "");
                        final String[] companion = companions.split("\\;");
                        //The CompanionParam for "relationship exists" is set to false and a date for the end of the relationship is saved
                        for (int i = 0; i < companion.length; i++) {
                            String[] companionParam = companion[i].split("\\,");
                            if (companionParam[0].equals(uID)) {
                                companionParam[1] = "false";
                                Calendar calendar = Calendar.getInstance();
                                companionParam[3] = DateFormat.getDateInstance().format(calendar.getTime());
                                companion[i] = "";
                                for (int a = 0; a < 8; a++) {
                                    companion[i] = companion[i] + companionParam[a] + ",";
                                }
                                companion[i] = companion[i] + companionParam[8];
                            }
                        }

                        companions = "";

                        for (int i = 0; i < companion.length; i++) {
                            companions = companions + companion[i] + ";";
                        }

                        //The Companiondata of the deleted user is called
                        final FirebaseFirestore db = FirebaseFirestore.getInstance();
                        final DocumentReference compRef = db.collection("Users").document(uID);
                        compRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                if (documentSnapshot.exists()) {
                                    String compData = documentSnapshot.getString("Companions");
                                    String[] companion = compData.split("\\;");

                                    //Changing the data corresponding to users Uid so, that the user isn't a Companion of the deleted Companion anymore
                                    int changedComp = 0;
                                    for (int i = 0; i < companion.length; i++) {
                                        String[] companionParam = companion[i].split("\\,");
                                        if (companionParam[0].equals(user.getUid())) {
                                            companion[i] = "";
                                            companionParam[1] = "false";
                                            Calendar calendar = Calendar.getInstance();
                                            companionParam[3] = DateFormat.getDateInstance().format(calendar.getTime());
                                            for (int a = 0; a < 8; a++) {
                                                companion[i] = companion[i] + companionParam[a] + ",";
                                            }
                                            companion[i] = companion[i] + companionParam[8];
                                        }
                                    }

                                    compData = "";
                                    for (int i = 0; i < companion.length; i++) {
                                        compData = compData + companion[i] + ";";
                                    }


                                    //Update the Database with the new Companionsstring for the deleted Companion
                                    Map<String, String> userData = new HashMap<>();
                                    userData.put("Companions", compData);
                                    compRef.set(userData, SetOptions.merge());


                                }
                            }
                        });

                        user = FirebaseAuth.getInstance().getCurrentUser();
                        final DocumentReference docRef = db.collection("Users").document(user.getUid());

                        //Save the new companiondata of the user to the internal storage
                        savePreferences.saveString(getActivity(), "Companions", companions);
                        String companionString = savePreferences.getString(getActivity(), "Companions", "");

                        //updating the database with the new string of companiondata in the document corresponding to the user
                        Map<String, String> userData = new HashMap<>();
                        userData.put("Companions", companions);
                        docRef.set(userData, SetOptions.merge());

                        //Delete the Document corresponding to the now deleted relationship in the "Relations" collection
                        final CollectionReference colRef = db.collection("Relations");
                        colRef.whereEqualTo("uID1", user.getUid()).whereEqualTo("uID2", uID).get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                String documentID = "";
                                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                    documentID = document.getId();
                                }
                                if (!documentID.equals("")) {
                                    DocumentReference relRef = colRef.document(documentID);
                                    relRef.delete();
                                }
                            }
                        });
                        colRef.whereEqualTo("uID2", user.getUid()).whereEqualTo("uID1", uID).get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                String documentID = "";
                                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                    documentID = document.getId();
                                }
                                if (!documentID.equals("")) {
                                    DocumentReference relRef = colRef.document(documentID);
                                    relRef.delete();
                                }
                            }
                        });
                        //Reloading the page
                        getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CompanionList()).commit();

                    }
                });
        builder.create();
        builder.show();
    }

    private void openEditDialog(final String uID) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();

        final View view = inflater.inflate(R.layout.dialog_edit_companion, null);
        final Spinner dropdown = view.findViewById(R.id.edit_relationship);
        final EditText username = view.findViewById(R.id.edit_username);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getActivity(), R.array.relationship, android.R.layout.simple_spinner_item);
        dropdown.setAdapter(adapter);

        user = FirebaseAuth.getInstance().getCurrentUser();
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        final DocumentReference docRef = db.collection("Users").document(user.getUid());


        docRef.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                if (documentSnapshot.exists()) {
                    companions = documentSnapshot.getString("Companions");
                    test.setText(companions);
                    test.setText("");

                    //Setting the Inputfield of the Nickname to the given nickname and disabling a relationship change
                    // if the relationship already has been changed
                    companion = companions.split("\\;");
                    for (int i = 0; i < companion.length; i++) {
                        String[] companionParam = companion[i].split("\\,");
                        if (companionParam[0].equals(uID)) {
                            username.setText(companionParam[4]);
                            if (companionParam[8].equals("true")) {
                                dropdown.setEnabled(false);
                            }
                        }
                    }
                }
            }
        });
        builder.setView(view)
                .setTitle("Edit Companion")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //Dialog closes without anything happening
                    }
                })
                .setPositiveButton("save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        String companions = savePreferences.getString(getActivity(), "Companions", "");
                        String[] companion = companions.split("\\;");


                        for (int i = 0; i < companion.length; i++) {
                            String[] companionParam = companion[i].split("\\,");
                            if (companionParam[0].equals(uID)) {

                                //Changing nickname to whatever is in the editbox
                                String nickname = username.getText().toString();
                                companionParam[4] = nickname;
                                companion[i]="";

                                //Checking if the relationship shall be changed and if the user wants to change the relationship
                                //further changes will be disabled
                                String dropdownSelected = (String) dropdown.getSelectedItem();
                                if (!dropdownSelected.equals(companionParam[7]) && !dropdownSelected.equals("")) {
                                    companionParam[7] = dropdownSelected;
                                    companionParam[8] = "true";
                                }
                                for (int a = 0; a < 8; a++) {
                                    companion[i] = companion[i] + companionParam[a] + ",";
                                }
                                companion[i] = companion[i] + companionParam[8];
                            }
                        }
                        companions = "";
                        for (int i = 0; i < companion.length; i++) {
                            companions = companions + companion[i] + ";";
                        }

                        //Loading the new Changes to the Database and into the internal Storage
                        Map<String, String> userData = new HashMap<>();
                        userData.put("Companions", companions);
                        docRef.set(userData, SetOptions.merge());
                        getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CompanionList()).commit();

                        savePreferences.saveString(getActivity(), "Companions", companions);
                        String companionString = savePreferences.getString(getActivity(), "Companions", "");

                    }
                });


        builder.create();
        builder.show();
    }

}