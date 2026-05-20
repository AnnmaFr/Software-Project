package com.example.moodtrackerapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.highsoft.highcharts.common.hichartsclasses.HILine;

import java.util.ArrayList;

public class CompanionListVis extends Fragment {

    private RecyclerView recyclerView;
    private VisCompanionAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseUser user;
    ArrayList<HILine> Series;
    ArrayList<ArrayList> arrs;

    Long startD;
    Long endD;
    ArrayList<Companion> companionList = new ArrayList<>();
    String[] companion;

    public CompanionListVis(Long startDate, Long endDate, ArrayList<HILine> Series, ArrayList<ArrayList> arrs) {
        this.startD = startDate;
        this.endD = endDate;

        this.Series = Series;
        this.arrs = arrs;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.companionlistvis, container, false);


        Button btn2 = (Button) view.findViewById(R.id.f3Prev);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                fragTr.replace(R.id.fragment_container, new Visualization(startD,endD, Series, arrs, false));
                fragTr.commit();
            }
        });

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
        adapter = new VisCompanionAdapter(companionList);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        adapter.setOnClickListener(new VisCompanionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String uID) {

                if(Series != null){
                    System.out.println(Series.size());
                    if(Series.size() > 6){
                        Toast.makeText(getActivity(),"You can only visualize up to 5 companions at a time. Please clear \n your visualization before you add new companions",Toast.LENGTH_LONG).show();
                    }else{
                        FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                        fragTr.replace(R.id.fragment_container, new Visualization(startD,endD, Series, arrs, uID));
                        fragTr.commit();
                    }
                }else{
                    FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                    fragTr.replace(R.id.fragment_container, new Visualization(startD,endD, Series, arrs, uID));
                    fragTr.commit();
                }
            }
        });
        return view;
    }
}