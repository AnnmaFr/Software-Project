package com.example.moodtrackerapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.functions.FirebaseFunctionsException;
import com.google.firebase.functions.HttpsCallableResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class Form7 extends Fragment {

    private RecyclerView recyclerView;
    private SelectCompanionAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseUser user;
    ArrayList<Companion> companionList = new ArrayList<>();
    String[] companion;

    int vMood;
    int vStress;

    public Form7(int valueMood, int stress) {
        this.vMood = valueMood;
        this.vStress = stress;
    }

    private Task<String> getDistance(String data) {

        return FirebaseFunctions.getInstance()
                .getHttpsCallable("calculateDistance")
                .call(data)
                .continueWith(new Continuation<HttpsCallableResult, String>() {
                    @Override
                    public String then(@NonNull Task<HttpsCallableResult> task) throws Exception {
                        // This continuation runs on either success or failure, but if the task
                        // has failed then getResult() will throw an Exception which will be
                        // propagated down.
                        String result = (String) task.getResult().getData();
                        return result;
                    }
                });
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_form7, container, false);
        Button btn = view.findViewById(R.id.f3Next);
        btn.setText("save");

        user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Users").document(user.getUid());
        docRef.get().addOnSuccessListener(getActivity(), new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                String companions = documentSnapshot.getString("Companions");
                savePreferences.saveString(getActivity(), "Companions", companions);
                String companionString = savePreferences.getString(getActivity(), "Companions", "");


                Log.d("CompanionString", companionString);
            }
        });


        String companions = savePreferences.getString(getActivity(), "Companions", "");

        if (!companions.equals("")) {
            int count = 0;

            for (int i = 0; i < companions.length(); i++) {
                if (companions.charAt(i) == ';')
                    count++;
            }

            companion = companions.split("\\;");
            companions = "";

            for (int i = 0; i < count; i++) {
                String[] companionParam = companion[i].split("\\,");
                if (companionParam[1].equals("true")) {
                    companions = companions + companion[i] + ";";
                    companionList.add(new Companion(R.drawable.ic_android_black_24dp, companionParam[4], companionParam[5], companionParam[6], companionParam[7], companionParam[0]));
                }

            }


        }

        recyclerView = view.findViewById(R.id.selectCompanionList);
        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new SelectCompanionAdapter(companionList);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FragmentTransaction fragTr = getFragmentManager().beginTransaction();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
                long dateInMillis = System.currentTimeMillis();
                String format = "yyyy-MM-dd HH:mm:ss";
                final SimpleDateFormat sdf = new SimpleDateFormat(format);

                final String dateString = sdf.format(new Date(dateInMillis));

                Log.d("dateString", dateString);
                Log.d("valueStress", String.valueOf(vStress));
                Log.d("valueMood", String.valueOf(vMood));
                Log.d("companionsSelected", adapter.getSelected());


                final String valueMood = String.valueOf(vMood);
                final String valueStress = String.valueOf(vStress);
                final String valueCompanions = adapter.getSelected();

                final String location;

                GPSTracker mGPS = new GPSTracker(getActivity());
                if (mGPS.canGetLocation) {
                    mGPS.getLocation();
                    location = mGPS.getLatitude() + " " + mGPS.getLongitude();
                } else {
                    location = "-1";
                }
                // ask to turn on GPS if disabled
                //intent1 = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                //startActivity(intent1);
                mGPS.stopUsingGPS();

                if (location != "-1" && location != " " && location != "" && location != "0.0 0.0") {
                    // System.out.println("HALOOOOOOOOOOOOOOOOOOOOO");
                    System.out.println(location);
                    Task<String> test = getDistance(valueCompanions + ";" + location);
                    test.addOnCompleteListener(new OnCompleteListener<String>() {
                        @Override
                        public void onComplete(@NonNull Task<String> task) {
                            if (!task.isSuccessful()) {
                                Exception e = task.getException();
                                if (e instanceof FirebaseFunctionsException) {
                                    FirebaseFunctionsException ffe = (FirebaseFunctionsException) e;
                                    FirebaseFunctionsException.Code code = ffe.getCode();
                                    Object details = ffe.getDetails();
                                }

                            } else {

                                String[] companions = adapter.getSelected().split(" ");
                                String[] distances = task.getResult().split(" ");
                                String tupleDistances = "(";
                                for (int i = 0; i < companions.length; i++) {
                                    tupleDistances = tupleDistances + " " + "(" + companions[i] + " " + distances[i] + ")";

                                }
                                tupleDistances = tupleDistances + ")";
                                String Old_Data = savePreferences.getString(getActivity(), "Input_Data", "");
                                String data = Old_Data + dateString + "," + valueMood + "," + valueStress + "," + "true" + "," + "false" + "," + tupleDistances + ";";
                                savePreferences.saveString(getActivity(), "Input_Data", data);

                            }
                        }
                    });
                } else {
                    String[] companions = adapter.getSelected().split(" ");
                    String tupleDistances = "(";
                    for (int i = 0; i < companions.length; i++) {
                        tupleDistances = tupleDistances + " " + "(" + companions[i] + " " + -1 + ")";
                    }
                    tupleDistances = tupleDistances + ")";
                    String Old_Data = savePreferences.getString(getActivity(), "Input_Data", "");
                    String data = Old_Data + dateString + "," + valueMood + "," + valueStress + "," + "true" + "," + "false" + "," + tupleDistances + ";";
                    savePreferences.saveString(getActivity(), "Input_Data", data);
                }

            }
        });

        Button btn2 = view.findViewById(R.id.f3Prev);

        //open previous Form on button click
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStack();
            }
        });

        return view;
    }


}
