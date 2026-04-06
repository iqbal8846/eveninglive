package com.app.eveninglive.retrofit;

import android.content.Context;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.google.gson.Gson;

import com.app.eveninglive.SessionManager;
import com.app.eveninglive.modelclass.BlockUnblockRoot;
import com.app.eveninglive.modelclass.ChatTopicRoot;
import com.app.eveninglive.modelclass.FollowUnfollowResponse;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class UserApiCall {


    SessionManager sessionManager;
    private Context context;

    public UserApiCall(Context context) {
        this.context = context;
        sessionManager = new SessionManager(context);
    }

    public void getUser(OnUserApiListner onUserApiListner) {
        //Toast.makeText(context, "Fetching Profile Data...", Toast.LENGTH_SHORT).show();
        String userId = sessionManager.getUser() != null ? sessionManager.getUser().getId() : "null";
        Log.d("TAG", "getUser: Requesting profile for userId: " + userId);
        Call<UserRoot> call = RetrofitBuilder.create().getUser(userId);
        Log.d("TAG", "getUser: Full request URL: " + call.request().url().toString());
        call.enqueue(new Callback<UserRoot>() {
            @Override
            public void onResponse(Call<UserRoot> call, Response<UserRoot> response) {
                Log.d("TAG", "getUser onResponse: Code " + response.code());
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus()) {
                        if (response.body().getUser() != null) {
                            onUserApiListner.onUserGetted(response.body().getUser());
                        } else {
                            onUserApiListner.onUserStatusFailed("User data is null");
                        }
                    } else {
                        onUserApiListner.onUserStatusFailed(response.body().getMessage());
                    }
                } else {
                    onUserApiListner.onUserStatusFailed("Response code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<UserRoot> call, Throwable t) {
                Log.e("TAG", "getUser onFailure: " + t.getMessage());
                onUserApiListner.onUserStatusFailed("Network Failure: " + t.getMessage());
            }
        });
    }

    public void getGuestProfile(String guestId, OnGuestUserApiListner onGuestUserApiListner) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", sessionManager.getUser().getId());
        jsonObject.addProperty("profileUserId", guestId);
        Call<GuestProfileRoot> call = RetrofitBuilder.create().getGuestUser(jsonObject);
        call.enqueue(new Callback<GuestProfileRoot>() {
            @Override
            public void onResponse(Call<GuestProfileRoot> call, Response<GuestProfileRoot> response) {
                if (response.code() == 200) {
                    if (response.body().isStatus() && response.body().getUser() != null) {
                        onGuestUserApiListner.onUserGetted(response.body().getUser());
                    } else {
                        onGuestUserApiListner.onFailure();
                    }
                }
            }

            @Override
            public void onFailure(Call<GuestProfileRoot> call, Throwable t) {
                Log.e("TAG", "onFailure: " + t.getMessage());
            }
        });
    }

    public void getGuestProfileByUserName(String userName, OnGuestUserApiListner onGuestUserApiListner) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", sessionManager.getUser().getId());
        jsonObject.addProperty("username", userName);
        Call<GuestProfileRoot> call = RetrofitBuilder.create().getGuestUser(jsonObject);
        call.enqueue(new Callback<GuestProfileRoot>() {
            @Override
            public void onResponse(Call<GuestProfileRoot> call, Response<GuestProfileRoot> response) {
                if (response.code() == 200) {
                    if (response.body().isStatus() && response.body().getUser() != null) {
                        onGuestUserApiListner.onUserGetted(response.body().getUser());
                    } else {
                        onGuestUserApiListner.onFailure();
                    }
                }
            }

            @Override
            public void onFailure(Call<GuestProfileRoot> call, Throwable t) {
                Log.e("TAG", "onFailure: " + t.getMessage());
            }
        });
    }

    public void followUnfollowUser(boolean followNow, String guestId, String liveStreamingId, OnFollowUnfollowListner onFollowUnfollowListner) {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("fromUserId", sessionManager.getUser().getId());
        jsonObject.addProperty("toUserId", guestId);
        if (!liveStreamingId.isEmpty()) {
            jsonObject.addProperty("liveStreamingId", liveStreamingId);
        }
        Call<FollowUnfollowResponse> call = RetrofitBuilder.create().toggleFollowUnfollow(jsonObject);
        call.enqueue(new Callback<FollowUnfollowResponse>() {
            @Override
            public void onResponse(Call<FollowUnfollowResponse> call, Response<FollowUnfollowResponse> response) {
                if (response.code() == 200) {
                    if (response.body() != null) {
                        if (response.body().isStatus()) {
                            if (response.body().isFollow()) {
                                onFollowUnfollowListner.onFollowSuccess();
                            } else {
                                onFollowUnfollowListner.onUnfollowSuccess();
                            }
                        } else {
                            onFollowUnfollowListner.onFail();
                        }
                    }
                } else {
                    onFollowUnfollowListner.onFail();
                }
            }

            @Override
            public void onFailure(Call<FollowUnfollowResponse> call, Throwable t) {
                onFollowUnfollowListner.onFail();
            }
        });
    }


    public void blockUnblock(String guestId , OnBlockUnblockListner onBlockUnblockListner){
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId",sessionManager.getUser().getId());
        jsonObject.addProperty("toUserId",guestId);

        Call<BlockUnblockRoot> call = RetrofitBuilder.create().BlockUser(sessionManager.getUser().getId(),guestId);
        call.enqueue(new Callback<BlockUnblockRoot>() {
            @Override
            public void onResponse(Call<BlockUnblockRoot> call, Response<BlockUnblockRoot> response) {
                if (response.code() == 200) {
                    if (response.body() != null) {
                        if (response.body().isStatus()) {
                            if (response.body().isIsBlocked()) {
                                onBlockUnblockListner.onBlockSuccess();
                            } else {
                                onBlockUnblockListner.onUnblockSuccess();
                            }
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<BlockUnblockRoot> call, Throwable t) {

            }
        });
    }

    public void createChatTopic(String localId, String guestId, OnChatTopicCreateLister onChatTopicCreateLister) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("senderUserId", localId);
        jsonObject.addProperty("receiverUserId", guestId);
        Call<ChatTopicRoot> call = RetrofitBuilder.create().createChatRoom(jsonObject);
        call.enqueue(new Callback<ChatTopicRoot>() {
            @Override
            public void onResponse(Call<ChatTopicRoot> call, Response<ChatTopicRoot> response) {
                if (response.code() == 200) {
                    if (response.body().isStatus()) {
                        if (response.body().getChatTopic().getId() != null && !response.body().getChatTopic().getId().isEmpty()) {
                            onChatTopicCreateLister.onTopicCreatd(response.body().getChatTopic().getId());
                        } else {
                            onChatTopicCreateLister.onTopicCreatd("");
                        }
                    } else {
                        onChatTopicCreateLister.onTopicCreatd("");
                    }
                } else {
                    onChatTopicCreateLister.onTopicCreatd("");
                }
            }

            @Override
            public void onFailure(Call<ChatTopicRoot> call, Throwable t) {
                onChatTopicCreateLister.onTopicCreatd("");
            }
        });

    }

    public interface OnChatTopicCreateLister {
        void onTopicCreatd(String s);
    }

    public interface OnFollowUnfollowListner {
        void onFollowSuccess();

        void onUnfollowSuccess();

        void onFail();
    }

    public interface OnBlockUnblockListner {
        void onBlockSuccess();

        void onUnblockSuccess();

    }

    public interface OnUserApiListner {
        void onUserGetted(UserRoot.User user);

        void onUserStatusFailed(String message);
    }

    public interface OnGuestUserApiListner {
        void onUserGetted(GuestProfileRoot.User user);
        void onTagsGetted(java.util.List<GuestProfileRoot.UploadTag> tags);
        void onFailure();
    }

    public void getUserTags(String userId, OnGuestUserApiListner onGuestUserApiListner) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", sessionManager.getUser().getUniqueId());
        jsonObject.addProperty("profileUserId", userId);
        Log.d("UserApiCall", "getUserTags for profileUserId: " + userId + " by userId: " + sessionManager.getUser().getUniqueId());
        Call<GuestProfileRoot> call = RetrofitBuilder.create().uploadTags(jsonObject);
        Log.d("UserApiCall", "getUserTags Request URL: " + call.request().url().toString());
        Log.d("UserApiCall", "getUserTags Request Body: " + call.request().body().toString());
        call.enqueue(new Callback<GuestProfileRoot>() {
            @Override
            public void onResponse(Call<GuestProfileRoot> call, Response<GuestProfileRoot> response) {
                Log.d("UserApiCall", "getUserTags onResponse: " + response.code());
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus()) {
                        if (response.body().getData() != null && !response.body().getData().isEmpty()) {
                            Log.d("UserApiCall", "getUserTags: Found " + response.body().getData().size() + " tags");
                            onGuestUserApiListner.onTagsGetted(response.body().getData());
                        } else if (response.body().getUser() != null && response.body().getUser().getUploadTags() != null) {
                            Log.d("UserApiCall", "getUserTags: Found " + response.body().getUser().getUploadTags().size() + " tags in user object");
                            onGuestUserApiListner.onTagsGetted(response.body().getUser().getUploadTags());
                        } else {
                            Log.d("UserApiCall", "getUserTags: No tags found in data or user object");
                            onGuestUserApiListner.onTagsGetted(new java.util.ArrayList<>());
                        }
                    } else {
                        Log.e("UserApiCall", "getUserTags status false: " + response.body().getMessage());
                        onGuestUserApiListner.onFailure();
                    }
                } else {
                    // Try to get error response body
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorBody = "Error reading error body: " + e.getMessage();
                    }
                    Log.e("UserApiCall", "getUserTags failed or empty: " + (response.body() != null ? response.body().getMessage() : "null body") + " Error Response: " + errorBody);
                    onGuestUserApiListner.onFailure();
                }
            }

            @Override
            public void onFailure(Call<GuestProfileRoot> call, Throwable t) {
                Log.e("UserApiCall", "getUserTags onFailure ERROR: " + t.getMessage());
                t.printStackTrace();
                onGuestUserApiListner.onFailure();
            }
        });
    }

    public void getUserBadges(String userId, OnGuestUserApiListner onGuestUserApiListner) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", sessionManager.getUser().getUniqueId());
        jsonObject.addProperty("profileUserId", userId);
        Log.d("UserApiCall", "getUserBadges for profileUserId: " + userId + " by userId: " + sessionManager.getUser().getUniqueId());
        Call<GuestProfileRoot> call = RetrofitBuilder.create().getBadges(jsonObject);
        Log.d("UserApiCall", "getUserBadges Request URL: " + call.request().url().toString());
        Log.d("UserApiCall", "getUserBadges Request Body: " + call.request().body().toString());
        call.enqueue(new Callback<GuestProfileRoot>() {
            @Override
            public void onResponse(Call<GuestProfileRoot> call, Response<GuestProfileRoot> response) {
                Log.d("UserApiCall", "getUserBadges onResponse: " + response.code());
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus()) {
                        if (response.body().getData() != null && !response.body().getData().isEmpty()) {
                            Log.d("UserApiCall", "getUserBadges: Found " + response.body().getData().size() + " badges");
                            onGuestUserApiListner.onTagsGetted(response.body().getData());
                        } else if (response.body().getUser() != null && response.body().getUser().getUploadTags() != null) {
                            Log.d("UserApiCall", "getUserBadges: Found " + response.body().getUser().getUploadTags().size() + " badges in user object");
                            onGuestUserApiListner.onTagsGetted(response.body().getUser().getUploadTags());
                        } else {
                            Log.d("UserApiCall", "getUserBadges: No badges found in data or user object");
                            onGuestUserApiListner.onTagsGetted(new java.util.ArrayList<>());
                        }
                    } else {
                        Log.e("UserApiCall", "getUserBadges status false: " + response.body().getMessage());
                        onGuestUserApiListner.onFailure();
                    }
                } else {
                    // Try to get error response body
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorBody = "Error reading error body: " + e.getMessage();
                    }
                    Log.e("UserApiCall", "getUserBadges failed or empty: " + (response.body() != null ? response.body().getMessage() : "null body") + " Error Response: " + errorBody);
                    onGuestUserApiListner.onFailure();
                }
            }

            @Override
            public void onFailure(Call<GuestProfileRoot> call, Throwable t) {
                Log.e("UserApiCall", "getUserBadges onFailure ERROR: " + t.getMessage());
                t.printStackTrace();
                onGuestUserApiListner.onFailure();
            }
        });
    }
}
