package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RoomUserRankingRoot {

    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Data data;

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Data getData() {
        return data;
    }

    public static class Data {
        // Server returns "today" and "overAll" (matching GuestProfileRoot.RankedUser)
        @SerializedName("today")
        private List<GuestProfileRoot.RankItem> daily;
        @SerializedName("weekly")
        private List<GuestProfileRoot.RankItem> weekly;
        @SerializedName("overAll")
        private List<GuestProfileRoot.RankItem> monthly;

        public List<GuestProfileRoot.RankItem> getDaily() {
            return daily;
        }

        public List<GuestProfileRoot.RankItem> getWeekly() {
            return weekly;
        }

        public List<GuestProfileRoot.RankItem> getMonthly() {
            return monthly;
        }
    }
}
