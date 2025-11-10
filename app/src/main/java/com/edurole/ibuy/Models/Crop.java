package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Crop {
    @Id public long id;
    public String UID;
    public String DateTime;
    public String Crop;
    public String Hectarage;
    public String Variety;
    public String Seed;
    public String Yield;
    public String Season;
    public String GPS;
    public String OwnerID;
    public String RegistrationDate;
    public String PeriodID;
    
    public String nrc = null;

    public String sync_status;

    public Crop() {
        this.sync_status = "Local";
    }
}
