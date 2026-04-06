package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SettingRoot {

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private boolean status;

    @SerializedName("setting")
    private Setting setting;

    public String getMessage() {
        return message;
    }

    public boolean isStatus() {
        return status;
    }

    public Setting getSetting() {
        return setting;
    }

    public static class Setting {

        @SerializedName("isAppActive")
        private boolean isAppActive;

        @SerializedName("callCharge")
        private int callCharge;

        @SerializedName("maxSecondForVideo")
        private int maxSecondForVideo;

        @SerializedName("googlePlayEmail")
        private String googlePlayEmail;

        @SerializedName("minRcoinForCashOut")
        private int minRcoinForCashOut;

        @SerializedName("stripeSwitch")
        private boolean stripeSwitch;

        @SerializedName("loginBonus")
        private int loginBonus;

        @SerializedName("privacyPolicyLink")
        private String privacyPolicyLink;

        @SerializedName("agoraKey")
        private String agoraKey;

        @SerializedName("rCoinForDiamond")
        private double rCoinForDiamond;

        @SerializedName("agoraCertificate")
        private String agoraCertificate;

        @SerializedName("googlePlaySwitch")
        private boolean googlePlaySwitch;

        @SerializedName("freeDiamondForAd")
        private int freeDiamondForAd;

        @SerializedName("privacyPolicyText")
        private String privacyPolicyText;

        @SerializedName("googlePlayKey")
        private String googlePlayKey;

        @SerializedName("referralBonus")
        private int referralBonus;

        @SerializedName("stripeSecretKey")
        private String stripeSecretKey;

        @SerializedName("stripePublishableKey")
        private String stripePublishableKey;

        @SerializedName("maxAdPerDay")
        private int maxAdPerDay;

        @SerializedName("chatCharge")
        private int chatCharge;

        @SerializedName("_id")
        private String id;

        @SerializedName("rCoinForCashOut")
        private int rCoinForCaseOut;

        @SerializedName("paymentGateway")
        private List<String> paymentGateway;

        @SerializedName("version")
        private int version;

        @SerializedName("locationApiKey")
        private String locationApiKey;


        @SerializedName("game")
        private List<Game> game;

        @SerializedName("currency")
        private Currency currency;

        public String getLocationApiKey() {
            return locationApiKey;
        }

        public int getFemaleCallCharge() {
            return femaleCallCharge;
        }

        public int getMaleCallCharge() {
            return maleCallCharge;
        }

        @SerializedName("femaleCallCharge")
        private int femaleCallCharge;

        @SerializedName("maleCallCharge")
        private int maleCallCharge;

        @SerializedName("bothRandomCallRate")
        private int bothRandomCallRate;

        @SerializedName("maleRandomCallRate")
        private int maleRandomCallRate;

        @SerializedName("femaleRandomCallRate")
        private int femaleRandomCallRate;

        public int getBothRandomCallRate() {
            return bothRandomCallRate;
        }

        public int getMaleRandomCallRate() {
            return maleRandomCallRate;
        }

        public int getFemaleRandomCallRate() {
            return femaleRandomCallRate;
        }

        public boolean isIsAppActive() {
            return isAppActive;
        }
        public List<Game> getGame() {
            return game;
        }

        public Currency getCurrency() {
            return currency;
        }

        public int getCallCharge() {
            return callCharge;
        }

        public int getMaxSecondForVideo() {
            return maxSecondForVideo;
        }

        public String getGooglePlayEmail() {
            return googlePlayEmail;
        }

        public int getMinRcoinForCashOut() {
            return minRcoinForCashOut;
        }

        public boolean isStripeSwitch() {
            return stripeSwitch;
        }

        public int getLoginBonus() {
            return loginBonus;
        }


        public String getPrivacyPolicyLink() {
            return privacyPolicyLink;
        }

        public String getAgoraKey() {
            return agoraKey;
        }

        public double getRCoinForDiamond() {
            return rCoinForDiamond;
        }

        public String getAgoraCertificate() {
            return agoraCertificate;
        }

        public boolean isGooglePlaySwitch() {
            return googlePlaySwitch;
        }

        public int getFreeDiamondForAd() {
            return freeDiamondForAd;
        }

        public String getPrivacyPolicyText() {
            return privacyPolicyText;
        }


        public String getGooglePlayKey() {
            return googlePlayKey;
        }

        public int getReferralBonus() {
            return referralBonus;
        }

        public String getStripeSecretKey() {
            return stripeSecretKey;
        }

        public String getStripePublishableKey() {
            return stripePublishableKey;
        }

        public int getMaxAdPerDay() {
            return maxAdPerDay;
        }

        public int getChatCharge() {
            return chatCharge;
        }

        public String getId() {
            return id;
        }

        public int getRCoinForCaseOut() {
            return rCoinForCaseOut;
        }

        public List<String> getPaymentGateway() {
            return paymentGateway;
        }

        public int getLetestVersonCode() {
            return version;
        }
    }

    public static class Game {

        @SerializedName("name")
        private String name;
        @SerializedName("link")
        private String link;
        @SerializedName("_id")
        private String id;
        @SerializedName("createdAt")
        private String createdAt;
        @SerializedName("updatedAt")
        private String updatedAt;
        @SerializedName("image")
        private String image;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }
    }

    public static class Currency{

        @SerializedName("symbol")
        private String symbol;

        @SerializedName("isDefault")
        private boolean isDefault;

        @SerializedName("countryCode")
        private String countryCode;

        @SerializedName("name")
        private String name;

        @SerializedName("currencyCode")
        private String currencyCode;

        public String getSymbol(){
            return symbol;
        }

        public boolean isIsDefault(){
            return isDefault;
        }

        public String getCountryCode(){
            return countryCode;
        }

        public String getName(){
            return name;
        }

        public String getCurrencyCode(){
            return currencyCode;
        }
    }
}
