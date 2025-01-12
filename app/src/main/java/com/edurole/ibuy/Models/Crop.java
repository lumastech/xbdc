package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Crop {
    @Id long id;
    public String nrc = null;
    public String grower_id = null;
    public String updated_by = null;
    public String barn = null;
    public String barnSize = null;
    public String crop = null;
    public String sheds = null;
    public String croptype = null;
    public String hectarage = null;
    public String variety = null;
    public String seed = null;
    public String yield = null;

    public Crop() {
        this.sync_status = "Local";
    }

    public String sync_status;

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

}
