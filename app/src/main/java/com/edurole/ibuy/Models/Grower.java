package com.edurole.ibuy.Models;

import java.util.ArrayList;
import java.util.List;


public class Grower {
    public String FirstName;
    public String MiddleName;
    public String Surname;
    public String Sex;
    public String ID;
    public String GovernmentID;
    public String DateOfBirth;
    public String PlaceOfBirth;
    public String Nationality;
    public String StreetName;
    public String PostalCode;
    public String Town;
    public String Country;
    public String District;
    public String MobilePhone;
    public String Disability;
    public String Province;
    public String PrivateEmail;
    public String MaritalStatus;
    public String AccountType;
    public String Status;
    public String ShortID;
    public String TBZNO;
    public String TPIN;
    public String sync_status = "Local";
    public String role = "0";
    public String club = "";
    public String updated = null;
    public String profile = null;
    public String nrcImage = null;
    public String nrcBackImage = null;
    
    public List<Contract> contracts = new ArrayList<>();
    public List<Input> inputs = new ArrayList<>();
    public Bank banks = new Bank();;
    public List<Crop> crops = new ArrayList<>();
    public List<Inspection> inspections = new ArrayList<>();

    public Grower() {}

    public Grower(User user) {
        this.Status = user.status;
        this.FirstName = user.FirstName;
        this.MiddleName = user.MiddleName;
        this.Surname = user.Surname;
        this.Town = user.Town ;
        this.AccountType = user.Type ;
        this.MobilePhone = user.Phone ;
        this.PrivateEmail = user.Email;
        this.Sex = user.Gender;
        this.StreetName = user.Address;
        this.District = user.District;
        this.Province = user.Province;
        this.Country = user.Country;
        this.ID = user.uid;
        this.GovernmentID = user.nrc;
        this.sync_status = user.sync_status;
        this.DateOfBirth = user.dob;
        this.club = user.club;
        this.profile = user.profile;


        if (user.getFirstName() == null && user.getName() != null) {
            String name = user.getName();
            String[] names = name.split(" ");

            this.FirstName = names[0];
            this.Surname = names[names.length - 1];
            this.MiddleName = (names.length > 2) ? names[1] : "";
        }
    }

}
