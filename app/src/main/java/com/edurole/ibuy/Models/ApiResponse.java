package com.edurole.ibuy.Models;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class ApiResponse {
    String message = "", token= "null", status = null;
    boolean success = false;

    User user;
    ArrayList<Grower> growers;

    Array errors;
    ArrayList<Club> clubs;
    ArrayList<Bank> banks;

    public ArrayList<Bank> getBanks() {
        return banks;
    }

    public void setBanks(ArrayList<Bank> banks) {
        this.banks = banks;
    }

    public ArrayList<Grower> getGrowers() {
        return growers;
    }

    public void setGrowers(ArrayList<Grower> growers) {
        this.growers = growers;
    }

    public ArrayList<Club> getClubs() {
        return clubs;
    }

    public void setClubs(ArrayList<Club> clubs) {
        this.clubs = clubs;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ApiResponse(String message, String token, boolean success, User user, Array errors) {
        this.message = message;
        this.token = token;
        this.success = success;
        this.user = user;
        this.errors = errors;
    }


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }



    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Array getErrors() {
        return errors;
    }

    public void setErrors(Array errors) {
        this.errors = errors;
    }

}
