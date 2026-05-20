package com.example.moodtrackerapp;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.highsoft.highcharts.common.HIColor;
import com.highsoft.highcharts.common.hichartsclasses.HIAnnotations;
import com.highsoft.highcharts.common.hichartsclasses.HICSSObject;
import com.highsoft.highcharts.common.hichartsclasses.HIChart;
import com.highsoft.highcharts.common.hichartsclasses.HICredits;
import com.highsoft.highcharts.common.hichartsclasses.HIEvents;
import com.highsoft.highcharts.common.hichartsclasses.HIExporting;
import com.highsoft.highcharts.common.hichartsclasses.HIHover;
import com.highsoft.highcharts.common.hichartsclasses.HILabelOptions;
import com.highsoft.highcharts.common.hichartsclasses.HILabels;
import com.highsoft.highcharts.common.hichartsclasses.HILegend;
import com.highsoft.highcharts.common.hichartsclasses.HILine;
import com.highsoft.highcharts.common.hichartsclasses.HIMarker;
import com.highsoft.highcharts.common.hichartsclasses.HIOptions;
import com.highsoft.highcharts.common.hichartsclasses.HIPlotOptions;
import com.highsoft.highcharts.common.hichartsclasses.HIPoint;
import com.highsoft.highcharts.common.hichartsclasses.HIScrollablePlotArea;
import com.highsoft.highcharts.common.hichartsclasses.HIStates;
import com.highsoft.highcharts.common.hichartsclasses.HITitle;
import com.highsoft.highcharts.common.hichartsclasses.HIXAxis;
import com.highsoft.highcharts.common.hichartsclasses.HIYAxis;
import com.highsoft.highcharts.core.HIChartView;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Vector;


public class Visualization extends Fragment {

    Long startDate;
    Long endDate;
    String userID;

    String toAdd = null;

    ArrayList<HILine>Series = null;

    ArrayList<ArrayList>arrs = null;

    HILine seriesMood = null;
    ArrayList<Number> moodD = null;

    HILine seriesStress = null;
    ArrayList<Number> stressD = null;

    HILine c1 = null;
    ArrayList<Number> moodC1 = null;

    HILine c2 = null;
    ArrayList<Number> moodC2 = null;

    HILine c3 = null;
    ArrayList<Number> moodC3 = null;

    HILine c4 = null;
    ArrayList<Number> moodC4 = null;

    HILine c5 = null;
    ArrayList<Number> moodC5 = null;

    boolean check = true;

    HashMap<String, Number> datesForVis = new HashMap<>();

    public ArrayList series = new ArrayList<>();
    public HIOptions options = new HIOptions();

    public Visualization(Long first, Long second) {
        this.startDate = first;
        this.endDate = second;
    }

    public Visualization(Long first, Long second, ArrayList<HILine> Series, ArrayList<ArrayList> arrs, String cID) {
        this.startDate = first;
        this.endDate = second;

        this.Series = Series;
        this.arrs = arrs;

        this.toAdd = cID;

        int i=0;
        if(Series != null){
            for (HILine serie : Series) {
                if(i == 0){
                    this.seriesMood = serie;
                }else if(i == 1){
                    this.seriesStress = serie;
                }else if(i == 2){
                    this.c1 = serie;
                }else if(i == 3){
                    this.c2 = serie;
                }else if(i == 4){
                    this.c3 = serie;
                }else if(i == 5){
                    this.c4 = serie;
                }else if(i == 6){
                    this.c5 = serie;
                }

                i++;
            }
        }


        int j = 0;
        if(arrs != null){
            for (ArrayList arr : arrs) {
                if(j == 0){
                    this.moodD = arr;
                }else if(j == 1){
                    this.stressD = arr;
                }else if(j == 2){
                    this.moodC1 = arr;
                }else if(j == 3){
                    this.moodC2 = arr;
                }else if(j == 4){
                    this.moodC3 = arr;
                }else if(j == 5){
                    this.moodC4 = arr;
                }else if(j == 6){
                    this.moodC5 = arr;
                }

                j++;
            }
        }
    }

