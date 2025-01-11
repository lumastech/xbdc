package com.edurole.ibuy.boxdb;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
class Grower {
     Grower(){}

    @Id long id;
    String role = null;
    boolean status = false;
    String Name = null;
    String Town = null;
    String Type = null;
    String Phone = null;
    String Location = null;
    String Email = null;
    String Gender = null;
    String Address = null;
    String District = null;
    String Province = null;
    String Country = null;
    String Username = null;
    String uid = null;
    String nrc = null;
    String idImage = null;
    String profileImage = null;
    String created_by = null;
}
