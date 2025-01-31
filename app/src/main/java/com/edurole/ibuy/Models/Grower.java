package com.edurole.ibuy.Models;

import java.util.ArrayList;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;


public class Grower {
    private String FirstName;
    private String MiddleName;
    private String Surname;
    private String Sex;
    private String ID;
    private String GovernmentID;
    private String DateOfBirth;
    private String PlaceOfBirth;
    private String Nationality;
    private String StreetName;
    private String PostalCode;
    private String Town;
    private String Country;
    private String District;
    private String MobilePhone;
    private String Disability;
    private String Province;
    private String PrivateEmail;
    private String MaritalStatus;
    private String AccountType;
    private String Status;
    private String ShortID;
    private String TBZNO;
    private String TPIN;
    public String sync_status;
    private String role = "0";
    public String club = "";
    public Grower() {
        this.sync_status = "Synced";
    }

    public String getCountry() {
        return Country;
    }

    public void setCountry(String country) {
        Country = country;
    }

    public String getFirstName() {
        return FirstName;
    }

    public void setFirstName(String firstName) {
        FirstName = firstName;
    }

    public String getMiddleName() {
        return MiddleName;
    }

    public void setMiddleName(String middleName) {
        MiddleName = middleName;
    }

    public String getSurname() {
        return Surname;
    }

    public void setSurname(String surname) {
        Surname = surname;
    }

    public String getSex() {
        return Sex;
    }

    public void setSex(String sex) {
        Sex = sex;
    }

    public String getID() {
        return ID;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public String getGovernmentID() {
        return GovernmentID;
    }

    public void setGovernmentID(String governmentID) {
        GovernmentID = governmentID;
    }

    public String getDateOfBirth() {
        return DateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        DateOfBirth = dateOfBirth;
    }

    public String getPlaceOfBirth() {
        return PlaceOfBirth;
    }

    public void setPlaceOfBirth(String placeOfBirth) {
        PlaceOfBirth = placeOfBirth;
    }

    public String getNationality() {
        return Nationality;
    }

    public void setNationality(String nationality) {
        Nationality = nationality;
    }

    public String getStreetName() {
        return StreetName;
    }

    public void setStreetName(String streetName) {
        StreetName = streetName;
    }

    public String getPostalCode() {
        return PostalCode;
    }

    public void setPostalCode(String postalCode) {
        PostalCode = postalCode;
    }

    public String getTown() {
        return Town;
    }

    public void setTown(String town) {
        Town = town;
    }

    public String getDistrict() {
        return District;
    }

    public void setDistrict(String district) {
        District = district;
    }

    public String getMobilePhone() {
        return MobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        MobilePhone = mobilePhone;
    }

    public String getDisability() {
        return Disability;
    }

    public void setDisability(String disability) {
        Disability = disability;
    }

    public String getProvince() {
        return Province;
    }

    public void setProvince(String province) {
        Province = province;
    }

    public String getPrivateEmail() {
        return PrivateEmail;
    }

    public void setPrivateEmail(String privateEmail) {
        PrivateEmail = privateEmail;
    }

    public String getMaritalStatus() {
        return MaritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        MaritalStatus = maritalStatus;
    }

    public String getAccountType() {
        return AccountType;
    }

    public void setAccountType(String accountType) {
        AccountType = accountType;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getShortID() {
        return ShortID;
    }

    public void setShortID(String shortID) {
        ShortID = shortID;
    }

    public String getTBZNO() {
        return TBZNO;
    }

    public void setTBZNO(String TBZNO) {
        this.TBZNO = TBZNO;
    }

    public String getTPIN() {
        return TPIN;
    }

    public void setTPIN(String TPIN) {
        this.TPIN = TPIN;
    }

    public String getSync_status() {
        return sync_status;
    }

    public void setSync_status(String sync_status) {
        this.sync_status = sync_status;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }
}
