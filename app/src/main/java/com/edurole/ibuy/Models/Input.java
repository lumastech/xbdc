package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Input {
    @Id public long id;
    public String nrc;
    public String GrowerID;
    public String Season;
    public String InventoryCode;
    public String SellingPrice;
    public String InputName;
    public float Quantity = 0;
    public String Unit;
    public String AssignedBy;
    public String DateAssigned;
    public String Status;
    public String sync_status;

    public Input() {
        this.sync_status = "Local";
    }
}
