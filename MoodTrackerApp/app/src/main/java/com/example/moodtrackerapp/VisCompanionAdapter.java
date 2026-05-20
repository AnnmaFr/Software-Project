package com.example.moodtrackerapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class VisCompanionAdapter extends RecyclerView.Adapter<VisCompanionAdapter.viewHolder> {

    private static ArrayList<Companion> companionList;
    private OnItemClickListener clickListener;

    public interface OnItemClickListener{
        void onItemClick(String uID);

    }

    public void setOnClickListener(OnItemClickListener listener){
        clickListener=listener;
    }

    public static class viewHolder extends RecyclerView.ViewHolder {
        public ImageView mImageView;
        public TextView mTextView1;
        public TextView mTextView2;
        public ImageView c;
        public ImageButton settingsButton;
        public ImageButton deleteButton;

        public viewHolder(View itemView, final OnItemClickListener listener) {
            super(itemView);
            mImageView = itemView.findViewById(R.id.imageView);
            mTextView1 = itemView.findViewById(R.id.textView);
            mTextView2 = itemView.findViewById(R.id.textView2);
            settingsButton = itemView.findViewById(R.id.settings);
            deleteButton =itemView.findViewById(R.id.delete);





            //When clicken on one of the Buttons to Edit or Delete the companion the UID of the companion is called and set for the next methods
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(listener!=null){
                        int position = getAdapterPosition();
                        if (position!=RecyclerView.NO_POSITION){
                            String uID = companionList.get(position).getUserID();
                            listener.onItemClick(uID);

                        }
                    }
                }
            });

        }
    }

    public VisCompanionAdapter(ArrayList<Companion> list) {
        companionList = list;
    }
    @Override
    public viewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.companion, parent, false);
        viewHolder vh = new viewHolder(v, clickListener);
        return vh;
    }
    @Override
    public void onBindViewHolder(viewHolder holder, int position) {
        Companion currentCompanion = companionList.get(position);
        holder.mImageView.setImageResource(currentCompanion.getImageResource());
        holder.mTextView1.setText(currentCompanion.getUsername());
        holder.mTextView2.setText(currentCompanion.getRelationship());
        holder.deleteButton.setVisibility(View.GONE);
        holder.settingsButton.setVisibility(View.GONE);


    }
    @Override
    public int getItemCount() {
        return companionList.size();
    }

}
