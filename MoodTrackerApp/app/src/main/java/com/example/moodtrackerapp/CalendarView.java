package com.example.moodtrackerapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.util.Calendar;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.TimeZone;
import java.util.Vector;

public class CalendarView extends Fragment{

    HashSet<CalendarDay> red = new HashSet<>();
    HashSet<CalendarDay> orange = new HashSet<>();
    HashSet<CalendarDay> yellow = new HashSet<>();
    HashSet<CalendarDay> cyan = new HashSet<>();
    HashSet<CalendarDay> blue = new HashSet<>();


    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        Timestamp timestamp = Timestamp.now();


        GPSTracker mGPS = new GPSTracker(getActivity());
        String location;
        if (mGPS.canGetLocation) {
            mGPS.getLocation();
            location =  mGPS.getLatitude() + " " + mGPS.getLongitude();
        } else {
            location = "-1";
        };
        mGPS.stopUsingGPS();

        String currentuser = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        DocumentReference docref = db.collection("Users").document(currentuser);

        System.out.println("Timestamp:"+ location);

        docref.update("posAge", timestamp );
        docref.update("lastPos", location);
        return inflater.inflate(R.layout.calendar, container, false);
    }

    private int averageMood(Vector<String> dayData){

        Iterator value = dayData.iterator();
        int result = 0;
        int count = 0;
        while (value.hasNext()) {
            result = result + Integer.parseInt((String) value.next());
            count++;
        }

        return (int) Math.round((double) result / count);
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container,new CalendarView()).commit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear();

        Long today = MaterialDatePicker.todayInUtcMilliseconds();
        //get time end

        //Calendar in calendar.xml to show user data
        final MaterialCalendarView calendarView = view.findViewById(R.id.calendarView3);

        // Disable normal selections in open calendar view
        calendarView.setSelectionMode(MaterialCalendarView.SELECTION_MODE_NONE);

        calendarView.setDateSelected(CalendarDay.today(), true);

                    String dataFBD = savePreferences.getString(getActivity(), "Input_Data", "");

                    if(dataFBD != ""){

                        //Get usedata and split into single entries
                        String[] data = dataFBD.split(";");
                        HashMap<String, Vector<String>> dates = new HashMap<>();

                        for( String entry: data ){
                            String[] values = entry.split(",");

                            String date = values[0];

                            //we only need the date part
                            String clearedDate = date.replaceAll("([0-9]+-[0-9]+-[0-9]+) *[0-9]+:[0-9]+:[0-9]+", "$1");

                            String mood;

                            if(clearedDate == ""){
                                //Just in case there was an error in the data
                                mood = "3";
                                clearedDate = "2020-08-09";
                            }else{
                                mood = values[1];
                            }


                            if(dates.containsKey(clearedDate)){
                                Vector v = dates.get(clearedDate);
                                v.add(mood);
                            }else{
                                Vector<String> moodValues = new Vector<>();
                                moodValues.add(mood);
                                dates.put(clearedDate, moodValues);
                            }
                        }

                        Iterator it = dates.entrySet().iterator();
                        while (it.hasNext()) {
                            Map.Entry pair = (Map.Entry)it.next();
                            int average = averageMood((Vector<String>) pair.getValue());
                            String key = (String) pair.getKey();

                            String[] dateParts = key.split("-");

                            //Set the correct calendar decoration (color varies)
                            switch(average){
                                case 1:
                                    red.add(CalendarDay.from(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2])));
                                    break;
                                case 2:
                                    orange.add(CalendarDay.from(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2])));
                                    break;
                                case 4:
                                    cyan.add(CalendarDay.from(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2])));
                                    break;
                                case 5:
                                    blue.add(CalendarDay.from(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2])));
                                    break;
                                default:
                                    yellow.add(CalendarDay.from(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2])));
                                    break;
                            }

                            System.out.println(pair.getKey() + " = " + pair.getValue());
                            it.remove(); // avoids a ConcurrentModificationException
                        }

                        // Hexcolors to INT
                        int redC = Color.parseColor("#f44336");
                        int orangeC = Color.parseColor("#ff9800");
                        int yellowC = Color.parseColor("#ffeb3b");
                        int cyanC = Color.parseColor("#00bcd4");
                        int blueC = Color.parseColor("#2196f3");

                        // Each color for the decorator is separate. Input the list of all Events that have a specific color
                        calendarView.addDecorator(new EventDecorator( redC    , red));
                        calendarView.addDecorator(new EventDecorator( orangeC   , orange));
                        calendarView.addDecorator(new EventDecorator( yellowC    , yellow));
                        calendarView.addDecorator(new EventDecorator( cyanC    , cyan));
                        calendarView.addDecorator(new EventDecorator( blueC   , blue));
                    }

        //The selection calendar
        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker();

        builder.setTitleText("Select a time frame to visualize");
        builder.setCalendarConstraints(new CalendarConstraints.Builder().setEnd(today).build());
        builder.setSelection(new Pair(today, today));


        final MaterialDatePicker<Pair<Long, Long>> materialDatePicker = builder.build();
        //Selection calendar end

        view.findViewById(R.id.button_calendar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                materialDatePicker.show(getFragmentManager(), "DATE_PICKER");
            }
        });

        materialDatePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener<Pair<Long, Long>>() {
            @Override
            public void onPositiveButtonClick(Pair<Long, Long> selection) {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container,new Visualization(selection.first, selection.second)).commit();
            }
        });
    }
}
