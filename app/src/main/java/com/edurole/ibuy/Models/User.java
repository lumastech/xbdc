package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class User {
    @Id
    public long id;
    public String FirstName = null;
    public String MiddleName = null;
    public String Surname = null;
    public String role = null;
    public String status = null;
    public String Name = null;
    public String Town = null;
    public String Type = null;
    public String Phone = null;
    public String Location = null;
    public String Email = null;
    public String Gender = null;
    public String Address = null;
    public String District = null;
    public String Province = null;
    public String Country = null;
    public String Username = null;
    public String uid = null;
    public String nrc = null;
    public String sync_status;
    public String idImage = null;
    public String profileImage = null;
    public String created_by = null;
    public String dob = null;
    public String club = null;
    public String updated = null;
    public String profile = null;
    public String nrcImage = null;
    public String nrcBackImage = null;


    public User() {
        this.sync_status = "Local";
    }
    public User(Grower grower) {
        this.status = grower.Status;
        this.FirstName = grower.FirstName;
        this.MiddleName = grower.MiddleName;
        this.Surname = grower.Surname;
        this.Name = grower.FirstName + " " + grower.MiddleName + " " + grower.Surname;
        this.Town = grower.Town;
        this.Type = grower.AccountType;
        this.Phone = grower.MobilePhone;
        this.Email = grower.PrivateEmail;
        this.Gender = grower.Sex;
        this.Address = grower.StreetName;
        this.District = grower.District;
        this.Province = grower.Province;
        this.Country = grower.Country;
        this.Username = grower.ID;
        this.uid = grower.ID;
        this.nrc = grower.GovernmentID;
        this.sync_status = "Synced";
        this.dob = grower.DateOfBirth;
        this.club = grower.club;
        this.updated = grower.updated;
        this.profile = grower.profile;
        this.nrcImage = grower.nrcImage;
        this.nrcBackImage = grower.nrcBackImage;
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
