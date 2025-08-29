package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Inspection {
    @Id public long id;
    public long GrowerID;
    public String InspectionBy;
    public String InspectionDate;
    public String InspectionLocation;
    public String Stage;
    public String Crop;
    public String Hectarage;
    public String Variety;
    public String Irrigation;
    public String Transplanted;
    public String Weeds;
    public String Rotation;
    public String Chemicals;
    public String ListChemicals;
    public String Diseases;
    public String Remarks;
    public String nrc;
    public String sync_status = "Local";
    public int Status;
}
