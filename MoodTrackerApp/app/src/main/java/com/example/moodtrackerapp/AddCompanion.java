package com.example.moodtrackerapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class AddCompanion extends AppCompatActivity {
    FirebaseUser user;
    private String companionCode;
    private Spinner relation;
    private Spinner relation2;
    private static final String[] options = {"Family", "Couple", "Friend", "Coworker", "Roommate", "Other"};
    Button button;
    private String chosenRel;
    EditText mail;
    Button button2;
    EditText compCode;
    private String relationshit;
    private String myCompanions;
    private String idk;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //drop down menu stuff
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_companions);

        relation = findViewById(R.id.relationships);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(AddCompanion.this,
                android.R.layout.simple_spinner_item, options);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        relation.setAdapter(adapter);

        relation2 = findViewById(R.id.relationships2);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(AddCompanion.this,
                android.R.layout.simple_spinner_item, options);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        relation2.setAdapter(adapter2);


        //Beginning add companion via email
        button = findViewById(R.id.send);
        chosenRel = relation.getSelectedItem().toString();
        mail = findViewById(R.id.emailAddress);


        //get companion code
        user = FirebaseAuth.getInstance().getCurrentUser();
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        final DocumentReference docRef = db.collection("Users").document(user.getUid());

        docRef.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                if (documentSnapshot.exists()) {
                    companionCode = documentSnapshot.getString("Companion_Code");
                }
            }
        });

        //on click share
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dynamicLinkCheck();
                Uri link = DynamicLinksUtil.generateContentLink();
                String[] rec = new String[]{mail.getText().toString()};
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_EMAIL, rec);
                sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Invite to Moodtracker App");
                sendIntent.putExtra(Intent.EXTRA_TEXT, link.toString() + "\n Add me with my companion code: " + companionCode);
                sendIntent.setType("message/rfc822");

                Intent shareIntent = Intent.createChooser(sendIntent, null);
                startActivity(shareIntent);
            }
        });


        //Beginning add companion with companion code
        button2 = findViewById(R.id.add);
        compCode = findViewById(R.id.userCode);
        relationshit = relation2.getSelectedItem().toString();
        final String[] uid = new String[4];


        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.collection("Users")
                        .whereEqualTo("Companion_Code", compCode.getText().toString().trim())
                        .get()
                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                for (final QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                    String companionData = "";
                                    final String compID = document.getId();
                                    Boolean compReqExist = false;

                                    String companions = savePreferences.getString(getApplicationContext(), "Companions", "");
                                    if (!companions.equals("")) {
                                        String[] companion = companions.split("\\;");
                                        for (int i = 0; i < companion.length; i++) {
                                            String[] companionParam = companion[i].split("\\,");
                                            if (companionParam[0].equals(compID) && (companionParam[2].equals("false") || companionParam[1].equals("true")) ) {
                                                compReqExist = true;
                                            }
                                        }

                                    }
                                    if (compReqExist == false) {
                                        //Save companionsdata as a String

                                        String nickname = document.getString("Nickname");
                                        String name = document.getString("FirstName");
                                        String name2 = document.getString("LastName");
                                        companionData = compID + "," + "false,false,null," + nickname + "," + name + "," + name2 + "," + relationshit + ",false;";

                                        final String finalCompanionData = companionData;
                                        Toast.makeText(getApplicationContext(), "Request sent", Toast.LENGTH_LONG).show();

                                        docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                            @Override
                                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                if (documentSnapshot.exists()) {
                                                    //Set the needed userinformations to a String which is added to the Companiondata
                                                    String compData = documentSnapshot.getString("Companions");
                                                    compData = compData + finalCompanionData;
                                                    String username = documentSnapshot.getString("Nickname");
                                                    String fName = documentSnapshot.getString("FirstName");
                                                    String lName = documentSnapshot.getString("LastName");
                                                    final String nCompData = user.getUid() + ",false,false,null," + username + "," + fName + "," + lName + ",null,false;";
                                                    final DocumentReference compRef = db.collection("Users").document(compID);
                                                    compRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                        @Override
                                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                            if (documentSnapshot.exists()) {
                                                                String dataComp = documentSnapshot.getString("Companions");
                                                                String newData = nCompData + dataComp;

                                                                //Save String with users information to companions CompanionsString to database
                                                                Map<String, String> userData = new HashMap<>();
                                                                userData.put("Companions", newData);
                                                                compRef.set(userData, SetOptions.merge());
                                                            }
                                                        }
                                                    });
                                                    //Save the added CompanionData to the Database
                                                    savePreferences.saveString(getApplicationContext(), "Companions", compData);
                                                    Map<String, String> userData = new HashMap<>();
                                                    userData.put("Companions", compData);
                                                    docRef.set(userData, SetOptions.merge());
                                                }
                                            }
                                        });
                                    } else {
                                        Toast.makeText(getApplicationContext(),"Either there is a pending request or you are already companions",Toast.LENGTH_LONG).show();
                                    }
                                }
                            }
                        });
            }
        });
    }

    private void dynamicLinkCheck() {
        FirebaseDynamicLinks.getInstance().getDynamicLink(getIntent()).addOnSuccessListener(this, new OnSuccessListener<PendingDynamicLinkData>() {
            @Override
            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                Log.i("AddCompanions", "dynamic link");
                Uri deepLink = null;
                if (pendingDynamicLinkData != null) {
                    deepLink = pendingDynamicLinkData.getLink();
                }
                if (deepLink != null) {
                    Log.i("AddCompanions", "deep link url: \n" +
                            deepLink.toString());

                }
            }
        }).addOnFailureListener(this, new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e("AddCompanions", "dynamic link data couldn't be retrieved");
            }
        });
    }
}