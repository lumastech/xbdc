package com.edurole.ibuy.Models;

public class BaleTagsRequest {
    private String GrowerID;
    private String type;
    private int bales;

    public BaleTagsRequest(String growerID, String type, int bales) {
        GrowerID = growerID;
        this.type = type;
        this.bales = bales;
    }

    public BaleTagsRequest() {
        this.type = "FCV";
        this.bales = 0;
    }

    public String getGrowerID() {
        return GrowerID;
    }

    public void setGrowerID(String growerID) {
        GrowerID = growerID;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getBales() {
        return bales;
    }

    public void setBales(int bales) {
        this.bales = bales;
    }
}
