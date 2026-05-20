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

public class Form1 extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        // Inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_form1, container, false);
        Button btn = (Button)view.findViewById(R.id.f1Next);

        final RadioGroup radioGroup = (RadioGroup) view.findViewById(R.id.moodScale);

        //open next form
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //check if mood has been selected
                if(radioGroup.getCheckedRadioButtonId()!=-1) {
                    int selectedId = radioGroup.getCheckedRadioButtonId();
                    View radioButton = (RadioButton) view.findViewById(selectedId);
                    int mood = radioGroup.indexOfChild(radioButton) + 1;

                    FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                    fragTr.replace(R.id.fragment, new Form2(mood));
                    fragTr.commit();
                }
                else{
                    Toast.makeText(getActivity(), "Select mood", Toast.LENGTH_LONG).show();
                }

            }
        });

        return view;
    }
}
