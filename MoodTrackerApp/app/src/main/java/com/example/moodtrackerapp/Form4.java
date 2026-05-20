package com.example.moodtrackerapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.functions.FirebaseFunctionsException;
import com.google.firebase.functions.HttpsCallableResult;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Form4 extends Fragment {

    int cMood;
    int cStress;
    String cCompanions;

    public Form4(int vMood, int vStress, String companions) {
        this.cMood = vMood;
        this.cStress = vStress;
        this.cCompanions = companions;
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.fragment_form4, container, false);

        final CheckBox b1 = (CheckBox)view.findViewById(R.id.f4_rb1);
        final CheckBox b2 = (CheckBox)view.findViewById(R.id.f4_rb2);
        final CheckBox b3 = (CheckBox)view.findViewById(R.id.f4_rb3);
        final CheckBox b4 = (CheckBox)view.findViewById(R.id.f4_rb4);
        final CheckBox b5 = (CheckBox)view.findViewById(R.id.f4_rb5);


        Button btn = (Button)view.findViewById(R.id.f4Save);
        final RadioGroup radioGroup2 = (RadioGroup) view.findViewById(R.id.negPos);
        radioGroup2.check(R.id.pos);



        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //check if special situation has been selected
                if ((radioGroup2.getCheckedRadioButtonId() != -1) && (b1.isChecked()|| b2.isChecked() || b3.isChecked() || b4.isChecked()
                        || b5.isChecked())) {
                    FragmentTransaction fragTr = getFragmentManager().beginTransaction();
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    startActivity(intent);

                    int selectedId2 = radioGroup2.getCheckedRadioButtonId();
                    RadioButton radioButtonNegPos = (RadioButton) view.findViewById(selectedId2);
                    final CharSequence negPos = radioButtonNegPos.getText();

                    //get selected situations
                    StringBuilder situation = new
                            StringBuilder("");

                    if (b1.isChecked()) {
                        situation.append(b1.getText() + " ");
                    } else {
                        b1.append("");
                    }

                    if (b2.isChecked()) {
                        situation.append(b2.getText() + " ");
                    } else {
                        b2.append("");
                    }

                    if (b3.isChecked()) {
                        situation.append(b3.getText() + " ");
                    } else {
                        b3.append("");
                    }

                    if (b4.isChecked()) {
                        situation.append(b4.getText() + " ");
                    } else {
                        b4.append("");
                    }

                    if (b5.isChecked()) {
                        situation.append(b5.getText());
                    } else {
                        b5.append("");
                    }

                    long dateInMillis = System.currentTimeMillis();
                    String format = "yyyy-MM-dd HH:mm:ss";
                    final SimpleDateFormat sdf = new SimpleDateFormat(format);

                    final String dateString = sdf.format(new Date(dateInMillis));

                    Log.d("dateString", String.valueOf(dateString));
                    Log.d("valueStress", String.valueOf(cStress));
                    Log.d("valueMood", String.valueOf(cMood));
                    Log.d("companionsSelected",cCompanions);
                    Log.d("valueSituation", String.valueOf(situation));


                    //check whether positive or negative
                    final String valueNegPos;

                    if (negPos == "Positive")
                    {
                        valueNegPos = "true";
                    }else{
                        valueNegPos ="false";
                    }

                    Log.d("valueNegPos", valueNegPos);

                    final String valueMood = String.valueOf(cMood);
                    final String valueStress = String.valueOf(cStress);
                    final String valueCompanions = cCompanions;
                    final String valueSituation = String.valueOf(situation);

                    final String location;



                    //calculate distance
                    GPSTracker mGPS = new GPSTracker(getActivity());
                    if (mGPS.canGetLocation) {
                        mGPS.getLocation();
                        location =  mGPS.getLatitude() + " " + mGPS.getLongitude();
                    } else {
                        location = "-1";
                    };
                        // ask to turn on GPS if disabled
                        //intent1 = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        //startActivity(intent1);
                    mGPS.stopUsingGPS();

                    if(location != "-1" && location != " " && location != "" && location != "0.0 0.0"){
                       // System.out.println("HALOOOOOOOOOOOOOOOOOOOOO");
                        System.out.println(location);
                        Task<String> test = getDistance(valueCompanions+";" + location);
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

                            }else{

                                String[] companions = cCompanions.split(" ");
                                String[] distances = task.getResult().split(" ");
                                String tupleDistances="(";
                                for(int i=0; i < companions.length; i++){
                                    tupleDistances=tupleDistances + " " + "(" + companions[i] + " " + distances[i] + ")";

                                }
                                tupleDistances = tupleDistances + ")";
                                //savePreferences.saveString(getActivity(),"Input_Data","2020-08-10 15:41:49,1,2,Other,false,true,true,((companionID1: 500m), (companionID2: 10000m));2020-08-10 15:55:44,1,3,Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 Lon = 8.729199534282088;2020-08-10 15:56:52,1,3,Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 17:05:07,1,3,Health ,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 17:05:56,1,3,Partner Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 17:06:27,1,4,Health ,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 17:10:55,1,3,Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 17:11:39,2,3,Health Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 18:21:56,2,3,Work Partner Other,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-10 22:00:38,2,4,Health ,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;y2020-08-12 00:22:18,5,1,Partner ,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-12 16:05:49,4,4,Partner ,false,true,true,((companionID1: 500m), (companionID2: 10000m)),47.73919828701764 8.729199534282088;2020-08-12 21:08:22,3,4,Partner ,false,true,true,,47.73919828701764 8.729199534282088;2020-08-12 21:13:52,2,4,Partner ,false,true,true,,47.73919828701764 8.729199534282088;2020-08-12 21:32:44,2,3,Partner Other,false,true,true,( ( ));2020-08-12 22:12:41,2,3,Partner ,false,true,true,( (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30091.272800157432));2020-08-12 22:13:35,2,3,Health ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 0));2020-08-12 22:14:24,5,3,Health ,false,true,true,( (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30091.272800157432));2020-08-12 22:15:51,5,3,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 0) (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30091.272800157432));2020-08-12 22:21:30,2,3,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 5375098.431131684));2020-08-12 22:22:34,2,3,Other,false,true,true,( (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30091.272800157432));2020-08-12 22:23:51,3,4,Other,false,true,true,( (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 5375970.715029737));2020-08-12 22:24:07,2,3,Health ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 5375098.431131684) (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 5375970.715029737));2020-08-12 22:34:50,4,1,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 -1) (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 -1));2020-08-12 22:35:13,2,4,Health ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 -1) (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 -1));2020-08-12 22:40:32,5,5,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 -1));2020-08-13 00:04:45,5,5,Other,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 0.0731154380362607));2020-08-13 00:05:00,5,3,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 0.0731154380362607));2020-08-13 00:05:53,2,4,Work Other,false,true,true,( (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30055.98901320692));2020-08-13 13:55:49,5,5,Partner ,false,true,true,( (p3EqhZiTYGd5e9hNColZYJ662IS2 5375091.851131076) (eL7jL0GLHnUBLEEREQBYM1pTZ7u2 30089.979355389398));2020-08-13 13:59:28,3,4,Health ,false,true,true,( ( ));2020-08-13 14:41:22,1,2,Health ,false,true,true,( ( ));2020-08-13 15:13:44,1,2,Health ,false,true,true,( ( ));2020-08-13 15:14:17,5,4,Health ,false,true,true,( ( ));2020-08-13 22:35:50,2,3,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.079775574595));2020-08-13 22:36:11,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:13,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:14,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:15,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:15,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:16,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:16,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:17,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:15,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:17,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:15,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:17,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:17,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:15,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:19,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:19,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:19,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:17,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:36:18,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.24060120418));2020-08-13 22:38:23,1,2,true,false,( ( ));2020-08-13 22:38:27,1,2,true,false,( ( ));2020-08-13 22:43:41,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:42,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:42,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:43,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:43,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:43,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56975.32127621262));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:44,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:45,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:45,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:45,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:45,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:45,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:46,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:46,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:47,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:47,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:49,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:49,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:43:50,1,2,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:46:32,2,3,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 56974.17696157897));2020-08-13 22:48:26,1,1,true,false,( ( ));2020-08-13 22:48:58,1,1,true,false,( ( ));2020-08-14 00:01:07,2,3,true,false,( (litefMIr0lUiPvQKo7m3wCBL6uj2 -1));2020-08-14 00:01:43,1,3,Partner ,false,true,true,( (litefMIr0lUiPvQKo7m3wCBL6uj2 -1));");
                                String Old_Data = savePreferences.getString(getActivity(),"Input_Data","");
                                String data = Old_Data + dateString +"," + valueMood + "," + valueStress + "," + valueSituation +"," + valueNegPos +"," + "true" + "," + "true" + "," + tupleDistances + ";";
                                savePreferences.saveString(getActivity(),"Input_Data",data);

                            }
                        }
                    });
                    }else{
                        String[] companions = cCompanions.split(" ");
                        String tupleDistances="(";
                        for(int i=0; i < companions.length; i++){
                            tupleDistances=tupleDistances + " " + "(" + companions[i] + " " + -1 + ")";
                        }
                        tupleDistances = tupleDistances + ")";
                        String Old_Data = savePreferences.getString(getActivity(),"Input_Data","");
                        String data = Old_Data + dateString +"," + valueMood + "," + valueStress + "," + valueSituation +"," + valueNegPos +"," + "true" + "," + "true" + "," + tupleDistances + ";";
                        savePreferences.saveString(getActivity(),"Input_Data",data);
                    }
                }
                else{
                    Toast.makeText(getActivity(), "Fill out special situations", Toast.LENGTH_LONG).show();
                }
            }
        });

        //open previous form
        Button btn2 = (Button)view.findViewById(R.id.f4Prev);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStack();
            }
        });

        return view;
    }
}
