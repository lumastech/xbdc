package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Contract {

    @Id public long id;
    public String nrc;
    public String ContractID;
    public String GrowerID;
    public String Season;
    public String Hectarage;
    public String Crop;
    public String tbznumber;
    public String tpin;
    public String CreatedBy;
    public String Status;
    public String UpdatedAt;
    public String CreatedAt;
    
    public String sync_status;

    public Contract() {
        this.sync_status = "Local";
    }
}
