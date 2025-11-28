package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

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
}
