package com.edurole.ibuy.Models;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;
import io.objectbox.annotation.Transient;

@Entity
public class Inspection {
    @Id public long lid;
    public String ID;
    public String GrowerID;
    public String InspectionBy;
    public String InspectionDate;
    public String InspectionLocation;
    public String QuestionData;
    public String InspectionType;

    public String Remarks;
    public String nrc;
    public String sync_status = "Local";
    public int Status;
    @Transient
    private static final Gson gson = new Gson();

    // Question to string and set to QuestionData
    public void setQuestionData(List<Question> questions) {
        this.QuestionData = gson.toJson(questions);
    }

    // String to Question and set to QuestionData
    public List<Question> getQuestionData() {
        if (this.QuestionData != null) {
            Type type = new TypeToken<List<Question>>(){}.getType();
            return gson.fromJson(this.QuestionData, type);
        }
        return new ArrayList<>();
    }
}
