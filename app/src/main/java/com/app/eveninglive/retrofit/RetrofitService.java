package com.app.eveninglive.retrofit;

import com.app.eveninglive.modelclass.CharmRankingRoot;
import com.app.eveninglive.modelclass.LiveStreamRoot;
import com.app.eveninglive.audioLive.ThemeRoot;
import com.app.eveninglive.dummyModels.CreateUserStripe;
import com.app.eveninglive.modelclass.AdsRoot;
import com.app.eveninglive.modelclass.BannerRoot;
import com.app.eveninglive.modelclass.BlockUnblockRoot;
import com.app.eveninglive.modelclass.BlockedUserListRoot;
import com.app.eveninglive.modelclass.CallRequestRoot;
import com.app.eveninglive.modelclass.ChatListRoot;
import com.app.eveninglive.modelclass.ChatTopicRoot;
import com.app.eveninglive.modelclass.ChatUserListRoot;
import com.app.eveninglive.modelclass.CoinRecordRoot;
import com.app.eveninglive.modelclass.CoinSellerDataRoot;
import com.app.eveninglive.modelclass.CoinSellerHistoryRoot;
import com.app.eveninglive.modelclass.CoinSellerRoot;
import com.app.eveninglive.modelclass.ComplainRoot;
import com.app.eveninglive.modelclass.DiamondPlanRoot;
import com.app.eveninglive.modelclass.FollowUnfollowResponse;
import com.app.eveninglive.modelclass.GiftCategoryRoot;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.GuestUsersListRoot;
import com.app.eveninglive.modelclass.HeshtagsRoot;
import com.app.eveninglive.modelclass.HistoryListRoot;
import com.app.eveninglive.modelclass.IpAddressRoot_e;
import com.app.eveninglive.modelclass.LevelRoot;
import com.app.eveninglive.modelclass.LiveSummaryRoot;
import com.app.eveninglive.modelclass.MyRecordTopDataRoot;
import com.app.eveninglive.modelclass.PostCommentRoot;
import com.app.eveninglive.modelclass.PostRoot;
import com.app.eveninglive.modelclass.ReactionRoot;
import com.app.eveninglive.modelclass.RecordRoot;
import com.app.eveninglive.modelclass.ReedemListRoot;
import com.app.eveninglive.modelclass.ReliteRoot;
import com.app.eveninglive.modelclass.RestResponse;
import com.app.eveninglive.modelclass.RoomRankingRoot;
import com.app.eveninglive.modelclass.RoomUserRankingRoot;
import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.app.eveninglive.modelclass.SearchLocationRoot;
import com.app.eveninglive.modelclass.SettingRoot;
import com.app.eveninglive.modelclass.SongRoot;
import com.app.eveninglive.modelclass.StickerRoot;
import com.app.eveninglive.modelclass.StripePaymentRoot2_e;
import com.app.eveninglive.modelclass.SvgaListRoot;
import com.app.eveninglive.modelclass.UpdateLiveTime;
import com.app.eveninglive.modelclass.UploadImageRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.modelclass.VipPlanRoot;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.google.gson.JsonObject;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RetrofitService {

//    @GET("json")
    @GET("/json/{ip}")
    Call<IpAddressRoot_e> getIp(@Path("ip") String ip);

    @GET("/setting")
    Call<SettingRoot> getSettings();

    @POST("/user/loginSignup")
    Call<UserRoot> createUser(@Body JsonObject jsonObject);

    @GET("/user/profile")
    Call<UserRoot> getUser(@Query("userId") String type);

    @POST("/history/income/seeAd")
    Call<UserRoot> addDiamondFromAds(@Body JsonObject jsonObject);


    @POST("/user/getUser")
    Call<GuestProfileRoot> getGuestUser(@Body JsonObject jsonObject);

    @Multipart
    @POST("/user/update")
    Call<UserRoot> updateUser(@PartMap Map<String, RequestBody> partMap,
                              @Part MultipartBody.Part requestBody, @Part MultipartBody.Part coverImage);

    @POST("/follow")
    Call<RestResponse> followUser(@Body JsonObject jsonObject);

    @POST("/unFollow")
    Call<RestResponse> unFollowUser(@Body JsonObject jsonObject);


    @POST("/follower/followUnfollow")
    Call<FollowUnfollowResponse> toggleFollowUnfollow(@Body JsonObject jsonObject);


    @GET("/banner")
    Call<BannerRoot> getBanner(@Query("type") String type);

    @POST("/user/checkUsername")
    Call<RestResponse> checkUserName(@Query("username") String username, @Query("userId") String userId);

    @POST("/follower/followerList")
    Call<GuestUsersListRoot> getFollowrsList(@Body JsonObject jsonObject);

    @POST("/follower/followingList")
    Call<GuestUsersListRoot> getFollowingList(@Body JsonObject jsonObject);


    @POST("/user/user/search")
    Call<GuestUsersListRoot> searchUser(@Body JsonObject jsonObject);

    @GET("/coinPlan")
    Call<DiamondPlanRoot> getDiamondsPlan();


    @GET("/vipPlan")
    Call<VipPlanRoot> getVipPlan();


    @GET("/v1/forward")
    Call<SearchLocationRoot> searchLocation(@Query("access_key") String key, @Query("query") String value);

    @GET("/hashtag")
    Call<HeshtagsRoot> searchHashtag(@Query("value") String keyword);

    @Multipart
    @POST("/post/uploadPost")
    Call<RestResponse> uploadPost(@PartMap Map<String, RequestBody> partMap,
                                  @Part MultipartBody.Part requestBody
    );

    @Multipart
    @POST("/video/uploadRelite")
    Call<RestResponse> uploadRelite(@PartMap Map<String, RequestBody> partMap,
                                    @Part MultipartBody.Part requestBody1,
                                    @Part MultipartBody.Part requestBody2,
                                    @Part MultipartBody.Part requestBody3
    );

    @GET("/song")
    Call<SongRoot> getSongs();

    @GET("/post/getPopularLatestPost")
    Call<PostRoot> getPostList(@Query("userId") String uId, @Query("type") String type,
                               @Query("start") int start, @Query("limit") int limit);

    @GET("/post/user")
    Call<PostRoot> getUserPostList(@Query("userId") String uId,
                                   @Query("start") int start, @Query("limit") int limit);

    @GET("/post/getFollowingPost")
    Call<PostRoot> getFollowingPost(@Query("userId") String uId, @Query("type") String type,
                                    @Query("start") int start, @Query("limit") int limit);


    @GET("/video/getRelite")
    Call<ReliteRoot> getRelites(@Query("userId") String uId, @Query("type") String type,
                                @Query("start") int start, @Query("limit") int limit);


    @GET("/favorite/likeUnlike")
    Call<RestResponse> toggleLikePost(@Query("userId") String userId, @Query("postId") String postId);

    @GET("/favorite/likeUnlike")
    Call<RestResponse> toggleLikeReel(@Query("userId") String userId, @Query("videoId") String videoId);

    @GET("/comment")
    Call<PostCommentRoot> getPostCommentList(@Query("userId") String uId, @Query("postId") String postId,
                                             @Query("start") int start, @Query("limit") int limit);

    @GET("/favorite")
    Call<PostCommentRoot> getPostLikeList(@Query("userId") String uId, @Query("postId") String postId,
                                          @Query("start") int start, @Query("limit") int limit);

    @GET("/comment")
    Call<PostCommentRoot> getReliteCommentList(@Query("userId") String uId, @Query("videoId") String postId,
                                               @Query("start") int start, @Query("limit") int limit);

    @GET("/likes")
    Call<PostCommentRoot> getReliteLikeList(@Query("userId") String uId, @Query("videoId") String postId,
                                            @Query("start") int start, @Query("limit") int limit);

    @POST("/comment")
    Call<RestResponse> addComment(@Body JsonObject jsonObject);

    @PATCH("liveUser/live")
    Call<LiveStreamRoot> makelivestreamUser(@Body JsonObject jsonObject);

    @PATCH("liveUser/live")
    Call<com.app.eveninglive.audioLive.LiveStreamRoot> makeliveUser();

    @Multipart
    @PATCH("liveUser/live")
    Call<com.app.eveninglive.audioLive.LiveStreamRoot> makeLiveUser(@PartMap Map<String, RequestBody> partMap,
                                                                 @Part MultipartBody.Part requestBody);

    @GET("/liveUser")
    Call<PkAudioLiveUserRoot> getLiveUsersList(@Query("userId") String uId, @Query("type") String type, @Query("keyword") String keyword, @Query("start") int start, @Query("limit") int limit);

    @GET("/liveUser/fakeLiveUser")
    Call<PkAudioLiveUserRoot> getFakeLiveList(@Query("start") int start, @Query("limit") int limit);

    /*   @GET("/liveUser")     //old method
       Call<NormalLiveUserRoot> getLiveUsersList(@Query("userId") String uId, @Query("type") String type);*/
    @GET("/getStreamingSummary")
    Call<LiveSummaryRoot> getLiveSummary(@Query("liveStreamingId") String liveStreamingId);


    @Multipart
    @POST("/complain")
    Call<RestResponse> addSupport(
            @PartMap Map<String, RequestBody> partMap,
            @Part MultipartBody.Part requestBody);

    @GET("/complain/userList")
    Call<ComplainRoot> getComplains(@Query("userId") String userid);


    @POST("/redeem")
    Call<RestResponse> cashOutDiamonds(@Body JsonObject jsonObject);


    @POST("/history/convertRcoinToDiamond")
    Call<UserRoot> convertRcoinToDiamond(@Body JsonObject jsonObject);

    @GET("/redeem/user")
    Call<ReedemListRoot> getReedemHistotry(@Query("userId") String userid);

    @POST("/user/addReferralCode")
    Call<UserRoot> reedemReferalCode(@Body JsonObject jsonObject);

    @GET("/giftCategory")
    Call<GiftCategoryRoot> getGiftCategory();

    @GET("/gift/{cId}")
    Call<GiftRoot> getGiftsByCategory(@Path("cId") String categoryId, @Query("userId") String userId);

    @POST("/coinPlan/purchase/googlePlay")
    Call<UserRoot> callPurchaseApiGooglePayDiamond(@Body JsonObject jsonObject);

    @POST("/vipPlan/purchase/googlePlay")
    Call<UserRoot> callVIPPurchaseApiGooglePayDiamond(@Body JsonObject jsonObject);

    @POST("/vipPlan/purchase/googlePlay")
    Call<UserRoot> callPurchaseApiGooglePayVip(@Body JsonObject jsonObject);


    @POST("/coinPlan/purchase/stripe")
    Call<StripePaymentRoot2_e> setStripeDiamonds(@Body JsonObject jsonObject);

    @POST("/coinPlan/purchase/stripe")
    Call<UserRoot> purchsePlanStripeDiamons(@Body JsonObject jsonObject);

    @POST("/vipPlan/purchase/stripe")
    Call<StripePaymentRoot2_e> setStripeVip(@Body JsonObject jsonObject);

    @POST("/vipPlan/purchase/stripe")
    Call<UserRoot> purchsePlanStripeVip(@Body JsonObject jsonObject);


    @GET("/history/diamondRcoinTotal")
    Call<CoinRecordRoot> getCoinRecord(@Query("userId") String userId,
                                       @Query("startDate") String startDate,
                                       @Query("endDate") String endDate);


    @GET("/history/diamondRcoinHistory")
    Call<HistoryListRoot> getCoinHostory(@Query("userId") String userId,
                                         @Query("startDate") String startDate,
                                         @Query("endDate") String endDate,
                                         @Query("type") String type,
                                         @Query("start") int start, @Query("limit") int limit);

    @POST("/chatTopic/createRoom")
    Call<ChatTopicRoot> createChatRoom(@Body JsonObject jsonObject);

    @GET("/chat/getOldChat")
    Call<ChatListRoot> getOldChats(@Query("topicId") String chatRoomId,
                                   @Query("start") int start, @Query("limit") int limit);

    @GET("/chatTopic/chatList")
    Call<ChatUserListRoot> getChatUserList(@Query("userId") String userId,
                                           @Query("start") int start, @Query("limit") int limit);

    @Multipart
    @POST("/chat/uploadImage")
    Call<UploadImageRoot> uploadChatImage(
            @PartMap Map<String, RequestBody> partMap,
            @Part MultipartBody.Part requestBody);

    @DELETE("/chat/deleteMessage")
    Call<RestResponse> deleteChat(@Query("chatId") String chatId);

    @DELETE("/comment")
    Call<RestResponse> deleteComment(@Query("commentId") String chatId);

    @POST("/user/online")
    Call<RestResponse> makeOnlineUser(@Body JsonObject jsonObject);

    @POST("/history/call")
    Call<CallRequestRoot> makeCallRequest(@Body JsonObject jsonObject);

    @POST("/notification")
    Call<UserRoot> changeUserNotificationSetting(@Body JsonObject jsonObject);

    @GET("/user/random")
    Call<GuestProfileRoot> getRandomUser(@Query("userId") String userId);

    @POST("/report")
    Call<RestResponse> reportThisUser(@Body JsonObject jsonObject);

    @GET("/sticker")
    Call<StickerRoot> getStickers();

    @GET("/level/list")
    Call<LevelRoot> getLevels(@Query("page") int page, @Query("limit") int limit);

    @GET("/level")
    Call<LevelRoot> getLevelsPaged(@Query("page") int page, @Query("limit") int limit);

    @GET("/advertisement")
    Call<AdsRoot> getAds();

    @DELETE("/post/deletePost")
    Call<RestResponse> deletePost(@Query("postId") String postId);

    @DELETE("/video/deleteRelite")
    Call<RestResponse> deleteRelite(@Query("videoId") String videoId);

    @GET("/theme/get")
    Call<ThemeRoot> getTheme(@Query("userId") String userId);

    @GET("/liveUser/getTime")
    Call<UpdateLiveTime> updateLiveTime(@Query("liveUserId") String liveUserId, @Query("liveStreamingId") String liveStreamingId);

    @GET("/coinSeller")
    Call<CoinSellerRoot> getCoinSellerList(@Query("userId") String userId);


    @POST("/history/live")
    Call<RecordRoot> getMyRecord(@Body JsonObject jsonObject);

    @POST("/history/liveAnalytic")
    Call<MyRecordTopDataRoot> getMyRecordTopData(@Body JsonObject jsonObject);

    @GET("/svga/get")
    Call<SvgaListRoot> getSvgaList(@Query("userId") String userId, @Query("type") String type, @Query("start") int start, @Query("limit") int limit);

    @POST("svga/purchase")
    Call<UserRoot> purchaseSvga(@Query("type") String type, @Body JsonObject jsonObject);

    @POST("svga/select")
    Call<UserRoot> selectSvga(@Body JsonObject jsonObject);

    @GET("/history/sendGiftFakeHost")
    Call<UserRoot> getCoin(@Query("senderUserId") String senderUserId, @Query("coin") int coin, @Query("receiverUserId") String receiverUserId, @Query("type") String type);

    @POST("/coinPlan/stripe/createCustomer")
    Call<CreateUserStripe> getStripeCustomer(@Body JsonObject jsonObject);

    @GET("/user/checkPlan")
    Call<RestResponse> checkUserPlan(@Query("userId") String userId);

    @GET("/coinSeller/getCoinSellerUser")
    Call<CoinSellerDataRoot> getMyCoinSellerData(@Query("userId") String userId);

    @PATCH("/coinSeller/coinByCoinSeller")
    Call<CoinSellerDataRoot> sendCoinToUser(@Body JsonObject jsonObject);

    @GET("/coinSellerHistory/historyOfCoinSellerToUser")
    Call<CoinSellerHistoryRoot> getTopupHistory(@Query("userId") String key);

    @Multipart
    @POST("/hostRequest/createRequest")
    Call<RestResponse> addHostRequest(@PartMap Map<String, RequestBody> partMap, @Part MultipartBody.Part requestBody);

    @GET("/reaction/getReaction")
    Call<ReactionRoot> getReactions();

    @Multipart
    @PATCH("/liveUser/updateRoomImage")
    Call<RestResponse> updateRoomImage(@PartMap Map<String, RequestBody> partMap,
                                       @Part MultipartBody.Part requestBody);

    @GET("liveUser/checkLive")
    Call<com.app.eveninglive.audioLive.LiveStreamRoot> checkUserLiveOrNot(@Query("userId") String userId);

    @PATCH("/liveUser/updatePrivateCode")
    Call<RestResponse> updatePasscode(@Query("privateCode") String privateCode,
                                      @Query("liveUserId") String liveUserId);

    @DELETE("/liveUser/terminateAudioSession")
    Call<RestResponse> deleteRoom(@Query("userId") String userId);


    @GET("hostLiveHistory/hostLive")
    Call<RestResponse> getHostApi(@Query("hostId") String hostId,
                                  @Query("liveType") String liveType,
                                  @Query("date") String date);


    @PATCH("/liveuser/broadcastAlertSound")
    Call<RestResponse> getNotification(@Query("userId") String userId);

    @DELETE("chatTopic/deleteAllChatsAndTopics")
    Call<RestResponse> deleteAllChat(@Query("userId") String userId);

    @POST("block/blockOrUnblockUser")
    Call<BlockUnblockRoot> BlockUser(@Query("userId") String userId,
                                     @Query("toUserId") String toUserId);

    @GET("/block/getBlockedUsers")
    Call<BlockedUserListRoot> getBlockUser(@Query("userId") String userId);

    @GET("/svip/get")
    Call<SVipPlanRoot> getSVipList(@Query("userId") String uId);

    @POST("/svip/purchase")
    Call<SVipPlanRoot> svipPurchase(@Body JsonObject jsonObject);

    @POST("/svip/select")
    Call<SVipPlanRoot> svipSelect(@Body JsonObject jsonObject);
//    @Query("userId") String userId,
//                                     @Query("Id") String toUserId);
    @DELETE("/user/delete-account")
    Call<RestResponse> deleteAccount(@Query("userId") String userId);

    @GET("/ranking/room-ranking")
    Call<RoomRankingRoot> getRoomRanking(@Query("type") String type);
    @GET("/ranking/gift_charm_ranking")
    Call<CharmRankingRoot> getCharmRanking(@Query("type") String type, @Query("role") String role, @Query("userId") String userId);

    @POST("/user/uploadTags")
    Call<GuestProfileRoot> uploadTags(@Body JsonObject jsonObject);

    @POST("/user/uploadBadges")
    Call<GuestProfileRoot> getBadges(@Body JsonObject jsonObject);

    @GET("liveUser/{roomId}/top-users")
    Call<RoomUserRankingRoot> getRoomUserRanking(@Path("roomId") String roomId, @Query("key") String key);

}
