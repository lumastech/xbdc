package com.edurole.ibuy.Models;

import android.os.Parcel;
import android.os.Parcelable;

public class Visitation implements Parcelable {
    // GV Section and Period
    public String gvSection;
    public String period;

    // GV1: JULY - Finalizing Marketing & Evaluation
    public double loanRecoveryAmount;
    public double volumeDelivered;
    public double recoveryRate;
    public boolean contractingCompleted;

    // GV2: AUGUST - Grower Contracting & Nursery Preparation
    public boolean growerContracted;
    public String clubFormation;
    public String nurserySiteLocation;
    public boolean motherbedsPrepared;
    public boolean inputsDistributed;
    public boolean fumigationCompleted;
    public String seedbedSowingDate;
    public boolean chemicalsApplied;
    public boolean mulchingCompleted;
    public String germinationStatus;

    // GV3: SEPTEMBER - Germination Monitoring
    public double germinationRate;
    public boolean diseaseDetected;
    public String diseaseType;
    public String weedStatus;
    public String moistureLevel;
    public boolean babyBedsReady;
    public boolean barnsInspected;
    public boolean resettingCompleted;

    // GV4: OCTOBER - Seedling Management
    public boolean copperApplication;
    public String seedbedGrowth;
    public String seedbedVigor;
    public boolean barnMaintenance;
    public int labourCount;
    public boolean ridgeMaking;
    public boolean plantingHoles;
    public String hardeningStatus;

    // GV5: NOV-MID DEC - Transplanting & Field Management
    public boolean clippingCompleted;
    public boolean chemicalApplication;
    public String transplantingDate;
    public boolean basalApplication;
    public boolean pesticideApplied;
    public int plantPopulation;
    public double mortalityRate;
    public boolean gapFilling;
    public boolean barnsReady;
    public boolean labourAvailable;
    public boolean firewoodAvailable;
    public String weedingStatus;

    // GV6: MID DEC-MID JAN - Field Maintenance
    public boolean topDressingApplied;
    public double fertilizerAmount;
    public boolean weedingCompleted;
    public boolean bankingCompleted;
    public boolean pestScouting;
    public String diseaseManagement;
    public boolean barnInspection;
    public boolean firewoodInspection;
    public boolean primingStarted;

    // GV7: MID JAN-MID FEB - Desuckering & Reaping
    public boolean toppingCompleted;
    public boolean suckerideApplied;
    public boolean reapingOngoing;
    public boolean curingOngoing;
    public String labourSufficiency;
    public String barnCapacity;
    public String foodSecurity;
    public String vendingActivities;

    // GV8: FEB. END - MID MAR - Reaping & Grading
    public boolean reapingContinuesGV8;
    public boolean curingContinuesGV8;
    public String firewoodStatus;
    public boolean conditioningTraining;
    public boolean gradingClinics;
    public boolean roughBalesMade;
    public boolean ntrmInspection;

    // GV9: MAR. END - MID APR - Grading & Baling
    public boolean reapingContinuesGV9;
    public boolean curingContinuesGV9;
    public boolean gradingOngoing;
    public boolean conditioningOngoing;
    public boolean balingOngoing;
    public boolean tobaccoStored;
    public boolean sideMarketingChecked;

    // GV10: APRIL - JUNE - Marketing & Loan Recovery
    public boolean gradingContinues;
    public boolean balingContinues;
    public boolean mopPreparation;
    public double tobaccoSales;
    public double loanRecoveryGV10;
    public boolean stalkDestructionTraining;
    public String nextContractingDate;

    public Visitation(){

    }

