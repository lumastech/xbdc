package com.edurole.ibuy;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.View;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.User;

import org.json.JSONObject;

import java.util.Objects;

public class Utility {
    private final Context context;

    public static User selectedGrower = null;
    public static Crop selectedCrop = null;
    public static Contract selectedContract = null;
    public static Bank selectedBank = null;
    public static Input selectedInput = null;

    public Utility(Context context) {
        this.context = context;
    }

    // WRITE TO FILE
    public void writeToFile(String filename, String content) {
        SharedPreferences mPrefs = context.getSharedPreferences(filename, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = mPrefs.edit();
        editor.putString(filename, content);
        editor.apply();
    }

    public String readFile(String filename){
        SharedPreferences sharedPreferences = context.getSharedPreferences(filename, Context.MODE_PRIVATE);
        return  sharedPreferences.getString(filename, null);
    }

    public void logout() {
        writeToFile("username", null);
        writeToFile("token", null);
    }



    public void generalDialog(String message){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        builder.setMessage(message);
        AlertDialog alertDialog;
        alertDialog = builder.create();
        alertDialog.show();
    }

    public User getProfile(){
        User user = new User();
        return user;
    }



    public void setError(View view){
        view.setBackgroundResource(R.drawable.bg_input_error);
    }

    public void removeError(View view){
        view.setBackgroundResource(R.drawable.bg_outline);
    }

    public void putFromJson(){
        // this function will be used to save class object into string
    }
    public String getFromJson(String filename, String string){
        String value = "";
        try {
            String profileText = readFile(filename);
            if(!Objects.equals(profileText, "")) {
                JSONObject userObject = new JSONObject(profileText);
                value = userObject.getString(string);
            }
        }catch (Exception ignored){}

        return  value;
    }

    public String token() {
        String token = readFile("token");
        if (token == null){
            logout();
            return null;
        }
        return token;
    }

    public String getUsername() {
        String str = readFile("username");
        if (str == null){
            logout();
        }
        return str;
    }

}
