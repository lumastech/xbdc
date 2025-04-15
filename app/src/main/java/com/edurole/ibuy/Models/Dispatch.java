package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Dispatch {
    @Id
    public long ID;
    public String DispatchType;
    public String MaterialType;
    public String From;
    public String To;
    public String Transporter;
    public String DriverName;
    public String DriverNRC;
    public String HorsePlateNum;
    public String TrailerPlateNum;
    public String TruckWeight;
    public String Status;
    public String CreatedBy;
    public String CreatedDate;
    public String UpdatedDate;
    public String action;
}