    private Visitation(Parcel in) {
        gvSection = in.readString();
        period = in.readString();
        loanRecoveryAmount = in.readDouble();
        volumeDelivered = in.readDouble();
        recoveryRate = in.readDouble();
        contractingCompleted = in.readByte() != 0;
        growerContracted = in.readByte() != 0;
        clubFormation = in.readString();
        nurserySiteLocation = in.readString();
        motherbedsPrepared = in.readByte() != 0;
        inputsDistributed = in.readByte() != 0;
        fumigationCompleted = in.readByte() != 0;
        seedbedSowingDate = in.readString();
        chemicalsApplied = in.readByte() != 0;
        mulchingCompleted = in.readByte() != 0;
        germinationStatus = in.readString();
        germinationRate = in.readDouble();
        diseaseDetected = in.readByte() != 0;
        diseaseType = in.readString();
        weedStatus = in.readString();
        moistureLevel = in.readString();
        babyBedsReady = in.readByte() != 0;
        barnsInspected = in.readByte() != 0;
        resettingCompleted = in.readByte() != 0;
        copperApplication = in.readByte() != 0;
        seedbedGrowth = in.readString();
        seedbedVigor = in.readString();
        barnMaintenance = in.readByte() != 0;
        labourCount = in.readInt();
        ridgeMaking = in.readByte() != 0;
        plantingHoles = in.readByte() != 0;
        hardeningStatus = in.readString();
        clippingCompleted = in.readByte() != 0;
        chemicalApplication = in.readByte() != 0;
        transplantingDate = in.readString();
        basalApplication = in.readByte() != 0;
        pesticideApplied = in.readByte() != 0;
        plantPopulation = in.readInt();
        mortalityRate = in.readDouble();
        gapFilling = in.readByte() != 0;
        barnsReady = in.readByte() != 0;
        labourAvailable = in.readByte() != 0;
        firewoodAvailable = in.readByte() != 0;
        weedingStatus = in.readString();
        topDressingApplied = in.readByte() != 0;
        fertilizerAmount = in.readDouble();
        weedingCompleted = in.readByte() != 0;
        bankingCompleted = in.readByte() != 0;
        pestScouting = in.readByte() != 0;
        diseaseManagement = in.readString();
        barnInspection = in.readByte() != 0;
        firewoodInspection = in.readByte() != 0;
        primingStarted = in.readByte() != 0;
        toppingCompleted = in.readByte() != 0;
        suckerideApplied = in.readByte() != 0;
        reapingOngoing = in.readByte() != 0;
        curingOngoing = in.readByte() != 0;
        labourSufficiency = in.readString();
        barnCapacity = in.readString();
        foodSecurity = in.readString();
        vendingActivities = in.readString();
        reapingContinuesGV8 = in.readByte() != 0;
        curingContinuesGV8 = in.readByte() != 0;
        firewoodStatus = in.readString();
        conditioningTraining = in.readByte() != 0;
        gradingClinics = in.readByte() != 0;
        roughBalesMade = in.readByte() != 0;
        ntrmInspection = in.readByte() != 0;
        reapingContinuesGV9 = in.readByte() != 0;
        curingContinuesGV9 = in.readByte() != 0;
        gradingOngoing = in.readByte() != 0;
        conditioningOngoing = in.readByte() != 0;
        balingOngoing = in.readByte() != 0;
        tobaccoStored = in.readByte() != 0;
        sideMarketingChecked = in.readByte() != 0;
        gradingContinues = in.readByte() != 0;
        balingContinues = in.readByte() != 0;
        mopPreparation = in.readByte() != 0;
        tobaccoSales = in.readDouble();
        loanRecoveryGV10 = in.readDouble();
        stalkDestructionTraining = in.readByte() != 0;
        nextContractingDate = in.readString();
    }