    public Visualization(Long first, Long second, ArrayList<HILine> Series, ArrayList<ArrayList> arrs, boolean check) {
        this.startDate = first;
        this.endDate = second;

        this.Series = Series;
        this.arrs = arrs;

        int i=0;

        if(Series != null){
            for (HILine serie : Series) {
                if(i == 0){
                    this.seriesMood = serie;
                }else if(i == 1){
                    this.seriesStress = serie;
                }else if(i == 2){
                    this.c1 = serie;
                }else if(i == 3){
                    this.c2 = serie;
                }else if(i == 4){
                    this.c3 = serie;
                }else if(i == 5){
                    this.c4 = serie;
                }else if(i == 6){
                    this.c5 = serie;
                }

                i++;
            }
        }

        int j = 0;

        if(arrs != null){
            for (ArrayList arr : arrs) {
                if(j == 0){
                    this.moodD = arr;
                }else if(j == 1){
                    this.stressD = arr;
                }else if(j == 2){
                    this.moodC1 = arr;
                }else if(j == 3){
                    this.moodC2 = arr;
                }else if(j == 4){
                    this.moodC3 = arr;
                }else if(j == 5){
                    this.moodC4 = arr;
                }else if(j == 6){
                    this.moodC5 = arr;
                }

                j++;
            }
        }

        this.check = check;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CalendarView()).commit();
            }
        };


        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String startD = formatter.format(startDate);
        String endD = formatter.format(endDate);

        HIExporting opexporting = new HIExporting();
        opexporting.setEnabled(false);
        options.setExporting(opexporting);


        String s = startD;
        String e = endD;
        LocalDate start = LocalDate.parse(s);
        LocalDate end = LocalDate.parse(e);
        List<LocalDate> totalDates = new ArrayList<>();

        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
        //Example get companions

        View view = inflater.inflate(R.layout.fragment_visualization, container, false);

        Button btnC = (Button)view.findViewById(R.id.button_companion_vis);
        btnC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                fragTr.replace(R.id.fragment_container, new CompanionListVis(startDate,endDate, Series, arrs));
                fragTr.commit();

            }
        });

        Button btnClear= (Button)view.findViewById(R.id.button_visualization_clear);
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FragmentTransaction fragTr = getFragmentManager().beginTransaction().addToBackStack(null);
                fragTr.replace(R.id.fragment_container, new Visualization(startDate,endDate));
                fragTr.commit();
            }
        });



        final HIChartView chartView = view.findViewById(R.id.hc);

        HIChart chart = new HIChart();

        HICredits credits = new HICredits();
        credits.setEnabled(false);
        options.setCredits(credits);

        HIScrollablePlotArea scrollablePlotArea = new HIScrollablePlotArea();
        scrollablePlotArea.setMinWidth(700);
        scrollablePlotArea.setScrollPositionX(1);

        HICSSObject titleStyle = new HICSSObject();
        titleStyle.setColor("black");
        titleStyle.setFontSize("25px");
        titleStyle.setFontWeight("bold");


        //chart.setZoomType("x")
        chart.setScrollablePlotArea(scrollablePlotArea);
        options.setChart(chart);

        HITitle title = new HITitle();
        title.setText("Your Mood and Stress Levels");
        title.setStyle(titleStyle);
        options.setTitle(title);

        HIXAxis xaxis = new HIXAxis();
        xaxis.setType("datetime");
        xaxis.setGridLineColor(HIColor.initWithName("black"));
        options.setXAxis(new ArrayList<>(Collections.singletonList(xaxis)));

        HIYAxis yaxis = new HIYAxis();
        yaxis.setTitle(new HITitle());
        yaxis.getTitle().setText("Value");
        options.setYAxis(new ArrayList<>(Collections.singletonList(yaxis)));

        HICSSObject legendstyle = new HICSSObject();
        legendstyle.setFontSize("15px");

        HILegend legend = new HILegend();
        legend.setLayout("vertical");
        legend.setAlign("center");
        legend.setVerticalAlign("bottom");
        legend.setWidth(400);
        legend.setBorderWidth(1);
        legend.setBorderColor(HIColor.initWithName("black"));
        legend.setSymbolWidth(50);
        legend.setItemStyle(legendstyle);
        options.setLegend(legend);


        HIEvents visibleLine = new HIEvents();
        visibleLine.getLegendItemClick();

        HIPlotOptions plotoptions = new HIPlotOptions();
        plotoptions.setLine(new HILine());
        plotoptions.getLine().setMarker(new HIMarker());
        plotoptions.getLine().getMarker().setRadius(3);
        plotoptions.getLine().setLineWidth(1);

        HIStates state = new HIStates();
        state.setHover(new HIHover());
        state.getHover().setLineWidth(1);
        options.setPlotOptions(plotoptions);

        seriesMood = new HILine();
        seriesMood.setName("Mood");

        seriesStress = new HILine();
        seriesStress.setName("Stress/Relaxation");

        HILine seriesMoodC1 = null;
        HILine seriesMoodC2 = null;
        HILine seriesMoodC3 = null;
        HILine seriesMoodC4 = null;
        HILine seriesMoodC5 = null;

        if(c1 != null){
            seriesMoodC1 = new HILine();
            seriesMoodC1.setName("Companion 1 mood");
        }

        if(c2 != null){
            seriesMoodC2 = new HILine();
            seriesMoodC2.setName("Companion 2 mood");
        }

        if(c3 != null){
            seriesMoodC3 = new HILine();
            seriesMoodC3.setName("Companion 3 mood");
        }

        if(c4 != null){
            seriesMoodC4 = new HILine();
            seriesMoodC4.setName("Companion 4 mood");
        }

        if(c5 != null){
            seriesMoodC5 = new HILine();
            seriesMoodC5.setName("Companion 5 mood");
        }

        HIAnnotations annotations1 = new HIAnnotations();
        annotations1.setLabelOptions(new HILabelOptions());

        HILabels labels1 = new HILabels();
        labels1.setPoint(new HIPoint());
        labels1.getPoint().setXAxis(0);
        labels1.getPoint().setYAxis(0);
        labels1.getPoint().setX(1370822400000L);
        labels1.getPoint().setY(2);
        labels1.setText("test");

        annotations1.setLabels(new ArrayList<>(Arrays.asList(labels1)));
        options.setAnnotations(new ArrayList<>(Arrays.asList(annotations1)));

        seriesMood.setColor(HIColor.initWithName("red"));
        seriesStress.setColor(HIColor.initWithName("blue"));


        series.add(seriesMood);
        series.add(seriesStress);
        //System.out.println(c1);
        if(c1 != null){
            series.add(c1);
        }

        if(c2 != null){
            series.add(c2);
        }

        if(c3 != null){
            series.add(c3);
        }

        if(c4 != null){
            series.add(c4);
        }

        if(c5 != null){
            series.add(c5);
        }

        options.setSeries(series);
        chartView.setOptions(options);

        String[] data = savePreferences.getString(getActivity(), "Input_Data", "").split(";");

        if (startDate.equals(endDate)) {

            btnC.setVisibility(View.GONE);
            btnClear.setVisibility(View.GONE);

            HashMap<String, Number> moodMap = new HashMap<>();
            HashMap<String, Number> stressMap = new HashMap<>();
            for (String entry : data) {
                String[] values = entry.split(",");
                String date = values[0];
                String mood = values[1];
                String stress = values[2];
                Number mval = Integer.parseInt(mood);
                Number sval = Integer.parseInt(stress);
                moodMap.put(date, mval);
                stressMap.put(date, sval);
            }

            TreeMap<String, Number> sortedM = new TreeMap<String, Number>(moodMap);
            TreeMap<String, Number> sortedS = new TreeMap<String, Number>(stressMap);

            SortedMap<String, Number> filteredM = sortedM.subMap(startD + " 00:00:00", startD + "23:59:59");
            SortedMap<String, Number> filteredS = sortedS.subMap(startD + " 00:00:00", startD + "23:59:59");

            String[] xaxisLabelsSingular = filteredM.keySet().toArray(new String[filteredM.keySet().size()]);
            Number[] moodValuesSingular = filteredM.values().toArray(new Number[filteredM.values().size()]);

            Number[] stressValuesSingular = filteredS.values().toArray(new Number[filteredS.values().size()]);


            xaxis.setCategories(new ArrayList<>(Arrays.asList(xaxisLabelsSingular)));
            seriesMood.setData(new ArrayList<>(Arrays.asList(moodValuesSingular)));
            seriesStress.setData(new ArrayList<>(Arrays.asList(stressValuesSingular)));

        } else {
            while (!start.isAfter(end)) {
                totalDates.add(start);
                datesForVis.put(start.toString(), null);
                start = start.plusDays(1);
            }
            Number[] stressD = new Number[datesForVis.size()];
            String[] xaxisLabels = new String[datesForVis.size()];
            Number[] moodD = new Number[datesForVis.size()];
            HashMap<String, Vector<String>> moodMap = new HashMap<>();
            for (String entry : data) {
                String[] values = entry.split(",");
                String date = values[0];
                String clearedDate = date.replaceAll("([0-9]+-[0-9]+-[0-9]+) *[0-9]+:[0-9]+:[0-9]+", "$1");
                String mood = values[1];
                if (moodMap.containsKey(clearedDate)) {
                    Vector v = moodMap.get(clearedDate);
                    v.add(mood);
                } else {
                    Vector<String> moodValues = new Vector<>();
                    moodValues.add(mood);
                    moodMap.put(clearedDate, moodValues);
                }
            }
            Iterator it1 = moodMap.entrySet().iterator();
            while (it1.hasNext()) {
                Map.Entry pair = (Map.Entry) it1.next();
                int average = averageMood((Vector<String>) pair.getValue());
                String key = (String) pair.getKey();
                datesForVis.replace(key, average);
            }

            Map<String, Number> sortedM = new TreeMap<String, Number>(datesForVis);


            Iterator it2 = sortedM.entrySet().iterator();
            int indexM = 0;
            while (it2.hasNext()) {
                Map.Entry pair = (Map.Entry) it2.next();
                String key = (String) pair.getKey();
                Number value = (Number) pair.getValue();
                xaxisLabels[indexM] = key;
                moodD[indexM] = value;
                indexM++;
            }

            HashMap<String, Vector<String>> stressMap = new HashMap<>();
            for (String entry : data) {
                String[] values = entry.split(",");
                String date = values[0];
                String clearedDate = date.replaceAll("([0-9]+-[0-9]+-[0-9]+) *[0-9]+:[0-9]+:[0-9]+", "$1");
                String stress = values[2];
                if (stressMap.containsKey(clearedDate)) {
                    Vector v = stressMap.get(clearedDate);
                    v.add(stress);
                } else {
                    Vector<String> stressValues = new Vector<>();
                    stressValues.add(stress);
                    stressMap.put(clearedDate, stressValues);
                }
            }
            Iterator it3 = stressMap.entrySet().iterator();
            while (it3.hasNext()) {
                Map.Entry pair = (Map.Entry) it3.next();
                int averageS = averageMood((Vector<String>) pair.getValue());
                String key = (String) pair.getKey();
                datesForVis.replace(key, averageS);
            }

            Map<String, Number> sortedS = new TreeMap<String, Number>(datesForVis);
            System.out.println("Stress :");
            Iterator it4 = sortedS.entrySet().iterator();
            int indexS = 0;
            while (it4.hasNext()) {
                Map.Entry pair = (Map.Entry) it4.next();

                Number value = (Number) pair.getValue();
                stressD[indexS] = value;
                indexS++;
            }

            xaxis.setCategories(new ArrayList<>(Arrays.asList(xaxisLabels)));
            seriesStress.setData(new ArrayList<>(Arrays.asList(stressD)));
            seriesMood.setData(new ArrayList<>(Arrays.asList(moodD)));

            if(moodC1 != null){
                seriesMoodC1.setData(new ArrayList<>(Arrays.asList(moodC1)));
            }

            if(moodC2 != null){
                seriesMoodC1.setData(new ArrayList<>(Arrays.asList(moodC2)));
            }

            if(moodC3 != null){
                seriesMoodC1.setData(new ArrayList<>(Arrays.asList(moodC3)));
            }

            if(moodC4 != null){
                seriesMoodC1.setData(new ArrayList<>(Arrays.asList(moodC4)));
            }

            if(moodC5 != null){
                seriesMoodC1.setData(new ArrayList<>(Arrays.asList(moodC5)));
            }

            //getCompanionData("KAVxjc9cFmd85AGkEPbbGk7FjD03");
            if(toAdd != null && toAdd != ""){
                getCompanionData(toAdd);
            }

        }


        view.findViewById(R.id.button_visualization).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new CalendarView()).commit();
            }
        });
        return view;
    }

    private int averageMood(Vector<String> dayData) {
        Iterator value = dayData.iterator();
        //Log.d("OHMEINLOG", dayData.toString());
        int result = 0;
        int count = 0;
        while (value.hasNext()) {
            result = result + Integer.parseInt((String) value.next());
            //Log.d("OHMEINLOG", Integer.toString(result));
            count++;
        }
        return (int) Math.round((double) result / count);
    }

    public void getCompanionData(final String idCompanion) {
        final String[] message = {null};

        FirebaseFirestore db2 = FirebaseFirestore.getInstance();
        final DocumentReference docRef2 = db2.collection("Users").document(idCompanion);
        docRef2.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                if (documentSnapshot.exists()) {
                    String dataF = documentSnapshot.getString("Input_Data");
                    if (dataF != "" && dataF != null) {
                        String[] dataC = dataF.split(";");
                        Number[] stressC = new Number[datesForVis.size()];
                        Number[] moodC = new Number[datesForVis.size()];
                        HashMap<String, Vector<String>> moodMap = new HashMap<>();
                        for (String entry : dataC) {
                            String[] values = entry.split(",");
                            String date = values[0];
                            String clearedDate = date.replaceAll("([0-9]+-[0-9]+-[0-9]+) *[0-9]+:[0-9]+:[0-9]+", "$1");
                            String mood = values[1];
                            if (moodMap.containsKey(clearedDate)) {
                                Vector v = moodMap.get(clearedDate);
                                v.add(mood);
                            } else {
                                Vector<String> moodValues = new Vector<>();
                                moodValues.add(mood);
                                moodMap.put(clearedDate, moodValues);
                            }
                        }
                        Iterator it1 = moodMap.entrySet().iterator();
                        while (it1.hasNext()) {
                            Map.Entry pair = (Map.Entry) it1.next();
                            int average = averageMood((Vector<String>) pair.getValue());
                            String key = (String) pair.getKey();
                            datesForVis.replace(key, average);
                        }

                        Map<String, Number> sortedM = new TreeMap<String, Number>(datesForVis);
                        Iterator it2 = sortedM.entrySet().iterator();
                        int indexM = 0;
                        while (it2.hasNext()) {
                            Map.Entry pair = (Map.Entry) it2.next();
                            String key = (String) pair.getKey();
                            Number value = (Number) pair.getValue();
                            moodC[indexM] = value;
                            indexM++;
                        }
                        HashMap<String, Vector<String>> stressMap = new HashMap<>();
                        for (String entry : dataC) {
                            String[] values = entry.split(",");
                            String date = values[0];
                            String clearedDate = date.replaceAll("([0-9]+-[0-9]+-[0-9]+) *[0-9]+:[0-9]+:[0-9]+", "$1");
                            String stress = values[2];
                            if (stressMap.containsKey(clearedDate)) {
                                Vector v = stressMap.get(clearedDate);
                                v.add(stress);
                            } else {
                                Vector<String> stressValues = new Vector<>();
                                stressValues.add(stress);
                                stressMap.put(clearedDate, stressValues);
                            }
                        }
                        Iterator it3 = stressMap.entrySet().iterator();
                        while (it3.hasNext()) {
                            Map.Entry pair = (Map.Entry) it3.next();
                            int averageS = averageMood((Vector<String>) pair.getValue());
                            String key = (String) pair.getKey();
                            datesForVis.replace(key, averageS);
                        }
                        Map<String, Number> sortedS = new TreeMap<String, Number>(datesForVis);
                        Iterator it4 = sortedS.entrySet().iterator();
                        int indexS = 0;
                        while (it4.hasNext()) {
                            Map.Entry pair = (Map.Entry) it4.next();

                            Number value = (Number) pair.getValue();
                            stressC[indexS] = value;
                            indexS++;
                        }
                        ArrayList moodDataC = new ArrayList<>(Arrays.asList(moodC));
                        ArrayList stressDataC = new ArrayList<>(Arrays.asList(stressC));
                        HILine seriesC1 = new HILine();
                        seriesC1.setName(idCompanion);
                        seriesC1.setColor(HIColor.initWithName("grey"));
                        seriesC1.setData(moodDataC);

                        HILine seriesC12 = new HILine();
                        seriesC12.setName(idCompanion + "Stress");
                        seriesC12.setColor(HIColor.initWithName("black"));
                        seriesC12.setData(stressDataC);
                        series.add(seriesC1);
                        series.add(seriesC12);

                        ArrayList<HILine> CurrentAndNewData = new ArrayList<>();

                        CurrentAndNewData.add(seriesMood);
                        CurrentAndNewData.add(seriesStress);
                        if (c1 != null) {
                            CurrentAndNewData.add(c1);
                        }
                        if (c2 != null) {
                            CurrentAndNewData.add(c2);
                        }
                        if (c3 != null) {
                            CurrentAndNewData.add(c3);
                        }
                        if (c4 != null) {
                            CurrentAndNewData.add(c4);
                        }
                        if (c5 != null) {
                            CurrentAndNewData.add(c5);
                        }

                        if (CurrentAndNewData.size() <= 6) {
                            CurrentAndNewData.add(seriesC1);
                        }

                        ArrayList<ArrayList> CurrentAndNewDataArrays = new ArrayList<>();

                        CurrentAndNewDataArrays.add(moodD);
                        CurrentAndNewDataArrays.add(stressD);
                        if (c1 != null) {
                            CurrentAndNewDataArrays.add(moodC1);
                        }
                        if (c2 != null) {
                            CurrentAndNewDataArrays.add(moodC2);
                        }
                        if (c3 != null) {
                            CurrentAndNewDataArrays.add(moodC3);
                        }
                        if (c4 != null) {
                            CurrentAndNewDataArrays.add(moodC4);
                        }
                        if (c5 != null) {
                            CurrentAndNewDataArrays.add(moodC5);
                        }

                        if (CurrentAndNewDataArrays.size() <= 6) {
                            CurrentAndNewDataArrays.add(moodDataC);
                        }

                        System.out.println(startDate.toString());
                        if (check) {
                            getFragmentManager().beginTransaction().replace(R.id.fragment_container, new Visualization(startDate, endDate, CurrentAndNewData, CurrentAndNewDataArrays, false)).commit();
                        }
                    }
                }
            }
        });
    }
}
