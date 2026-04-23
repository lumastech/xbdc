package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class InputType {
    @Id
    long id;
    public String iID;
    public String InventoryCode;
    public String InventoryName;
    public String Unit;
    public String SellingPrice;
    public String AdditionalInfo;
    public String ItemGroup;
    public String ItemCategory;
    public float quantity = 0;
}