    public static final Creator<Visitation> CREATOR = new Creator<Visitation>() {
        @Override
        public Visitation createFromParcel(Parcel in) {
            return new Visitation(in);
        }

        @Override
        public Visitation[] newArray(int size) {
            return new Visitation[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(gvSection);
        dest.writeString(period);
        dest.writeDouble(loanRecoveryAmount);
        dest.writeDouble(volumeDelivered);
        dest.writeDouble(recoveryRate);
        dest.writeByte((byte) (contractingCompleted ? 1 : 0));
        dest.writeByte((byte) (growerContracted ? 1 : 0));
        dest.writeString(clubFormation);
        dest.writeString(nurserySiteLocation);
        dest.writeByte((byte) (motherbedsPrepared ? 1 : 0));
        dest.writeByte((byte) (inputsDistributed ? 1 : 0));
        dest.writeByte((byte) (fumigationCompleted ? 1 : 0));
        dest.writeString(seedbedSowingDate);
        dest.writeByte((byte) (chemicalsApplied ? 1 : 0));
        dest.writeByte((byte) (mulchingCompleted ? 1 : 0));
        dest.writeString(germinationStatus);
        dest.writeDouble(germinationRate);
        dest.writeByte((byte) (diseaseDetected ? 1 : 0));
        dest.writeString(diseaseType);
        dest.writeString(weedStatus);
        dest.writeString(moistureLevel);
        dest.writeByte((byte) (babyBedsReady ? 1 : 0));
        dest.writeByte((byte) (barnsInspected ? 1 : 0));
        dest.writeByte((byte) (resettingCompleted ? 1 : 0));
        dest.writeByte((byte) (copperApplication ? 1 : 0));
        dest.writeString(seedbedGrowth);
        dest.writeString(seedbedVigor);
        dest.writeByte((byte) (barnMaintenance ? 1 : 0));
        dest.writeInt(labourCount);
        dest.writeByte((byte) (ridgeMaking ? 1 : 0));
        dest.writeByte((byte) (plantingHoles ? 1 : 0));
        dest.writeString(hardeningStatus);
        dest.writeByte((byte) (clippingCompleted ? 1 : 0));
        dest.writeByte((byte) (chemicalApplication ? 1 : 0));
        dest.writeString(transplantingDate);
        dest.writeByte((byte) (basalApplication ? 1 : 0));
        dest.writeByte((byte) (pesticideApplied ? 1 : 0));
        dest.writeInt(plantPopulation);
        dest.writeDouble(mortalityRate);
        dest.writeByte((byte) (gapFilling ? 1 : 0));
        dest.writeByte((byte) (barnsReady ? 1 : 0));
        dest.writeByte((byte) (labourAvailable ? 1 : 0));
        dest.writeByte((byte) (firewoodAvailable ? 1 : 0));
        dest.writeString(weedingStatus);
        dest.writeByte((byte) (topDressingApplied ? 1 : 0));
        dest.writeDouble(fertilizerAmount);
        dest.writeByte((byte) (weedingCompleted ? 1 : 0));
        dest.writeByte((byte) (bankingCompleted ? 1 : 0));
        dest.writeByte((byte) (pestScouting ? 1 : 0));
        dest.writeString(diseaseManagement);
        dest.writeByte((byte) (barnInspection ? 1 : 0));
        dest.writeByte((byte) (firewoodInspection ? 1 : 0));
        dest.writeByte((byte) (primingStarted ? 1 : 0));
        dest.writeByte((byte) (toppingCompleted ? 1 : 0));
        dest.writeByte((byte) (suckerideApplied ? 1 : 0));
        dest.writeByte((byte) (reapingOngoing ? 1 : 0));
        dest.writeByte((byte) (curingOngoing ? 1 : 0));
        dest.writeString(labourSufficiency);
        dest.writeString(barnCapacity);
        dest.writeString(foodSecurity);
        dest.writeString(vendingActivities);
        dest.writeByte((byte) (reapingContinuesGV8 ? 1 : 0));
        dest.writeByte((byte) (curingContinuesGV8 ? 1 : 0));
        dest.writeString(firewoodStatus);
        dest.writeByte((byte) (conditioningTraining ? 1 : 0));
        dest.writeByte((byte) (gradingClinics ? 1 : 0));
        dest.writeByte((byte) (roughBalesMade ? 1 : 0));
        dest.writeByte((byte) (ntrmInspection ? 1 : 0));
        dest.writeByte((byte) (reapingContinuesGV9 ? 1 : 0));
        dest.writeByte((byte) (curingContinuesGV9 ? 1 : 0));
        dest.writeByte((byte) (gradingOngoing ? 1 : 0));
        dest.writeByte((byte) (conditioningOngoing ? 1 : 0));
        dest.writeByte((byte) (balingOngoing ? 1 : 0));
        dest.writeByte((byte) (tobaccoStored ? 1 : 0));
        dest.writeByte((byte) (sideMarketingChecked ? 1 : 0));
        dest.writeByte((byte) (gradingContinues ? 1 : 0));
        dest.writeByte((byte) (balingContinues ? 1 : 0));
        dest.writeByte((byte) (mopPreparation ? 1 : 0));
        dest.writeDouble(tobaccoSales);
        dest.writeDouble(loanRecoveryGV10);
        dest.writeByte((byte) (stalkDestructionTraining ? 1 : 0));
        dest.writeString(nextContractingDate);
    }
}
