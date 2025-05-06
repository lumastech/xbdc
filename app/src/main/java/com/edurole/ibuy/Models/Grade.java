package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Grade {
    @Id
    public long id;
    public String Code;
    public String International;
    public String BuyerID;
    public float Price;
    public String Date;
    public String Type;
    public int Valid;
}
