package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Input {
    @Id long id;
    public String nrc;
    public String GrowerID;
    public String Season;
    public String InputName;
    public double Quantity;
    public String Unit;
    public String AssignedBy;
    public String DateAssigned;
    public String Status;
    public String sync_status;

    public Input() {
        this.sync_status = "Local";
    }
}
