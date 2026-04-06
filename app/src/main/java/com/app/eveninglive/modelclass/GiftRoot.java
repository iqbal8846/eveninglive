package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GiftRoot {

    @SerializedName("gifts")
    private List<GiftItem> gift;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private boolean status;

    public List<GiftItem> getGift() {
        return gift;
    }

    public String getMessage() {
        return message;
    }

    public boolean isStatus() {
        return status;
    }

    public static class GiftItem {

        @SerializedName("image")
        private String image;

        @SerializedName("createdAt")
        private String createdAt;

        @SerializedName("_id")
        private String id;

        @SerializedName("type")
        private int type;

        @SerializedName("category")
        private String category;

        public String getSvgaImage() {
            return svgaImage;
        }

        @SerializedName("svgaImage")
        private String svgaImage;

        @SerializedName("coin")
        private int coin;

        @SerializedName("name")
        private String name;

        public String getName() {
            return name;
        }

        @SerializedName("thumbnail")
        private String thumbnail;

        public String getThumbnail() {
            return thumbnail;
        }

        @SerializedName("receiverUserName")
        private List<String> receiverUserName;

        public List<String> getReceiverUserName() {
            return receiverUserName;

        }

        public void setReceiverUserName(List<String> receiverUserName) {
            this.receiverUserName = receiverUserName;
        }

        public void setName(String name) {
            this.name = name;
        }

        private int count;

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        @SerializedName("updatedAt")
        private String updatedAt;

        public String getImage() {
            return image;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getId() {
            return id;
        }

        public int getType() {
            return type;
        }

        public String getCategory() {
            return category;
        }

        public int getCoin() {
            return coin;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        @Override
        public String toString() {
            return "GiftItem{" +
                    "image='" + image + '\'' +
                    ", createdAt='" + createdAt + '\'' +
                    ", id='" + id + '\'' +
                    ", type=" + type +
                    ", category='" + category + '\'' +
                    ", coin=" + coin +
                    ", count=" + count +
                    ", updatedAt='" + updatedAt + '\'' +
                    '}';
        }
    }
}
