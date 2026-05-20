package com.example.moodtrackerapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class Form2 extends Fragment {

    int valueMood;

    public Form2(int mood) {
        this.valueMood = mood;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_form2, container, false);
        Button btn = (Button)view.findViewById(R.id.f2Next);
        final RadioGroup radioGroup = (RadioGroup) view.findViewById(R.id.stressScale);



        //open next form
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //check if stress has been selected
                if(radioGroup.getCheckedRadioButtonId() != -1) {
                    int selectedId = radioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = (RadioButton) view.findViewById(selectedId);
                    int stress = radioGroup.indexOfChild(radioButton) + 1;
                    FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                    fragTr.replace(R.id.fragment, new Form3(valueMood, stress));
                    fragTr.commit();
                }
                else {Toast.makeText(getActivity(), "Select stress", Toast.LENGTH_LONG).show();
                }
            }
        });

        //open previous form
        Button btn2 = (Button)view.findViewById(R.id.f2Prev);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStack();
            }
        });

        return view;
    }

}
