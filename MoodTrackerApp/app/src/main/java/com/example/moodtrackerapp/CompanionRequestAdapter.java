package com.example.moodtrackerapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CompanionRequestAdapter extends RecyclerView.Adapter<CompanionRequestAdapter.viewHolder> {

    private static ArrayList<Companion> companionList;
    private OnItemClickListener clickListener;

    public interface OnItemClickListener{
        void onCheckClick(String uID, String name);

        void onDeleteClick(String uID);
    }

    public void setOnClickListener(OnItemClickListener listener){
        clickListener=listener;
    }

    public CompanionRequestAdapter(ArrayList<Companion> list) {
        companionList = list;
    }

    public static class viewHolder extends RecyclerView.ViewHolder {
        public ImageView mImageView;
        public TextView mTextView1;
        public ImageButton acceptButton;
        public ImageButton deleteButton;

        public viewHolder(View itemView, final OnItemClickListener listener) {
            super(itemView);
            mImageView = itemView.findViewById(R.id.compReqPhoto);
            mTextView1 = itemView.findViewById(R.id.compReqName);
            acceptButton = itemView.findViewById(R.id.compReqAccept);
            deleteButton =itemView.findViewById(R.id.compReqReject);

            acceptButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(listener!=null){
                        int position = getAdapterPosition();
                        String uID = companionList.get(position).getUserID();
                        String name= companionList.get(position).getNickname();
                        if (position!=RecyclerView.NO_POSITION){
                            listener.onCheckClick(uID, name);
                        }
                    }
                }
            });

            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(listener!=null){
                        int position = getAdapterPosition();
                        String uID=companionList.get(position).getUserID();
                        if (position!=RecyclerView.NO_POSITION){
                            listener.onDeleteClick(uID);
                        }
                    }

                }
            });
        }
    }


    @Override
    public viewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.companion_request, parent, false);
        viewHolder vh = new viewHolder(v, clickListener);
        return vh;
    }
    @Override
    public void onBindViewHolder(viewHolder holder, int position) {
        Companion currentCompanion = companionList.get(position);
        holder.mImageView.setImageResource(currentCompanion.getImageResource());
        holder.mTextView1.setText(currentCompanion.getUsername());
    }
    @Override
    public int getItemCount() {
        return companionList.size();
    }

}
