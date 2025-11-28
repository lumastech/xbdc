package com.edurole.ibuy.Models;

import android.os.Parcel;
import android.os.Parcelable;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class User implements Parcelable {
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

    protected User(Parcel in) {
        id = in.readLong();
        FirstName = in.readString();
        MiddleName = in.readString();
        Surname = in.readString();
        role = in.readString();
        status = in.readString();
        Name = in.readString();
        Town = in.readString();
        Type = in.readString();
        Phone = in.readString();
        Location = in.readString();
        Email = in.readString();
        Gender = in.readString();
        Address = in.readString();
        District = in.readString();
        Province = in.readString();
        Country = in.readString();
        Username = in.readString();
        uid = in.readString();
        nrc = in.readString();
        sync_status = in.readString();
        idImage = in.readString();
        profileImage = in.readString();
        created_by = in.readString();
        dob = in.readString();
        club = in.readString();
        updated = in.readString();
        profile = in.readString();
        nrcImage = in.readString();
        nrcBackImage = in.readString();
    }

    public static final Creator<User> CREATOR = new Creator<User>() {
        @Override
        public User createFromParcel(Parcel in) {
            return new User(in);
        }

        @Override
        public User[] newArray(int size) {
            return new User[size];
        }
    };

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

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(FirstName);
        dest.writeString(MiddleName);
        dest.writeString(Surname);
        dest.writeString(role);
        dest.writeString(status);
        dest.writeString(Name);
        dest.writeString(Town);
        dest.writeString(Type);
        dest.writeString(Phone);
        dest.writeString(Location);
        dest.writeString(Email);
        dest.writeString(Gender);
        dest.writeString(Address);
        dest.writeString(District);
        dest.writeString(Province);
        dest.writeString(Country);
        dest.writeString(Username);
        dest.writeString(uid);
        dest.writeString(nrc);
        dest.writeString(sync_status);
        dest.writeString(idImage);
        dest.writeString(profileImage);
        dest.writeString(created_by);
        dest.writeString(dob);
        dest.writeString(club);
        dest.writeString(updated);
        dest.writeString(profile);
        dest.writeString(nrcImage);
        dest.writeString(nrcBackImage);
    }
}
