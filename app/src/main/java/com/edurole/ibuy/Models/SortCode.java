package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class SortCode {
    @Id
    public long lID;
    public String ID;
    public String Bank;
    public String Branch;
    public String Sort;
}
