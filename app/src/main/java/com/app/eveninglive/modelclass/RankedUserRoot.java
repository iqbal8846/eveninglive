package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RankedUserRoot {

    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    @SerializedName("rankedUser")
    private List<RankedUser> rankedUser;

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<RankedUser> getRankedUser() {
        return rankedUser;
    }

    public static class RankedUser {
        @SerializedName("totalDiamonds")
        private long totalDiamonds;

        @SerializedName("rank")
        private int rank;

        @SerializedName("user")
        private User user;

        public long getTotalDiamonds() {
            return totalDiamonds;
        }

        public void setTotalDiamonds(long totalDiamonds) {
            this.totalDiamonds = totalDiamonds;
        }

        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }
    }

    public static class User {
        @SerializedName("id")
        private String id;

        @SerializedName("uniqueId")
        private String uniqueId;

        @SerializedName("name")
        private String name;

        @SerializedName("image")
        private String image;

        @SerializedName("activeSvipId")
        private String activeSvipId;

        @SerializedName("gender")
        private String gender;

        @SerializedName("level")
        private Level level;

        @SerializedName("avatarFrameImage")
        private String avatarFrameImage;

        @SerializedName("avatarFrame")
        private String avatarFrame;

        public String getAvatarFrameImage() {
            if (avatarFrameImage != null && !avatarFrameImage.isEmpty()) return avatarFrameImage;
            return avatarFrame;
        }

        public void setAvatarFrameImage(String avatarFrameImage) {
            this.avatarFrameImage = avatarFrameImage;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getUniqueId() {
            return uniqueId;
        }

        public void setUniqueId(String uniqueId) {
            this.uniqueId = uniqueId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getActiveSvipId() {
            return activeSvipId;
        }

        public void setActiveSvipId(String activeSvipId) {
            this.activeSvipId = activeSvipId;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public Level getLevel() {
            return level;
        }

        public void setLevel(Level level) {
            this.level = level;
        }
    }

    public static class Level {
        @SerializedName("name")
        private String name;

        @SerializedName("image")
        private String image;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }
    }
}
