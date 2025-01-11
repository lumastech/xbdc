package com.edurole.ibuy.Models;

public class Crop {
    private String nrc = null;
    private String grower_id = null;
    private String updated_by = null;
    private String barn = null;
    private String barnSize = null;
    private String crop = null;
    private String sheds = null;
    private String croptype = null;
    private String hectarage = null;
    private String variety = null;
    private String seed = null;
    private String yield = null;
    private String sponsor = null;

    public String getSheds() {
        return sheds;
    }

    public String getGrower_id() {
        return grower_id;
    }

    public void setGrower_id(String grower_id) {
        this.grower_id = grower_id;
    }

    public String getUpdated_by() {
        return updated_by;
    }

    public void setUpdated_by(String updated_by) {
        this.updated_by = updated_by;
    }

    public void setSheds(String sheds) {
        this.sheds = sheds;
    }

    public String getBarnSize() {
        return barnSize;
    }

    public void setBarnSize(String barnSize) {
        this.barnSize = barnSize;
    }

    public String getNrc() {
        return nrc;
    }

    public void setNrc(String nrc) {
        this.nrc = nrc;
    }

    public String getBarn() {
        return barn;
    }

    public void setBarn(String barn) {
        this.barn = barn;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getCroptype() {
        return croptype;
    }

    public void setCroptype(String croptype) {
        this.croptype = croptype;
    }

    public String getHectarage() {
        return hectarage;
    }

    public void setHectarage(String hectarage) {
        this.hectarage = hectarage;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public String getSeed() {
        return seed;
    }

    public void setSeed(String seed) {
        this.seed = seed;
    }

    public String getYield() {
        return yield;
    }

    public void setYield(String yield) {
        this.yield = yield;
    }

    public String getSponsor() {
        return sponsor;
    }

    public void setSponsor(String sponsor) {
        this.sponsor = sponsor;
    }
}
