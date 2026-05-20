package com.example.moodtrackerapp;

import java.io.Serializable;

public class Companion implements Serializable {
    private int image;
    private String username;
    private String relationship;
    private Boolean isChecked;
    private String userID;
    private String nickName;
    public Companion(int imageResource, String text1, String text2, String text3, String text4, String text5) {
        image = imageResource;
        username = text1+ " ("+text2+" "+text3+")";
        relationship = text4;
        isChecked=false;
        userID=text5;
        nickName=text1;


    }
    public int getImageResource() {
        return image;
    }
    public String getUsername() {
        return username;
    }
    public String getRelationship() {
        return relationship;
    }
    public String getUserID() {return userID;}
    public boolean getChecked() { return  isChecked;}
    public void setChecked(boolean checked) {isChecked=checked;}
    public String getNickname(){return nickName; }
}
