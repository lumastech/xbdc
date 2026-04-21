package com.edurole.ibuy.Models;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class ApiResponse {
    String message = "", token= "null", status = null;
    boolean success = false;

    User user;
    Bank bank;
    Crop crop;
    Contract contract;
    Input input;
    FloorBooking floorBooking;
    Bale bale;
    BaleDispatch baleDispatch;
    Grade grade;
    Dispatch dispatch;
    ArrayList<Grower> growers;
    ArrayList<Crop> crops;
    ArrayList<Contract> contracts;
    ArrayList<Input> inputs;
    ArrayList<FloorBooking> bookings;
    ArrayList<BaleTagsRequest> baleTagRequests;
    ArrayList<Dispatch> dispatches;
    ArrayList<BaleDispatch> baleDispatches;
    ArrayList<Bale> bales;
    public ArrayList<InputType> inputTypes;
    public List<SortCode> sortCodes;

    Array errors;
    ArrayList<Club> clubs;
    ArrayList<Bank> banks;
    ArrayList<Grade> grades;


    public Bank getBank() {
        return bank;
    }

    public void setBank(Bank bank) {
        this.bank = bank;
    }

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }

    public ArrayList<Crop> getCrops() {
        return crops;
    }

    public void setCrops(ArrayList<Crop> crops) {
        this.crops = crops;
    }

    public ArrayList<Contract> getContracts() {
        return contracts;
    }

    public void setContracts(ArrayList<Contract> contracts) {
        this.contracts = contracts;
    }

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

    public Input getInput() {
        return input;
    }

    public void setInput(Input input) {
        this.input = input;
    }

    public ArrayList<Input> getInputs() {
        return inputs;
    }

    public void setInputs(ArrayList<Input> inputs) {
        this.inputs = inputs;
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

    public FloorBooking getFloorBooking() {
        return floorBooking;
    }

    public ArrayList<FloorBooking> getBookings() {
        return bookings;
    }

    public ArrayList<BaleTagsRequest> getBaleTagRequests() {
        return baleTagRequests;
    }

    public Bale getBale() {
        return bale;
    }

    public ArrayList<Bale> getBales() {
        return bales;
    }

    public Grade getGrade() {
        return grade;
    }

    public ArrayList<Grade> getGrades() {
        return grades;
    }

    public Dispatch getDispatch() {
        return dispatch;
    }

    public ArrayList<Dispatch> getDispatches() {
        return dispatches;
    }

    public BaleDispatch getBaleDispatch() {
        return baleDispatch;
    }

    public ArrayList<BaleDispatch> getBaleDispatches() {
        return baleDispatches;
    }
}
