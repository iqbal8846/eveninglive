package com.app.eveninglive.modelclass;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GuestProfileRoot {

    @SerializedName("message")
    private String message;

    @SerializedName("user")
    private User user;

    @SerializedName("status")
    private boolean status;

    @SerializedName("data")
    private List<UploadTag> data;

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    public boolean isStatus() {
        return status;
    }

    public List<UploadTag> getData() {
        return data;
    }

    public void setData(List<UploadTag> data) {
        this.data = data;
    }

    public static class User {
        @SerializedName("image")
        private String image;

        public String getCoverImage() {
            return coverImage;
        }

        @SerializedName("coverImage")
        private String coverImage;
        @SerializedName("country")
        private String country;
        @SerializedName("gender")
        private String gender;
        @SerializedName("level")
        private Level level;
        @SerializedName("bio")
        private String bio;
        @SerializedName("video")
        private int video;
        @SerializedName("userId")
        private String userId;
        @SerializedName("isVIP")
        private boolean isVIP;
        @SerializedName("isFollow")
        private boolean isFollow;

        @SerializedName("isBlock")
        private boolean isBlock;

        public boolean isBlock() {
            return isBlock;
        }

        public void setBlock(boolean block) {
            isBlock = block;
        }

        @SerializedName("isFake")
        private boolean isFake;
        @SerializedName("followers")
        private int followers;
        @SerializedName("post")
        private int post;
        @SerializedName("following")
        private int following;
        @SerializedName("name")
        private String name;



        @SerializedName("link")
        private String link;
        @SerializedName("_id")
        private String id;
        @SerializedName("age")
        private int age;
        @SerializedName("username")
        private String username;

        @SerializedName("uniqueId")
        private String uniqueId;
        @SerializedName("avatarFrameImage")
        private String avatarFrameImage;

        @SerializedName("isHost")
        private boolean isHost;


        @SerializedName("isAgency")
        private boolean isAgency;

        @SerializedName("isCoinSeller")
        private boolean isCoinSeller;

        @SerializedName("svip")
        private SVipPlanRoot.SVipPlanItem sVipPlanItem;

        @SerializedName("svipPlan")
        private SVipPlanRoot.SVipPlanItem svipPlan;

        @SerializedName("activeSvip")
        private String activeSvipId;

        @SerializedName("sVip")
        private SVipPlanRoot.SVipPlanItem sVip;

        @SerializedName("vipPlan")
        private SVipPlanRoot.SVipPlanItem userVipPlan;

        @SerializedName("isSvip")
        private boolean isSvip;

        @SerializedName("liveJoinSvga")
        private UserRoot.User.LiveJoinSvga liveJoinSvga;

        public UserRoot.User.LiveJoinSvga getLiveJoinSvga() {
            return liveJoinSvga;
        }

        public boolean isSvip() {
            return isSvip || (activeSvipId != null && !activeSvipId.isEmpty());
        }

        public SVipPlanRoot.SVipPlanItem getSvipItem(){
            if (sVipPlanItem != null) return sVipPlanItem;
            if (svipPlan != null) return svipPlan;
            if (sVip != null) return sVip;
            return userVipPlan;
        }

        public String getActiveSvipId() {
            return activeSvipId;
        }

        public boolean isCoinSeller() {
            return isCoinSeller;
        }

        public boolean isHost() {
            return isHost;
        }


        public boolean isAgency() {
            return isAgency;
        }

        public String getAvatarFrameImage() {
            return avatarFrameImage;
        }

        public void setAvatarFrameImage(String avatarFrameImage) {
            this.avatarFrameImage = avatarFrameImage;
        }

        public boolean isFake() {
            return isFake;
        }
        public String getLink() {
            return link;
        }
        public String getUniqueId() {
            return uniqueId;
        }

        public boolean isVIP() {
            return isVIP;
        }

        public void setVIP(boolean VIP) {
            isVIP = VIP;
        }

        public boolean isFollow() {
            return isFollow;
        }

        public void setFollow(boolean follow) {
            isFollow = follow;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }


        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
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

        public String getBio() {
            return bio;
        }

        public void setBio(String bio) {
            this.bio = bio;
        }

        public int getVideo() {
            return video;
        }

        public void setVideo(int video) {
            this.video = video;
        }

        public String getUserId() {
            if (userId == null || userId.isEmpty()) {
                return id;
            }
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public boolean isIsVIP() {
            return isVIP;
        }

        public boolean isIsFollow() {
            return isFollow;
        }

        public int getFollowers() {
            return followers;
        }

        public void setFollowers(int followers) {
            this.followers = followers;
        }

        public int getPost() {
            return post;
        }

        public void setPost(int post) {
            this.post = post;
        }

        public int getFollowing() {
            return following;
        }

        public void setFollowing(int following) {
            this.following = following;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        @SerializedName("uploadTags")
        private List<UploadTag> uploadTags;

        public List<UploadTag> getUploadTags() {
            return uploadTags;
        }

        @SerializedName("rankedUser")
        private RankedUser rankedUser;

        public RankedUser getRankedUser() {
            return rankedUser;
        }
    }

    public static class RankedUser {
        @SerializedName("today")
        private List<RankItem> today;
        @SerializedName("weekly")
        private List<RankItem> weekly;
        @SerializedName("overAll")
        private List<RankItem> overAll;

        public List<RankItem> getToday() { return today; }
        public List<RankItem> getWeekly() { return weekly; }
        public List<RankItem> getOverAll() { return overAll; }
    }

    public static class RankItem {
        @SerializedName("totalDiamonds")
        private long totalDiamonds;
        @SerializedName("rank")
        private int rank;
        @SerializedName("user")
        private User user;

        public long getTotalDiamonds() { return totalDiamonds; }
        public int getRank() { return rank; }
        public User getUser() { return user; }

        public void setTotalDiamonds(long totalDiamonds) { this.totalDiamonds = totalDiamonds; }
        public void setRank(int rank) { this.rank = rank; }
        public void setUser(User user) { this.user = user; }
    }

    public static class UploadTag {
        @SerializedName("_id")
        private String id;

        @SerializedName("name")
        private String name;

        @SerializedName("frame")
        private String frame;

        @SerializedName("type")
        private String type;

        @SerializedName("text")
        private String text;

        public String getId() { return id; }
        public String getName() { return name; }
        public String getFrame() { return frame; }
        public String getType() { return type; }
        public String getText() { return text; }
    }

    public static class Level {

        @SerializedName("image")
        private String image;

        @SerializedName("createdAt")
        private String createdAt;

        @SerializedName("name")
        private String name;

        @SerializedName("_id")
        private String id;

        @SerializedName("coin")
        private int coin;

        @SerializedName("updatedAt")
        private String updatedAt;

        public String getImage() {
            return image;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getName() {
            return name;
        }

        public String getId() {
            return id;
        }

        public int getCoin() {
            return coin;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setName(String name) { this.name = name; }
        public void setImage(String image) { this.image = image; }
    }
}
