package com.edurole.ibuy.Models;

import io.objectbox.annotation.Entity;
import io.objectbox.annotation.Id;

@Entity
public class Bank {
    @Id public long id;
    public String nrc;
    public String GrowerID;
    public String BankName;
    public String BranchCode;
    public String Branch;
    public String BankCodeID;
    public String AccountNo;
    public String AccountBeneficiary;
    public String sync_status;

    public Bank() {
        this.sync_status = "Local";
    }
}
