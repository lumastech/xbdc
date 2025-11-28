package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Question {
    @Id public long lid;
    public String ID;
    public String Question;
    public String Type;
    public String Mandatory = "0";
    public String dateAdded;
    public String inspectionTypeName;
    public String inspectionType;
    public String Description;
    public String Stage;
    public String Deadline;
    public String Status;
    public String answer;

    public boolean getMandatory() {
        return Mandatory != null && (Mandatory.equals("1") || Mandatory.equals("true"));
    }
}
