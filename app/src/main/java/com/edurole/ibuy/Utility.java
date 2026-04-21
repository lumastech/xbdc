package com.edurole.ibuy;


import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.EditText;

import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;

import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.Models.Grade;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.SortCode;
import com.edurole.ibuy.Models.User;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class Utility {

    //  ENVIRONMENTS
    public static String TEST_URL = "https://test.bltc.co.zm/api/"; // TEST ENV
    public static String PROD_URL = "https://ibuyerp.bltc.co.zm/api/"; // PROD ENV
    public static String BASE_URL = PROD_URL;
    public static CardView cardView;

    private final Context context;

    public static User selectedGrower = null;
    public static Crop selectedCrop = null;
    public static Contract selectedContract = null;
    public static Bank selectedBank = null;
    public static Input selectedInput = null;
    public static FloorBooking selectedBooking = null;
    public static BaleTagsRequest selectedBaleTagRequest = null;
    public static String BALE_SCAN = null;
    public static String BALE_SCAN_TYPE = null;
    public static Dispatch SELECT_DISPATCH = null;
    public static String DISPATCH_MODE = "Dispatch";

    public Utility(Context context) {
        this.context = context;
        BASE_URL = getBaseUrl();
    }

    public Uri createImageFile(String imageType, String nrc) throws IOException {
        // Create an image file name
        String xnr = nrc.trim().replace("/", "-").trim();
        String imageFileName = xnr + '-' + imageType + ".jpg";
        File storageDir = context.getFilesDir();
        File image = new File(storageDir, imageFileName);

        // If file already exists, overwrite when writing later
        if (!image.exists()) {
            image.createNewFile();
        }

        return FileProvider.getUriForFile(context, "com.edurole.ibuy.fileprovider", image);
    }

    public void progressBar(boolean show){
        if (cardView != null){
            if (show){
                cardView.setVisibility(View.VISIBLE);
            }else {
                cardView.setVisibility(View.GONE);
            }
        }
    }

    public String getBaseUrl(){
        String url = readFile("baseurl");
        if (url == null){
            url = PROD_URL;
        }
        return url;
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
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }



    public void dialog(String message){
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

    public void showDatePickerDialog(EditText etSaleDate) {
        // Get current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create and show DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format the selected date as YYYY-MM-DD
                    String formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    etSaleDate.setText(formattedDate); // Set the selected date to the EditText
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    public void vibrate(int duration){
        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            //deprecated in API 26
            v.vibrate(duration);
        }
    }

    public ArrayList<String> gradeToList(List<Grade> grades){
        ArrayList<String> list = new ArrayList<>();
        list.add("Select Class");
        for (Grade grade : grades){
            list.add(grade.Code);
        }
        return list;
    }

    public void showToast(String message) {
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    // bank to list
    public ArrayList<String> bankToList(List<SortCode> banks) {
        ArrayList<String> list = new ArrayList<>();
        list.add("Select Bank");
        for (SortCode bank : banks) {
            if(!list.contains(bank.Bank)) {
                list.add(bank.Bank);
            }
        }
        return list;
    }

    public ArrayList<String> branchToList(List<SortCode> banks) {
        ArrayList<String> list = new ArrayList<>();
        list.add("Select Branch");
        for (SortCode bank : banks) {
            list.add(bank.Branch);
        }
        return list;
    }

    public static String extractQuestionText(String fullText) {
        if (fullText.contains("||")) {
            return fullText.split("\\|\\|", 2)[0].trim();
        }
        return fullText;
    }

    public static List<String> extractChoices(String fullText) {
        List<String> choices = new ArrayList<>();
        if (fullText.contains("||")) {
            String[] parts = fullText.split("\\|\\|", 2);
            if (parts.length > 1 && !parts[1].isEmpty()) {
                String[] choiceArray = parts[1].split("\\|");
                for (String choice : choiceArray) {
                    if (!choice.trim().isEmpty()) {
                        choices.add(choice.trim());
                    }
                }
            }
        }
        return choices;
    }

}
