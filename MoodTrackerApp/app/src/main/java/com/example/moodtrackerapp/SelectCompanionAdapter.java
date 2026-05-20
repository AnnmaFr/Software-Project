package com.example.moodtrackerapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SelectCompanionAdapter extends RecyclerView.Adapter<SelectCompanionAdapter.compViewHolder> {
    private ArrayList<Companion> compList;
    public static class compViewHolder extends RecyclerView.ViewHolder {
        public ImageView mImageView;
        public TextView mTextView1;
        public TextView mTextView2;
        public ImageView checked;
        public compViewHolder(View itemView) {
            super(itemView);
            mImageView = itemView.findViewById(R.id.companionPhoto);
            mTextView1 = itemView.findViewById(R.id.companionName);
            mTextView2 = itemView.findViewById(R.id.companionRelation);
            checked= itemView.findViewById(R.id.companionChecked);

        }
    }
    public SelectCompanionAdapter(ArrayList<Companion> companionList) {
        compList = companionList;
    }
    @Override
    public compViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.select_companion, parent, false);
        return new compViewHolder(v);
    }
    @Override
    public void onBindViewHolder(final compViewHolder holder, int position) {
        final Companion currentItem = compList.get(position);
        holder.mImageView.setImageResource(currentItem.getImageResource());
        holder.mTextView1.setText(currentItem.getUsername());
        holder.mTextView2.setText(currentItem.getRelationship());
        holder.itemView.setBackgroundColor(currentItem.getChecked() ? Color.parseColor("#d1c4e9") : Color.WHITE);
        holder.checked.setVisibility(currentItem.getChecked() ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                currentItem.setChecked(!currentItem.getChecked());
                holder.itemView.setBackgroundColor(currentItem.getChecked() ? Color.parseColor("#d1c4e9") : Color.WHITE);
                holder.checked.setVisibility(currentItem.getChecked() ? View.VISIBLE : View.GONE);
            }
        });
    }
    @Override
    public int getItemCount() {
        return compList.size();
    }

    //Saves the uIDs of the selected useres in one String with a space between them
    public String getSelected() {
        String selected = "";
        for (int i = 0; i < compList.size(); i++) {
            if (compList.get(i).getChecked()) {
                if(selected==""){
                    selected=compList.get(i).getUserID();
                }else {
                selected += " " +compList.get(i).getUserID();
                }

            }
        }
        return selected;
    }

}
