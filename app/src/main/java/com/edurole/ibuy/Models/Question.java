package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Question {
    @Id public long lid;
    public String ID;
    public String Question;
    public String Type;
    public String mandatory = "0";
    public String dateAdded;
    public String inspectionTypeName;
    public String inspectionType;
    public String Description;
    public String Stage;
    public String Deadline;
    public String Status;
    public String answer;

    public boolean isMandatory () {
        return mandatory != null && (mandatory.equals("1") || mandatory.equals("true"));
    }
}
