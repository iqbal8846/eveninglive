package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SVipPlanRoot {

    @SerializedName("data")
    private List<SVipPlanItem> svipPlan;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private boolean status;

    public List<SVipPlanItem> getVipPlan() {
        return svipPlan;
    }

    public String getMessage() {
        return message;
    }

    public boolean isStatus() {
        return status;
    }

    public static class SVipPlanItem {

        @SerializedName("borderFinal")
        private String borderFinal;

        @SerializedName("name")
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @SerializedName("frame")
        private String frame;

        @SerializedName("createdAt")
        private String createdAt;

        @SerializedName("badge")
        private String badge;

        public String getBadge() {
            return badge;
        }

        @SerializedName("msgBox")
        private String msgBox;

        @SerializedName("vipNamePlate")
        private String vipNamePlate;

        @SerializedName("_id")
        private String id;

        @SerializedName("validity")
        private int validity;

        @SerializedName("profileCard")
        private String profileCard;

        @SerializedName("roomBg")
        private String roomBg;

        @SerializedName("updatedAt")
        private String updatedAt;

        @SerializedName("entryEffect")
        private String entryEffect;

        public String getentryEffect() {
            return entryEffect;
        }
        public String getborderFinal() {
            return borderFinal;
        }

        public String getFrame() {
            return frame;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getmsgBox() {
            return msgBox;
        }

        public String getvipNamePlate() {
            return vipNamePlate;
        }

        public String getId() {
            return id;
        }

        public int getValidity() {
            return validity;
        }

        public String getprofileCard() {
            return profileCard;
        }

        public String getroomBg() {
            return roomBg;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        @SerializedName("diamond")
        private int diamond;

        public int getdiamond() {
            return diamond;
        }

        @SerializedName("validityType")
        private String validityType;

        public String getvalidityType() {
            return validityType;
        }

        @SerializedName("isDelete")
        private Boolean isDelete;

        public Boolean getisDelete() {
            return isDelete;
        }

        @SerializedName("isPurchase")
        private Boolean isPurchase;

        public Boolean getisPurchase() {
            return isPurchase;
        }

        @SerializedName("isSelected")
        private Boolean isSelected;

        public Boolean getisSelected() {
            return isSelected;
        }
    }
}
