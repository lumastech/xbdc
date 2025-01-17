package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Contract {

    @Id long id;
    public String nrc, year, hectares, crop, dob, tbznumber, tpin, club;
    public String sync_status;

    public Contract() {
        this.sync_status = "Local";
    }
}
