package com.edurole.ibuy.Models;

public class FloorBooking {
    private String GrowerID, Bales, SaleDate, SalesFloor, nrc, Status, name;

    public FloorBooking(String name, String growerID, String bales, String saleDate, String salesFloor, String nrc, String Status) {
        this.name = name;
        GrowerID = growerID;
        Bales = bales;
        SaleDate = saleDate;
        SalesFloor = salesFloor;
        this.nrc = nrc;
        this.Status = Status;
    }

    public FloorBooking() {
    }

    public String getGrowerID() {
        return GrowerID;
    }

    public void setGrowerID(String growerID) {
        GrowerID = growerID;
    }

    public String getBales() {
        return Bales;
    }

    public void setBales(String bales) {
        Bales = bales;
    }

    public String getSaleDate() {
        return SaleDate;
    }

    public void setSaleDate(String saleDate) {
        SaleDate = saleDate;
    }

    public String getSalesFloor() {
        return SalesFloor;
    }

    public void setSalesFloor(String salesFloor) {
        SalesFloor = salesFloor;
    }

    public String getNrc() {
        return nrc;
    }

    public void setNrc(String nrc) {
        this.nrc = nrc;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
