package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class CharmRankingRoot {

    @SerializedName("top1")
     RoomRankingTop top1;
    @SerializedName("top2")
     RoomRankingTop top2;
    @SerializedName("top3")
     RoomRankingTop top3;

    @SerializedName("others")
    ArrayList<RoomRankingTop> others;
    @SerializedName("type")
     String type;

    @SerializedName("status")
    private boolean status;

    public String getType() {
        return type;
    }

    public RoomRankingTop getTop1() {
        return top1;
    }

    public RoomRankingTop getTop2() {
        return top2;
    }

    public RoomRankingTop getTop3() {
        return top3;
    }

    public ArrayList<RoomRankingTop> getOthers() {
        return others;
    }

    public boolean isStatus() {
        return status;
    }

    public static class RoomRankingTop {
        @SerializedName("rank")
         int rank;
        @SerializedName("total")
        int total;
        @SerializedName("frame")
         String frame;
        @SerializedName("user")
        UserRoot.User user;

        public int getRank() {
            return rank;
        }

        public int getTotal() {
            return total;
        }

        public String getFrame() {
            return frame;
        }

        public UserRoot.User getUser() {
            return user;
        }
    }

}
