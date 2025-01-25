package com.edurole.ibuy.Models;

import java.util.ArrayList;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class User {
    @Id
    public long id;
    public String FirstName = null;
    public String MiddleName = null;
    public String Surname = null;
    private String role = null;
    private String status = null;
    private String Name = null;
    private String Town = null;
    private String Type = null;
    private String Phone = null;
    private String Location = null;
    private String Email = null;
    private String Gender = null;
    private String Address = null;
    private String District = null;
    private String Province = null;
    private String Country = null;
    private String Username = null;
    public String uid = null;
    public String nrc = null;
    public String sync_status;
    public String idImage = null;
    public String profileImage = null;
    public String created_by = null;
    public String dob = null;
    public String club = null;

    public User() {
        this.sync_status = "Local";
    }
    public User(Grower grower) {
        this.status = grower.getStatus();
        this.FirstName = grower.getFirstName();
        this.MiddleName = grower.getMiddleName();
        this.Surname = grower.getSurname();
        this.Name = grower.getFirstName() + " " + grower.getMiddleName() + " " + grower.getSurname() ;
        this.Town = grower.getTown() ;
        this.Type = grower.getAccountType() ;
        this.Phone = grower.getMobilePhone() ;
        this.Email = grower.getPrivateEmail();
        this.Gender = grower.getSex();
        this.Address = grower.getStreetName();
        this.District = grower.getDistrict();
        this.Province = grower.getProvince();
        this.Country = grower.getCountry();
        this.Username = grower.getID();
        this.uid = grower.getID();
        this.nrc = grower.getGovernmentID();
        this.sync_status = "Online";
        this.dob = grower.getDateOfBirth();
        this.club = grower.club;
    }

    public String getSync_status() {
        return sync_status;
    }

    public void setSync_status(String sync_status) {
        this.sync_status = sync_status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCreated_by() {
        return created_by;
    }

    public void setCreated_by(String created_by) {
        this.created_by = created_by;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getIdImage() {
        return idImage;
    }

    public void setIdImage(String idImage) {
        this.idImage = idImage;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNrc() {
        return nrc;
    }

    public void setNrc(String nrc) {
        this.nrc = nrc;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getTown() {
        return Town;
    }

    public void setTown(String town) {
        Town = town;
    }

    public String getType() {
        return Type;
    }

    public void setType(String type) {
        Type = type;
    }

    public String getPhone() {
        return Phone;
    }

    public void setPhone(String phone) {
        Phone = phone;
    }

    public String getLocation() {
        return Location;
    }

    public void setLocation(String location) {
        Location = location;
    }


    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getGender() {
        return Gender;
    }

    public void setGender(String gender) {
        Gender = gender;
    }

    public String getAddress() {
        return Address;
    }

    public void setAddress(String address) {
        Address = address;
    }

    public String getDistrict() {
        return District;
    }

    public void setDistrict(String district) {
        District = district;
    }

    public String getProvince() {
        return Province;
    }

    public void setProvince(String province) {
        Province = province;
    }

    public String getCountry() {
        return Country;
    }

    public void setCountry(String country) {
        Country = country;
    }

    public String getUsername() {
        return Username;
    }

    public void setUsername(String username) {
        Username = username;
    }
}
