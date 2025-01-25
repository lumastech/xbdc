package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Club {
    @Id long id;
    public String Name, Supervisor, RegionID;
    public String sync_status;

    public Club() {
        this.sync_status = "Local";
    }
}
