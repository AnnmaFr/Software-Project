package com.example.moodtrackerapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class Form3 extends Fragment {

    private RecyclerView recyclerView;
    private SelectCompanionAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseUser user;
    ArrayList<Companion> companionList = new ArrayList<>();
    String[] companion;

    int vMood;
    int vStress;

    public Form3(int valueMood, int stress) {
        this.vMood = valueMood;
        this.vStress = stress;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_form3, container, false);


        //open previous form
        Button btn2 = (Button) view.findViewById(R.id.f3Prev);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStack();
            }
        });

        //get user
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


        //get selected companions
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

        //open next form
        Button btn = (Button) view.findViewById(R.id.f3Next);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                fragTr.replace(R.id.fragment, new Form4(vMood, vStress,adapter.getSelected()));
                fragTr.commit();
            }
        });



        return view;

    }


}
