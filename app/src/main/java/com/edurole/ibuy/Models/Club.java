package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Club {
    @Id long id;
    public String Name, Supervisor, RegionID;
}
