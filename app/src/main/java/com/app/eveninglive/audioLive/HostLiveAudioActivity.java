package com.app.eveninglive.audioLive;

import static android.provider.MediaStore.MediaColumns.DATA;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.bottomsheets.BottomSheetRoomRanking;
import com.app.eveninglive.bottomsheets.BottomSheetRoomTools;
import com.app.eveninglive.modelclass.GiftCount;
import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.app.eveninglive.HostAPICall;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.adapter.GiftReceiveAdapter;
import com.app.eveninglive.agora.AgoraBaseActivity;
import com.app.eveninglive.agora.RtcStatsView;
import com.app.eveninglive.agora.stats.RemoteStatsData;
import com.app.eveninglive.agora.stats.StatsData;
import com.app.eveninglive.agora.token.RtcTokenBuilderSample;
import com.app.eveninglive.audioLive.reactions.BottomSheetReactions;
import com.app.eveninglive.audioLive.reactions.ReactionsViewModel;
import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomChangePasscode;
import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomName;
import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomSetting;
import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomWelcomeMsg;
import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomWheatMode;
import com.app.eveninglive.bottomsheets.BottomSheetBannedList;
import com.app.eveninglive.bottomsheets.UserProfileBottomSheet;
import com.app.eveninglive.bottomsheets.BottomSheetAudioPlayer;
import com.app.eveninglive.databinding.ActivityHostLiveAudioBinding;
import com.app.eveninglive.databinding.BottomSheetAudioroomSettingsBinding;
import com.app.eveninglive.databinding.BottomSheetOnlineProfileBinding;
import com.app.eveninglive.databinding.ItemSeatBinding;
import com.app.eveninglive.emoji.EmojiBottomsheetFragment;
import com.app.eveninglive.emoji.UserSelectableClass;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameCasino;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameList;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameTeenPatti;
import com.app.eveninglive.liveGame.dialog.DialogGame;
import com.app.eveninglive.liveStreamming.LiveSummaryActivity;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.LiveStramComment;
import com.app.eveninglive.modelclass.RestResponse;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.socket.AudioRoomHandler;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.socket.SocketConnectHandler;
import com.app.eveninglive.utils.FloatingButtonService;
import com.app.eveninglive.viewModel.EmojiSheetViewModel;
import com.app.eveninglive.viewModel.HostLiveViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import io.agora.rtc.Constants;
import io.agora.rtc.IRtcEngineEventHandler;
import io.socket.emitter.Emitter;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HostLiveAudioActivity extends AgoraBaseActivity {

    public static final String TAG = "hostliveactivity";
    private static final int REQUEST_CODE_PICK_IMAGE = 1001;
    private static final int REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE = 1002;
    private static final int REQUEST_CODE_CHOOSE_AUDIO = 1003;
    private boolean isAudioPlaying = false;
    private String currentAudioPath = "";
    private int currentAudioVolume = 50;
    public static int hostPosition = -1;
    ActivityHostLiveAudioBinding binding;
    SessionManager sessionManager;
    JSONArray jsonArray;
    JSONArray finalArray;
    SeatAdapter seatAdapter;
    boolean isspeak = false;
    GridLayoutManager gridLayoutManager;
    JSONArray blockedUsersList = new JSONArray();
    UserProfileBottomSheet userProfileBottomSheet;
    long animationDurationMillis;
    EmojiBottomsheetFragment emojiBottomsheetFragment;
    List<PkAudioLiveUserRoot.UsersItem.SeatItem> bookedSeatItemList = new ArrayList<>();
    List<GiftRoot.GiftItem> giftList = new ArrayList<>();
    GiftReceiveAdapter giftReceiveAdapter = new GiftReceiveAdapter();
    int uuid;
    int selfPosition = 0;
    private int userListPosition = 0;
    private HostLiveViewModel viewModel;
    private EmojiSheetViewModel giftViewModel;
    private PkAudioLiveUserRoot.UsersItem liveUser;

    private Queue<JSONObject> giftQueue = new LinkedList<>();
    private boolean isGiftDisplaying = false;
    private long timeStamp;
    private Queue<JSONObject> entryQueue = new LinkedList<>();
    private boolean isEntryEffectRunning = false;

    int finalCoin = 0;
    int updateCoin;
    int coin;
    HostAPICall hostAPICall;
    JSONArray blockUserList = new JSONArray();
    SocketConnectHandler socketConnectHandler = new SocketConnectHandler() {
        @Override
        public void onConnect() {
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().on("userJoined", userJoinedListner);
                MySocketManager.getInstance().getSocket().on("userLeft", userLeftListner);
            }
        }

        @Override
        public void onDisconnect() {

        }

        @Override
        public void onReconnecting() {

        }

        @Override
        public void onReconnected(Object[] args) {
            Log.d(TAG, "onReconnected: " + args[0].toString());
            JSONObject jsonObject = new JSONObject();
            try {
                String liveId = "";
                if (liveUser != null) {
                    liveId = liveUser.getLiveStreamingId();
                }
                
                if (liveId != null && !liveId.isEmpty()) {
                    jsonObject.put("liveStreamingId", liveId);
                    jsonObject.put("userId", sessionManager.getUser().getId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.LIVE_REJOIN, jsonObject);
                    }
                } else {
                    Log.e(TAG, "onReconnected: Cannot rejoin - liveStreamingId is null");
                }

                // Re-register listeners
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().on("userJoined", userJoinedListner);
                    MySocketManager.getInstance().getSocket().on("userLeft", userLeftListner);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    };

    private Emitter.Listener userJoinedListner = args -> {
        if (args.length > 0 && args[0] != null) {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    String userName = jsonObject.optString("userName", "User");

                    // Show join message
                    LiveStramComment joinComment = new LiveStramComment(userName + " joined the room", sessionManager.getUser(), true, (liveUser != null) ? liveUser.getLiveStreamingId() : "", "", "comment", "");
                    if (viewModel != null && viewModel.liveStramCommentAdapter != null) {
                        viewModel.liveStramCommentAdapter.addSingleComment(joinComment);
                        scrollAdapterLogic();
                    }

                    // Trigger entry effect with queue limit
                    if (entryQueue.size() < 20) {
                        entryQueue.add(jsonObject);
                        triggerNextEntryEffect();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            });
        }
    };

    private Emitter.Listener userLeftListner = args -> {
        // Handle user left if needed
    };
    private SVGAParser svgaParser;
    private long lastOnViewUpdateTime = 0;
    private static final long ON_VIEW_UPDATE_INTERVAL = 1000; // 1 second throttle
    private JSONArray pendingFinalArray = null;
    private PkAudioLiveUserRoot.UsersItem.SeatItem viewerListItem = null;
    private BottomSheetRoomRanking bottomSheetRoomRanking;

    private List<com.app.eveninglive.modelclass.RankedUserRoot.RankedUser> cachedRankedUsers = new java.util.ArrayList<>();

    AudioRoomHandler audioRoomHandler = new AudioRoomHandler() {


        @Override
        public void onTotalRoomcoins(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d(TAG, "run: ====host roomcoin " + args[0].toString());
                        binding.tvRcoins.setText(formatCoins(args[0].toString()));
                    }
                });
            }
        }

        @Override
        public void onUpdateReceiverCoins(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d(TAG, "run: =====watch roomcoin " + args[0].toString());
                        String data = args[0].toString();
                        try {
                            JSONObject jsonObject = new JSONObject(data);
                            String receiverId = jsonObject.optString("id");
                            long coins = (long) jsonObject.optDouble("coins", 0);

                            GiftCount giftCount = new GiftCount();
                            giftCount.setId(receiverId);
                            giftCount.setCoins(coins);

                            if (receiverId.equals(sessionManager.getUser().getId())) {
                                binding.tvLikes.setText(formatCoins(String.valueOf(coins)));
                            }
                            seatAdapter.addGift(receiverId, giftCount.getCoins());
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            }
        }

        @Override
        public void onRankedUser(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    try {
                        com.google.gson.Gson gson = new com.google.gson.Gson();
                        com.app.eveninglive.modelclass.RankedUserRoot rankedUserRoot = gson.fromJson(args[0].toString(), com.app.eveninglive.modelclass.RankedUserRoot.class);
                        Log.d(TAG, "onRankedUser: data received " + args[0].toString());
                        if (rankedUserRoot != null && rankedUserRoot.getRankedUser() != null) {
                            synchronized (cachedRankedUsers) {
                                cachedRankedUsers.clear();
                                cachedRankedUsers.addAll(rankedUserRoot.getRankedUser());
                            }
                            if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                                bottomSheetRoomRanking.updateListFromSocket(cachedRankedUsers);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        }

        @Override
        public void onAudioLiveHostRemove(Object[] args) {

        }

        @Override
        public void onHostEnter(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d(TAG, "run: =====enter host");
                    }
                });
            }
        }

        @Override
        public void onLiveEndByEnd(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {

                    removeRtcVideo(0, true);

                    JSONObject jsonObject = new JSONObject();
                    try {
                        jsonObject.put("liveRoom", liveUser.getLiveStreamingId());
                        jsonObject.put("liveHostRoom", sessionManager.getUser().getId());
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }

                    if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit("liveHostEnd", jsonObject);
                    PopupBuilder popupBuilder = new PopupBuilder(HostLiveAudioActivity.this);
                    popupBuilder.showLiveEndPopup(getString(R.string.your_live_session_end_by_admin_text), getString(R.string.dismiss), () -> {

                        startActivity(new Intent(HostLiveAudioActivity.this, LiveSummaryActivity.class).putExtra(Const.DATA, liveUser.getLiveStreamingId()));
                        finish();
                        Toast.makeText(HostLiveAudioActivity.this, R.string.end_live_video, Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "liveEndByEnd: liveEndByEnd" + args[0].toString());

                    });

                });
            }

        }

        @Override
        public void onUserCoinUpdate(Object[] args) {
            if (args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        UserRoot.User user = sessionManager.getUser();
                        user.setDiamond(Integer.parseInt(args[0].toString()));
                        sessionManager.saveUser(user);
                    }
                });
            }
        }

        @Override
        public void onComment(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                Log.d(TAG, "onComment: " + args[0].toString());
                runOnUiThread(() -> {
                    String data = args[0].toString();
                    if (!data.isEmpty()) {
                        LiveStramComment liveStramComment = new Gson().fromJson(data.toString(), LiveStramComment.class);
                        if (liveStramComment != null) {
                            viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment);
                            scrollAdapterLogic();
                        }
                    }
                });
            }
        }



        @Override
        public void onGift(Object[] args) {

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (args.length > 0 && args[0] != null) {
                    String data = args[0].toString();
                    Log.d(TAG, "onGift: ======" + args[0]);
                    try {
                        JSONObject jsonObject = new JSONObject(data);
                        if (jsonObject.opt("gift") != null) {
                            // Add the gift data to the queue with limit
                            if (giftQueue.size() < 20) {
                                giftQueue.add(jsonObject);
                                Log.d(TAG, "onGift: Gift added to queue. Queue size: " + giftQueue.size());
                                if (!isGiftDisplaying) {
                                    processNextGift();
                                }
                            }
                        }

                        coin = jsonObject.optInt("coin", 0);


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                // Handle sender details (args[1])
                if (args.length > 1 && args[1] != null) {
                    try {
                        // NEW LOGIC TO UPDATE ROOM RANKING MANUALLY
                        JSONObject giftData = new JSONObject(args[0].toString());
                        long coinsSent = giftData.optLong("coin", 0);
                        if (coinsSent > 0) {
                            com.app.eveninglive.modelclass.UserRoot.User senderUser = new com.google.gson.Gson().fromJson(args[1].toString(), com.app.eveninglive.modelclass.UserRoot.User.class);
                            if (senderUser != null && senderUser.getId() != null) {
                                boolean found = false;
                                 synchronized (cachedRankedUsers) {
                                    for (com.app.eveninglive.modelclass.RankedUserRoot.RankedUser rUser : cachedRankedUsers) {
                                        if (rUser.getUser() != null && senderUser.getId().equals(rUser.getUser().getId())) {
                                            rUser.setTotalDiamonds(rUser.getTotalDiamonds() + coinsSent);
                                            found = true;
                                            break;
                                        }
                                    }
                                    if (!found) {
                                        com.app.eveninglive.modelclass.RankedUserRoot.RankedUser newRankedUser = new com.app.eveninglive.modelclass.RankedUserRoot.RankedUser();
                                        newRankedUser.setTotalDiamonds(coinsSent);
                                        com.app.eveninglive.modelclass.RankedUserRoot.User rankUser = new com.app.eveninglive.modelclass.RankedUserRoot.User();
                                        rankUser.setId(senderUser.getId());
                                        rankUser.setName(senderUser.getName());
                                        rankUser.setImage(senderUser.getImage());
                                        if (senderUser.getLevel() != null) {
                                            com.app.eveninglive.modelclass.RankedUserRoot.Level lvl = new com.app.eveninglive.modelclass.RankedUserRoot.Level();
                                            lvl.setName(senderUser.getLevel().getName());
                                            rankUser.setLevel(lvl);
                                        }
                                        newRankedUser.setUser(rankUser);
                                        cachedRankedUsers.add(newRankedUser);
                                    }
                                    java.util.Collections.sort(cachedRankedUsers, (u1, u2) -> Long.compare(u2.getTotalDiamonds(), u1.getTotalDiamonds()));
                                    for (int i = 0; i < cachedRankedUsers.size(); i++) {
                                        cachedRankedUsers.get(i).setRank(i + 1);
                                    }
                                }
                                if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                                    bottomSheetRoomRanking.updateListFromSocket(cachedRankedUsers);
                                }
                            }
                        }

                        JSONObject jsonObject = new JSONObject(args[1].toString());
                        UserRoot.User user = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);
                        if (user != null && user.getId().equals(sessionManager.getUser().getId())) {
                            sessionManager.saveUser(user);
                            giftViewModel.localUserCoin.setValue(user.getDiamond());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                // Handle host details (args[2])
                if (args.length > 2 && args[2] != null) {
                    try {
                        Log.d(TAG, "onGift2: =====" + args[2].toString());
                        JSONObject jsonObject = new JSONObject(args[2].toString());
                        UserRoot.User host = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);
                        if (host != null && host.getId().equals(sessionManager.getUser().getId())) {
//                            updateCoin = updateCoin + coin;
//                            sessionManager.saveInt("updateCoin",updateCoin);
//                            binding.tvRcoins.setText(String.valueOf(host.getRCoin()));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }





        @Override
        public void onView(Object[] args) {
            HostLiveAudioActivity.this.runOnUiThread(() -> {
                if (args.length > 0 && args[0] != null) {
                    Log.d(TAG, "onView: viewListner " + args[0].toString());

                    try {
                        jsonArray = new JSONArray(args[0].toString());
                        finalArray = new JSONArray();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            try {
                                JSONObject rawObject = jsonArray.getJSONObject(i);
                                // Merge everything into finalUserObject: Root + viewUserData + user
                                JSONObject finalUserObject = new JSONObject(rawObject.toString());
                                
                                // Merge viewUserData
                                if (rawObject.has("viewUserData") && rawObject.optJSONObject("viewUserData") != null) {
                                    JSONObject viewData = rawObject.getJSONObject("viewUserData");
                                    JSONArray names = viewData.names();
                                    if (names != null) {
                                        for (int j = 0; j < names.length(); j++) {
                                            String name = names.getString(j);
                                            finalUserObject.put(name, viewData.get(name));
                                        }
                                    }
                                }
                                
                                // Merge nested user object
                                if (finalUserObject.has("user") && finalUserObject.optJSONObject("user") != null) {
                                    JSONObject innerUser = finalUserObject.getJSONObject("user");
                                    JSONArray names = innerUser.names();
                                    if (names != null) {
                                        for (int j = 0; j < names.length(); j++) {
                                            String name = names.getString(j);
                                            finalUserObject.put(name, innerUser.get(name));
                                        }
                                    }
                                }
                                
                                if (rawObject.optBoolean("isAdd", finalUserObject.optBoolean("isAdd", true))) {
                                    finalArray.put(finalUserObject);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                        long currentTime = System.currentTimeMillis();
                        if (currentTime - lastOnViewUpdateTime > ON_VIEW_UPDATE_INTERVAL) {
                            lastOnViewUpdateTime = currentTime;
                            if (viewModel != null && viewModel.liveViewUserAdapter != null) {
                                viewModel.liveViewUserAdapter.addData(finalArray);
                                binding.tvViewUserCount.setText(RayziUtils.format(finalArray.length()));
                                binding.lytviewcount.setVisibility(VISIBLE);
                            }
                        } else {
                            pendingFinalArray = finalArray;
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                if (pendingFinalArray != null && System.currentTimeMillis() - lastOnViewUpdateTime >= ON_VIEW_UPDATE_INTERVAL) {
                                    lastOnViewUpdateTime = System.currentTimeMillis();
                                    if (viewModel != null && viewModel.liveViewUserAdapter != null) {
                                        viewModel.liveViewUserAdapter.addData(pendingFinalArray);
                                        binding.tvViewUserCount.setText(RayziUtils.format(pendingFinalArray.length()));
                                        binding.lytviewcount.setVisibility(VISIBLE);
                                    }
                                    pendingFinalArray = null;
                                }
                            }, ON_VIEW_UPDATE_INTERVAL);
                        }

                        Log.d(TAG, "views2 : " + jsonArray);
                        binding.tvNoOneJoined.setVisibility(jsonArray.length() > 0 ? View.GONE : VISIBLE);

                    } catch (JSONException e) {
                        Log.d(TAG, "207: ");
                        e.printStackTrace();
                    }
                }

                if (args.length > 1 && args[1] != null) {
                    try {
                        JSONObject jsonObject;
                        if (args[1] instanceof JSONObject) {
                            jsonObject = (JSONObject) args[1];
                        } else {
                            jsonObject = new JSONObject(args[1].toString());
                        }
                        
                        // Check for nested viewUserData
                        if (jsonObject.has("viewUserData")) {
                            jsonObject = jsonObject.getJSONObject("viewUserData");
                        }

                        // Debug toast removed - was showing "DEBUG Entry"
                        if (jsonObject.has("userName")) {
                            Log.d(TAG, "onView: New Entry Detected: " + jsonObject.toString());
                            if (entryQueue.size() < 20) {
                                entryQueue.add(jsonObject);
                                triggerNextEntryEffect();  // Trigger the next effect
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

            });
            

        }



        @Override
        public void onAddRequested(Object[] args) {

        }

        @Override
        public void onDeclineInvite(Object[] args) {

        }

        @Override
        public void onAddParticipants(Object[] args) {

        }

        @Override
        public void onLessParticipants(Object[] args) {

        }

        @Override
        public void onMuteSeat(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d("mute======", "run: ===muteseat.." + args[0].toString());
                        try {
                            JSONObject jsonObject = new JSONObject(args[0].toString());
                            if (jsonObject.getInt("position") == -1) {
                                int mute = (jsonObject.getInt("mute"));
//                                viewModel.isMuted = mute != 0;

                                if (jsonObject.getInt("mute") == 1 || jsonObject.getInt("mute") == 2) {
                                    binding.ivMute.setVisibility(VISIBLE);
                                } else {
                                    binding.ivMute.setVisibility(View.GONE);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        }

        @Override
        public void onLockSeat(Object[] args) {

        }

        @Override
        public void onAllSeatLock(Object[] args) {

        }

        @Override
        public void onChangeTheme(Object[] args) {
            runOnUiThread(() -> {
                if (args[0] != null) {
                    Log.d(TAG, "call: changetheme" + args[0]);

                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        String image = jsonObject.getString("background");
                        Glide.with(HostLiveAudioActivity.this).load("https://admin.cutelive.site/" + image).placeholder(R.drawable.default_bg_audioroom).into(binding.mainImg);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }

        @Override
        public void onSeat(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                Log.d(TAG, "onSeat: args[0] =================== " + Arrays.toString(args));
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String data = args[0].toString();
                        JsonParser parser = new JsonParser();
                        JsonElement mJson = parser.parse(data);
                        Log.d(TAG, "run: ====" + data);
                        Gson gson = new Gson();
                        liveUser = gson.fromJson(mJson, PkAudioLiveUserRoot.UsersItem.class);
                        bookedSeatItemList = liveUser.getSeat();

                        List<PkAudioLiveUserRoot.UsersItem.SeatItem> combinedList = prepareSeatList(liveUser.getSeat());
                        seatAdapter.updateData(combinedList);

                        binding.tvRcoins.setText(formatCoins(String.valueOf(liveUser.getRCoin())));

                        int mute = (liveUser.getAudioRoomConfig() != null) ? liveUser.getAudioRoomConfig().isHostMute() : 0;
                        Log.d("mute======", "run: ====seat mute + " + mute);

                        if (viewModel.isMuted) {
                            binding.ivMute.setVisibility(VISIBLE);
                        } else {
                            binding.ivMute.setVisibility(GONE);
                        }

                        if (liveUser.getSeat() != null && liveUser.getSeat().size() >= 14) {
                            gridLayoutManager.setSpanCount(5);
                        } else {
                            gridLayoutManager.setSpanCount(4);
                        }

                        if (binding.hostProfileLyt != null) {
                            binding.hostProfileLyt.setVisibility(View.GONE);
                        }
                    }
                });
            }
        }

        @Override
        public void onBlock(Object[] args) {
            Log.d(TAG, "onBlock: " + args[0].toString());
            runOnUiThread(() -> {
                if (args[0] != null) {
                    Object data = args[0];
                    try {
                        JSONObject jsonObject = new JSONObject(data.toString());
                        JSONArray blockedList = jsonObject.getJSONArray("blocked");
                        for (int i = 0; i < blockedList.length(); i++) {
                            Log.d(TAG, "block user : " + blockedList.get(i).toString());
                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {
                                Toast.makeText(HostLiveAudioActivity.this, R.string.you_are_blocked_by_host, Toast.LENGTH_SHORT).show();
                                new Handler(Looper.myLooper()).postDelayed(() -> confirmedEndLive(), 500);
                            }
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }


        @Override
        public void onBanned(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                Log.d(TAG, "onBlock: " + args[0].toString());
                runOnUiThread(() -> {
                    Object data = args[0];
                    try {
                        JSONObject jsonObject = new JSONObject(data.toString());
                        JSONArray blockedList = jsonObject.getJSONArray("blocked");
                        for (int i = 0; i < blockedList.length(); i++) {
                            Log.d(TAG, "block user : " + blockedList.get(i).toString());
                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {
                                Toast.makeText(HostLiveAudioActivity.this, R.string.you_are_blocked_by_host, Toast.LENGTH_SHORT).show();
                                new Handler(Looper.myLooper()).postDelayed(() -> confirmedEndLive(), 500);
                            }
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
        }

        @Override
        public void onBannedUserlist(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                try {
                    blockUserList = new JSONArray(args[0].toString());
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                Log.d(TAG, "createGlobal: event blockeduserlist args0 " + args[0].toString());
            }
        }

        @Override
        public void onBlockuseralert(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                Log.d(TAG, "onBlock: " + args[0].toString());
                runOnUiThread(() -> {
                    Toast.makeText(HostLiveAudioActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();
                    confirmedEndLive();
                });
            }
        }

        @Override
        public void onGetUser(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                Log.d(TAG, "onGetUser: " + args[0].toString());
                runOnUiThread(() -> {
                    String data = args[0].toString();
                    JsonParser parser = new JsonParser();
                    JsonElement mJson = parser.parse(data);
                    Gson gson = new Gson();
                    GuestProfileRoot.User userData = gson.fromJson(mJson, GuestProfileRoot.User.class);

                    if (userData != null) {
                        doUserTask(userData, userListPosition, viewerListItem);
                    }
                    if (customDialogClass != null) customDialogClass.dismiss();
                });
            }
        }

        @Override
        public void onGetUser2(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    String data = args[0].toString();
                    JsonParser parser = new JsonParser();
                    JsonElement mJson = parser.parse(data);
                    Gson gson = new Gson();
                    GuestProfileRoot.User userData = gson.fromJson(mJson, GuestProfileRoot.User.class);

                    if (userData != null) {
                        if (!isFinishing()) {
                            if (userData.getUserId().equals(liveUser.getLiveUserId())) {
                                userProfileBottomSheet.show(true, userData, liveUser.getLiveStreamingId(), false);
                            } else {
                                userProfileBottomSheet.show(false, userData, "", false);
                            }
                        }
                        if (customDialogClass != null) customDialogClass.dismiss();
                    }
                });
            }
        }

        @Override
        public void onInvite(Object[] args) {

        }

        @Override
        public void onLiveEnd(Object[] argr) {

        }

        @Override
        public void onReactionReceived(Object[] args1) {
            handleReactionReceived(args1);
        }

        @Override
        public void onRoomNameChange(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject jsonObject = new JSONObject(args[0].toString());
                            binding.tvName.setText(jsonObject.getString("roomName"));
                            liveUser.setRoomName(jsonObject.getString("roomName"));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            }
        }

        @Override
        public void onWelcomeMessage(Object[] args) {

        }

        @Override
        public void onRoomImageChange(Object[] args) {
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String url = args[0].toString();
                        String encodedUrl = url;
                        try {
                            if (url.contains(" ") || !url.matches("^[\\x00-\\x7F]*$")) {
                                String baseUrl = url.substring(0, url.lastIndexOf("/") + 1);
                                String fileName = url.substring(url.lastIndexOf("/") + 1);
                                encodedUrl = baseUrl + java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        liveUser.setRoomImage(url);
                        Glide.with(HostLiveAudioActivity.this)
                                .asBitmap()
                                .load(encodedUrl)
                                .into(binding.imgProfile);
                    }
                });
            }
        }

    };

    private List<PkAudioLiveUserRoot.UsersItem.SeatItem> prepareSeatList(List<PkAudioLiveUserRoot.UsersItem.SeatItem> seats) {
        List<PkAudioLiveUserRoot.UsersItem.SeatItem> fullSeats = new ArrayList<>();

        // Always add Host as Seat 1 (Position -1 in adapter, to avoid conflicting with guest seat 0)
        int hostMuteFlag = viewModel.isMuted ? 1 : 0;
        PkAudioLiveUserRoot.UsersItem.SeatItem hostSeat = new PkAudioLiveUserRoot.UsersItem.SeatItem(
                liveUser.getImage(), liveUser.getCountry(), true, liveUser.getName(), false, liveUser.getAgoraUID(),
                hostMuteFlag, true, liveUser.getId(), -1, false, liveUser.getLiveUserId()
        );
        hostSeat.setCoins(String.valueOf((int) liveUser.getRCoin()));
        hostSeat.setAvatarFrame(liveUser.getAvatarFrameImage());
        fullSeats.add(hostSeat);

        if (seats != null) {
            for (PkAudioLiveUserRoot.UsersItem.SeatItem seat : seats) {
                if (!(seat.getUserId() != null &&
                        (seat.getUserId().equalsIgnoreCase(liveUser.getId())
                                || seat.getUserId().equalsIgnoreCase(liveUser.getLiveUserId())))) {
                    fullSeats.add(seat);
                }
            }
        }

        int expectedSeatCount = 7;
        Set<Integer> occupiedPositions = new HashSet<>();
        for (PkAudioLiveUserRoot.UsersItem.SeatItem seat : fullSeats) {
            occupiedPositions.add(seat.getPosition());
        }

        for (int i = 0; i < expectedSeatCount; i++) {
            if (!occupiedPositions.contains(i)) {
                PkAudioLiveUserRoot.UsersItem.SeatItem emptySeat = new PkAudioLiveUserRoot.UsersItem.SeatItem(
                        "", "", false, String.valueOf(i + 1), false, 0, 0, false, null, i, false, null
                );
                fullSeats.add(emptySeat);
            }
        }

        fullSeats.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));
        return fullSeats;
    }

    private RtcStatsView rtcStatsView;
    private BottomSheetReactions bottomSheetReactions;
    private String picturePath;

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void handleReactionReceived(Object[] args1) {
        Log.d(TAG, "onReactionRecived: ");

        if (args1.length > 0 && args1[0] != null) {
            runOnUiThread(() -> {
                try {
                    JSONObject jsonObject = new JSONObject(args1[0].toString());
                    if (jsonObject.getInt("position") == -1) {
                        UserRoot.User user = new Gson().fromJson(jsonObject.getString("user"), UserRoot.User.class);
                        LiveStramComment liveStramComment = new LiveStramComment("", user, false, liveUser.getLiveStreamingId(), jsonObject.getString("image"), "reaction", "");
                        viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment);
                        scrollAdapterLogic();

                    } else if (jsonObject.getInt("position") == -2) {
                        RecyclerView.LayoutManager layoutManager = binding.rvSeat.getLayoutManager();
                        if (layoutManager instanceof LinearLayoutManager linearLayoutManager) {
                            View itemView = linearLayoutManager.findViewByPosition(0);
                            if (itemView != null) {
                                @NonNull ItemSeatBinding seatBinding = Objects.requireNonNull(DataBindingUtil.bind(itemView));
                                setUpReaction(jsonObject.getString("image"), seatBinding.imgHostReaction, 7000);
                            }
                        }
                    } else {

                        RecyclerView.LayoutManager layoutManager = binding.rvSeat.getLayoutManager();

                        if (layoutManager instanceof LinearLayoutManager linearLayoutManager) {

                            int position = jsonObject.getInt("position"); // Replace 0 with the position of the item you want
                            int rvPosition = position + 1;

                            // Get the View at the specified position from the LayoutManager
                            View itemView = linearLayoutManager.findViewByPosition(rvPosition);

                            // Now you can use itemView to access the ViewBinding object if you have one
                            if (itemView != null && seatAdapter != null && seatAdapter.getList() != null && rvPosition < seatAdapter.getList().size()) {
                                @NonNull ItemSeatBinding seatBinding = Objects.requireNonNull(DataBindingUtil.bind(itemView));
                                assert seatBinding != null;
                                PkAudioLiveUserRoot.UsersItem.SeatItem seatItem = seatAdapter.getList().get(rvPosition);
                                setUpReaction(jsonObject.optString("image"), seatBinding.imgHostReaction, 7000);
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private void scrollAdapterLogic() {
        binding.rvComments.scrollToPosition(0);
    }

    @Override
    public void onBackPressed() {
        endLive();
    }

    private void endLive() {
        Log.d(TAG, "endLive: ma jay che ==== ");
        if (!isFinishing()) {
            new PopupBuilder(this).showLiveEndPopup(new PopupBuilder.OnMultButtonPopupLister() {
                @Override
                public void onClickCountinue() {
                    PkAudioLiveUserRoot.UsersItem.AudioRoomConfig audioRoomConfig = new PkAudioLiveUserRoot.UsersItem.AudioRoomConfig();
                    audioRoomConfig.setHostMute(viewModel.isMuted ? 1 : 1);
                    if (rtcEngine() != null) {
                        rtcEngine().muteLocalAudioStream(viewModel.isMuted);
                    }
                    Log.d(TAG, "onClickCancel: ===ishostmute" + viewModel.isMuted);
                    confirmedEndLive();
                }

                @Override
                public void onClickCancel() {
                    if (checkOverlayDisplayPermission()) {
                        sessionManager.saveBooleanValue("isHostKeep", true);
                        startService(new Intent(HostLiveAudioActivity.this, FloatingButtonService.class).putExtra("image", sessionManager.getUser().getImage()));
                        finish();
                    } else {
                        requestOverlayDisplayPermission();
                    }
                    if (rtcEngine() != null) {
                        rtcEngine().muteLocalAudioStream(viewModel.isMuted);
                    }
                    PkAudioLiveUserRoot.UsersItem.AudioRoomConfig audioRoomConfig = new PkAudioLiveUserRoot.UsersItem.AudioRoomConfig();
                    audioRoomConfig.setHostMute(viewModel.isMuted ? 1 : 0);
                    Log.d(TAG, "onClickCancel: ===ishostmute" + viewModel.isMuted);
                    liveUser.setAudioRoomConfig(audioRoomConfig);
                    sessionManager.saveLiveUserForBackground(liveUser);
                    sessionManager.setIsAudioRoomBackground(true);
                    sessionManager.setIsAudioRoomExit(false);
                }
            });
        }
    }

    private void confirmedEndLive() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveUserId", liveUser.getId());
            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit("audioLiveHostRemove", jsonObject);
        Log.d(TAG, "confirmedEndLive: ===audioLiveHostRemove");
        if (rtcEngine() != null) {
            rtcEngine().leaveChannel();
        }
        sessionManager.saveBooleanValue("isHostKeep", false);
        sessionManager.saveLiveUserForBackground(liveUser);
        sessionManager.setIsAudioRoomBackground(true);
        sessionManager.setIsAudioRoomExit(true);
        finish();
    }

//    private void confirmedEndLive() {
//        JSONObject jsonObject = new JSONObject();
//        try {
//            Log.d(TAG, "onClickCountinue: liveUser.getLiveStreamingId() ================ " + liveUser.getLiveStreamingId());
//            Log.d(TAG, "onClickCountinue: sessionManager.getUser().getId() ================ " + sessionManager.getUser().getId());
//            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
//            jsonObject.put("liveUserId", liveUser.getLiveUserId());
//        } catch (JSONException e) {
//            throw new RuntimeException(e);
//        }
////        MySocketManager.getInstance().getSocket().emit("liveHostEnd", jsonObject);
//        Log.d(TAG, "onClickCountinue: emit kre che ============== " + Const.HOSTLIVEEND);
//        seatAdapter.clear();

    /// /        startActivity(new Intent(HostLiveAudioActivity.this, LiveSummaryActivity.class).putExtra(Const.DATA, liveUser.getLiveStreamingId()));
//        finish();
//    }
    private void joinChannel() {
        try {
            if (rtcEngine() != null) {
                rtcEngine().setChannelProfile(Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);
                rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER); // Host is broadcaster
                rtcEngine().enableAudio();
                String tkn = RtcTokenBuilderSample.main(liveUser.getChannel() + "audio", sessionManager.getSetting().getAgoraKey(), sessionManager.getSetting().getAgoraCertificate());
                rtcEngine().joinChannel(tkn, liveUser.getChannel() + "audio", "", liveUser.getAgoraUID());
                Log.d("fatal", "onCreate: audio live" + liveUser.getChannel());
                rtcEngine().enableAudioVolumeIndication(1000, 3, true); // atyare kon bole chhe ae detect karva mate
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void startBroadcast() {

        Log.d(TAG, "startBroadcast: ");
        try {
            if (rtcEngine() != null) {
                rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
                rtcEngine().enableAudio();
                rtcEngine().disableVideo();
            }
//            SurfaceView surface = prepareRtcVideo(0, true);
//            mVideoGridContainer.addUserVideoSurface(0, surface, true);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void onClickSendComment(View view) {
        String comment = binding.etComment.getText().toString();
        if (!comment.isEmpty()) {
            binding.etComment.setText("");
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("comment", comment);
                jsonObject.put("user", new Gson().toJson(sessionManager.getUser()));
                jsonObject.put("isJoined", false);
                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.put("userId", sessionManager.getUser().getId());
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            LiveStramComment liveStramComment = new LiveStramComment(comment, sessionManager.getUser(), false, liveUser.getLiveStreamingId(), "", "comment", "");
            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));
//            hideKeyboard(HostLiveAudioActivity.this);
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_host_live_audio);

        MySocketManager.getInstance().addAudioRoomHandler(audioRoomHandler);
        MySocketManager.getInstance().addSocketConnectHandler(socketConnectHandler);

        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new HostLiveViewModel()).createFor()).get(HostLiveViewModel.class);
        giftViewModel = ViewModelProviders.of(this, new ViewModelFactory(new EmojiSheetViewModel()).createFor()).get(EmojiSheetViewModel.class);
        ReactionsViewModel reactionsViewModel = ViewModelProviders.of(this, new ViewModelFactory(new ReactionsViewModel()).createFor()).get(ReactionsViewModel.class);
        svgaParser = com.app.eveninglive.MainApplication.getSharedParser();
        sessionManager = new SessionManager(this);
        hostAPICall = new HostAPICall(this, "audio");
        giftViewModel.initEmojiSheet(this);
        giftViewModel.getGiftCategory();
        binding.setViewModel(viewModel);

        binding.etComment.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().length() > 0) {
                    binding.lytActions.setVisibility(View.GONE);
                } else {
                    binding.lytActions.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        binding.lytviewcount.setOnClickListener(v -> {
            new BottomSheetViewersUsers(this, viewModel.liveViewUserAdapter.getList(), userDummy -> {
                viewModel.clickedUser.setValue(userDummy);
            });
        });

        emojiBottomsheetFragment = new EmojiBottomsheetFragment(true);

        bottomSheetReactions = new BottomSheetReactions(this);
        reactionsViewModel.loadReactions(bottomSheetReactions::loadData);

        userProfileBottomSheet = new UserProfileBottomSheet(this);
        binding.rvComments.scrollToPosition(0);
        viewModel.initLister();

        gridLayoutManager = new GridLayoutManager(this, 4);
        binding.rvSeat.setLayoutManager(gridLayoutManager);
        seatAdapter = new SeatAdapter(HostLiveAudioActivity.this, sessionManager);
        binding.rvViewUsers.setAdapter(viewModel.liveViewUserAdapter);
        binding.rvSeat.setAdapter(seatAdapter);

        if (isMyServiceRunning()) {
            stopService(new Intent(HostLiveAudioActivity.this, FloatingButtonService.class));
        }

        Intent intent = getIntent();

        if (intent != null) {
            String data = intent.getStringExtra(Const.DATA);
            String privacy = intent.getStringExtra(Const.PRIVACY);

            if (data == null || data.isEmpty()) {
                Log.e(TAG, "Missing room data in intent");
                Toast.makeText(this, "Error starting room: missing data", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            try {
                liveUser = new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class);
            } catch (Exception e) {
                Log.e(TAG, "Error parsing liveUser", e);
            }

            if (liveUser == null) {
                Log.e(TAG, "liveUser is null after parsing");
                Toast.makeText(this, "Error starting room: Invalid data", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            liveUser.setAgoraUID(1);
            binding.hostProfileLyt.setVisibility(View.GONE);
            binding.tvRcoins.setText(formatCoins(String.valueOf(liveUser.getRCoin())));

            // DEBUG LOGGING
            android.util.Log.d("HostLiveAudio", "RoomName: '" + liveUser.getRoomName() + "', RoomImage: '" + liveUser.getRoomImage() + "'");
            android.util.Log.d("HostLiveAudio", "HostName: '" + liveUser.getName() + "', HostImage: '" + liveUser.getImage() + "'");

            // Top Bar Data - Aggressively favor Room Info
            String roomImage = liveUser.getRoomImage();
            String roomName = liveUser.getRoomName();

            // Default to Host Info if Room Info is truly null
            String displayImage = (roomImage != null && !roomImage.isEmpty()) ? roomImage : liveUser.getImage();
            String displayName = (roomName != null && !roomName.isEmpty()) ? roomName : liveUser.getName();


            // Top Bar - Load Room Image with error handling
            android.util.Log.d("HostLiveAudio", "Loading top bar image: " + displayImage);
            Glide.with(this)
                    .load(displayImage)
                    .error(Glide.with(this).load(R.drawable.girl)) // Fallback to default
                    .circleCrop()
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            android.util.Log.e("HostLiveAudio", "Failed to load top bar image: " + displayImage, e);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            android.util.Log.d("HostLiveAudio", "Successfully loaded top bar image: " + displayImage);
                            return false;
                        }
                    })
                    .into(binding.imgProfile);
            binding.tvName.setText(displayName);
            binding.tvUniqueId.setText("ID: " + liveUser.getUniqueId());

            // Center Host Profile Data - Sync with Top Bar
            binding.mainHostProfileImage.setUserImage(displayImage, "", 20);
            binding.mainHostnameCount.setText(displayName);

            if (liveUser.getSvipItem() != null)
                setSvg(liveUser.getSvipItem().getFrame(), binding.avatarFrame);
            else
                setSvg(liveUser.getAvatarFrameImage(), binding.avatarFrame);

            if (liveUser.getBackground() != null && !liveUser.getBackground().isEmpty()) {
                String bgUrl = liveUser.getBackground().startsWith("http") ? liveUser.getBackground() : com.app.eveninglive.retrofit.Const.IMAGE_URL + liveUser.getBackground();
                Glide.with(HostLiveAudioActivity.this).load(bgUrl).placeholder(R.drawable.default_bg_audioroom).into(binding.mainImg);
            } else {
                Glide.with(HostLiveAudioActivity.this).load(R.drawable.default_bg_audioroom).into(binding.mainImg);
            }

            if (sessionManager != null && sessionManager.getIsAudioRoomExit()) {
                Call<RestResponse> call = RetrofitBuilder.create().getNotification(sessionManager.getUser().getId());
                call.enqueue(new Callback<RestResponse>() {
                    @Override
                    public void onResponse(Call<RestResponse> call, Response<RestResponse> response) {}
                    @Override
                    public void onFailure(Call<RestResponse> call, Throwable t) {}
                });
            }

            Log.d(TAG, "onCreate: live room id " + liveUser.getLiveStreamingId());
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("liveUserId", sessionManager.getUser().getId());
                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());

                if (MySocketManager.getInstance().getSocket() != null) {
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.LIVEROOMCONNECT, jsonObject);
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_HOSTJOINAUDIOROOM, jsonObject);
                    }
                }
                Log.d(TAG, "onCreate: liveroomconnect and hostjoinaudioroom emitted...");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            boolean userfrombackround = getIntent().getBooleanExtra("backgroundroom", false);


            binding.tvName.setText(liveUser.getRoomName());
            RayziUtils.marqueeText(binding.tvName);

            binding.tvUniqueId.setText(getString(R.string.id) + sessionManager.getUser().getUniqueId());

            // DEBUG: Check room image data
            android.util.Log.d("HostLiveAudio_TopBar", "==================== TOP BAR IMAGE DEBUG ====================");
            android.util.Log.d("HostLiveAudio_TopBar", "Room Name: '" + liveUser.getRoomName() + "'");
            android.util.Log.d("HostLiveAudio_TopBar", "Room Image URL: '" + liveUser.getRoomImage() + "'");
            android.util.Log.d("HostLiveAudio_TopBar", "Host Name: '" + liveUser.getName() + "'");
            android.util.Log.d("HostLiveAudio_TopBar", "Host Image URL: '" + sessionManager.getUser().getImage() + "'");
            android.util.Log.d("HostLiveAudio_TopBar", "========================================================");

            // Load room image with error handling
            Glide.with(this)
                    .load(liveUser.getRoomImage())
                    .apply(MainApplication.requestOptions)
                    .error(Glide.with(this).load(R.drawable.girl))
                    .circleCrop()
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            android.util.Log.e("HostLiveAudio_TopBar", "❌ FAILED to load room image: " + liveUser.getRoomImage(), e);
                            if (e != null) {
                                android.util.Log.e("HostLiveAudio_TopBar", "Error details: " + e.getMessage());
                            }
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            android.util.Log.d("HostLiveAudio_TopBar", "✅ SUCCESS: Room image loaded from " + dataSource);
                            return false;
                        }
                    })
                    .into(binding.imgProfile);


            // Use Host User Image for center profile
            String centerDisplayImage = (sessionManager.getUser().getImage() != null && !sessionManager.getUser().getImage().isEmpty())
                    ? sessionManager.getUser().getImage() : liveUser.getRoomImage();

            android.util.Log.d("HostLiveAudio_Center", "==================== CENTER IMAGE DEBUG ====================");
            android.util.Log.d("HostLiveAudio_Center", "Center Display Image URL: '" + centerDisplayImage + "'");
            android.util.Log.d("HostLiveAudio_Center", "========================================================");

            binding.mainHostProfileImage.setUserImage(centerDisplayImage, "", 20);
            if (sessionManager.getUser().getSvipItem() != null)
                setSvg(sessionManager.getUser().getSvipItem().getFrame(), binding.avatarFrame);
            else
                setSvg(sessionManager.getUser().getAvatarFrameImage(), binding.avatarFrame);

            // Use Host User Name for center profile
            String centerDisplayName = sessionManager.getUser().getName();
            binding.mainHostnameCount.setText(centerDisplayName);
            binding.hostProfileLyt.setVisibility(View.GONE);

            bookedSeatItemList = liveUser.getSeat();
            List<PkAudioLiveUserRoot.UsersItem.SeatItem> fullSeats = prepareSeatList(liveUser.getSeat());
            seatAdapter.updateData(fullSeats);

            // Set up click listeners for the host profile to show their own profile bottom sheet
            View.OnClickListener hostProfileClickListener = v -> {
                userProfileBottomSheet.showHost(true, sessionManager.getUser(), "", false);
            };
            binding.lytHost.setOnClickListener(hostProfileClickListener);
            binding.hostProfileLyt.setOnClickListener(hostProfileClickListener);
            binding.layMainHost.setOnClickListener(hostProfileClickListener);
            binding.mainHostProfileImage.setOnClickListener(hostProfileClickListener);
            binding.mainHostnameCount.setOnClickListener(hostProfileClickListener);
            binding.imgProfile.setOnClickListener(hostProfileClickListener);
            binding.tvName.setOnClickListener(hostProfileClickListener);
            binding.tvUniqueId.setOnClickListener(hostProfileClickListener);
            binding.ivLikes.setOnClickListener(hostProfileClickListener);
            binding.tvLikes.setOnClickListener(hostProfileClickListener);

            rtcStatsView = findViewById(R.id.single_host_rtc_stats);
            initLister();
            joinChannel();
            startBroadcast();
            if (liveUser.getBackground() != null && !liveUser.getBackground().isEmpty()) {
                Log.d(TAG, "onCreate:  ====> " + liveUser.getBackground());
                String bgUrl = liveUser.getBackground().startsWith("http") ? liveUser.getBackground() : com.app.eveninglive.retrofit.Const.IMAGE_URL + liveUser.getBackground();
                Glide.with(HostLiveAudioActivity.this).load(bgUrl).placeholder(R.drawable.default_bg_audioroom).into(binding.mainImg);
            } else {
                Glide.with(HostLiveAudioActivity.this).load(R.drawable.default_bg_audioroom).into(binding.mainImg);
            }

            binding.lytRcoin.setOnClickListener(v -> {
                // Always create a fresh instance so latest ranking data is fetched
                if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                    return; // Already open, do nothing
                }
                bottomSheetRoomRanking = new BottomSheetRoomRanking(liveUser.getLiveStreamingId(), userId -> {
                    // Handle clicked user from ranking if needed
                });
                bottomSheetRoomRanking.setInitialCachedData(cachedRankedUsers);
                bottomSheetRoomRanking.show(getSupportFragmentManager(), "RoomRanking");
            });

            binding.rvViewUsers.setAdapter(viewModel.liveViewUserAdapter);
            binding.rvGift.setAdapter(giftReceiveAdapter);

            if (liveUser.getRoomWelcome() != null) {
                viewModel.liveStramCommentAdapter.addSingleComment(null);
                LiveStramComment liveStramComment1 = new LiveStramComment("Announcement : " + liveUser.getRoomWelcome(), sessionManager.getUser(), true, liveUser.getLiveStreamingId(), "", "comment", "");
                viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment1);
            } else {
                viewModel.liveStramCommentAdapter.addSingleComment(null);
                LiveStramComment liveStramComment1 = new LiveStramComment(getString(R.string.announcement_welcome_to_room), sessionManager.getUser(), true, liveUser.getLiveStreamingId(), "", "comment", "");
                viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment1);
            }

            if (rtcEngine() != null) {
                rtcEngine().muteLocalAudioStream(false);
            }

            if (sessionManager.getLiveUserForBackground() != null && sessionManager.getLiveUserForBackground().getAudioRoomConfig() != null) {
                int isMuted = sessionManager.getLiveUserForBackground().getAudioRoomConfig().isHostMute();
                viewModel.isMuted = isMuted != 0;
                if (rtcEngine() != null) {
                    rtcEngine().muteLocalAudioStream(viewModel.isMuted);
                }
                Log.e(TAG, "initLister: >>>>>>>>>>>>>  " + viewModel.isMuted);
                JsonObject muteObj = new JsonObject();
                muteObj.addProperty("position", -1);
                muteObj.addProperty("liveUserMongoId", liveUser.getId());
                muteObj.addProperty("liveUserId", liveUser.getLiveUserId());
                Log.d(TAG, "onMuteMic: liveUser.getLiveStreamingId() === " + liveUser.getLiveStreamingId());
                muteObj.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                muteObj.addProperty("agoraId", liveUser.getAgoraUID());

                muteObj.addProperty("mute", (viewModel.isMuted) ? 1 : 0);
                muteObj.addProperty("mutedUserId", sessionManager.getUser().getId());
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, muteObj);
                }
                Log.d(TAG, "onCreate: hostmute===" + viewModel.isMuted);
                if (viewModel.isMuted) {
                    binding.ivMute.setVisibility(VISIBLE);
                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(HostLiveAudioActivity.this, R.drawable.ic_mute));
                } else {
                    binding.ivMute.setVisibility(GONE);
                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(HostLiveAudioActivity.this, R.drawable.ic_unmute));
                }
                sessionManager.saveLiveUserForBackground(null);
            }
            setupAudioPlayerControls();
        }
    }

    private void initLister() {
        binding.btnsend.setOnClickListener(this::onClickSendComment);

        viewModel.clickedComment.observe(this, user -> {
            getUser2(user.getId());
        });
        viewModel.clickedUser.observe(this, user -> {
            try {
                getUser2(user.get("userId").toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });

        binding.imgGame.setOnClickListener(v -> {
            new BottomSheetGameList(this, (gameItem, position) -> {
                if (position == 0) {
                    new BottomSheetGameCasino(this, gameItem.getLink(), new BottomSheetGameCasino.OnDialogDismissListener() {
                        @Override
                        public void onDismiss() {
                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                            }
                            Log.d(TAG, "onDismiss: couns:..." + sessionManager.getUser().getDiamond());
                        }
                    });
                } else if (position == 1) {
                    new DialogGame(this, gameItem.getLink(), new DialogGame.OnDialogDismissListener() {
                        @Override
                        public void onDismiss() {
                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                        }
                    });
                } else {
                    new BottomSheetGameTeenPatti(this, gameItem.getLink(), new BottomSheetGameTeenPatti.OnDialogDismissListener() {
                        @Override
                        public void onDismiss() {
                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                        }
                    });
                }
            });
        });

        binding.btnMute.setOnClickListener(v -> {
            if (rtcEngine() != null) {
                viewModel.isMuted = !viewModel.isMuted;
                rtcEngine().muteLocalAudioStream(viewModel.isMuted);
                Log.e(TAG, "initLister: >>>>>>>>>>>>>  " + viewModel.isMuted);
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", -1);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveUserId", liveUser.getLiveUserId());
                Log.d(TAG, "onMuteMic: liveUser.getLiveStreamingId() === " + liveUser.getLiveStreamingId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("agoraId", liveUser.getAgoraUID());
                jsonObject.addProperty("mute", (viewModel.isMuted) ? 1 : 0);
                jsonObject.addProperty("mutedUserId", sessionManager.getUser().getId());
                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, jsonObject);
                if (viewModel.isMuted) {
                    binding.ivMute.setVisibility(VISIBLE);
                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(HostLiveAudioActivity.this, R.drawable.ic_mute));
                } else {
                    binding.ivMute.setVisibility(GONE);
                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(HostLiveAudioActivity.this, R.drawable.ic_unmute));
                }
            }
        });

        binding.btnSetting.setOnClickListener(v -> {
            new BottomSheetAudioRoomSetting(HostLiveAudioActivity.this, liveUser, new BottomSheetAudioRoomSetting.RoomSettingListener() {
                @Override
                public void onRoomNameChanged(BottomSheetAudioroomSettingsBinding audioroomSettingsBinding) {
                    new BottomSheetAudioRoomName(HostLiveAudioActivity.this, liveUser, audioroomSettingsBinding.tvName::setText);
                }

                @Override
                public void onRoomImageChanged(BottomSheetAudioroomSettingsBinding audioroomSettingsBinding) {
                    requestGalleryPermissions(HostLiveAudioActivity.this);
                }

                @Override
                public void onSeatSizeChanged(BottomSheetAudioroomSettingsBinding audioroomSettingsBinding) {
                    int seatCount = (liveUser.getSeat() != null) ? liveUser.getSeat().size() : 0;
                    new BottomSheetAudioRoomWheatMode(HostLiveAudioActivity.this, seatCount, new BottomSheetAudioRoomWheatMode.OnSeatClickListener() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onSeatClick(int seatCount) {
                            JSONObject jsonObject = new JSONObject();
                            try {
                                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                                jsonObject.put("seatCount", seatCount);
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATE_SEAT_COUNT, jsonObject);
                            Toast.makeText(HostLiveAudioActivity.this, R.string.seat_update, Toast.LENGTH_SHORT).show();
                            audioroomSettingsBinding.tvSeatCount.setText(seatCount + getString(R.string.people));
                        }
                    });
                }

                @Override
                public void onRoomWelcomeMessageChanged(BottomSheetAudioroomSettingsBinding audioroomSettings) {
                    new BottomSheetAudioRoomWelcomeMsg(HostLiveAudioActivity.this, liveUser, text -> {
                        audioroomSettings.tvWelcomemsg.setText(text);
                        liveUser.setRoomWelcome(text);
                    });
                }

                @Override
                public void onRoomPasscodeChanged(BottomSheetAudioroomSettingsBinding audioroomSettings) {
                    new BottomSheetAudioRoomChangePasscode(HostLiveAudioActivity.this, liveUser, Roompasscode -> {
                        audioroomSettings.tvPassCode.setText(Roompasscode);
                        liveUser.setPrivateCode(Integer.parseInt(Roompasscode));
                    });

                }

                @Override
                public void onRoomBackgroundChanged() {
                    new BottomSheetOtions(HostLiveAudioActivity.this, image -> {

                        Glide.with(HostLiveAudioActivity.this).load("https://admin.cutelive.site/" + image).into(binding.mainImg);
                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("liveUserMongoId", liveUser.getId());
                            jsonObject.put("background", image);
                            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                            jsonObject.put("isDefault", true);

                            Log.d(TAG, "onRoomBackgroundChanged:  ====> " + image);

                            liveUser.setBackground(image);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_CHANGE_THEME, jsonObject);
                    });
                }

                @Override
                public void onBannedUser() {
                    new BottomSheetBannedList(HostLiveAudioActivity.this, blockUserList, new BottomSheetBannedList.OnclickListener() {
                        @Override
                        public void onUnblockclick(String id) {
                            try {

                                JSONObject jsonObject1 = new JSONObject();
                                jsonObject1.put("blocked", blockedUsersList);
                                jsonObject1.put("type", "unblock");
                                jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
                                jsonObject1.put("blockedUserId", id);
//                                jsonObject1.put("blockUntil",blockUntil);
                                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }

                @Override
                public void onRoomClose() {
                    new PopupBuilder(HostLiveAudioActivity.this).showReliteDiscardPopup("Are you sure you want to delete your room?", "", "Yes", "No", () -> {
                        RetrofitBuilder.create().deleteRoom(sessionManager.getUser().getId()).enqueue(new Callback<RestResponse>() {
                            @Override
                            public void onResponse(Call<RestResponse> call, Response<RestResponse> response) {
                                confirmedEndLive();
                                Toast.makeText(HostLiveAudioActivity.this, "Your room deleted successfully..", Toast.LENGTH_SHORT).show();
                                sessionManager.setIsAudioRoomBackground(false);
                            }

                            @Override
                            public void onFailure(Call<RestResponse> call, Throwable t) {

                            }
                        });
                    });
                }

                @Override
                public void onAudioPickerClicked() {
                    openAudioBottomSheet();
                }
            });
        });

        binding.btnClose.setOnClickListener(v -> {
            endLive();
        });

//        binding.ivShare.setOnClickListener(v -> {
////            binding.ivShare.setEnabled(false);
//            try {
//                Intent shareIntent = new Intent(Intent.ACTION_SEND);
//                shareIntent.setType("text/plain");
//                String shareMessage = "url";
//                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
//                startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));
////                    binding.ivShare.setEnabled(true);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
////            BranchUniversalObject buo = new BranchUniversalObject().setCanonicalIdentifier("content/12345").setTitle("Watch My room").setContentDescription("By : " + sessionManager.getUser().getName()).setContentImageUrl(sessionManager.getUser().getImage()).setContentMetadata(new ContentMetadata().addCustomMetadata("type", "AUDIO_LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(liveUser)));
////            LinkProperties lp = new LinkProperties().setChannel("facebook").setFeature("sharing").setCampaign("content 123 launch").setStage("new user").addControlParameter("", "").addControlParameter("", Long.toString(Calendar.getInstance().getTimeInMillis()));
////            buo.generateShortUrl(this, lp, (url, error) -> {
////
////            });
//        });

        binding.btnReaction.setOnClickListener(view -> bottomSheetReactions.show());
        bottomSheetReactions.setOnReactionClickListner(reaction -> {
            Log.d(TAG, "initLister: " + reaction.getImage());
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.put("position", -2); // for host
                jsonObject.put("image", reaction.getImage());
                jsonObject.put("user", new Gson().toJson(sessionManager.getUser()));
                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENTSENDREACTION, jsonObject);
            } catch (Exception o) {
                o.printStackTrace();
            }
        });

        giftViewModel.finelGift.observe(this, giftItem -> {
            if (giftItem != null) {
                int totalCoin = giftItem.getCoin() * giftItem.getCount();
                if (sessionManager.getUser().getDiamond() < totalCoin) {
                    Toast.makeText(HostLiveAudioActivity.this, R.string.you_not_have_enough_diamonds_to_send_gift, Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    if (!giftViewModel.userListAdapter.getUsers().isEmpty()) {
                        List<String> selectedUsers = giftViewModel.userListAdapter.getUsers().stream().filter(UserSelectableClass::isSelected).map(user -> user.getSeatItem().getUserId()).collect(Collectors.toList());

                        List<String> selectedUsersName = giftViewModel.userListAdapter.getUsers().stream()
                                .filter(UserSelectableClass::isSelected)
                                .map(user -> user.getSeatItem().getName())
                                .collect(Collectors.toList());

                        // Collect receiver images for local boom notification
                        List<String> selectedUsersImages = giftViewModel.userListAdapter.getUsers().stream()
                                .filter(UserSelectableClass::isSelected)
                                .map(user -> user.getSeatItem().getImage() != null ? user.getSeatItem().getImage() : "")
                                .collect(Collectors.toList());

                        if (selectedUsers.isEmpty()) {
                            Toast.makeText(this, R.string.select_at_least_one_user, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("senderUserId", sessionManager.getUser().getId());
                        jsonObject.put("receiverUserId", Arrays.toString(selectedUsers.toArray()));
                        jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                        jsonObject.put("userName", sessionManager.getUser().getName());
                        jsonObject.put("receiverUserName", Arrays.toString(selectedUsersName.toArray()));
                        jsonObject.put("coin", giftItem.getCoin() * giftItem.getCount());
                        jsonObject.put("gift", new Gson().toJson(giftItem));
                        jsonObject.put("giftCount", giftItem.getCount());
                        jsonObject.put("timeStamp", System.currentTimeMillis());
                        jsonObject.put("hostId", liveUser.getLiveUserId());
                        jsonObject.put("liveType", "audio");
                        int i = selectedUsers.size();
                        int totalGiftCoin = giftItem.getCoin() * i;
                        long totalDiamond = sessionManager.getUser().getDiamond();

                        Log.d("===TAG", "receiverUserId: " + i);
                        Log.d("===TAG", "totalGiftCoin: " + totalGiftCoin);
                        Log.d("===TAG", "totalDiamond: " + totalDiamond);
                        if (totalDiamond >= totalGiftCoin) {
                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_NORMALUSER_GIFT, jsonObject);

                            // Show local boom notification with correct images (not global)
                            String senderImg = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";

                            // Fallback for receiver image: first selected user, then host
                            String receiverImg = "";
                            if (!selectedUsersImages.isEmpty()) {
                                receiverImg = selectedUsersImages.get(0);
                            } else {
                                receiverImg = sessionManager.getUser().getImage(); // Host sends to room/themselves?
                            }

                            // Fallback for gift image: thumbnail
                            String giftImg = giftItem.getImage() != null ? giftItem.getImage() :
                                    (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");

                            Log.d(TAG, "initLister: Triggering showLuckyBoom Locally (Host): sender=" + senderImg + ", receiver=" + receiverImg + ", gift=" + giftImg);
                            showLuckyBoom(senderImg, receiverImg, giftImg, giftItem.getCount());

                        } else {
                            Toast.makeText(HostLiveAudioActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, R.string.don_t_have_user_to_sent_a_gift_wait_for_user, Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        seatAdapter.setOnSeatClick(new SeatAdapter.onSeatClick() {
            @Override
            public void OnClickSeat(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, int position) {
                if (position == 0) {
                    // Host seat clicked
                    userProfileBottomSheet.showHost(true, sessionManager.getUser(), "", false);
                } else {
                    doWork(seatItem, position - 1);
                }
                selfPosition = position;
            }
        });

        userProfileBottomSheet.setOnUserTapListner(new UserProfileBottomSheet.OnUserTapListner() {
            @Override
            public void onBlockClick(GuestProfileRoot.User userDummy) {
                blockedUsersList.put(userDummy.getUserId());

                try {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put("blocked", blockedUsersList);
                    jsonObject1.put("type", "block");
                    jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject1.put("blockedUserId", userDummy.getUserId());
                    if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFollowStatusChanged(boolean isFollow) {

            }
        });


        binding.options.setOnClickListener(v -> {
            new BottomSheetOtions(HostLiveAudioActivity.this, image -> {
                Glide.with(HostLiveAudioActivity.this).load("https://admin.cutelive.site/" + image).into(binding.mainImg);

                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("liveUserMongoId", liveUser.getId());
                    jsonObject.put("background", image);
                    jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                    sessionManager.saveStringValue(Const.THEME_STR, image);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_CHANGE_THEME, jsonObject);
                }
                Log.d(TAG, "onGalleryClick: " + jsonObject.toString());

            });

        });

        binding.btnGift.setOnClickListener(v -> {
            if (!emojiBottomsheetFragment.isAdded()) {
                giftViewModel.users.clear();
                giftViewModel.users.add(new UserSelectableClass(new PkAudioLiveUserRoot.UsersItem.SeatItem(liveUser.getImage(), liveUser.getCountry(), true,
                        liveUser.getName(), false, liveUser.getAgoraUID(), 0, true, liveUser.getId(), -1, false, liveUser.getLiveUserId())));
                if (liveUser.getSeat() != null) {
                    liveUser.getSeat().stream().filter(PkAudioLiveUserRoot.UsersItem.SeatItem::isReserved).map(UserSelectableClass::new).forEach(giftViewModel.users::add);
                }
                emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");
            }
        });



        binding.btnAudioPicker.setOnClickListener(v -> openAudioBottomSheet());

        binding.btnMore.setOnClickListener(v -> {
            new BottomSheetRoomTools(this, new BottomSheetRoomTools.OnRoomToolsClickLister() {
                @Override
                public void onClickNotice() {
                    new BottomSheetAudioRoomWelcomeMsg(HostLiveAudioActivity.this, liveUser, text -> {
                        liveUser.setRoomWelcome(text);
                    });
                }

                @Override
                public void onClickInbox() {

                }

                @Override
                public void onClickChat() {

                }

                @Override
                public void onClickBeansBag() {

                }

                @Override
                public void onClickGiftRecord() {

                }

                @Override
                public void onClickRoomSkin() {
                    new BottomSheetOtions(HostLiveAudioActivity.this, image -> {
                        Glide.with(HostLiveAudioActivity.this).load("https://admin.cutelive.site/" + image).into(binding.mainImg);

                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("liveUserMongoId", liveUser.getId());
                            jsonObject.put("background", image);
                            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                            jsonObject.put("isDefault", true);

                            Log.d(TAG, "onRoomBackgroundChanged:  ====> " + image);

                            liveUser.setBackground(image);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_CHANGE_THEME, jsonObject);
                    });
                }

                @Override
                public void onClickShare() {
                    try {
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        String shareMessage = "url";
                        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                        startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onClickEffect() {

                }

                @Override
                public void onClickGame() {
                    binding.imgGame.performClick();
                }

                @Override
                public void onClickDice() {
                    onDiceClick();
                }
            });
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
    }

    private void requestGalleryPermissions(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE);
            } else {
                openGallery();
            }
        }
    }


    private void doWork(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, int i) {
        Log.e(TAG, "doWork: >>>>>>>>>>  " + i);

        if (seatItem.isReserved() && seatItem.getUserId().equalsIgnoreCase(sessionManager.getUser().getId())) {
            new PopupBuilder(this).showRemovePopup(() -> {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", i);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());

                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);

                Log.d(TAG, "doWork: remove sit by it self" + jsonObject.toString());

            });
            return;
        }

        if (seatItem.isReserved()) {
            getUser(seatItem.getUserId(), i, seatItem);
        }

        // Always show mic options for reserved seats (even with frame)
        if (seatItem.isReserved()) {
            new BottomSheetHostMic(HostLiveAudioActivity.this, seatItem, new BottomSheetHostMic.OnClickListner() {
                @Override
                public void onTakeMic() {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("position", i);
                    jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                    jsonObject.addProperty("userId", sessionManager.getUser().getId());
                    jsonObject.addProperty("name", sessionManager.getUser().getName());
                    jsonObject.addProperty("country", sessionManager.getUser().getCountry());
                    jsonObject.addProperty("agoraUid", liveUser.getAgoraUID());
                    jsonObject.addProperty("image", sessionManager.getUser().getImage());
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_PARTICIPATED, jsonObject);
//                hostPosition = i;
                }

                @Override
                public void onGiveMic() {
                    if (finalArray != null && finalArray.length() > 0) {
                        Log.e(TAG, "onGiveMic: Click>>>>>>>>>>>>>>>>>>>>>> if condition");

                        new BottomSheetViewersUsers(HostLiveAudioActivity.this, finalArray, userDummy -> {
                            try {
                                Log.e(TAG, "onGiveMic: >>>>>>>>>>>>>>>try catch");
//                            getUser(userDummy.get("userId").toString(), i, seatItem);
//                            userPosition = i;
                                Log.d(TAG, "onGiveMic: userDummy.toString() == " + userDummy.toString());
                                Log.d(TAG, "onGiveMic: userDummy.toString() == i " + i);
                                Log.d(TAG, "onGiveMic: userDummy.toString() == liveUser.getId() " + liveUser.getId());
                                Log.d(TAG, "onGiveMic: userDummy.toString() == liveUser.getLiveStreamingId() " + liveUser.getLiveStreamingId());
                                JsonObject jsonObject = new JsonObject();
                                jsonObject.addProperty("position", i);
                                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                                jsonObject.addProperty("liveUserId", liveUser.getLiveUserId());
                                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                                jsonObject.addProperty("agoraId", -1);
                                jsonObject.addProperty("name", userDummy.get("name").toString());
                                jsonObject.addProperty("country", userDummy.get("country").toString());
                                jsonObject.addProperty("agoraUid", -1);
                                jsonObject.addProperty("image", userDummy.get("image").toString());
                                jsonObject.addProperty("avatarFrame", userDummy.get("avatarFrameImage").toString());
                                MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_REQUESTED, jsonObject);
                                Log.d(TAG, "onGiveMic: emit(Const.EVENT_ADD_REQUESTED=== " + jsonObject.toString());
                            } catch (JSONException e) {
                                e.printStackTrace();
                                Log.d(TAG, "onGiveMic: catch  == " + e.getMessage());
                            }
                        });
                    } else {
                        Toast.makeText(HostLiveAudioActivity.this, R.string.there_s_no_user_to_invite_on_mic, Toast.LENGTH_SHORT).show();
                    }

                }

                @Override
                public void onLockMic() {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("position", i);
                    jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                    jsonObject.addProperty("lock", !seatItem.isLock());
                    jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_LOCK_SEAT, jsonObject);
                }

                @Override
                public void onMuteMic() {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("position", i);
                    jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                    jsonObject.addProperty("liveUserId", liveUser.getLiveUserId());
                    Log.d(TAG, "onMuteMic: liveUser.getLiveStreamingId() === " + liveUser.getLiveStreamingId());
                    jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject.addProperty("agoraId", seatItem.getAgoraUid());
                    jsonObject.addProperty("mute", (seatItem.isMute() == 1) ? 0 : 1);
                    jsonObject.addProperty("mutedUserId", seatItem.getUserId());
                    if (rtcEngine() != null) {
                        rtcEngine().muteRemoteAudioStream(seatItem.getAgoraUid(), true);
                    }
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, jsonObject);
                }

                @Override
                public void onCancelClick() {

                }

                @Override
                public void onClickRemove() {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("position", i);
                    jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                    jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
                }
            });
        }

        new BottomSheetHostMic(HostLiveAudioActivity.this, seatItem, new BottomSheetHostMic.OnClickListner() {
            @Override
            public void onTakeMic() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", i);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("userId", sessionManager.getUser().getId());
                jsonObject.addProperty("name", sessionManager.getUser().getName());
                jsonObject.addProperty("country", sessionManager.getUser().getCountry());
                jsonObject.addProperty("agoraUid", liveUser.getAgoraUID());
                jsonObject.addProperty("image", sessionManager.getUser().getImage());
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_PARTICIPATED, jsonObject);
//                hostPosition = i;

            }

            @Override
            public void onGiveMic() {
                if (finalArray != null && finalArray.length() > 0) {
                    Log.e(TAG, "onGiveMic: Click>>>>>>>>>>>>>>>>>>>>>> if condition");

                    new BottomSheetViewersUsers(HostLiveAudioActivity.this, finalArray, userDummy -> {
                        try {
                            Log.e(TAG, "onGiveMic: >>>>>>>>>>>>>>>try catch");
//                            getUser(userDummy.get("userId").toString(), i, seatItem);
//                            userPosition = i;
                            Log.d(TAG, "onGiveMic: userDummy.toString() ==  " + userDummy.toString());
                            Log.d(TAG, "onGiveMic: userDummy.toString() ==  i " + i);
                            Log.d(TAG, "onGiveMic: userDummy.toString() ==  liveUser.getId() " + liveUser.getId());
                            Log.d(TAG, "onGiveMic: userDummy.toString() ==  liveUser.getLiveStreamingId() " + liveUser.getLiveStreamingId());
                            JsonObject jsonObject = new JsonObject();
                            jsonObject.addProperty("position", i);
                            jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                            jsonObject.addProperty("userId", userDummy.get("userId").toString());
                            jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                            jsonObject.addProperty("name", userDummy.get("name").toString());
                            jsonObject.addProperty("country", userDummy.get("country").toString());
                            jsonObject.addProperty("agoraUid", -1);
                            jsonObject.addProperty("image", userDummy.get("image").toString());
                            jsonObject.addProperty("avatarFrame", userDummy.get("avatarFrameImage").toString());
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_REQUESTED, jsonObject);
                            Log.d(TAG, "onGiveMic: emit(Const.EVENT_ADD_REQUESTED=== " + jsonObject.toString());
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.d(TAG, "onGiveMic: catch  == " + e.getMessage());
                        }
                    });
                } else {
                    Toast.makeText(HostLiveAudioActivity.this, R.string.there_s_no_user_to_invite_on_mic, Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onLockMic() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", i);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("lock", !seatItem.isLock());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LOCK_SEAT, jsonObject);
            }

            @Override
            public void onMuteMic() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", i);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveUserId", liveUser.getLiveUserId());
                Log.d(TAG, "onMuteMic: liveUser.getLiveStreamingId() === " + liveUser.getLiveStreamingId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("agoraId", seatItem.getAgoraUid());
                jsonObject.addProperty("mute", (seatItem.isMute() == 1) ? 0 : 1);
                jsonObject.addProperty("mutedUserId", seatItem.getUserId());
                if (rtcEngine() != null) {
                    rtcEngine().muteRemoteAudioStream(seatItem.getAgoraUid(), true);
                }
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, jsonObject);
            }

            @Override
            public void onCancelClick() {

            }

            @Override
            public void onClickRemove() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", i);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());

                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);

            }
        });
    }

    public void onclickGiftIcon(View view) {
        if (!emojiBottomsheetFragment.isAdded()) {
            giftViewModel.users.clear();
            giftViewModel.users.add(new UserSelectableClass(new PkAudioLiveUserRoot.UsersItem.SeatItem(liveUser.getImage(), liveUser.getCountry(), true, liveUser.getName(), false, liveUser.getAgoraUID(), 0, true, liveUser.getId(), -1, false, liveUser.getLiveUserId())));

            if (liveUser.getSeat() != null) {
                liveUser.getSeat().stream().filter(PkAudioLiveUserRoot.UsersItem.SeatItem::isReserved).map(UserSelectableClass::new).forEach(giftViewModel.users::add);
            }
            emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");
        }
    }

    private void getUser(String userId, int postion, PkAudioLiveUserRoot.UsersItem.SeatItem seatItem) {
        if (isFinishing() || isDestroyed()) return;
        if (!customDialogClass.isShowing()) {
            customDialogClass.show();
        }
        userListPosition = postion;
        viewerListItem = seatItem;
        Log.d(TAG, "getUser: vali methos call thay che userListPosition ======" + userListPosition);
        Log.d(TAG, "getUser: vali methos call thay che viewerListItem ======" + viewerListItem);
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fromUserId", sessionManager.getUser().getId());
            jsonObject.put("toUserId", userId);
            Log.d(TAG, "getUser:request  " + jsonObject);
            MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER, jsonObject);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void getUser2(String userId) {
        if (isFinishing() || isDestroyed()) return;
        if (!customDialogClass.isShowing()) {
            customDialogClass.show();
        }
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fromUserId", sessionManager.getUser().getId());
            jsonObject.put("toUserId", userId);
            Log.d(TAG, "getUser:request  " + jsonObject);
            MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER_2, jsonObject);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void doUserTask(GuestProfileRoot.User userData, int postion, PkAudioLiveUserRoot.UsersItem.SeatItem seatItem) {

        new BottomSheetViewersUserProfile(this, seatItem, userData, new BottomSheetViewersUserProfile.OnClickListner() {
            @Override
            public void onUnMute(BottomSheetOnlineProfileBinding sheetDilogBinding) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", postion);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveUserId", liveUser.getLiveUserId());
                jsonObject.addProperty("mute", (seatItem.isMute() == 1 || seatItem.isMute() == 2) ? 0 : 2);
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("agoraId", seatItem.getAgoraUid());
                jsonObject.addProperty("mutedUserId", seatItem.getUserId());
                Log.e(TAG, "onUnMute: >>>>>>>>>>>>>>>>  " + seatItem.isMute());
                Log.e(TAG, "onUnMute: >>>>>>>>>>>>>>>> getAgoraUid  " + seatItem.getAgoraUid());
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, jsonObject);
                //   rtcEngine().muteRemoteAudioStream(seatItem.getAgoraUid(), seatItem.isMute() != 0);

                if (seatItem.isMute() == 1) {
                    sheetDilogBinding.txtMic.setText(getString(R.string.unmute_mic));
                    Glide.with(HostLiveAudioActivity.this).load(R.drawable.speaker_off).into(sheetDilogBinding.mute);
                } else {
                    sheetDilogBinding.txtMic.setText(getString(R.string.mute_mic));
                    Glide.with(HostLiveAudioActivity.this).load(R.drawable.speaker).into(sheetDilogBinding.mute);
                }
            }

            @Override
            public void onRemoveSeat() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", postion);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("userId", seatItem.getUserId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("name", sessionManager.getUser().getName());
                jsonObject.addProperty("country", sessionManager.getUser().getCountry());
                jsonObject.addProperty("agoraUid", liveUser.getAgoraUID());
                jsonObject.addProperty("removedUserID", seatItem.getUserId());
                jsonObject.addProperty("image", sessionManager.getUser().getImage());
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);

            }

            @Override
            public void onkickOut() {

                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", postion);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("removedUserID", seatItem.getUserId());
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
                }
                blockedUsersList.put(seatItem.getUserId());
                Log.d(TAG, "initLister: blocked " + blockedUsersList.toString());
                try {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put("blocked", blockedUsersList);
                    jsonObject1.put("type", "block");
                    jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject1.put("blockedUserId", seatItem.getUserId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }


//                new BottomSheetBlockTime(HostLiveAudioActivity.this, new BottomSheetBlockTime.BlockTimeListner() {
//
//                    @Override
//                    public void onehour(String blockUntil) {
//                        blockUntil = "1 hour";
//
//                        JsonObject jsonObject = new JsonObject();
//                        jsonObject.addProperty("position", postion);
//                        jsonObject.addProperty("liveUserMongoId", liveUser.getId());
//                        jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
//                        jsonObject.addProperty("removedUserID", seatItem.getUserId());
//                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
//                        blockedUsersList.put(seatItem.getUserId());
//                        Log.d(TAG, "initLister: blocked " + blockedUsersList.toString());
//                        try {
//                            JSONObject jsonObject1 = new JSONObject();
//                            jsonObject1.put("blocked", blockedUsersList);
//                            jsonObject1.put("type", "block");
//                            jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
//                            jsonObject1.put("blockedUserId", seatItem.getUserId());
//                            jsonObject1.put("blockUntil", blockUntil);
//                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//
//                    }
//
//                    @Override
//                    public void oneday(String blockUntil) {
//                        blockUntil = "1 day";
//
//                        JsonObject jsonObject = new JsonObject();
//                        jsonObject.addProperty("position", postion);
//                        jsonObject.addProperty("liveUserMongoId", liveUser.getId());
//                        jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
//                        jsonObject.addProperty("removedUserID", seatItem.getUserId());
//                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
//                        blockedUsersList.put(seatItem.getUserId());
//                        Log.d(TAG, "initLister: blocked " + blockedUsersList.toString());
//                        try {
//                            JSONObject jsonObject1 = new JSONObject();
//                            jsonObject1.put("blocked", blockedUsersList);
//                            jsonObject1.put("type", "block");
//                            jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
//                            jsonObject1.put("blockedUserId", seatItem.getUserId());
//                            jsonObject1.put("blockUntil", blockUntil);
//                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void lifetime(String blockUntil) {
//                        blockUntil = "lifetime";
//
//                        JsonObject jsonObject = new JsonObject();
//                        jsonObject.addProperty("position", postion);
//                        jsonObject.addProperty("liveUserMongoId", liveUser.getId());
//                        jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
//                        jsonObject.addProperty("removedUserID", seatItem.getUserId());
//                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
//                        blockedUsersList.put(seatItem.getUserId());
//                        Log.d(TAG, "initLister: blocked " + blockedUsersList.toString());
//                        try {
//                            JSONObject jsonObject1 = new JSONObject();
//                            jsonObject1.put("blocked", blockedUsersList);
//                            jsonObject1.put("type", "block");
//                            jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
//                            jsonObject1.put("blockedUserId", seatItem.getUserId());
//                            jsonObject1.put("blockUntil", blockUntil);
//                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                });

            }

            @Override
            public void inviteUser() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("position", postion);
                jsonObject.addProperty("liveUserMongoId", liveUser.getId());
                jsonObject.addProperty("userId", userData.getUserId());
                jsonObject.addProperty("liveStreamingId", liveUser.getLiveStreamingId());
                jsonObject.addProperty("name", userData.getName());
                jsonObject.addProperty("country", userData.getCountry());
                jsonObject.addProperty("agoraUid", -1);
                jsonObject.addProperty("image", userData.getImage());
                jsonObject.addProperty("avatarFrame", userData.getAvatarFrameImage());
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_REQUESTED, jsonObject);
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

    }

    @Override
    public void onErr(int err) {
        Log.d(TAG, "onErr: " + err);
    }

    @Override
    public void onConnectionLost() {
        Log.d(TAG, "onConnectionLost: ");
    }

    @Override
    public void onVideoStopped() {
        Log.d(TAG, "onVideoStopped: ");
    }


    @Override
    protected void onDestroy() {
        if (sessionManager != null && sessionManager.getUser() != null && sessionManager.getUser().isHost()) {
            if (hostAPICall != null) hostAPICall.stopApiCallLoop();
        }
        endLive();
        MySocketManager.getInstance().removeAudioRoomHandler(audioRoomHandler);
        MySocketManager.getInstance().removeSocketConnectHandler(socketConnectHandler);
        statsManager().clearAllData();
        if (giftQueue != null) giftQueue.clear();
        if (entryQueue != null) entryQueue.clear();
        if (cachedRankedUsers != null) cachedRankedUsers.clear();
        if (bookedSeatItemList != null) bookedSeatItemList.clear();
        
        if (binding != null) {
            binding.rvComments.setAdapter(null);
            binding.rvSeat.setAdapter(null);
            binding.rvViewUsers.setAdapter(null);
            binding.rvGift.setAdapter(null);
            binding = null;
        }
        super.onDestroy();
    }

    @Override
    public void onFirstRemoteVideoDecoded(int uid, int width, int height, int elapsed) {
    }

    @Override
    public void onLeaveChannel(IRtcEngineEventHandler.RtcStats stats) {
        Log.d(TAG, "onLeaveChannel: stts " + stats);
    }

    @Override
    public void onJoinChannelSuccess(String channel, int uid, int elapsed) {
        Log.d(TAG, "onJoinChannelSuccess: chanel " + channel + " uid" + uid + "  elapsed " + elapsed);
        this.uuid = uid;
    }

    @Override
    public void onUserOffline(int uid, int reason) {
        Log.d(TAG, "onUserOffline: " + uid + " reason" + reason);

    }

    @Override
    public void onUserJoined(int uid, int elapsed) {
        Log.d(TAG, "onUserJoined: " + uid + "  elapsed" + elapsed);
    }

    @Override
    public void onLastmileQuality(int quality) {

    }

    @Override
    public void onLastmileProbeResult(IRtcEngineEventHandler.LastmileProbeResult result) {

    }

    @Override
    public void onLocalVideoStats(IRtcEngineEventHandler.LocalVideoStats stats) {
        Log.d(TAG, "onLocalVideoStats: ");
        if (!statsManager().isEnabled()) return;

    }

    @Override
    public void onRtcStats(IRtcEngineEventHandler.RtcStats stats) {
        runOnUiThread(() -> {
            if (rtcStatsView != null && rtcStatsView.getVisibility() == VISIBLE) {
                rtcStatsView.setLocalStats(stats.rxKBitRate, stats.rxPacketLossRate, stats.txKBitRate, stats.txPacketLossRate);
            }
        });

    }

    @Override
    public void onNetworkQuality(int uid, int txQuality, int rxQuality) {
        if (!statsManager().isEnabled()) return;

        StatsData data = statsManager().getStatsData(uid);
        if (data == null) return;

        data.setSendQuality(statsManager().qualityToString(txQuality));
        data.setRecvQuality(statsManager().qualityToString(rxQuality));
    }

    @Override
    public void onRemoteVideoStats(IRtcEngineEventHandler.RemoteVideoStats stats) {

        RemoteStatsData data = (RemoteStatsData) statsManager().getStatsData(stats.uid);
        if (data == null) return;

        data.setWidth(stats.width);
        data.setHeight(stats.height);
        data.setFramerate(stats.rendererOutputFrameRate);
        data.setVideoDelay(stats.delay);
    }

    private Runnable hideAnimationRunnable = new Runnable() {
        @Override
        public void run() {
            binding.animationView1.setVisibility(View.GONE);
        }
    };

    @Override
    public void onAudioVolumeIndication(IRtcEngineEventHandler.AudioVolumeInfo[] speakers, int totalVolume) {
        runOnUiThread(() -> {
            if (totalVolume <= 0 || speakers == null) return;
            for (IRtcEngineEventHandler.AudioVolumeInfo info : speakers) {
                if (info.volume <= 8) continue;

                if (info.uid == 0) {
                    info.uid = liveUser.getAgoraUID();
                }

                if (seatAdapter != null) {
                    seatAdapter.onAudioVolumeIndicationSingle(info);
                }
            }
        });
    }


    @Override
    public void onActiveSpeaker(int uid) {
        Log.d(TAG, "onActiveSpeaker: " + uid);
    }

    @Override
    public void onAudioMixingStateChanged(int state, int reason) {

    }

    @Override
    public void onTokenPrivilegeWillExpire(String token) {
        Log.d(TAG, "onTokenPrivilegeWillExpire: ");
        try {
            if (rtcEngine() != null) {
                String tkn = RtcTokenBuilderSample.main(liveUser.getChannel(), sessionManager.getSetting().getAgoraKey(), sessionManager.getSetting().getAgoraCertificate());
                rtcEngine().renewToken(tkn);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void onRequestToken() {
        Log.d(TAG, "onRequestToken: ");
    }

    @Override
    public void onAudioRouteChanged(int routing) {

    }

    @Override
    public void onRemoteAudioStats(IRtcEngineEventHandler.RemoteAudioStats stats) {

        if (!statsManager().isEnabled()) return;

        RemoteStatsData data = (RemoteStatsData) statsManager().getStatsData(stats.uid);
        if (data == null) return;

        data.setAudioNetDelay(stats.networkTransportDelay);
        data.setAudioNetJitter(stats.jitterBufferDelay);
        data.setAudioLoss(stats.audioLossRate);
        data.setAudioQuality(statsManager().qualityToString(stats.quality));
    }

    @Override
    public void onChannelMediaRelayStateChanged(int state, int code) {

    }

    @Override
    public void onChannelMediaRelayEvent(int code) {

    }

    @Override
    public void onFirstLocalAudioFramePublished(int elapsed) {
        Log.d(TAG, "onFirstLocalAudioFramePublished: " + elapsed);
    }

    @Override
    public void onFirstRemoteAudioFrame(int uid, int elapsed) {
        Log.d(TAG, "onFirstRemoteAudioFrame: " + uid);
    }

    @Override
    public void onUserMuteAudio(int uid, boolean muted) {
        Log.d(TAG, "onUserMuteAudio: " + uid);
    }

    private Handler reactionHandler = new Handler();
    private Runnable currentReactionRunnable;
    private boolean isReactionRunning = false;

    public void setUpReaction(String image, ImageView imgHostReaction, int duration) {
        // If a reaction is already running, cancel it
        if (isReactionRunning && currentReactionRunnable != null) {
            reactionHandler.removeCallbacks(currentReactionRunnable);
            imgHostReaction.setImageDrawable(null); // Clear the current reaction
            isReactionRunning = false;
        }

        // Set up the new reaction
        isReactionRunning = true;
        Glide.with(this).load(image).listener(new RequestListener<Drawable>() {
            @Override
            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                isReactionRunning = false;
                return false;
            }

            @Override
            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                // Define a new runnable for the current reaction
                currentReactionRunnable = new Runnable() {
                    @Override
                    public void run() {
                        imgHostReaction.setImageDrawable(null); // Clear the reaction after the duration
                        isReactionRunning = false;
                    }
                };

                // Schedule the runnable to execute after the specified duration
                reactionHandler.postDelayed(currentReactionRunnable, duration);
                return false;
            }
        }).into(imgHostReaction);
    }
//    public void setUpReaction(String image,PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, ImageView imgHostReaction) {
//        Glide.with(this).load(image).into(imgHostReaction);
//        new Handler().postDelayed(() -> {
//            imgHostReaction.setImageDrawable(null);
//        }, 8000);
//    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK) {
            // ... (keep existing image pick logic)
            RequestOptions requestOptions = new RequestOptions();
            requestOptions = requestOptions.transforms(new CenterCrop(), new RoundedCorners(16));

            Glide.with(this).load(data.getData()).apply(requestOptions).into(binding.imgProfile);
            String[] filePathColumn = {DATA};
            Cursor cursor = this.getContentResolver().query(data.getData(), filePathColumn, null, null, null);
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
            picturePath = cursor.getString(columnIndex);
            cursor.close();

            RequestBody liveUserIdBody = RequestBody.create(MediaType.parse("text/plain"), liveUser.getLiveUserId());

            HashMap<String, RequestBody> map = new HashMap<>();
            MultipartBody.Part body = null;

            if (picturePath != null) {
                File file = new File(picturePath);
                RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
                body = MultipartBody.Part.createFormData("roomImage", file.getName(), requestFile);
            }
            map.put("liveUserId", liveUserIdBody);

            Call<RestResponse> call = RetrofitBuilder.create().updateRoomImage(map, body);
            call.enqueue(new Callback<RestResponse>() {
                @Override
                public void onResponse(@NonNull Call<RestResponse> call, Response<RestResponse> response) {

                    if (response.body() != null) {
                        if (response.body().isStatus()) {
                            Toast.makeText(HostLiveAudioActivity.this, R.string.room_image_updated, Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<RestResponse> call, Throwable t) {

                }
            });

        } else if (requestCode == REQUEST_CODE_CHOOSE_AUDIO && resultCode == RESULT_OK && data != null) {
            android.net.Uri uri = data.getData();
            if (uri != null) {
                String path = copyUriToFile(uri);
                if (path != null) {
                    File file = new File(path);
                    String name = file.getName();
                    long sizeBytes = file.length();
                    String sizeStr;
                    if (sizeBytes >= 1024 * 1024) {
                        sizeStr = String.format("%.2fM", sizeBytes / (1024.0 * 1024.0));
                    } else {
                        sizeStr = String.format("%.2fKB", sizeBytes / 1024.0);
                    }

                    // Add to bottom sheet list
                    BottomSheetAudioPlayer.addSelectedSong(this, new BottomSheetAudioPlayer.SongItem(name, "<Device>", sizeStr, path));

                    // Song added, but don't auto-open bottom sheet as per user request
                }
                // Optional: Auto-play the newly added song if desired,
                // but the user said "jb koi audio chalani ho uskay play pr click kry"
            }
        }
    }

    private String copyUriToFile(android.net.Uri uri) {
        try {
            java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            File tempFile = new File(getExternalFilesDir(null), "temp_audio_" + System.currentTimeMillis() + ".mp3");
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return tempFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void openAudioPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("audio/*");
        startActivityForResult(Intent.createChooser(intent, "Select Audio"), REQUEST_CODE_CHOOSE_AUDIO);
    }

    private void openAudioBottomSheet() {
        BottomSheetAudioPlayer audioSheet = new BottomSheetAudioPlayer();
        audioSheet.setPlayingState(isAudioPlaying, currentAudioPath,
                binding.tvAudioName != null ? binding.tvAudioName.getText().toString() : "", currentAudioVolume);
        audioSheet.setOnSongSelectedListener(new BottomSheetAudioPlayer.OnSongSelectedListener() {
            @Override
            public void onSongSelected(String path, String name) {
                if (path == null) {
                    openAudioPicker();
                    return;
                }
                if (rtcEngine() != null) {
                    rtcEngine().stopAudioMixing();
                    int res = rtcEngine().startAudioMixing(path, false, false, -1);
                    if (res == 0) {
                        currentAudioPath = path;
                        isAudioPlaying = true;
                        String fileName = name != null ? name : new java.io.File(path).getName();
                        if (fileName.contains(".")) {
                            fileName = fileName.substring(0, fileName.lastIndexOf('.'));
                        }
                        // binding.lytAudioPlayer.setVisibility(VISIBLE); // Hide as per user request
                        binding.tvAudioName.setText(fileName);
                        binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                    } else {
                        Toast.makeText(HostLiveAudioActivity.this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onPlayPauseToggle(boolean playing) {
                if (rtcEngine() == null) return;
                if (playing) {
                    rtcEngine().resumeAudioMixing();
                    isAudioPlaying = true;
                    binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                } else {
                    rtcEngine().pauseAudioMixing();
                    isAudioPlaying = false;
                    binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);
                }
            }

            @Override
            public void onStop() {
                if (rtcEngine() != null) rtcEngine().stopAudioMixing();
                isAudioPlaying = false;
                currentAudioPath = "";
                binding.lytAudioPlayer.setVisibility(GONE);
            }

            @Override
            public void onVolumeChanged(int progress) {
                currentAudioVolume = progress;
                if (rtcEngine() != null) {
                    rtcEngine().adjustAudioMixingVolume(progress);
                    rtcEngine().adjustAudioMixingPublishVolume(progress);
                }
            }
        });
        audioSheet.show(getSupportFragmentManager(), "audioPlayerSheet");
    }

    private String formatCoins(String value) {
        try {
            double num = Double.parseDouble(value);
            if (num >= 1_000_000_000) {
                double val = num / 1_000_000_000.0;
                return val % 1 == 0 ? String.format("%.0fB", val) : String.format("%.1fB", val);
            } else if (num >= 1_000_000) {
                double val = num / 1_000_000.0;
                return val % 1 == 0 ? String.format("%.0fM", val) : String.format("%.1fM", val);
            } else if (num >= 1_000) {
                double val = num / 1_000.0;
                return val % 1 == 0 ? String.format("%.0fK", val) : String.format("%.1fK", val);
            } else {
                return String.valueOf((long) num);
            }
        } catch (Exception e) {
            return value;
        }
    }

    private void setupAudioPlayerControls() {
        binding.btnAudioPlayPause.setOnClickListener(v -> {
            if (rtcEngine() == null) return;
            if (isAudioPlaying) {
                rtcEngine().pauseAudioMixing();
                isAudioPlaying = false;
                binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);
            } else {
                rtcEngine().resumeAudioMixing();
                isAudioPlaying = true;
                binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
            }
        });

        binding.btnAudioStop.setOnClickListener(v -> {
            if (rtcEngine() != null) rtcEngine().stopAudioMixing();
            isAudioPlaying = false;
            currentAudioPath = "";
            binding.lytAudioPlayer.setVisibility(GONE);
        });

        binding.btnAudioNext.setOnClickListener(v -> openAudioBottomSheet());
    }

    @Override
    public void finish() {
        super.finish();
        statsManager().clearAllData();

    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: isFinishing ===== " + isFinishing());
//        if (!isFinishing()) {
//            confirmedEndLive();
//        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.getUser().isHost()) {
            hostAPICall.startApiCallLoop();
        }
    }

    private void setSvg(String avatar, SVGAImageView svgImage) {
        if (avatar == null || avatar.isEmpty() || svgImage == null) {
            if (svgImage != null) {
                svgImage.setTag(null);
                svgImage.setImageDrawable(null);
                svgImage.stopAnimation();
                svgImage.setVisibility(View.GONE);
            }
            return;
        }
        Log.d(TAG, "setSvg: Background SVGA / Avatar Frame requested. URL: " + avatar);

        String fullUrl = avatar.startsWith("http") ? avatar : com.app.eveninglive.retrofit.Const.IMAGE_URL + avatar;

        if (svgImage.getTag() != null && svgImage.getTag().equals(fullUrl)) {
            if (svgImage.getVisibility() != View.VISIBLE) svgImage.setVisibility(View.VISIBLE);
            return;
        }

        svgImage.setTag(fullUrl);
        svgImage.setVisibility(View.VISIBLE);
        
        try {
            svgaParser.decodeFromURL(new URL(fullUrl), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        if (fullUrl.equals(svgImage.getTag())) {
                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                            svgImage.setImageDrawable(drawable);
                            svgImage.startAnimation();
                        }
                    });
                }

                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        if (fullUrl.equals(svgImage.getTag())) {
                            svgImage.setTag(null);
                            svgImage.setVisibility(View.GONE);
                        }
                    });
                }
            }, null);
        } catch (MalformedURLException e) {
            svgImage.setTag(null);
            Log.e(TAG, "setSvg: Malformed URL: " + fullUrl);
        }
    }

    private void processNextGift() {
        if (isFinishing() || giftQueue.isEmpty()) {
            isGiftDisplaying = false;
            return;
        }

        isGiftDisplaying = true;
        JSONObject giftJson = giftQueue.poll();
        Log.d(TAG, "processNextGift: Polled gift from queue. Remaining: " + giftQueue.size() + ", Gift: " + (giftJson != null ? giftJson.toString() : "null"));
        if (giftJson == null) {
            processNextGift();
            return;
        }

        try {
            long receivedTimeStamp = giftJson.optLong("timeStamp", 0);

            if (timeStamp != receivedTimeStamp) {
                timeStamp = receivedTimeStamp;

                JSONObject giftObj = null;
                Object giftMaybe = giftJson.opt("gift");
                if (giftMaybe instanceof String) {
                    try {
                        giftObj = new JSONObject((String) giftMaybe);
                    } catch (JSONException e) {
                        Log.e(TAG, "processNextGift: Error parsing gift string: " + e.getMessage());
                    }
                } else if (giftMaybe instanceof JSONObject) {
                    giftObj = (JSONObject) giftMaybe;
                }

                if (giftObj != null) {
                    GiftRoot.GiftItem giftData = new Gson().fromJson(giftObj.toString(), GiftRoot.GiftItem.class);
                    if (giftData != null) {
                        String finalGiftLink = null;
                        List<GiftRoot.GiftItem> giftItemList = sessionManager.getGiftsList(giftData.getCategory());
                        for (GiftRoot.GiftItem item : giftItemList) {
                            if (giftData.getId().equals(item.getId())) {
                                if (item.getType() == 2 && item.getSvgaImage() != null && !item.getSvgaImage().isEmpty()) {
                                    finalGiftLink = "https://admin.cutelive.site/" + item.getSvgaImage();
                                } else {
                                    finalGiftLink = "https://admin.cutelive.site/" + item.getImage();
                                }
                                Log.d(TAG, "processNextGift: Identified gift in session list. Type: " + item.getType() + ", Image: " + item.getImage() + ", SvgaImage: " + item.getSvgaImage());
                                break;
                            }
                        }

                        if (finalGiftLink == null && giftObj != null) {
                            String img = giftObj.optString("image");
                            if (img != null && !img.isEmpty()) {
                                finalGiftLink = "https://admin.cutelive.site/" + img;
                                Log.d(TAG, "processNextGift: Using fallback gift link from socket data: " + finalGiftLink);
                            }
                        }
                        String name = giftJson.optString("userName", "User");
                        giftData.setName(name);
                        String receivername = giftJson.optString("receiverUserName", "User");
                        giftData.setReceiverUserName(Collections.singletonList(receivername));

                        Log.d(TAG, "processNextGift: Displaying gift: " + giftData.getName() + " (Type: " + giftData.getType() + "), Link: " + finalGiftLink);

                        if (giftData.getType() == 2) {
                            if (finalGiftLink != null && (finalGiftLink.toLowerCase().endsWith(".png") || finalGiftLink.toLowerCase().endsWith(".jpg") || finalGiftLink.toLowerCase().endsWith(".jpeg") || finalGiftLink.toLowerCase().endsWith(".webp") || finalGiftLink.toLowerCase().endsWith(".gif"))) {
                                handleImageGift(finalGiftLink, giftData);
                            } else {
                                handleSVGAGift(finalGiftLink, giftJson, giftObj, giftData);
                            }
                        } else {
                            handleImageGift(finalGiftLink, giftData);
                        }
                    } else {
                        processNextGift();
                    }
                } else {
                    processNextGift();
                }
            } else {
                processNextGift();
            }
        } catch (Exception e) {
            e.printStackTrace();
            processNextGift();
        }
    }

    private void handleImageGift(String giftLink, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;
        List<GiftRoot.GiftItem> singleGiftList = new ArrayList<>();
        singleGiftList.add(giftData);
        giftReceiveAdapter.addData(singleGiftList);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing()) {
                giftReceiveAdapter.remove(giftData);
                processNextGift();
            }
        }, 3000);
    }

    private void handleSVGAGift(String giftLink, JSONObject jsonObject, JSONObject giftObj, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;

        // Check for Global (One-to-One) Gift
        if (giftLink != null && giftLink.contains("one_to_one")) {
            handleGlobalGiftAnimation(giftLink, jsonObject, giftData);
            return;
        }

        // Check for CP Gift
        boolean isCP = jsonObject.optBoolean("isCPGift", false) ||
                jsonObject.optBoolean("isCP", false) ||
                (giftObj != null && (giftObj.optBoolean("isCPGift", false) ||
                        giftObj.optString("giftType", "").equalsIgnoreCase("cp") ||
                        giftObj.optString("categoryName", "").toLowerCase().contains("cp") ||
                        giftObj.optString("categoryName", "").toLowerCase().contains("couple")));

        if (!isCP && giftLink != null) {
            String linkLower = giftLink.toLowerCase();
            if (linkLower.contains("cp_banner") || linkLower.contains("cp_gift") || linkLower.contains("couple_gift")) {
                isCP = true;
            }
        }

        if (isCP) {
            handleCpGiftAnimation(giftLink, jsonObject, giftData);
            return;
        }

        Log.d(TAG, "handleSVGAGift: Starting SVGA Animation. Link: " + giftLink + ", Gift: " + giftData.getName());
        binding.svgaImage.setVisibility(VISIBLE);
        SVGAImageView imageView = binding.svgaImage;

        try {
            Log.d(TAG, "handleSVGAGift: Parsing URL: " + giftLink);
            URL url = new URL(giftLink);
            svgaParser.decodeFromURL(url, new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    Log.d(TAG, "handleSVGAGift: Parsing successful. Duration (frames): " + svgaVideoEntity.getFrames() + ", FPS: " + svgaVideoEntity.getFPS());
                    runOnUiThread(() -> {
                        if (isFinishing()) return;

                        Log.d(TAG, "handleSVGAGift: Setting video item and starting animation.");
                        binding.svgaImage.setVideoItem(svgaVideoEntity);
                        binding.svgaImage.startAnimation();

                        try {
                            Glide.with(HostLiveAudioActivity.this)
                                    .load(RayziUtils.getImageFromNumber(giftData.getCount()))
                                    .into(binding.imgSvgaGiftCount);
                        } catch (Exception e) {
                            Log.e(TAG, "handleSVGAGift: Glide error: " + e.getMessage());
                        }

                        String name = jsonObject.optString("userName", "User");
                        String receivername = jsonObject.optString("receiverUserName", "User");
                        String receiverNames = receivername.replace("[", "").replace("]", "").replace("\"", "");

                        binding.tvSvgaGiftUserName.setText(name + " Sent a gift to " + receiverNames);
                        binding.lytSvgagift.setVisibility(VISIBLE);

                        float fps = svgaVideoEntity.getFPS();
                        if (fps <= 0) fps = 20;
                        long animationDurationMillis = (long) ((float) svgaVideoEntity.getFrames() / fps * 1000L);
                        Log.d(TAG, "handleSVGAGift: Calculated duration: " + animationDurationMillis + "ms");

                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                Log.d(TAG, "handleSVGAGift: Animation finished. Cleaning up.");
                                if (binding != null) {
                                    binding.svgaImage.setVisibility(GONE);
                                    binding.lytSvgagift.setVisibility(GONE);
                                    binding.svgaImage.stepToFrame(0, false);
                                    binding.svgaImage.stopAnimation();
                                }
                                processNextGift();
                            }
                        }, animationDurationMillis);
                    });
                }

                @Override
                public void onError() {
                    Log.e(TAG, "handleSVGAGift: SVGA Parsing FAILED for URL: " + giftLink);
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            if (binding != null) {
                                binding.svgaImage.setVisibility(GONE);
                                binding.lytSvgagift.setVisibility(GONE);
                            }
                            // FALLBACK: If SVGA fails, show as a normal image gift
                            Log.d(TAG, "handleSVGAGift: Falling back to handleImageGift for link: " + giftLink);
                            handleImageGift(giftLink, giftData);
                        }
                    });
                }
            }, null);
        } catch (Exception e) {
            e.printStackTrace();
            processNextGift();
        }
    }

    private void handleGlobalGiftAnimation(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;
        Log.d(TAG, "handleGlobalGiftAnimation: Starting Global Gift SVGA. Link: " + giftLink + ", From: " + jsonObject.optString("userName") + " To: " + jsonObject.optString("receiverUserName"));
        binding.lytGlobalGift.setVisibility(VISIBLE);
        SVGAImageView imageView = binding.svgaGlobalGift;

        svgaParser.decodeFromAssets("svga_gift_one_to_one.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    imageView.setImageDrawable(drawable);
                    imageView.startAnimation();

                    String name = jsonObject.optString("userName", "User");
                    String receivername = jsonObject.optString("receiverUserName", "User");
                    receivername = receivername.replace("[", "").replace("]", "").replace("\"", "");

                    if (binding.tvGlobalGiftSender != null) binding.tvGlobalGiftSender.setText(name);
                    if (binding.tvGlobalGiftReceiver != null) binding.tvGlobalGiftReceiver.setText(receivername);

                    String userImage = jsonObject.optString("userImage", jsonObject.optString("image", ""));
                    if (!userImage.isEmpty()) {
                        String finalUserImage = userImage.startsWith("http") ? userImage : "https://admin.cutelive.site/" + userImage;
                        Glide.with(HostLiveAudioActivity.this).load(finalUserImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftSender);
                    }

                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty()) {
                        String finalReceiverImage = receiverImage.startsWith("http") ? receiverImage : "https://admin.cutelive.site/" + receiverImage;
                        Glide.with(HostLiveAudioActivity.this).load(finalReceiverImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftReceiver);
                    }

                    float fps_g = svgaVideoEntity.getFPS();
                    if (fps_g <= 0) fps_g = 20;
                    long animationDurationMillis = (long) ((float) svgaVideoEntity.getFrames() / fps_g * 1000L);

                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!isFinishing()) {
                            binding.lytGlobalGift.setVisibility(GONE);
                            binding.svgaGlobalGift.clear();
                            processNextGift();
                        }
                    }, animationDurationMillis);
                });
            }

            @Override
            public void onError() {
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        binding.lytGlobalGift.setVisibility(GONE);
                        processNextGift();
                    }
                });
            }
        }, null);
    }

    private void handleCpGiftAnimation(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;
        Log.d(TAG, "handleCpGiftAnimation: Starting CP Gift SVGA. Link: " + giftLink + ", From: " + jsonObject.optString("userName") + " To: " + jsonObject.optString("receiverUserName"));
        binding.lytCpGift.setVisibility(VISIBLE);
        SVGAImageView imageView = binding.svgaCpGift;

        svgaParser.decodeFromAssets("gift_cp_banner_2.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    imageView.setImageDrawable(drawable);
                    imageView.startAnimation();

                    String name = jsonObject.optString("userName", "User");
                    String receivername = jsonObject.optString("receiverUserName", "User");
                    receivername = receivername.replace("[", "").replace("]", "").replace("\"", "");

                    if (binding.tvCpGiftSender != null) binding.tvCpGiftSender.setText(name);
                    if (binding.tvCpGiftReceiver != null) binding.tvCpGiftReceiver.setText(receivername);

                    String userImage = jsonObject.optString("userImage", jsonObject.optString("image", ""));
                    if (!userImage.isEmpty()) {
                        String finalUserImage = userImage.startsWith("http") ? userImage : "https://admin.cutelive.site/" + userImage;
                        Glide.with(HostLiveAudioActivity.this).load(finalUserImage).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftSender);
                    }

                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty()) {
                        String finalReceiverImage = receiverImage.startsWith("http") ? receiverImage : "https://admin.cutelive.site/" + receiverImage;
                        Glide.with(HostLiveAudioActivity.this).load(finalReceiverImage).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftReceiver);
                    }

                    float fps_c = svgaVideoEntity.getFPS();
                    if (fps_c <= 0) fps_c = 20;
                    long animationDurationMillis = (long) ((float) svgaVideoEntity.getFrames() / fps_c * 1000L);

                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!isFinishing()) {
                            binding.lytCpGift.setVisibility(GONE);
                            binding.svgaCpGift.clear();
                            processNextGift();
                        }
                    }, animationDurationMillis);
                });
            }

            @Override
            public void onError() {
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        binding.lytCpGift.setVisibility(GONE);
                        processNextGift();
                    }
                });
            }
        }, null);
    }

    private void triggerNextEntryEffect() {
        if (isEntryEffectRunning || entryQueue.isEmpty() || isFinishing()) return;

        isEntryEffectRunning = true;
        JSONObject jsonObject = entryQueue.poll();
        Log.d(TAG, "triggerNextEntryEffect: STARTING for " + jsonObject.optString("userName") + ", SVGA: " + jsonObject.optString("entrySvga"));

        try {
            String userName = jsonObject.optString("userName", "User");
            String userImage = jsonObject.optString("image", "");
            String avatarFrame = jsonObject.optString("avatarFrame", "");
            String entrySvga = jsonObject.optString("entrySvga", "");

            LiveStramComment arrivedComment = new LiveStramComment(
                    userName + " has arrived",
                    sessionManager.getUser(),
                    true,
                    liveUser.getLiveStreamingId(),
                    "", "comment", "");
            viewModel.liveStramCommentAdapter.addSingleComment(arrivedComment);
            scrollAdapterLogic();

            binding.svgImage.clear();
            binding.layEntry.setVisibility(VISIBLE);

            if (!entrySvga.isEmpty()) {
                svgaParser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + entrySvga), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            binding.svgImage.setImageDrawable(new SVGADrawable(svgaVideoEntity));
                            binding.svgImage.startAnimation();

                            long animDuration = (long) (svgaVideoEntity.getFrames() / (double) svgaVideoEntity.getFPS() * 1000L);
                            if (animDuration < 3000) animDuration = 4000;

                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                Animation outAnim = AnimationUtils.loadAnimation(HostLiveAudioActivity.this, R.anim.slide_out_right);
                                outAnim.setAnimationListener(new Animation.AnimationListener() {
                                    @Override
                                    public void onAnimationStart(Animation animation) {}
                                    @Override
                                    public void onAnimationEnd(Animation animation) {
                                        if (binding != null) {
                                            binding.layEntry.setVisibility(View.GONE);
                                            binding.svgImage.clear();
                                        }
                                        isEntryEffectRunning = false;
                                        triggerNextEntryEffect();
                                    }
                                    @Override
                                    public void onAnimationRepeat(Animation animation) {}
                                });
                                if (binding != null) binding.nameLyt.startAnimation(outAnim);
                            }, animDuration);
                        });
                    }

                    @Override
                    public void onError() {
                        runOnUiThread(() -> {
                            handleEntryFallback();
                        });
                    }
                }, null);
            } else {
                handleEntryFallback();
            }

            binding.userName.setText(userName);
            if (!userImage.isEmpty()) {
                Glide.with(this).load(userImage).circleCrop().into(binding.userImage);
            }
            if (!avatarFrame.isEmpty()) {
                setSvg(avatarFrame, binding.avatarFrameImage);
            }

            Animation animation = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            animation.setFillAfter(true);
            binding.nameLyt.startAnimation(animation);

        } catch (Exception e) {
            e.printStackTrace();
            handleEntryFallback();
        }
    }

    private void handleEntryFallback() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Animation outAnim = AnimationUtils.loadAnimation(HostLiveAudioActivity.this, R.anim.slide_out_right);
            outAnim.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}
                @Override
                public void onAnimationEnd(Animation animation) {
                    binding.layEntry.setVisibility(View.GONE);
                    binding.svgImage.clear();
                    isEntryEffectRunning = false;
                    triggerNextEntryEffect();
                }
                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            binding.nameLyt.startAnimation(outAnim);
        }, 3000);
    }

    private void onDiceClick() {
        int random = new Random().nextInt(6) + 1;
        String diceName = "dice_" + random;
        LiveStramComment liveStramComment = new LiveStramComment(diceName, sessionManager.getUser(), false, liveUser.getLiveStreamingId(), "", "dice", "");
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));
        }
    }
}
