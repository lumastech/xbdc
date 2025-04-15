package com.edurole.ibuy.Models;

public class BaleDispatch {
    public String ID, DispatchID, BaleID, Status, action;

    public BaleDispatch(String baleID, String dispatchID) {
        DispatchID = dispatchID;
        BaleID = baleID;
    }
}
