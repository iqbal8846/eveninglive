package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.text.NumberFormat;
import java.util.Locale;

public class GiftCount {


    @SerializedName("id")
    private String id;

    @SerializedName("coins")
    private Long coins;

    public void setId(String id) {
        this.id = id;
    }

    public void setCoins(Long coins) {
        this.coins = coins;
    }

    public String getId() {
        return id;
    }

    public String getCoins() {
        String numberString = "";
        if (Math.abs(coins / 1000000) > 1) {
            numberString = (coins / 1000000) + "m";

        } else if (Math.abs(coins / 1000) > 1) {
            numberString = (coins / 1000) + "k";

        } else {
            numberString = coins.toString();

        }
//        NumberFormat formatter = NumberFormat.getNumberInstance(
//                Locale.US);

        return numberString; //formatter.format(coins);
    }


}
