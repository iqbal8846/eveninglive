package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class RoomRankingRoot {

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
        @SerializedName("room")
        Room room;

        public int getRank() {
            return rank;
        }

        public int getTotal() {
            return total;
        }

        public String getFrame() {
            return frame;
        }

        public Room getRoom() {
            return room;
        }
    }

    public static class Room {
        @SerializedName("name")
        String name;
        @SerializedName("image")
        String image;

        @SerializedName("rCoin")
        Double rCoin;

        public String getName() {
            return name;
        }

        public String getImage() {
            return image;
        }

        public Double getrCoin() {
            return rCoin;
        }
    }
}
