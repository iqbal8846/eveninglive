package com.app.eveninglive.audioLive;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import android.Manifest;

import android.annotation.SuppressLint;

import android.content.Intent;

import android.content.pm.PackageManager;

import android.graphics.drawable.Drawable;

import android.net.Uri;

import android.os.Build;

import android.os.Bundle;

import android.os.Handler;

import android.os.Looper;

import android.text.TextUtils;

import androidx.core.app.ActivityCompat;

import android.util.Log;

import android.view.Gravity;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.view.animation.Animation;

import android.view.animation.AnimationUtils;

import android.widget.ImageView;

import android.view.animation.TranslateAnimation;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.core.content.ContextCompat;

import androidx.databinding.DataBindingUtil;

import androidx.lifecycle.ViewModelProviders;

import androidx.recyclerview.widget.GridLayoutManager;

import androidx.recyclerview.widget.LinearLayoutManager;

import androidx.recyclerview.widget.RecyclerView;



import com.app.eveninglive.bottomsheets.BottomSheetAudioPlayer;

import com.app.eveninglive.bottomsheets.BottomSheetRoomRanking;
import com.app.eveninglive.modelclass.GiftCount;

import com.bumptech.glide.Glide;

import com.bumptech.glide.load.DataSource;

import com.bumptech.glide.load.engine.DiskCacheStrategy;

import com.bumptech.glide.load.engine.GlideException;

import com.bumptech.glide.request.RequestListener;

import com.bumptech.glide.request.target.Target;

import com.app.eveninglive.MainApplication;

import com.app.eveninglive.R;

import com.app.eveninglive.RayziUtils;

import com.app.eveninglive.SessionManager;

import com.app.eveninglive.activity.CpRankingActivity;

import com.app.eveninglive.activity.ProfileStyle2Activity;

import com.app.eveninglive.adapter.GiftReceiveAdapter;

import com.app.eveninglive.agora.AgoraBaseActivity;

import com.app.eveninglive.agora.stats.RemoteStatsData;

import com.app.eveninglive.agora.stats.StatsData;

import com.app.eveninglive.agora.token.RtcTokenBuilderSample;

import com.app.eveninglive.audioLive.reactions.BottomSheetReactions;

import com.app.eveninglive.audioLive.reactions.ReactionsViewModel;

import com.app.eveninglive.bottomsheets.BottomSheetAudioRoomPasscode;

import com.app.eveninglive.bottomsheets.BottomSheetReport_g;

import com.app.eveninglive.bottomsheets.UserProfileBottomSheet;

import com.app.eveninglive.databinding.ActivityWatchAudioLiveBinding;
import com.app.eveninglive.databinding.AudienceMoreOptionsSheetBinding;

import com.app.eveninglive.databinding.ItemSeatBinding;

import com.app.eveninglive.emoji.EmojiBottomsheetFragment;

import com.app.eveninglive.emoji.UserSelectableClass;

import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameCasino;

import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameList;

import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameTeenPatti;

import com.app.eveninglive.liveGame.dialog.DialogGame;

import com.app.eveninglive.modelclass.GiftRoot;

import com.app.eveninglive.modelclass.GuestProfileRoot;

import com.app.eveninglive.modelclass.LiveStramComment;

import com.app.eveninglive.modelclass.SVipPlanRoot;

import com.app.eveninglive.modelclass.UserRoot;

import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;

import com.app.eveninglive.popups.PopupBuilder;

import com.app.eveninglive.retrofit.Const;

import com.app.eveninglive.retrofit.UserApiCall;

import com.app.eveninglive.socket.AudioRoomHandler;

import com.app.eveninglive.socket.MySocketManager;

import com.app.eveninglive.socket.SocketConnectHandler;

import com.app.eveninglive.utils.FloatingButtonService;

import io.socket.emitter.Emitter;

import com.app.eveninglive.viewModel.EmojiSheetViewModel;

import com.app.eveninglive.viewModel.ViewModelFactory;

import com.app.eveninglive.viewModel.WatchLiveViewModel;

import com.google.gson.Gson;

import com.google.gson.JsonElement;

import com.google.gson.JsonObject;

import com.google.gson.JsonParser;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.opensource.svgaplayer.SVGADrawable;

import com.opensource.svgaplayer.SVGADynamicEntity;

import com.opensource.svgaplayer.SVGAImageView;

import com.opensource.svgaplayer.SVGAParser;

import com.opensource.svgaplayer.SVGAVideoEntity;



import org.json.JSONArray;

import org.json.JSONException;

import org.json.JSONObject;



import java.net.MalformedURLException;

import java.net.URL;

import java.util.ArrayList;

import java.util.ArrayList;

import java.util.Arrays;

import java.util.Calendar;

import java.util.Collections;

import java.util.HashSet;

import java.util.LinkedList;

import java.util.List;

import java.util.Queue;

import java.util.Random;

import java.util.Set;

import java.util.stream.Collectors;



import eightbitlab.com.blurview.RenderScriptBlur;

import io.agora.rtc.Constants;

import io.agora.rtc.IRtcEngineEventHandler;

import io.branch.indexing.BranchUniversalObject;

import io.branch.referral.util.ContentMetadata;

import io.branch.referral.util.LinkProperties;



public class WatchAudioLiveActivity extends AgoraBaseActivity {

    private static final String TAG = "watchliveact";

    private static int MY_UID = 0;

    ActivityWatchAudioLiveBinding binding;

    boolean isMuteByHost = false;

    SessionManager sessionManager;

    String token = "";

    EmojiBottomsheetFragment emojiBottomsheetFragment;

    List<PkAudioLiveUserRoot.UsersItem.SeatItem> bookedSeatItemList = new ArrayList<>();

    WatchLiveViewModel viewModel;

    PkAudioLiveUserRoot.UsersItem host;

    EmojiSheetViewModel giftViewModel;

    int uuid;

    private static final int PICK_AUDIO_REQUEST = 1111;

    private boolean isAudioPlaying = false;
    private String currentAudioPath = "";
    private int currentAudioVolume = 50;

    ArrayList<PkAudioLiveUserRoot.UsersItem.SeatItem> coHostList = new ArrayList<>();

    SeatAdapter seatAdapter;

    List<String> uidlist = new ArrayList<>();

    List<GiftCount> giftCounts = new ArrayList<>();

    int selfPosition = -1;

    UserProfileBottomSheet userProfileBottomSheet;

    GridLayoutManager gridLayoutManager;

    boolean isHost = false;

    JSONArray blockedUsersList = new JSONArray();

    long animationDurationMillis;

    List<GiftRoot.GiftItem> giftList = new ArrayList<>();

    GiftReceiveAdapter giftReceiveAdapter = new GiftReceiveAdapter();

    private static final int SPEAKING_THRESHOLD = 8; // minimum volume to consider as speaking

    private final Handler speakingAnimHandler = new Handler(Looper.getMainLooper());

    private final Runnable hostHideAnimRunnable = new Runnable() {

        @Override

        public void run() {

            binding.animationView1.setVisibility(GONE);

        }

    };



    private boolean isUserProfileRequested = false;

    private boolean isProcessingSeatClick = false;

    private boolean hostExists;

    private SVGAParser svgaParser;

    private long lastOnViewUpdateTime = 0;

    private static final long ON_VIEW_UPDATE_INTERVAL = 1000; // 1 second throttle

    private JSONArray pendingFinalArray = null;



    private Queue<JSONObject> giftQueue = new LinkedList<>();
    private boolean isGiftDisplaying = false;
    private long timeStamp;
    private final Set<String> displayedGifts = new HashSet<>();
    private Queue<JSONObject> entryQueue = new LinkedList<>();
    private boolean isEntryEffectRunning = false;
    private Queue<String> vipEntryQueue = new LinkedList<>();
    private boolean isVipEntryRunning = false;
    private BottomSheetRoomRanking bottomSheetRoomRanking;





    private String formatNumber(long num) {

        if (num >= 1_000_000_000) {

            double val = (double) num / 1_000_000_000.0;

            return val % 1 == 0 ? String.format("%.0fB", val) : String.format("%.1fB", val);

        } else if (num >= 1_000_000) {

            double val = (double) num / 1_000_000.0;

            return val % 1 == 0 ? String.format("%.0fM", val) : String.format("%.1fM", val);

        } else if (num >= 1_000) {

            double val = (double) num / 1_000.0;

            return val % 1 == 0 ? String.format("%.0fK", val) : String.format("%.1fK", val);

        } else {

            return String.valueOf(num);

        }

    }

    private List<com.app.eveninglive.modelclass.RankedUserRoot.RankedUser> cachedRankedUsers = new java.util.ArrayList<>();

    AudioRoomHandler audioRoomHandler = new AudioRoomHandler() {

        @Override

        public void onTotalRoomcoins(Object[] args) {

            if (args.length > 0 && args[0] != null) {

                runOnUiThread(new Runnable() {

                    @Override

                    public void run() {

                        Log.d(TAG, "run: =====watch roomcoin " + args[0].toString());

                        try {

                            long totalCoins = (long) Double.parseDouble(args[0].toString());

                            binding.tvRcoins.setText(formatNumber(totalCoins));

                        } catch (Exception e) {

                            binding.tvRcoins.setText(args[0].toString());

                        }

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

                            long coinsValue = (long) jsonObject.optDouble("coins", 0);



                            GiftCount giftCount = new GiftCount();

                            giftCount.setId(receiverId);

                            giftCount.setCoins(coinsValue);



                            if (host != null && receiverId.equals(host.getLiveUserId())) {

                                binding.tvLikes.setText(formatNumber(coinsValue));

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
                    try {
                        com.google.gson.Gson gson = new com.google.gson.Gson();
                        com.app.eveninglive.modelclass.RankedUserRoot rankedUserRoot = gson.fromJson(args[0].toString(), com.app.eveninglive.modelclass.RankedUserRoot.class);
                        Log.d(TAG, "onRankedUser: data received " + args[0].toString());
                        if (rankedUserRoot != null && rankedUserRoot.getRankedUser() != null) {
                            cachedRankedUsers = rankedUserRoot.getRankedUser();
                            if (bottomSheetRoomRanking != null) {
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

            runOnUiThread(() -> {



                if (args[0] != null) {

                    Log.d(TAG, "onAudioLiveHostRemove: ====" + args[0].toString());

                    String data = args[0].toString();

                    Log.d(TAG, "onAudioLiveHostRemove: " + data);



                    if (!data.isEmpty()) {

                        try {

                            JSONObject jsonObject = new JSONObject(data);

                            hostExists = jsonObject.optBoolean("isHostExists", false);



                            if (hostExists) {

                                binding.mainHostProfileImage.setUserImage(host.getImage(), host.getAvatarFrameImage(), 20);

                                binding.mainHostProfileImage.setVisibility(VISIBLE);

                                setSvg(host.getAvatarFrameImage(), binding.avatarFrame);

                                binding.ivPlaceholder.setVisibility(GONE);

                            } else {

                                binding.ivPlaceholder.setVisibility(VISIBLE);

                                binding.mainHostProfileImage.setVisibility(GONE);

                            }



                        } catch (JSONException e) {

                            e.printStackTrace();

                        }

                    }

                }

            });

        }



        @Override

        public void onHostEnter(Object[] args) {

            if (args.length > 0 && args[0] != null) {

                runOnUiThread(new Runnable() {

                    @Override

                    public void run() {

                        Log.d(TAG, "run: ====enter host");



                    }

                });

            }

        }



        @Override

        public void onLiveEndByEnd(Object[] args) {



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

        public void onGift(Object[] args) {



            runOnUiThread(() -> {

                if (args.length > 0 && args[0] != null) {

                    String data = args[0].toString();

                    Log.d(TAG, "onGift0: =================" + args[0].toString());

                    try {

                        JSONObject jsonObject = new JSONObject(data);

                        if (jsonObject.opt("gift") != null) {
                            // Add the gift data to the queue with a size limit to prevent OOM
                            if (giftQueue.size() < 20) {
                                giftQueue.add(jsonObject);
                                Log.d(TAG, "onGift: Gift added to queue. Queue size: " + giftQueue.size() + ", Data: " + jsonObject.toString());

                                if (!isGiftDisplaying) {
                                    processNextGift();
                                }
                            } else {
                                Log.w(TAG, "onGift: Gift queue full, skipping display");
                            }
                        }

                    } catch (JSONException e) {

                        e.printStackTrace();

                    }

                }



                if (args.length > 1 && args[1] != null) {  // gift sender user

//                    Log.d(TAG, "user string   : " + args[1].toString());

                    Log.d(TAG, "onGift1: =================" + args[1].toString());

                    try {

                        JSONObject jsonObject = new JSONObject(args[1].toString());

                        UserRoot.User user = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);

                        if (user != null) {

                            Log.d(TAG, ":getted user    " + user.toString());

                            if (user.getId().equals(sessionManager.getUser().getId())) {

                                sessionManager.saveUser(user);

                                giftViewModel.localUserCoin.setValue(user.getDiamond());

                            }

                        }
                    } catch (JSONException e) {

                        e.printStackTrace();

                    }

                }

                if (args.length > 2 && args[2] != null) {   // host

//                    Log.d(TAG, "host string   : " + args[2].toString());

                    Log.d(TAG, "onGift2: =================" + args[2].toString());

                    try {

                        // NEW LOGIC TO UPDATE ROOM RANKING MANUALLY
                        JSONObject giftData = new JSONObject(args[0].toString());
                        long coinsSent = giftData.optLong("coin", 0);
                        if (coinsSent > 0 && args.length > 1 && args[1] != null) {
                            com.app.eveninglive.modelclass.UserRoot.User senderUser = new com.google.gson.Gson().fromJson(args[1].toString(), com.app.eveninglive.modelclass.UserRoot.User.class);
                            if (senderUser != null && senderUser.getId() != null) {
                                synchronized (cachedRankedUsers) {
                                    boolean found = false;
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

                        JSONObject jsonObject = new JSONObject(args[2].toString());

                        UserRoot.User user = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);

                        if (user != null && user.getId().equals(host.getLiveUserId())) {

                            Log.d(TAG, ":getted host    " + user.toString());

//                            binding.tvRcoins.setText(String.valueOf(host.getRCoin()));

//                            updateCoin = updateCoin + coin;

//                            sessionManager.saveInt("updateCoin",updateCoin);

//                            binding.tvRcoins.setText(String.valueOf(updateCoin));



                        }

                    } catch (JSONException e) {

                        e.printStackTrace();

                    }



                }

            });



        }



        @Override
        public void onView(Object[] args) {
            runOnUiThread(() -> {
                if (args.length > 0 && args[0] != null) {
                    try {
                        JSONArray jsonArray = new JSONArray(args[0].toString());
                        JSONArray finalArray = new JSONArray();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            
                            // Check for nested viewUserData
                            if (jsonObject.has("viewUserData")) {
                                jsonObject = jsonObject.getJSONObject("viewUserData");
                            }
                            
                            if (jsonObject.optBoolean("isAdd", true)) {
                                finalArray.put(jsonObject);
                            }
                        }

                        long currentTime = System.currentTimeMillis();
                        if (currentTime - lastOnViewUpdateTime > ON_VIEW_UPDATE_INTERVAL) {
                            lastOnViewUpdateTime = currentTime;
                            viewModel.liveViewUserAdapter.addData(finalArray);
                            binding.tvViewUserCount.setText(RayziUtils.format(finalArray.length()));
                            binding.lytviewcount.setVisibility(View.VISIBLE);
                        } else {
                            pendingFinalArray = finalArray;
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                if (pendingFinalArray != null && System.currentTimeMillis() - lastOnViewUpdateTime >= ON_VIEW_UPDATE_INTERVAL) {
                                    lastOnViewUpdateTime = System.currentTimeMillis();
                                    viewModel.liveViewUserAdapter.addData(pendingFinalArray);
                                    binding.tvViewUserCount.setText(RayziUtils.format(pendingFinalArray.length()));
                                    binding.lytviewcount.setVisibility(View.VISIBLE);
                                    pendingFinalArray = null;
                                }
                            }, ON_VIEW_UPDATE_INTERVAL);
                        }
                        Log.d(TAG, "onView: Views count: " + jsonArray.length());

                        // Periodically clear the displayed gifts set to avoid memory leak
                        if (displayedGifts != null && displayedGifts.size() > 500) {
                            displayedGifts.clear();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                // Check if a new user joined (often provided in args[1] of view event)
                if (args.length > 1 && args[1] != null) {
                    try {
                        Log.d(TAG, "onView: New user joined from args[1]: " + args[1].toString());
                        userJoinedListner.call(args[1]);
                    } catch (Exception e) {
                        Log.e(TAG, "onView: Error handling join from args[1]: " + e.getMessage());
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

            if (args[0] != null) {



                runOnUiThread(() -> {

                    String data = args[0].toString();

                    Log.d(TAG, "onLessParticipants: data ==== " + data);

                    if (data.equals(MY_UID)) {

                        if (rtcEngine() != null) {

                            rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);

                        }

                        selfPosition = -1;

                    }

                });



            }

        }



        @Override

        public void onMuteSeat(Object[] args) {

            Log.d(TAG, "onMuteSeat: " + args[0].toString());

            if (args[0] != null) {

                runOnUiThread(() -> {

                    String data = args[0].toString();

                    try {

                        JSONObject json = new JSONObject(data);

                        int seatPosition = json.getInt("position");



                        if (json.getInt("position") == -1) {

                            int mute = json.getInt("mute");

                            Log.d("mute======", "onMuteSeat: ====" + mute);

                            if (json.getInt("mute") == 1 || json.getInt("mute") == 2) {

                                binding.btnMute.setVisibility(VISIBLE);

                            } else {

                                binding.btnMute.setVisibility(GONE);

                            }

                        }



                        if (json.getInt("position") != -1) {

                            if (json.has("agoraId")) {

                                if (bookedSeatItemList != null && seatPosition >= 0 && seatPosition < bookedSeatItemList.size() && bookedSeatItemList.get(seatPosition).getAgoraUid() == json.getInt("agoraId")) {

                                    int mute = json.getInt("mute");

                                    String seatUserId = bookedSeatItemList.get(seatPosition).getUserId();

                                    String localUserId = sessionManager.getUser().getId();

                                    if (seatUserId != null && seatUserId.equals(localUserId)) {

                                        if (mute == 2) {

                                            isMuteByHost = true;

                                            viewModel.isMuted = true;

                                            binding.btnMute.setEnabled(false);

                                            binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.mute_blocked));

                                        } else if (mute == 1) {

                                            isMuteByHost = false;

                                            viewModel.isMuted = true;

                                            binding.btnMute.setEnabled(true);

                                            binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

                                        } else {

                                            isMuteByHost = false;

                                            viewModel.isMuted = false;

                                            binding.btnMute.setEnabled(true);

                                            binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));

                                        }

                                        if (rtcEngine() != null) {

                                            rtcEngine().muteLocalAudioStream(viewModel.isMuted);

                                        }

                                        Log.d(TAG, "onMuteSeat: isMute isMuteByHost===== " + isMuteByHost);

                                        Log.d(TAG, "onMuteSeat: isMute viewModel.isMuted===== " + viewModel.isMuted);

                                    }

                                }

                            }

                        } else {

                            if (json.getInt("mute") == 1 || json.getInt("mute") == 2) {

                                binding.btnMute.setVisibility(VISIBLE);

                            } else {

                                binding.btnMute.setVisibility(GONE);

                            }

                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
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

                        host.setBackground(image);

                        Glide.with(WatchAudioLiveActivity.this)

                                .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + image)

                                .diskCacheStrategy(DiskCacheStrategy.ALL)

                                .into(binding.mainImg);

                    } catch (JSONException e) {

                        e.printStackTrace();

                    }

                }

            });



        }



        @Override

        public void onSeat(Object[] args) {

            if (args.length > 0 && args[0] != null) {

                Log.d(TAG, "onSeat: listener ma listen thya che =================" + args[0].toString());

                Log.d("onAudioVolumeIndication", ": seat listner" + args[0]);



                runOnUiThread(new Runnable() {

                    @Override

                    public void run() {

                        String data = args[0].toString();

                        Log.d("onAudioVolumeIndication", "initLister: usr sty1 " + data);

                        JsonParser parser = new JsonParser();

                        JsonElement mJson = parser.parse(data);

                        Log.d("onAudioVolumeIndication", "initLister: usr sty2 " + mJson);

                        Gson gson = new Gson();



                        JSONObject jsonObject = null;

                        try {

                            jsonObject = new JSONObject(data);

                            hostExists = jsonObject.optBoolean("isHostExists", false);



                            JSONObject audioConfig = jsonObject.optJSONObject("audioConfig");

                            int isHostMute = (audioConfig != null) ? audioConfig.optInt("isHostMute", 0) : 0;



                            Log.d("mute======", "seat: ========" + isHostMute);



                            if (isHostMute == 1) {

                                // binding.btnMute.setVisibility(VISIBLE);

                            } else {

                                // binding.btnMute.setVisibility(GONE);

                            }

                            Log.d("&&&&&", "run: === watch setishostmute + " + isHostMute);

                            Log.d(TAG, "run: hostExists==== hostExists" + hostExists);



                            if (hostExists) {
                                binding.mainHostProfileImage.setUserImage(host.getImage(), "", 0);
                                binding.mainHostProfileImage.setVisibility(VISIBLE);
                                setSvg(host.getAvatarFrameImage(), binding.avatarFrame);
                                binding.ivPlaceholder.setVisibility(GONE);
                            } else {
                                binding.ivPlaceholder.setVisibility(VISIBLE);
                                binding.mainHostProfileImage.setVisibility(GONE);
                                binding.avatarFrame.setVisibility(GONE);
                                binding.avatarFrame.setTag(null);
                                binding.avatarFrame.setImageDrawable(null);
                                binding.avatarFrame.stopAnimation();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }



                        PkAudioLiveUserRoot.UsersItem userData = gson.fromJson(mJson, PkAudioLiveUserRoot.UsersItem.class);
                        if (userData == null) return;

                        if (userData.getAudioRoomConfig() != null) {

                            host.setAudioRoomConfig(userData.getAudioRoomConfig());

                        }

                        host.setSeat(userData.getSeat());

                        host.setrCoin(userData.getRCoin());

                        binding.tvRcoins.setText(String.valueOf(userData.getRCoin()));

                        if (userData.getSeat() != null) {
                            bookedSeatItemList = userData.getSeat();
                        }

                        runOnUiThread(() -> {

                            if (host != null && host.getSeat() != null && host.getSeat().size() >= 14) {

                                gridLayoutManager.setSpanCount(5); // Change to 5 columns when item count is 16 or more

                            } else {

                                gridLayoutManager.setSpanCount(4); // Default back to 4 columns for less than 16 items

                            }

                            // Update seat list with current data; prepareSeatList handles null appropriately
                            List<PkAudioLiveUserRoot.UsersItem.SeatItem> combinedList = prepareSeatList(userData.getSeat());
                            seatAdapter.updateData(combinedList);



                            if (binding.hostProfileLyt != null) {

                                binding.hostProfileLyt.setVisibility(View.GONE);

                            }

                        });

                        coHostList.clear();

                        if (userData.getSeat() != null) {
                            for (int i = 0; i < userData.getSeat().size(); i++) {

                                if (userData.getSeat().get(i).getUserId() != null) {

                                    coHostList.add(userData.getSeat().get(i));

                                }

                            }
                        }



                        Log.d(TAG, "doWork: ======> Position " + selfPosition);

                        int currentSeatSize = (host != null && host.getSeat() != null) ? host.getSeat().size() : 0;
                        Log.d(TAG, "doWork: ======> Seat Size " + currentSeatSize);



                        // Refresh our role based on the updated seat list

                        PkAudioLiveUserRoot.UsersItem.SeatItem updatedSelfPos = getSelfPositionFromSeat();

                        if (updatedSelfPos != null) {

                            isHost = true;

                            binding.btnMute.setVisibility(VISIBLE);

                            selfPosition = updatedSelfPos.getPosition();

                            Log.d(TAG, "onSeat: I am still a broadcaster at position " + selfPosition);

                        } else if (host != null && host.getLiveUserId().equals(sessionManager.getUser().getId())) {

                            // Fallback for room owner

                            isHost = true;

                            binding.btnMute.setVisibility(VISIBLE);

                        } else {

                            isHost = false;

                            binding.btnMute.setVisibility(GONE);

                            selfPosition = -1;

                        }



                        // If the user's seat position is greater or equal than the updated seat size, remove them from their seat.

                        if (selfPosition >= currentSeatSize && currentSeatSize > 0) {

                            JsonObject jsonObject1 = new JsonObject();

                            jsonObject1.addProperty("position", selfPosition);

                            jsonObject1.addProperty("liveUserMongoId", host.getId());

                            jsonObject1.addProperty("liveStreamingId", host.getLiveStreamingId());

                            if (MySocketManager.getInstance().getSocket() != null) {
                                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject1);
                            }

                            Log.d(TAG, "doWork: become audence");

                            if (rtcEngine() != null) {

                                rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);

                                rtcEngine().disableVideo();

                            }

                            isHost = false;

                            binding.btnMute.setVisibility(GONE);

                            selfPosition = -1;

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

                        Log.d(TAG, "onBlock: BBKK blocklist " + blockedList.length());

                        for (int i = 0; i < blockedList.length(); i++) {

                            Log.d(TAG, "block user : " + blockedList.get(i).toString());

                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {

                                Toast.makeText(WatchAudioLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();

                                new Handler(Looper.myLooper()).postDelayed(() -> confirmEndLive(), 500);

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

            Log.d(TAG, "onBlock:onBanned " + args[0].toString());

            runOnUiThread(() -> {

                if (args[0] != null) {

                    Object data = args[0];

                    try {

                        JSONObject jsonObject = new JSONObject(data.toString());

                        JSONArray blockedList = jsonObject.getJSONArray("blocked");

                        Log.d(TAG, "onBlock: BBKK blocklist " + blockedList.length());

                        for (int i = 0; i < blockedList.length(); i++) {

                            Log.d(TAG, "block user : " + blockedList.get(i).toString());

                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {

                                Toast.makeText(WatchAudioLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();

                                new Handler(Looper.myLooper()).postDelayed(() -> confirmEndLive(), 500);

                            }

                        }



                    } catch (JSONException e) {

                        e.printStackTrace();

                    }

                }

            });

        }



        @Override

        public void onBannedUserlist(Object[] args) {



        }



        @Override

        public void onBlockuseralert(Object[] args) {

            Log.d(TAG, "onBlock:onBlockuseralert " + args[0].toString());

            runOnUiThread(() -> {

                Toast.makeText(WatchAudioLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();

                confirmEndLive();

            });

        }



        @Override

        public void onGetUser(Object[] args) {

            Log.d(TAG, "onGetUser: " + args[0].toString());

            runOnUiThread(() -> {

                if (args != null && args.length > 0 && args[0] != null) {

                    try {

                        String data = args[0].toString();

                        JsonParser parser = new JsonParser();
                        JsonElement mJson = parser.parse(data);
                        Gson gson = new Gson();

                        GuestProfileRoot.User userData =
                                gson.fromJson(mJson, GuestProfileRoot.User.class);

                        if (userData != null && !isFinishing() && !isDestroyed()) {

                            if (isUserProfileRequested) {
                                if (userData.getUserId().equals(host.getLiveUserId())) {
                                    userProfileBottomSheet.show(true, userData, host.getLiveStreamingId(), false);
                                } else {
                                    userProfileBottomSheet.show(false, userData, "", false);
                                }
                                isUserProfileRequested = false;
                            }

                            // Check self-entry
                            Log.d(TAG, "onGetUser: Checking self-entry. isUserJoined="
                                    + isUserJoined + ", userId=" + userData.getUserId()
                                    + ", sessionUserId=" + sessionManager.getUser().getId());

                            if (!isUserJoined &&
                                    userData.getUserId().equals(sessionManager.getUser().getId())) {

                                Log.d(TAG, "onGetUser: Triggering self-entry effect");

                                isUserJoined = true;

                                JSONObject selfJoinObj = new JSONObject();
                                selfJoinObj.put("userName", userData.getName());
                                selfJoinObj.put("image", userData.getImage());
                                selfJoinObj.put("avatarFrame", userData.getAvatarFrameImage());
                                selfJoinObj.put("isVIP", userData.isIsVIP());

                                if (userData.getLiveJoinSvga() != null) {
                                    selfJoinObj.put("entrySvga",
                                            userData.getLiveJoinSvga().getImage());
                                }

                                userJoinedListner.call(selfJoinObj);
                            }
                        }

                    } catch (Exception e) {
                        Log.e(TAG, "onGetUser parse error: " + e.getMessage());
                    }

                    // Safe Dialog dismiss
                    try {
                        if (!isFinishing() && !isDestroyed()
                                && customDialogClass != null
                                && customDialogClass.isShowing()) {

                            customDialogClass.dismiss();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Dialog dismiss error: " + e.getMessage());
                    }
                }

            });

        }



        @Override

        public void onGetUser2(Object[] args) {

            Log.d(TAG, "onGetUser2: " + args[0].toString());

            runOnUiThread(() -> {

                if (args[0] != null) {

                    String data = args[0].toString();

                    JsonParser parser = new JsonParser();

                    JsonElement mJson = parser.parse(data);

                    Gson gson = new Gson();

                    GuestProfileRoot.User userData = gson.fromJson(mJson, GuestProfileRoot.User.class);



                    if (userData != null && !isFinishing()) {

                        if (userData.getUserId().equals(host.getLiveUserId())) {

                            userProfileBottomSheet.show(true, userData, host.getLiveStreamingId(), false);

                        } else {

                            userProfileBottomSheet.show(false, userData, "", false);

                        }

                    }

                    customDialogClass.dismiss();

                }

            });

        }



        @Override

        public void onInvite(Object[] args) {

            runOnUiThread(new Runnable() {

                @Override

                public void run() {



                    if (args[0] != null) {

                        try {

                            JSONObject jsonObject1 = new JSONObject(args[0].toString());



                            Log.d(TAG, "call:inviteListner " + args[0]);

                            String id = jsonObject1.getString("userId");

                            if (id.equalsIgnoreCase(sessionManager.getUser().getId())) {

                                new PopupBuilder(WatchAudioLiveActivity.this).showPkRequestPopup(getString(R.string.audio_request_received_from) + host.getName(), host.getImage(), host.getAvatarFrameImage(), "Accept", "Decline", new PopupBuilder.OnMultButtonPopupLister() {

                                    @Override

                                    public void onClickCountinue() {

                                        JsonObject jsonObject = new JsonObject();

                                        try {

                                            jsonObject.addProperty("position", jsonObject1.getInt("position"));

                                            jsonObject.addProperty("liveUserMongoId", host.getId());

                                            jsonObject.addProperty("userId", sessionManager.getUser().getId());

                                            jsonObject.addProperty("name", sessionManager.getUser().getName());

                                            jsonObject.addProperty("country", sessionManager.getUser().getCountry());

                                            jsonObject.addProperty("agoraUid", MY_UID);

                                            jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());

                                            jsonObject.addProperty("image", sessionManager.getUser().getImage());

                                            jsonObject.addProperty("avatarFrame", sessionManager.getUser().getAvatarFrameImage());

                                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_PARTICIPATED, jsonObject);



                                            int mute = jsonObject1.getInt("mute");



                                            Log.d(TAG, "onClickCountinue: =======" + mute);



                                            int currentState = mute;

                                            if (currentState == 0) {

                                                currentState = viewModel.isMuted ? 1 : 0;

                                            }

                                            PkAudioLiveUserRoot.UsersItem.SeatItem selfPos = getSelfPositionFromSeat();

                                            if (selfPos != null && selfPos.isMute() == 2) {

                                                currentState = 2;

                                            }



                                            becomeHost(selfPos, true);

                                            selfPosition = jsonObject1.getInt("position");

                                            Log.d(TAG, "doWork: CURRENTSTSTE MUTE : " + currentState);

                                            if (currentState == 2) {

                                                isMuteByHost = true;

                                                viewModel.isMuted = true;

                                                binding.btnMute.setEnabled(false);

                                                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.mute_blocked));

                                            } else if (currentState == 1) {

                                                isMuteByHost = false;

                                                viewModel.isMuted = true;

                                                binding.btnMute.setEnabled(true);

                                                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

                                            } else {

                                                isMuteByHost = false;

                                                viewModel.isMuted = false;

                                                binding.btnMute.setEnabled(true);

                                                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));



                                            }

                                            if (rtcEngine() != null) {

                                                rtcEngine().muteLocalAudioStream(viewModel.isMuted);

                                            }



                                        } catch (JSONException e) {

                                            e.printStackTrace();

                                        }



                                    }



                                    @Override

                                    public void onClickCancel() {



                                    }

                                });

                            }



                        } catch (JSONException e) {

                            e.printStackTrace();

                        }

                    }



                }



            });



        }



        @Override

        public void onLiveEnd(Object[] argr) {

            if (argr[0] != null) {

                if (!isFinishing()) {

                    confirmEndLive();

                }

            }

        }



        @Override

        public void onReactionReceived(Object[] args1) {

            Log.d(TAG, "onReactionRecived: ");

            if (args1.length > 0 && args1[0] != null) {

                runOnUiThread(() -> {

                    try {

                        JSONObject jsonObject = new JSONObject(args1[0].toString());

                        if (jsonObject.getInt("position") == -1) {

                            UserRoot.User user = new Gson().fromJson(jsonObject.getString("user"), UserRoot.User.class);

                            LiveStramComment liveStramComment = new LiveStramComment("", user, false, host.getLiveStreamingId(), jsonObject.getString("image"), "reaction", "");



                            viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment);

                            scrollAdapterLogic();



                        } else if (jsonObject.getInt("position") == -2) {

                            setUpReaction(jsonObject.getString("image"), binding.imgReactionFloat, 7000);

                        } else {

                            RecyclerView.LayoutManager layoutManager = binding.rvSeat.getLayoutManager();

                            if (layoutManager instanceof LinearLayoutManager) {

                                LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;

                                int seatPosition = jsonObject.getInt("position");
                                int adapterPosition = -1;
                                for (int i = 0; i < seatAdapter.getList().size(); i++) {
                                    if (seatAdapter.getList().get(i).getPosition() == seatPosition) {
                                        adapterPosition = i;
                                        break;
                                    }
                                }

                                if (adapterPosition < 0 || adapterPosition >= seatAdapter.getItemCount()) {
                                    Log.w(TAG, "onReactionReceived: invalid seatPosition=" + seatPosition + " adapterPosition=" + adapterPosition + " payload=" + jsonObject);
                                    return;
                                }

                                // Get the View at the specified position from the LayoutManager

                                View itemView = linearLayoutManager.findViewByPosition(adapterPosition);

                                // Now you can use itemView to access the ViewBinding object if you have one

                                if (itemView != null) {

                                    @NonNull ItemSeatBinding seatBinding = DataBindingUtil.bind(itemView);

                                    PkAudioLiveUserRoot.UsersItem.SeatItem seatItem = seatAdapter.getList().get(adapterPosition);

                                    setUpReaction(jsonObject.getString("image"), seatItem, seatBinding.imgHostReaction, 7000);

                                }

                            }



                        }



                    } catch (JSONException e) {

                        throw new RuntimeException(e);

                    }

                });

            }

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

                        host.setRoomImage(args[0].toString());

                        Glide.with(WatchAudioLiveActivity.this).load(args[0].toString()).into(binding.imgProfile);

                    }

                });

            }

        }



    };

    private void triggerVipEntryEffect() {
        Log.d(TAG, "triggerVipEntryEffect: called. isRunning=" + isVipEntryRunning + ", queueSize=" + vipEntryQueue.size());
        if (isVipEntryRunning || vipEntryQueue.isEmpty() || isFinishing()) return;

        isVipEntryRunning = true;

        String userName = vipEntryQueue.poll();
        Log.d(TAG, "triggerVipEntryEffect: STARTING for " + userName + ", SVGA: vip0_banner.svga");
        Log.d(TAG, "triggerVipEntryEffect: starting for " + userName);

        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || binding == null) {
                isVipEntryRunning = false;
                triggerVipEntryEffect();
                return;
            }
            binding.tvVipName.setText(userName + "\nHas Arrived");
            binding.lytVipEntry.setVisibility(VISIBLE);

            svgaParser.decodeFromAssets("vip0_banner.svga", new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            isVipEntryRunning = false;
                            triggerVipEntryEffect();
                            return;
                        }
                        SVGADrawable drawable = new SVGADrawable(videoEntity);
                        binding.ivVipBanner.setImageDrawable(drawable);
                        binding.ivVipBanner.startAnimation();

                        int screenWidth = getResources().getDisplayMetrics().widthPixels;

                        TranslateAnimation slideIn = new TranslateAnimation(-screenWidth, 0, 0, 0);
                        slideIn.setDuration(1000);
                        slideIn.setFillAfter(true);

                        slideIn.setAnimationListener(new Animation.AnimationListener() {
                            @Override
                            public void onAnimationStart(Animation animation) {}

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    if (isFinishing() || isDestroyed() || binding == null) {
                                        isVipEntryRunning = false;
                                        triggerVipEntryEffect();
                                        return;
                                    }
                                    TranslateAnimation slideOut = new TranslateAnimation(0, screenWidth, 0, 0);
                                    slideOut.setDuration(1000);
                                    slideOut.setFillAfter(true);
                                    slideOut.setAnimationListener(new Animation.AnimationListener() {
                                        @Override
                                        public void onAnimationStart(Animation animation) {}

                                        @Override
                                        public void onAnimationEnd(Animation animation) {
                                            if (binding != null) {
                                                binding.lytVipEntry.setVisibility(GONE);
                                            }
                                            isVipEntryRunning = false;
                                            triggerVipEntryEffect();
                                        }

                                        @Override
                                        public void onAnimationRepeat(Animation animation) {}
                                    });
                                    if (binding != null) binding.lytVipEntry.startAnimation(slideOut);
                                }, 1000);
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) {}
                        });

                        binding.lytVipEntry.startAnimation(slideIn);
                    });
                }

                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        isVipEntryRunning = false;
                        triggerVipEntryEffect();
                    });
                }
            }, null);
        });
    }

    private void triggerNextEntryEffect() {
        Log.d(TAG, "triggerNextEntryEffect: called. isRunning=" + isEntryEffectRunning + ", queueSize=" + entryQueue.size());
        if (isEntryEffectRunning || entryQueue.isEmpty() || isFinishing()) return;

        isEntryEffectRunning = true;
        JSONObject jsonObject = entryQueue.poll();
        Log.d(TAG, "triggerNextEntryEffect: STARTING for " + jsonObject.optString("userName") + ", SVGA: " + jsonObject.optString("entrySvga"));
        Log.d(TAG, "triggerNextEntryEffect: starting for json=" + (jsonObject != null ? jsonObject.toString() : "null"));

        try {
            String userName = jsonObject.optString("userName", "User");
            String userImage = jsonObject.optString("image", "");
            String avatarFrame = jsonObject.optString("avatarFrame", "");
            String entrySvga = jsonObject.optString("entrySvga", "");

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
                                Animation outAnim = AnimationUtils.loadAnimation(WatchAudioLiveActivity.this, R.anim.slide_out_right);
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
            Animation outAnim = AnimationUtils.loadAnimation(WatchAudioLiveActivity.this, R.anim.slide_out_right);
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
        }, 3000);
    }



    SocketConnectHandler socketConnectHandler = new SocketConnectHandler() {

        @Override
        public void onConnect() {
            Log.d(TAG, "onConnect: Socket connected successfully");
            if (MySocketManager.getInstance().getSocket() != null) {
                // Add user joined/left listeners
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

                jsonObject.put("liveStreamingId", host.getLiveStreamingId());

                jsonObject.put("userId", sessionManager.getUser().getId());

                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.LIVE_REJOIN, jsonObject);

            } catch (JSONException e) {

                throw new RuntimeException(e);

            }

        }

    };

    private BottomSheetReactions bottomSheetReactions;

    private boolean isUserJoined = false;

    private boolean firstTime = false;



    private Emitter.Listener userJoinedListner = args -> {
        Log.d(TAG, "userJoinedListner: Event received. Args length: " + args.length);
        if (args.length > 0 && args[0] != null) {
            runOnUiThread(() -> {
                try {
                    Log.d(TAG, "userJoinedListner: Processing join data: " + args[0].toString());
                    JSONObject jsonObject;
                    if (args[0] instanceof JSONObject) {
                        jsonObject = (JSONObject) args[0];
                    } else {
                        jsonObject = new JSONObject(args[0].toString());
                    }
                    String userName = jsonObject.optString("userName", jsonObject.optString("name", "User"));
                    String userImage = jsonObject.optString("image", "");
                    String userId = jsonObject.optString("userId", "");
                    boolean isVIP = jsonObject.optBoolean("isVIP", false) || jsonObject.optBoolean("isSvip", false) || jsonObject.optBoolean("isVip", false);

                    Log.d(TAG, "userJoinedListner: userName=" + userName + ", isVIP=" + isVIP);

                    // Create User object for comment adapter
                    UserRoot.User joinedUser = new UserRoot.User();
                    joinedUser.setName(userName);
                    joinedUser.setImage(userImage);
                    joinedUser.setUserId(userId);
                    joinedUser.setVIP(isVIP);

                    // Show 'has arrived' message
                    Log.d(TAG, "userJoinedListner: Adding 'has arrived' comment for " + userName);
                    LiveStramComment joinComment = new LiveStramComment(userName + " has arrived", joinedUser, true, host.getLiveStreamingId(), "", "comment", "");
                    viewModel.liveStramCommentAdapter.addSingleComment(joinComment);
                    scrollAdapterLogic();

                    // Trigger entry effect with queue limits
                    if (isVIP) {
                        Log.d(TAG, "userJoinedListner: Adding to VIP queue");
                        if (vipEntryQueue.size() < 20) {
                            vipEntryQueue.add(userName);
                            triggerVipEntryEffect();
                        }
                    } else {
                        Log.d(TAG, "userJoinedListner: Adding to Normal queue");
                        if (entryQueue.size() < 20) {
                            entryQueue.add(jsonObject);
                            triggerNextEntryEffect();
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            });
        }
    };



    private Emitter.Listener userLeftListner = args -> {

        if (args.length > 0 && args[0] != null) {

            runOnUiThread(() -> {

                try {

                    JSONObject jsonObject = new JSONObject(args[0].toString());

                    String userName = jsonObject.getString("userName");

                    String userId = jsonObject.getString("userId");



                    // Show leave message for all users (REMOVED: as per user request)

                    /*LiveStramComment leaveComment = new LiveStramComment(userName + " left the room", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");

                    viewModel.liveStramCommentAdapter.addSingleComment(leaveComment);

                    binding.rvComments.scrollToPosition(0);*/

                } catch (JSONException e) {

                    e.printStackTrace();

                }

            });

        }

    };



    private void scrollAdapterLogic() {

        binding.rvComments.scrollToPosition(0);

    }



    private void updateSeatFunction(SeatItem seat) {

//        becomeHost();

        if (seat.isMute() == 1) {

            if (seat.getUserId() != null && seat.getUserId().equalsIgnoreCase(sessionManager.getUser().getId()))

                rtcEngine().muteLocalAudioStream(seat.isMute() == 1);

            rtcEngine().enableLocalAudio(false);

            Toast.makeText(this, "muted", Toast.LENGTH_SHORT).show();

        }

    }



    @SuppressLint("SetTextI18n")

    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_watch_audio_live);
        svgaParser = com.app.eveninglive.MainApplication.getSharedParser();



        MySocketManager.getInstance().addAudioRoomHandler(audioRoomHandler);
        MySocketManager.getInstance().addSocketConnectHandler(socketConnectHandler);

        // Register listeners immediately if socket is already connected
        if (MySocketManager.getInstance().getSocket() != null && MySocketManager.getInstance().getSocket().connected()) {
            Log.d(TAG, "onCreate: Socket already connected, registering listeners");
            MySocketManager.getInstance().getSocket().on("userJoined", userJoinedListner);
            MySocketManager.getInstance().getSocket().on("userLeft", userLeftListner);
        }



        giftViewModel = ViewModelProviders.of(this, new ViewModelFactory(new EmojiSheetViewModel()).createFor()).get(EmojiSheetViewModel.class);

        ReactionsViewModel reactionsViewModel = ViewModelProviders.of(this, new ViewModelFactory(new ReactionsViewModel()).createFor()).get(ReactionsViewModel.class);

        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new WatchLiveViewModel()).createFor()).get(WatchLiveViewModel.class);



        sessionManager = new SessionManager(this);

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

        svgaParser = com.app.eveninglive.MainApplication.getSharedParser();

        userProfileBottomSheet = new UserProfileBottomSheet(this);

        emojiBottomsheetFragment = new EmojiBottomsheetFragment(true);

        viewModel.initLister();

        giftViewModel.initEmojiSheet(this);

        giftViewModel.getGiftCategory();



        bottomSheetReactions = new BottomSheetReactions(this);

        reactionsViewModel.loadReactions(bottomSheetReactions::loadData);



        Intent intent = getIntent();

        String userStr = intent.getStringExtra(Const.DATA);

        boolean isNotification = intent.getBooleanExtra(Const.isNotification, false);



        if (isNotification) {

            ((MainApplication) getApplication()).initAgora(WatchAudioLiveActivity.this);

        }



        if (userStr != null && !userStr.isEmpty()) {

            host = new Gson().fromJson(userStr, PkAudioLiveUserRoot.UsersItem.class);

            token = host.getToken();



            binding.tvRcoins.setText(String.valueOf(host.getRCoin()));



            // DEBUG LOGGING

            android.util.Log.d("WatchAudioLive", "RoomName: '" + host.getRoomName() + "', RoomImage: '" + host.getRoomImage() + "'");

            android.util.Log.d("WatchAudioLive", "HostName: '" + host.getName() + "', HostImage: '" + host.getImage() + "'");



            // Top Bar - Always show Room Info

            String topBarImage = (host.getRoomImage() != null && !host.getRoomImage().isEmpty()) ? host.getRoomImage() : host.getImage();

            String topBarName = (host.getRoomName() != null && !host.getRoomName().isEmpty()) ? host.getRoomName() : host.getName();



            binding.tvName.setText(topBarName);
            RayziUtils.marqueeText(binding.tvName);
            binding.tvUniqueId.setText(getString(R.string.id) + ": " + host.getUniqueId());



            // Load top bar image

            android.util.Log.d("WatchAudioLive", "Loading top bar image: " + topBarImage);

            if (!isFinishing() && !isDestroyed()) {

                Glide.with(this)

                        .load(topBarImage)

                        .apply(MainApplication.requestOptions)

                        .error(R.drawable.profile_placeholder)

                        .circleCrop()

                        .into(binding.imgProfile);

            }



            gridLayoutManager = new GridLayoutManager(this, 4);

            binding.rvSeat.setLayoutManager(gridLayoutManager);

            seatAdapter = new SeatAdapter(WatchAudioLiveActivity.this, sessionManager);

            binding.rvSeat.setAdapter(seatAdapter);



            // Host Center Profile - Always show Host's personal details

            String hostPersonalImage = (host.getImage() != null && !host.getImage().isEmpty()) ? host.getImage() : host.getRoomImage();

            if (binding.mainHostProfileImage != null) {

                binding.mainHostProfileImage.setUserImage(hostPersonalImage, host.getAvatarFrameImage(), 20);

            }



            if (host.getSvipItem() != null)

                setSvg(host.getSvipItem().getFrame(), binding.avatarFrame);

            else

                setSvg(host.getAvatarFrameImage(), binding.avatarFrame);



            binding.mainHostnameCount.setText(host.getName());



            if (host.getBackground() != null && !host.getBackground().isEmpty()) {

                Glide.with(WatchAudioLiveActivity.this).load(host.getBackground()).thumbnail(Glide.with(WatchAudioLiveActivity.this).load(com.app.eveninglive.retrofit.Const.IMAGE_URL + host.getBackground())).placeholder(R.drawable.default_bg_audioroom).into(binding.mainImg);

            } else {

                Glide.with(WatchAudioLiveActivity.this).load(R.drawable.default_bg_audioroom).into(binding.mainImg);

            }



//            binding.imgUser1.setOnClickListener(new View.OnClickListener() {

//                @Override

//                public void onClick(View view) {

//                    Gson gson = new Gson();

//                    GuestProfileRoot.User userData = gson.fromJson(userStr, GuestProfileRoot.User.class);

//                    userProfileBottomSheet.show(false, userData, host.getLiveStreamingId(), true);

//                }

//            });



            checkFollowStatus();

            Log.d(TAG, "onCreate: " + host.getBackground());



            if (isMyServiceRunning()) {

                stopService(new Intent(WatchAudioLiveActivity.this, FloatingButtonService.class));

            }

            // Initialize seat list regardless of whether seats are currently occupied
            // prepareSeatList handles null by showing host and empty seats
            seatAdapter.addData(prepareSeatList(host.getSeat()));



            // Hide separate host profile since host is now in seat list

            if (binding.hostProfileLyt != null) {

                binding.hostProfileLyt.setVisibility(View.GONE);

            }



            PkAudioLiveUserRoot.UsersItem.SeatItem selfPos = getSelfPositionFromSeat();



            if (selfPos != null) {

                MY_UID = selfPos.getAgoraUid();

            } else {

                MY_UID = new Random().nextInt(500) + 2;

            }



            binding.lytRcoin.setOnClickListener(v -> {
                // Always create a fresh instance so latest ranking data is fetched
                if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                    return; // Already open, do nothing
                }
                bottomSheetRoomRanking = new BottomSheetRoomRanking(host.getLiveStreamingId(), userId -> {
                    getUser(userId);
                });
                bottomSheetRoomRanking.show(getSupportFragmentManager(), "RoomRanking");
            });



            binding.btnMore.setOnClickListener(v -> openViewerMoreSheet());

            initLister();

            setupAudioPlayerControls();

            addLessView(true);

            joinChannel();



            // Set up click listeners for the main host profile to show the user profile bottom sheet

            View.OnClickListener hostProfileClickListener = v -> {

                if (host != null && host.getLiveUserId() != null) {

                    getUser(host.getLiveUserId());

                }

            };

            binding.mainHostProfileImage.setOnClickListener(hostProfileClickListener);

            binding.layMainHost.setOnClickListener(hostProfileClickListener);

            binding.hostProfileLyt.setOnClickListener(hostProfileClickListener);

            binding.lytHost.setOnClickListener(hostProfileClickListener);

            binding.mainHostnameCount.setOnClickListener(hostProfileClickListener);

            binding.imgProfile.setOnClickListener(hostProfileClickListener);

            binding.tvName.setOnClickListener(hostProfileClickListener);

            binding.tvUniqueId.setOnClickListener(hostProfileClickListener);

            binding.ivLikes.setOnClickListener(hostProfileClickListener);

            binding.tvLikes.setOnClickListener(hostProfileClickListener);



//            bookedSeatItemList=host.getSeat();

//            updateSeat(bookedSeatItemList);



            binding.rvViewUsers.setAdapter(viewModel.liveViewUserAdapter);
            if (binding.rvViewUsers.getLayoutManager() == null) {
                binding.rvViewUsers.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            }
            binding.rvGift.setAdapter(giftReceiveAdapter);



            if (host.getRoomWelcome() != null) {

                viewModel.liveStramCommentAdapter.addSingleComment(null);

                LiveStramComment liveStramComment1 = new LiveStramComment("Announcement : " + host.getRoomWelcome(), sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");

                viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment1);

            } else {

                viewModel.liveStramCommentAdapter.addSingleComment(null);

                binding.btnMute.setVisibility(GONE);

            }



            userProfileBottomSheet.setOnUserTapListner(new UserProfileBottomSheet.OnUserTapListner() {

                @Override

                public void onBlockClick(GuestProfileRoot.User userDummy) {



                }



                @Override

                public void onFollowStatusChanged(boolean isFollow) {

                    updateFollowButtonStatus(isFollow);

                }

            });

            handleIfIamHost(selfPos);

        }

    }



    private void handleIfIamHost(PkAudioLiveUserRoot.UsersItem.SeatItem selfPos) {

        if (selfPos != null && host != null) {

            MY_UID = selfPos.getAgoraUid();

            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("position", selfPos.getPosition());

            jsonObject.addProperty("liveUserMongoId", host.getId());

            jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());

            jsonObject.addProperty("userId", sessionManager.getUser().getId());

            jsonObject.addProperty("name", sessionManager.getUser().getName());

            jsonObject.addProperty("country", sessionManager.getUser().getCountry());

            jsonObject.addProperty("agoraUid", MY_UID);

            jsonObject.addProperty("mute", selfPos.isMute());

            jsonObject.addProperty("image", sessionManager.getUser().getImage());

            jsonObject.addProperty("avatarFrame", sessionManager.getUser().getAvatarFrameImage());



            if (MySocketManager.getInstance().getSocket() != null) {
                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_PARTICIPATED, jsonObject);
            }

            Log.d(TAG, "doWork: add partiicpate emit " + jsonObject);



            becomeHost(selfPos, false);

            selfPosition = selfPos.getPosition();



            if (selfPos.isMute() == 2) {

                isMuteByHost = true;

                viewModel.isMuted = true;

                binding.btnMute.setEnabled(false);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.mute_blocked));

            } else if (selfPos.isMute() == 1) {

                isMuteByHost = false;

                viewModel.isMuted = true;

                binding.btnMute.setEnabled(true);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

            } else {

                isMuteByHost = false;

                viewModel.isMuted = false;

                binding.btnMute.setEnabled(true);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));

            }

            if (rtcEngine() != null) {

                rtcEngine().muteLocalAudioStream(viewModel.isMuted);

            }

            binding.btnMute.setVisibility(VISIBLE);

        }

    }



    private void becomeHost(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, boolean fromOnSeatClicked) {

        isHost = true;

        binding.btnMute.setVisibility(VISIBLE);

        if (rtcEngine() != null) {

            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);

            rtcEngine().enableAudio();

            rtcEngine().disableVideo();

        }

    }



    private void addLessView(boolean isAdd) {

        if (host == null || sessionManager == null || sessionManager.getUser() == null) {

            Log.e(TAG, "addLessView: host or sessionManager is null");

            return;

        }



        JSONObject jsonObject = new JSONObject();

        try {

            jsonObject.put("liveStreamingId", host.getLiveStreamingId());

            jsonObject.put("liveUserMongoId", host.getId());

            jsonObject.put("userId", sessionManager.getUser().getId());
            jsonObject.put("isAdd", isAdd);
            jsonObject.put("image", sessionManager.getUser().getImage());
            jsonObject.put("userName", sessionManager.getUser().getName());
            jsonObject.put("isVIP", sessionManager.getUser().isIsVIP());

            if (MySocketManager.getInstance().getSocket() != null) {
                if (isAdd) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADDVIEW, jsonObject);
                } else {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESSVIEW, jsonObject);
                }
            } else {
                Log.e(TAG, "addLessView: Socket is null, cannot emit view event");
            }

        } catch (JSONException e) {

            e.printStackTrace();

        }

    }



    private void joinChannel() {

        try {

            if (TextUtils.isEmpty(token) || TextUtils.equals(token, "#YOUR ACCESS TOKEN#")) {

                token = null; // default, no token

            }



            // Safe check for channel

            if (host == null || TextUtils.isEmpty(host.getChannel())) {

                Log.e(TAG, "joinChannel: Host or channel is null/empty");

                return;

            }



            String channelName = host.getChannel() + "audio";

            String tkn = RtcTokenBuilderSample.main(channelName, sessionManager.getSetting().getAgoraKey(), sessionManager.getSetting().getAgoraCertificate());

            if (rtcEngine() != null) {

                rtcEngine().setChannelProfile(Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);

                rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE); // Start as audience

                rtcEngine().enableAudio(); // Enable audio engine to receive sound

                rtcEngine().disableVideo();

                rtcEngine().enableAudioVolumeIndication(200, 3, true); // faster VAD for speaking indicator

                // configVideo();

                Log.d(TAG, "joinChannel: " + channelName);

                rtcEngine().joinChannel(tkn, channelName, "", MY_UID);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

    }



    private void initView() {

        if (emojiBottomsheetFragment == null) {
            emojiBottomsheetFragment = new EmojiBottomsheetFragment(true);
        }

        if (userProfileBottomSheet == null) {
            userProfileBottomSheet = new UserProfileBottomSheet(this);
        }



        if (rtcEngine() == null) {

            Log.d(TAG, "initView: rtc engine null");

            return;

        }

        if (rtcEngine() != null) {

            rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);

        }

        isHost = false;

        binding.btnMute.setVisibility(GONE);



    }



    @Override

    public void onBackPressed() {

        endLive();

    }



    private void endLive() {

        Log.d(TAG, "endLive: ma jay che ==== ");

        new PopupBuilder(this).showLiveEndPopup(new PopupBuilder.OnMultButtonPopupLister() {

            @Override

            public void onClickCountinue() {

                confirmEndLive();

                sessionManager.setIsUserBackgroundLive(false);

                finish();

            }



            @Override

            public void onClickCancel() {// todo

                if (checkOverlayDisplayPermission()) {

                    if (rtcEngine() != null) {

                        rtcEngine().muteLocalAudioStream(viewModel.isMuted);

                    }

                    sessionManager.setIsUserBackgroundLive(true);

                    sessionManager.saveUserAudioBgModel(host);

                    sessionManager.saveBooleanValue("isUserKeep", true);

                    startService(new Intent(WatchAudioLiveActivity.this, FloatingButtonService.class).putExtra("image", host.getImage()));

                    finish();

                } else {

                    requestOverlayDisplayPermission();

                }



            }

        });



    }



    private void confirmEndLive() {



        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("position", selfPosition);

        jsonObject.addProperty("liveUserMongoId", host.getId());

        jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());



        if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);



        if (rtcEngine() != null) {

            rtcEngine().leaveChannel();

        }



        addLessView(false);

        sessionManager.saveBooleanValue("isUserKeep", false);

        try {

            //removeRtcVideo(0, true);

        } catch (Exception e) {

            e.printStackTrace();

        }

        //mVideoGridContainer.removeUserVideo(0, true);



        finish();



    }



    @Override
    protected void onDestroy() {
        if (giftQueue != null) giftQueue.clear();
        if (entryQueue != null) entryQueue.clear();
        if (vipEntryQueue != null) vipEntryQueue.clear();
        if (displayedGifts != null) displayedGifts.clear();
        if (uidlist != null) uidlist.clear();
        if (giftCounts != null) giftCounts.clear();
        if (cachedRankedUsers != null) cachedRankedUsers.clear();
        if (bookedSeatItemList != null) bookedSeatItemList.clear();
        if (coHostList != null) coHostList.clear();
        
        if (binding != null) {
            binding.rvComments.setAdapter(null);
            binding.rvSeat.setAdapter(null);
            binding.rvViewUsers.setAdapter(null);
            binding.rvGift.setAdapter(null);
            binding = null;
        }

        try {
            MySocketManager.getInstance().removeAudioRoomHandler(audioRoomHandler);
            MySocketManager.getInstance().removeSocketConnectHandler(socketConnectHandler);
            if (rtcEngine() != null) {
                rtcEngine().leaveChannel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        super.onDestroy();
    }
    private void initLister() {
        binding.btnsend.setOnClickListener(v -> {
            String comment = binding.etComment.getText().toString();
            if (!comment.isEmpty()) {
                binding.etComment.setText("");
                LiveStramComment liveStramComment = new LiveStramComment(comment, sessionManager.getUser(), false, host.getLiveStreamingId(), "", "comment", "");
                if (MySocketManager.getInstance().getSocket() != null)
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));
            }
        });

        binding.lytRcoin.setOnClickListener(v -> {
            if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                return; // Already open
            }
            bottomSheetRoomRanking = new BottomSheetRoomRanking(host.getLiveStreamingId(), userId -> {
                getUser(userId);
            });
            bottomSheetRoomRanking.setInitialCachedData(cachedRankedUsers);
            bottomSheetRoomRanking.show(getSupportFragmentManager(), "RoomRanking");
        });

        binding.rvViewUsers.setAdapter(viewModel.liveViewUserAdapter);



        binding.imgGame.setOnClickListener(v -> {

            new BottomSheetGameList(this, (gameItem, position) -> {

                if (position == 0) {

                    new BottomSheetGameCasino(this, gameItem.getLink(), new BottomSheetGameCasino.OnDialogDismissListener() {

                        @Override

                        public void onDismiss() {

                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());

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



            PkAudioLiveUserRoot.UsersItem.SeatItem selfItem = getSelfPositionFromSeat();

            if (selfItem != null && selfItem.isMute() == 2) {

                Toast.makeText(this, "You cant Unmute your slef", Toast.LENGTH_SHORT).show();

                return;

            }

            viewModel.isMuted = !viewModel.isMuted;

            if (rtcEngine() != null) {

                int kk = rtcEngine().muteLocalAudioStream(viewModel.isMuted);

                Log.e(TAG, "initLister: kkk  " + kk);

            }

            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("position", selfPosition);

            jsonObject.addProperty("liveUserMongoId", host.getId());

            jsonObject.addProperty("liveUserId", host.getLiveUserId());

            jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());

            jsonObject.addProperty("agoraId", host.getAgoraUID());

            jsonObject.addProperty("mute", (viewModel.isMuted) ? 1 : 0);

            jsonObject.addProperty("mutedUserId", sessionManager.getUser().getId());

            if (selfPosition != -1) {

                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_MUTESEAT, jsonObject);

            }

            if (viewModel.isMuted) {

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

            } else {

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));

            }

        });



        viewModel.clickedComment.observe(this, user -> {

            getUser(user.getId());

        });
        viewModel.clickedUser.observe(this, user -> {

            try {

                getUser(user.get("userId").toString());

            } catch (JSONException e) {

                e.printStackTrace();

            }

        });



        binding.btnFollow.setOnClickListener(v -> {

            boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");

            followUser(!isFollowed);

        });

        binding.btnFollowViewer.setOnClickListener(v -> {

            boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");

            followUser(!isFollowed);

        });



//        binding.ivShare.setOnClickListener(v -> {

//            binding.ivShare.setEnabled(false);

//            BranchUniversalObject buo = new BranchUniversalObject().setCanonicalIdentifier("content/12345").setTitle("Watch Live Video").setContentDescription("By : " + sessionManager.getUser().getName()).setContentImageUrl(sessionManager.getUser().getImage()).setContentMetadata(new ContentMetadata().addCustomMetadata("type", "LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(host)));

//            LinkProperties lp = new LinkProperties().setChannel("facebook").setFeature("sharing").setCampaign("content 123 launch").setStage("new user")



//                    .addControlParameter("", "").addControlParameter("", Long.toString(Calendar.getInstance().getTimeInMillis()));

//            buo.generateShortUrl(this, lp, (url, error) -> {

//                try {

//                    Intent shareIntent = new Intent(Intent.ACTION_SEND);

//                    shareIntent.setType("text/plain");

//                    String shareMessage = url;

//                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);

//                    startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));

//                    binding.ivShare.setEnabled(true);

//                } catch (Exception e) {

//                    e.printStackTrace();

//                }

//            });

//        });



        binding.btnReaction.setOnClickListener(view -> bottomSheetReactions.show());



        // Add long press test for CP gift

        binding.btnReaction.setOnLongClickListener(v -> {

            // Test CP Gift Animation

            try {

                JSONObject testCpGiftJson = new JSONObject();

                testCpGiftJson.put("userName", "TestUser");

                testCpGiftJson.put("receiverUserName", "[TestReceiver]");

                testCpGiftJson.put("userImage", "default_user.png");

                testCpGiftJson.put("receiverUserImage", "default_user.png");

                testCpGiftJson.put("isCPGift", true);



                GiftRoot.GiftItem testGiftData = new GiftRoot.GiftItem();

                testGiftData.setName("CP Gift Test");



                handleCpGiftAnimation(com.app.eveninglive.retrofit.Const.IMAGE_URL + "gift_cp_banner_2.svga", testCpGiftJson, testGiftData);



                Toast.makeText(this, "CP Gift Test Triggered", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                e.printStackTrace();

                Toast.makeText(this, "CP Gift Test Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();

            }

            return true;

        });

        bottomSheetReactions.setOnReactionClickListner(reaction -> {

            Log.d(TAG, "initLister: " + reaction.getImage());



            try {

                JSONObject jsonObject = new JSONObject();

                jsonObject.put("liveStreamingId", host.getLiveStreamingId());

                jsonObject.put("position", selfPosition);// seatpos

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

                    Toast.makeText(WatchAudioLiveActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();

                    return;

                }

                if (!giftViewModel.userListAdapter.getUsers().isEmpty()) {

                    List<String> selectedUsers = giftViewModel.userListAdapter.getUsers().stream()

                            .filter(UserSelectableClass::isSelected)

                            .map(user -> user.getSeatItem().getUserId())

                            .collect(Collectors.toList());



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

                        Toast.makeText(this, getString(R.string.select_at_least_one_user), Toast.LENGTH_SHORT).show();

                        return;

                    }

                    try {

                        JSONObject jsonObject = new JSONObject();

                        jsonObject.put("senderUserId", sessionManager.getUser().getId());

                        jsonObject.put("receiverUserId", Arrays.toString(selectedUsers.toArray()));

                        jsonObject.put("hostId", host.getLiveUserId());

                        jsonObject.put("liveStreamingId", host.getLiveStreamingId());

                        jsonObject.put("userName", sessionManager.getUser().getName());

                        jsonObject.put("receiverUserName", Arrays.toString(selectedUsersName.toArray()));

                        jsonObject.put("coin", giftItem.getCoin() * giftItem.getCount());

                        jsonObject.put("gift", new Gson().toJson(giftItem));

                        jsonObject.put("giftCount", giftItem.getCount());

                        jsonObject.put("timeStamp", System.currentTimeMillis());

                        jsonObject.put("liveType", "audio");

                        int i = selectedUsers.size();

                        int totalGiftCoin = giftItem.getCoin() * i;

                        double totalDiamond = sessionManager.getUser().getDiamond();



                        if (totalDiamond >= totalGiftCoin) {

                            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_NORMALUSER_GIFT, jsonObject);

                            // Show local boom notification with correct images (not global)
                            String senderImg = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";

                            // Fallback for receiver image: first selected user, then host
                            String receiverImg = "";
                            if (!selectedUsersImages.isEmpty()) {
                                receiverImg = selectedUsersImages.get(0);
                            } else if (host != null) {
                                receiverImg = host.getImage();
                            }

                            // Fallback for gift image: thumbnail
                            String giftImg = giftItem.getImage() != null ? giftItem.getImage() :
                                    (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");

                            Log.d(TAG, "initLister: Triggering showLuckyBoom Locally: sender=" + senderImg + ", receiver=" + receiverImg + ", gift=" + giftImg);
                            showLuckyBoom(senderImg, receiverImg, giftImg, giftItem.getCount());

                        } else {

                            Toast.makeText(WatchAudioLiveActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();

                        }

                        Log.d(TAG, "initLister: =========== gift emited");

                        if (emojiBottomsheetFragment != null && emojiBottomsheetFragment.isAdded()) {
                            emojiBottomsheetFragment.dismiss();
                        }

                    } catch (JSONException e) {

                        e.printStackTrace();

                    }

                } else {

                    Toast.makeText(this, getString(R.string.don_t_have_user_to_sent_a_gift_wait_for_user), Toast.LENGTH_SHORT).show();

                }

            }

        });



        binding.btnGift.setOnClickListener(v -> {

            if (!emojiBottomsheetFragment.isAdded()) {

                giftViewModel.users.clear();

                giftViewModel.users.add(new UserSelectableClass(new PkAudioLiveUserRoot.UsersItem.SeatItem(host.getImage(), host.getCountry(), true,

                        host.getName(), false, host.getAgoraUID(), 0, true, host.getId(), -1, false, host.getLiveUserId())));

                if (host.getSeat() != null) {
                    host.getSeat().stream().filter(PkAudioLiveUserRoot.UsersItem.SeatItem::isReserved).map(UserSelectableClass::new).forEach(giftViewModel.users::add);
                }

                emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");

            }

        });



        seatAdapter.setOnSeatClick(new SeatAdapter.onSeatClick() {

            @Override

            public void OnClickSeat(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, int position) {

//                Toast.makeText(WatchAudioLiveActivity.this, "" + position, Toast.LENGTH_SHORT).show();



                Log.d(TAG, "OnClickSeat: isMute ====  " + seatItem.isMute());

                if (!isMuteByHost) {

                    if (rtcEngine() != null) {

                        rtcEngine().muteLocalAudioStream(seatItem.isMute() != 0);

                    }

                }

                // Use the seat's internal position (0-indexed) for socket logic

                doWork(seatItem, seatItem.getPosition());



            }



        });



    }



    private PkAudioLiveUserRoot.UsersItem.SeatItem getSelfPositionFromSeat() {

        List<PkAudioLiveUserRoot.UsersItem.SeatItem> seatList = seatAdapter.getList();

        for (int i = 0; i < seatList.size(); i++) {

            if (seatList.get(i).isReserved()) {

                if (seatList.get(i).getUserId().equals(sessionManager.getUser().getId())) {



                    return seatList.get(i);

                }

            }

        }

        return null;

    }



    private void doWork(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, int i) {

        Log.d(TAG, "doWork: isReseved " + seatItem.isReserved());



        if (seatItem.isReserved() && seatItem.getUserId().equalsIgnoreCase(sessionManager.getUser().getId())) {

            new PopupBuilder(WatchAudioLiveActivity.this).showRemovePopup(() -> {

                JsonObject jsonObject = new JsonObject();

                jsonObject.addProperty("position", i);

                jsonObject.addProperty("liveUserMongoId", host.getId());

                jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());

                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);

                Log.d(TAG, "doWork: become audence");

                if (rtcEngine() != null) {

                    rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);

                    //rtcEngine().disableAudio();

                    rtcEngine().disableVideo();

                }

                isHost = false;

                selfPosition = -1;

                // binding.btnMute.setVisibility(gone);

            });

            return;

        }



        if (seatItem.isReserved()) {

            getUser(seatItem.getUserId());

        } else if (seatItem.isLock()) {

            Toast.makeText(this, R.string.this_seat_is_locked_by_host, Toast.LENGTH_SHORT).show();

        } else {



            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("position", i);

            jsonObject.addProperty("liveUserMongoId", host.getId());

            jsonObject.addProperty("liveStreamingId", host.getLiveStreamingId());

            jsonObject.addProperty("userId", sessionManager.getUser().getId());

            jsonObject.addProperty("name", sessionManager.getUser().getName());

            jsonObject.addProperty("country", sessionManager.getUser().getCountry());

            jsonObject.addProperty("agoraUid", MY_UID);



            int currentState = seatItem.isMute();

            if (currentState == 0) {

                currentState = viewModel.isMuted ? 1 : 0;

            }

            PkAudioLiveUserRoot.UsersItem.SeatItem selfPos = getSelfPositionFromSeat();

            if (selfPos != null && selfPos.isMute() == 2) {

                currentState = 2;

            }



            jsonObject.addProperty("mute", currentState);

            jsonObject.addProperty("image", sessionManager.getUser().getImage());

//            jsonObject.addProperty("avatarFrame", sessionManager.getUser().getAvatarFrameImage());

            if (sessionManager.getUser().getSvipItem() != null) {

                jsonObject.addProperty("avatarFrame", sessionManager.getUser().getSvipItem().getFrame());

            } else

                jsonObject.addProperty("avatarFrame", sessionManager.getUser().getAvatarFrameImage());



            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADD_PARTICIPATED, jsonObject);

            Log.d(TAG, "doWork: add partiicpate emit " + jsonObject);



            becomeHost(seatItem, true);

            selfPosition = i;

            Log.d(TAG, "doWork: CURRENTSTSTE MUTE : " + currentState);

            if (currentState == 2) {

                isMuteByHost = true;

                viewModel.isMuted = true;

                binding.btnMute.setEnabled(false);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.mute_blocked));

            } else if (currentState == 1) {

                isMuteByHost = false;

                viewModel.isMuted = true;

                binding.btnMute.setEnabled(true);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

            } else {

                isMuteByHost = false;

                viewModel.isMuted = false;

                binding.btnMute.setEnabled(true);

                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));

               /* if (viewModel.isMuted){

                    isMuteByHost = false;

                    viewModel.isMuted = true;

                    binding.btnMute.setEnabled(true);

                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_mute));

                }else {

                    isMuteByHost = false;

                    viewModel.isMuted = false;

                    binding.btnMute.setEnabled(true);

                    binding.btnMute.setImageDrawable(ContextCompat.getDrawable(WatchAudioLiveActivity.this, R.drawable.ic_unmute));

                }*/



            }

            if (rtcEngine() != null) {

                rtcEngine().muteLocalAudioStream(viewModel.isMuted);

            }

        }

    }



    private void getUser(String userId) {
        if (isFinishing() || isDestroyed()) return;
        isUserProfileRequested = true;
        if (!customDialogClass.isShowing()) {
            customDialogClass.show();
        }

        try {

            JSONObject jsonObject = new JSONObject();

            jsonObject.put("fromUserId", sessionManager.getUser().getId());

            jsonObject.put("toUserId", userId);

            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER, jsonObject);

        } catch (JSONException e) {

            isUserProfileRequested = false;

            e.printStackTrace();

            customDialogClass.dismiss();

        }

    }



    @Override

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {

            return;

        }



    }



    @Override

    protected void onPause() {

        super.onPause();

    }



    @Override

    protected void onResume() {

        super.onResume();

        // Simple visibility check - show button by default unless user is the host

        if (host != null && !sessionManager.getUser().getId().equals(host.getLiveUserId())) {

            binding.btnFollow.setVisibility(View.VISIBLE);

        } else {

            binding.btnFollow.setVisibility(View.GONE);

        }

    }



    public void onClickBack(View view) {

        onBackPressed();

    }



    public void onClickSendComment(View view) {



        String comment = binding.etComment.getText().toString();

        if (!comment.isEmpty()) {

            binding.etComment.setText("");

            LiveStramComment liveStramComment = new LiveStramComment(comment, sessionManager.getUser(), false, host.getLiveStreamingId(), "", "comment", "");

            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));

        }

    }



    public void onclickShare(View view) {



        BranchUniversalObject buo = new BranchUniversalObject().setCanonicalIdentifier("content/12345").setTitle("Watch Live Video").setContentDescription("By : " + host.getName()).setContentImageUrl(host.getImage()).setContentMetadata(new ContentMetadata().addCustomMetadata("type", "LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(host)));



        LinkProperties lp = new LinkProperties().setChannel("facebook").setFeature("sharing").setCampaign("content 123 launch").setStage("new user")



                .addControlParameter("", "").addControlParameter("", Long.toString(Calendar.getInstance().getTimeInMillis()));



        buo.generateShortUrl(this, lp, (url, error) -> {

            Log.d(TAG, "initListnear: branch url" + url);

            try {

                Log.d(TAG, "initListnear: share");

                Intent shareIntent = new Intent(Intent.ACTION_SEND);

                shareIntent.setType("text/plain");

                String shareMessage = url;

                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);

                startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));

            } catch (Exception e) {

                Log.d(TAG, "initListnear: " + e.getMessage());

                //e.toString();

            }

        });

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



//    public void onclickGiftIcon(View view) {

//        emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");

//    }



    @Override

    public void onFirstRemoteVideoDecoded(int uid, int width, int height, int elapsed) {

        Log.d(TAG, "onFirstRemoteVideoDecoded: elapsed ===== " + elapsed);

    }



    private void renderRemoteUser(int uid) {

        Log.d(TAG, "renderRemoteUser: ");

//        SurfaceView surface = prepareRtcVideo(uid, false);

//        mVideoGridContainer.addUserVideoSurface(uid, surface, false);

        if (host != null && sessionManager != null && sessionManager.getUser() != null) {

            LiveStramComment liveStramComment = new LiveStramComment("", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");

            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));

            addLessView(true);

        }

//        try {

//            JSONObject jsonObject = new JSONObject();

//            jsonObject.put("liveStreamingId", host.getLiveStreamingId());

//            jsonObject.put("comment", new Gson().toJson(liveStramComment));

//            getSocket().emit(Const.EVENT_COMMENT, jsonObject);



//            addLessView(true);

//        } catch (JSONException e) {

//            e.printStackTrace();

//        }

    }



    private void removeRemoteUser(int uid) {

        removeRtcVideo(uid, false);

//        mVideoGridContainer.removeUserVideo(uid, false);

    }



    @Override

    public void onLeaveChannel(IRtcEngineEventHandler.RtcStats stats) {

        Log.d(TAG, "onLeaveChannel: stts" + stats);

    }



    @Override
    public void onJoinChannelSuccess(String channel, int uid, int elapsed) {
        Log.d(TAG, "onJoinChannelSuccess: ");
        this.uuid = uid;
        Log.d(TAG, "onJoinChannelSuccess: isUserJoined  " + isUserJoined);

        if (!isUserJoined) {
            isUserJoined = true;
            Log.d(TAG, "onJoinChannelSuccess: Triggering self arrival message");
            triggerSelfJoinMessage();
        }

        // Fetch local user data to trigger entry EFFECT (SVGA)
        if (sessionManager != null && sessionManager.getUser() != null) {
            getUser(sessionManager.getUser().getId());
        }
    }

    private void triggerSelfJoinMessage() {
        if (sessionManager != null && sessionManager.getUser() != null) {
            UserRoot.User user = sessionManager.getUser();
            try {
                JSONObject obj = new JSONObject();
                obj.put("userName", user.getName());
                obj.put("userId", user.getId());
                obj.put("image", user.getImage());
                obj.put("isVIP", user.isIsVIP() || user.isSvip());
                userJoinedListner.call(obj);
            } catch (Exception e) {
                Log.e(TAG, "triggerSelfJoinMessage: Error: " + e.getMessage());
            }
        }
    }



    @Override

    public void onUserOffline(int uid, int reason) {

        Log.d(TAG, "onUserOffline: " + uid + " reason" + reason);

        runOnUiThread(new Runnable() {

            @Override

            public void run() {

                // removeRemoteUser(uid);

//                if (uid == 1) {

//                    endLive();

//                }

            }

        });

    }



    @Override

    public void onUserJoined(int uid, int elapsed) {

        Log.d(TAG, "onUserJoined: ma jay che =================================================================");

        Log.d(TAG, "onUserJoined: " + uid + "  elapsed" + elapsed);

        binding.rvSeat.setVisibility(VISIBLE);

        binding.mining.setVisibility(GONE);

        isUserJoined = true;

    }



    @Override

    public void onLastmileQuality(int quality) {



    }



    @Override

    public void onLastmileProbeResult(IRtcEngineEventHandler.LastmileProbeResult result) {



    }



    @Override

    public void onLocalVideoStats(IRtcEngineEventHandler.LocalVideoStats stats) {

        if (!statsManager().isEnabled()) return;



    }



    @Override

    public void onRtcStats(IRtcEngineEventHandler.RtcStats stats) {

        if (!statsManager().isEnabled()) return;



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

        if (!statsManager().isEnabled()) return;



        RemoteStatsData data = (RemoteStatsData) statsManager().getStatsData(stats.uid);

        if (data == null) return;



        data.setWidth(stats.width);

        data.setHeight(stats.height);

        data.setFramerate(stats.rendererOutputFrameRate);

        data.setVideoDelay(stats.delay);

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



    }



    @Override

    public void onFirstRemoteAudioFrame(int uid, int elapsed) {

        Log.d(TAG, "onFirstRemoteAudioFrame: user join thay che ========= " + elapsed);

    }



    @Override

    public void onUserMuteAudio(int uid, boolean muted) {



    }



    @Override

    public void onAudioVolumeIndication(IRtcEngineEventHandler.AudioVolumeInfo[] speakers, int totalVolume) {

        Log.d("onAudioVolumeIndication", "onAudioVolumeIndication: ============================ NEW SESSION ============================");



        Log.d("onAudioVolumeIndication", "onAudioVolumeIndication: speakers.length  " + speakers.length);

        Log.d("onAudioVolumeIndication", "onAudioVolumeIndication: totalVolume  " + totalVolume);



        runOnUiThread(() -> {

            if (totalVolume <= 0) return;



            if (speakers == null || speakers.length == 0) return;



            for (IRtcEngineEventHandler.AudioVolumeInfo info : speakers) {

                Log.d("onAudioVolumeIndication", "onAudioVolumeIndication: uid " + info.uid);

                Log.d("onAudioVolumeIndication", "onAudioVolumeIndication: volumne" + info.volume);

                if (info.volume <= SPEAKING_THRESHOLD) {
                    continue; // ignore background noise
                }

                if (info.uid == 1 && host != null) {
                    info.uid = host.getAgoraUID();
                } else if (isHost && info.uid == 0) {
                    info.uid = MY_UID;
                }

                if (seatAdapter != null) {
                    seatAdapter.onAudioVolumeIndicationSingle(info);
                }




//                if (info.uid == 1) {

//                    info.uid = host.getAgoraUID();

//                    info.channelId = host.getChannel();

//                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {

//                        @Override

//                        public void run() {

//                            binding.animationView1.setVisibility(View.GONE);

//                        }

//                    }, 1500);

//                    binding.animationView1.setVisibility(View.VISIBLE);

//                }

            }

        });

    }



    @Override

    public void onAudioRouteChanged(int routing) {



    }



    @Override

    public void finish() {

        super.finish();

        statsManager().clearAllData();

    }



    private Handler reactionHandler = new Handler();

    private Runnable currentReactionRunnable;

    private boolean isReactionRunning = false;



    public void setUpReaction(String image, PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, ImageView imgHostReaction, int duration) {

        // Update the dataset

        seatItem.setReactionImage(image);

        seatItem.setReactionRunning(true);



        Glide.with(this).load(image).into(imgHostReaction);



        // Clear the reaction after the duration

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            seatItem.setReactionRunning(false);

            seatItem.setReactionImage(null);

            imgHostReaction.setImageDrawable(null);

            seatAdapter.notifyItemChanged(seatAdapter.getList().indexOf(seatItem)); // Update UI for the item

        }, duration);

    }



    public void setUpReaction(String image, ImageView imgHostReaction, int duration) {

        // If a reaction is already running, cancel it

        if (isReactionRunning && currentReactionRunnable != null) {

            reactionHandler.removeCallbacks(currentReactionRunnable);

            imgHostReaction.setImageDrawable(null);
            imgHostReaction.setVisibility(android.view.View.GONE);

            isReactionRunning = false;

        }

        // Show the overlay and load reaction image
        imgHostReaction.setVisibility(android.view.View.VISIBLE);

        isReactionRunning = true;

        Glide.with(this).load(image).listener(new RequestListener<Drawable>() {

            @Override

            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                imgHostReaction.setVisibility(android.view.View.GONE);
                isReactionRunning = false;

                return false;

            }

            @Override

            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                // Define a new runnable for the current reaction

                currentReactionRunnable = new Runnable() {

                    @Override

                    public void run() {

                        imgHostReaction.setImageDrawable(null);
                        imgHostReaction.setVisibility(android.view.View.GONE);

                        isReactionRunning = false;

                    }

                };

                // Schedule the runnable to execute after the specified duration

                reactionHandler.postDelayed(currentReactionRunnable, duration);

                return false;

            }

        }).into(imgHostReaction);

    }



    private void setSvg(String avatar, SVGAImageView svgImage) {
        if (avatar == null || avatar.isEmpty() || svgImage == null) {
            if (svgImage != null) {
                svgImage.setTag(null);
                svgImage.setImageDrawable(null);
                svgImage.stopAnimation();
                svgImage.setVisibility(GONE);
            }
            return;
        }
        
        Log.d(TAG, "setSvg: Background SVGA / Avatar Frame requested. URL: " + avatar);

        String fullUrl = avatar.startsWith("http") ? avatar : com.app.eveninglive.retrofit.Const.IMAGE_URL + avatar;

        if (svgImage.getTag() != null && svgImage.getTag().equals(fullUrl)) {
            if (svgImage.getVisibility() != VISIBLE) svgImage.setVisibility(VISIBLE);
            return;
        }

        svgImage.setTag(fullUrl);
        svgImage.setVisibility(VISIBLE);
        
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
                            svgImage.setVisibility(GONE);
                        }
                    });
                }
            }, null);

        } catch (MalformedURLException e) {
            svgImage.setTag(null);
            Log.e(TAG, "setSvg: Malformed URL: " + fullUrl);
        }
    }



    private void checkFollowStatus() {

        // Null safety checks

        if (host == null) {

            binding.btnFollow.setVisibility(View.GONE);

            return;

        }

        if (sessionManager == null || sessionManager.getUser() == null) {

            binding.btnFollow.setVisibility(View.GONE);

            return;

        }

        if (sessionManager.getUser().getId().equals(host.getLiveUserId())) {

            binding.btnFollow.setVisibility(View.GONE);

            return;

        }



        binding.btnFollow.setVisibility(View.VISIBLE);



        // Socket null check

        if (MySocketManager.getInstance() == null || MySocketManager.getInstance().getSocket() == null) return;



        MySocketManager.getInstance().getSocket().on(Const.EVENT_GET_USER, args1 -> {

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                if (args1 != null && args1.length > 0 && args1[0] != null) {

                    String data = args1[0].toString();

                    JsonParser parser = new JsonParser();

                    JsonElement mJson = parser.parse(data);

                    Gson gson = new Gson();

                    GuestProfileRoot.User userData = gson.fromJson(mJson, GuestProfileRoot.User.class);



                    if (userData != null) {

                        updateFollowButtonStatus(userData.isFollow());

                    }

                }

            });

            if (MySocketManager.getInstance() != null && MySocketManager.getInstance().getSocket() != null) {

                MySocketManager.getInstance().getSocket().off(Const.EVENT_GET_USER);

            }

        });

        try {

            JSONObject jsonObject = new JSONObject();

            jsonObject.put("fromUserId", sessionManager.getUser().getId());

            jsonObject.put("toUserId", host.getLiveUserId());

            if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER, jsonObject);

        } catch (Exception e) {

            e.printStackTrace();

        }

    }



    private void followUser(boolean isFollow) {

        UserApiCall userApiCall = new UserApiCall(this);

        userApiCall.followUnfollowUser(isFollow, host.getLiveUserId(), host.getLiveStreamingId(), new UserApiCall.OnFollowUnfollowListner() {

            @Override

            public void onFollowSuccess() {
                updateFollowButtonStatus(true);
                String hostName = host.getName();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) {
                    hostName = host.getUsername();
                    if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = "Host";
                }
                Toast.makeText(WatchAudioLiveActivity.this, sessionManager.getUser().getName() + " followed " + hostName, Toast.LENGTH_SHORT).show();

                // Emit follow comment
                LiveStramComment followComment = new LiveStramComment(sessionManager.getUser().getName() + " followed the Host", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(followComment));
            }

            @Override
            public void onUnfollowSuccess() {
                updateFollowButtonStatus(false);
                String hostName = host.getName();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) {
                    hostName = host.getUsername();
                    if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = "Host";
                }
                Toast.makeText(WatchAudioLiveActivity.this, sessionManager.getUser().getName() + " unfollowed " + hostName, Toast.LENGTH_SHORT).show();

                LiveStramComment unfollowComment = new LiveStramComment(sessionManager.getUser().getName() + " unfollowed the Host", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");

                if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(unfollowComment));

            }



            @Override

            public void onFail() {

                Toast.makeText(WatchAudioLiveActivity.this, "Action Failed", Toast.LENGTH_SHORT).show();

            }

        });

    }



    private void updateFollowButtonStatus(boolean isFollowed) {

        if (isFollowed) {

            binding.btnFollow.setVisibility(View.GONE);

            binding.tvFollowViewer.setText("Unfollow");

            binding.imgFollowViewer.setImageResource(R.drawable.ic_baseline_check_24);

        } else {

            binding.btnFollow.setVisibility(View.VISIBLE);

            binding.tvFollowViewer.setText("Follow me for update");

            binding.imgFollowViewer.setImageResource(R.drawable.ic_baseline_add_24);

        }

    }



    public void onClickReport(View view) {
        if (host == null) return;
        new BottomSheetReport_g(this, host.getLiveUserId(), () -> {
            // Report success - no toast as requested
        });
    }

    private void openViewerMoreSheet() {
        if (host == null) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        AudienceMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.audience_more_options_sheet, null, false);
        bottomSheetDialog.setContentView(moreBinding.getRoot());

        // Check follow status (if tvFollowViewer text is Unfollow, it means followed)
        boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
        if (isFollowed) {
            moreBinding.imgFollow.setImageResource(R.drawable.ic_baseline_check_24);
            moreBinding.tvFollow.setText("Unfollow");
        } else {
            moreBinding.imgFollow.setImageResource(R.drawable.plus);
            moreBinding.tvFollow.setText("Follow");
        }

        moreBinding.lytFollow.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            boolean follow = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Follow me for update");
            followUser(follow);
        });

        moreBinding.lytReport.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onClickReport(v);
        });

        moreBinding.lytShare.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onclickShare(v);
        });

        moreBinding.lytAudio.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            openAudioBottomSheet();
        });

        moreBinding.lytDice.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onDiceClick();
        });

        bottomSheetDialog.show();
    }

    private void onDiceClick() {
        int random = new Random().nextInt(6) + 1;
        String diceName = "dice_" + random;
        LiveStramComment liveStramComment = new LiveStramComment(diceName, sessionManager.getUser(), false, host.getLiveStreamingId(), "", "dice", "");
        if (MySocketManager.getInstance().getSocket() != null) MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT_AUDIO, new Gson().toJson(liveStramComment));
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
                        binding.tvAudioName.setText(fileName);
                        binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                    } else {
                        Toast.makeText(WatchAudioLiveActivity.this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();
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
                if (binding.lytAudioPlayer != null) binding.lytAudioPlayer.setVisibility(View.GONE);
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
        audioSheet.show(getSupportFragmentManager(), "audio_sheet");
    }



    private void openAudioPicker() {

        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{permission}, 100);

            return;

        }



        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);

        intent.setType("audio/*");

        startActivityForResult(Intent.createChooser(intent, "Select Audio"), PICK_AUDIO_REQUEST);

    }



    @Override

    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_AUDIO_REQUEST && resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();

            if (uri != null) {

                try {

                    String path = getAudioPathFromUri(uri);

                    if (path != null) {

                        if (rtcEngine() != null) {

                            // Pehle se chal raha ho to stop karo

                            rtcEngine().stopAudioMixing();

                            int res = rtcEngine().startAudioMixing(path, false, false, -1);

                            if (res == 0) {

                                currentAudioPath = path;

                                isAudioPlaying = true;

                                // Song ka naam file path se nikalo

                                String fileName = new java.io.File(path).getName();

                                // Extension hata do

                                if (fileName.contains(".")) {

                                    fileName = fileName.substring(0, fileName.lastIndexOf('.'));

                                }

                                // audio_mix_ prefix hata do (temp files ke liye)

                                if (fileName.startsWith("audio_mix_")) {

                                    fileName = "Audio Track";

                                }

                                // Player bar show karo

                                binding.lytAudioPlayer.setVisibility(VISIBLE);

                                binding.tvAudioName.setText(fileName);

                                binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);

                            } else {

                                Toast.makeText(this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();

                            }

                        } else {

                            Toast.makeText(this, "Agora Engine not ready", Toast.LENGTH_SHORT).show();

                        }

                    } else {

                        Toast.makeText(this, "Failed to get audio path", Toast.LENGTH_SHORT).show();

                    }

                } catch (Exception e) {

                    e.printStackTrace();

                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                }

            }

        }

    }



    private void setupAudioPlayerControls() {

        // Play / Pause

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



        // Stop

        binding.btnAudioStop.setOnClickListener(v -> {

            if (rtcEngine() != null) {

                rtcEngine().stopAudioMixing();

            }

            isAudioPlaying = false;

            currentAudioPath = "";

            binding.lytAudioPlayer.setVisibility(GONE);

        });



        // Next — nayi audio pick karo from bottom sheet

        //binding.btnAudioNext.setOnClickListener(v -> openAudioBottomSheet());

    }



//    private void openAudioBottomSheet() {

//        BottomSheetAudioPlayer audioSheet = new BottomSheetAudioPlayer();

//        audioSheet.setPlayingState(isAudioPlaying, currentAudioPath,

//                binding.tvAudioName != null ? binding.tvAudioName.getText().toString() : "");

//        audioSheet.setOnSongSelectedListener(new BottomSheetAudioPlayer.OnSongSelectedListener() {

//            @Override

//            public void onSongSelected(String path, String name) {

//                if (path == null) {

//                    // null = user pressed 'Add from device' — open system picker

//                    openAudioPicker();

//                    return;

//                }

//                if (rtcEngine() != null) {

//                    rtcEngine().stopAudioMixing();

//                    int res = rtcEngine().startAudioMixing(path, false, false, -1);

//                    if (res == 0) {

//                        currentAudioPath = path;

//                        isAudioPlaying = true;

//                        String fileName = name != null ? name : new java.io.File(path).getName();

//                        if (fileName.contains(".")) {

//                            fileName = fileName.substring(0, fileName.lastIndexOf('.'));

//                        }

//                        binding.lytAudioPlayer.setVisibility(VISIBLE);

//                        binding.tvAudioName.setText(fileName);

//                        binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);

//                    } else {

//                        Toast.makeText(WatchAudioLiveActivity.this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();

//                    }

//                } else {

//                    Toast.makeText(WatchAudioLiveActivity.this, "Agora Engine not ready", Toast.LENGTH_SHORT).show();

//                }

//            }

//

//            @Override

//            public void onPlayPauseToggle(boolean playing) {

//                if (rtcEngine() == null) return;

//                if (playing) {

//                    rtcEngine().resumeAudioMixing();

//                    isAudioPlaying = true;

//                    binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);

//                } else {

//                    rtcEngine().pauseAudioMixing();

//                    isAudioPlaying = false;

//                    binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);

//                }

//            }

//

//            @Override

//            public void onStop() {

//                if (rtcEngine() != null) rtcEngine().stopAudioMixing();

//                isAudioPlaying = false;

//                currentAudioPath = "";

//                binding.lytAudioPlayer.setVisibility(GONE);

//            }

//        });

//        audioSheet.show(getSupportFragmentManager(), "audioPlayerSheet");

//    }



    /**

     * Android 10+ (Scoped Storage) compatible method.

     * URI se audio file ko cache folder mein copy karke real path return karta hai.

     */

    private String getAudioPathFromUri(Uri uri) {

        try {

            // Pehle try karo direct path (purane Android ke liye)

            String directPath = getRealPathFromURI(uri);

            if (directPath != null && !directPath.isEmpty()) {

                java.io.File f = new java.io.File(directPath);

                if (f.exists()) return directPath;

            }



            // Android 10+ ke liye: URI se temp file mein copy karo

            String fileName = "audio_mix_" + System.currentTimeMillis() + ".mp3";

            java.io.File outFile = new java.io.File(getCacheDir(), fileName);



            try (java.io.InputStream inputStream = getContentResolver().openInputStream(uri);

                 java.io.FileOutputStream outputStream = new java.io.FileOutputStream(outFile)) {

                if (inputStream == null) return null;

                byte[] buffer = new byte[4096];

                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {

                    outputStream.write(buffer, 0, bytesRead);

                }

            }

            return outFile.getAbsolutePath();

        } catch (Exception e) {

            e.printStackTrace();

            return null;

        }

    }



    private List<PkAudioLiveUserRoot.UsersItem.SeatItem> prepareSeatList(List<PkAudioLiveUserRoot.UsersItem.SeatItem> seats) {
        List<PkAudioLiveUserRoot.UsersItem.SeatItem> fullSeats = new ArrayList<>();

        if (host == null) return fullSeats;
        // Always add Host as Seat 1 (Position -1)
        int hostMuteFlag = host.getAudioRoomConfig() != null ? host.getAudioRoomConfig().isHostMute() : 0;

        PkAudioLiveUserRoot.UsersItem.SeatItem hostSeat = new PkAudioLiveUserRoot.UsersItem.SeatItem(
                host.getImage(), host.getCountry(), true, host.getName(), false,
                host.getAgoraUID(), hostMuteFlag, true, host.getId(), -1, false, host.getLiveUserId()
        );
        hostSeat.setCoins(String.valueOf((int) host.getRCoin()));
        hostSeat.setAvatarFrame(host.getAvatarFrameImage());
        fullSeats.add(hostSeat);

        if (seats != null) {
            for (PkAudioLiveUserRoot.UsersItem.SeatItem seat : seats) {
                if (seat != null && seat.getUserId() != null &&
                        !(seat.getUserId().equalsIgnoreCase(host.getId())
                                || seat.getUserId().equalsIgnoreCase(host.getLiveUserId()))) {
                    fullSeats.add(seat);
                }
            }
        }

        // Ensure we have empty seats to fill up to the seat count
        // Get the expected seat count (default to 8 if not specified)
        int expectedSeatCount = 7; // Default seat count
        // Note: getSeatCount() method doesn't exist, using fixed count of 7

        // Create empty seats for any missing positions
        Set<Integer> occupiedPositions = new HashSet<>();
        for (PkAudioLiveUserRoot.UsersItem.SeatItem seat : fullSeats) {
            occupiedPositions.add(seat.getPosition());
        }

        Log.d(TAG, "prepareSeatList: Expected seat count: " + expectedSeatCount + ", Occupied positions: " + occupiedPositions.size());

        for (int i = 0; i < expectedSeatCount; i++) {
            if (!occupiedPositions.contains(i)) {
                // Create empty seat for this position
                PkAudioLiveUserRoot.UsersItem.SeatItem emptySeat = new PkAudioLiveUserRoot.UsersItem.SeatItem(
                        "", "", false, "Seat " + (i + 1), false, 0, 0, false, null, i, false, null
                );
                fullSeats.add(emptySeat);
                Log.d(TAG, "prepareSeatList: Created empty seat at position " + i);
            }
        }

        // Sort seats by position to ensure correct order
        fullSeats.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));

        Log.d(TAG, "prepareSeatList: Final fullSeats size: " + fullSeats.size());
        return fullSeats;
    }






    @Override

    public void onTokenPrivilegeWillExpire(String token) {

        Log.d(TAG, "onTokenPrivilegeWillExpire: ");

        try {

            if (rtcEngine() != null && host != null && !TextUtils.isEmpty(host.getChannel())) {

                String tkn = RtcTokenBuilderSample.main(host.getChannel(), sessionManager.getSetting().getAgoraKey(), sessionManager.getSetting().getAgoraCertificate());

                rtcEngine().renewToken(tkn);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

    }



    @Override

    public void onRequestToken() {

        Log.d(TAG, "onRequestToken: ");

    }



    @Override

    public void onActiveSpeaker(int uid) {

        Log.d(TAG, "onActiveSpeaker: " + uid);

    }



    @Override

    public void onAudioMixingStateChanged(int state, int reason) {

        Log.d(TAG, "onAudioMixingStateChanged: state=" + state + ", reason=" + reason);

    }



    private void processNextGift() {
        if (isFinishing() || giftQueue.isEmpty()) {
            isGiftDisplaying = false;
            return;
        }

        isGiftDisplaying = true;

        while (!giftQueue.isEmpty()) {
            JSONObject giftJson = giftQueue.poll();
            if (giftJson == null) continue;

            Log.d(TAG, "processNextGift: Polled gift from queue. Remaining: " + giftQueue.size() + ", Gift: " + giftJson.toString());

            try {
                long receivedTimeStamp = giftJson.optLong("timeStamp", 0);

                if (timeStamp != receivedTimeStamp) {
                    timeStamp = receivedTimeStamp;
                    Log.d(TAG, "processNextGift: ====call this");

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
                                        finalGiftLink = com.app.eveninglive.retrofit.Const.IMAGE_URL + item.getSvgaImage();
                                    } else {
                                        finalGiftLink = com.app.eveninglive.retrofit.Const.IMAGE_URL + item.getImage();
                                    }
                                    Log.d(TAG, "processNextGift: Identified gift in session list. Type: " + item.getType() + ", Image: " + item.getImage() + ", SvgaImage: " + item.getSvgaImage());
                                    break;
                                }
                            }

                            if (finalGiftLink == null && giftObj != null) {
                                String img = giftObj.optString("image");
                                if (img != null && !img.isEmpty()) {
                                        finalGiftLink = com.app.eveninglive.retrofit.Const.IMAGE_URL + img;
                                    Log.d(TAG, "processNextGift: Using fallback gift link from socket data: " + finalGiftLink);
                                }
                            }

                            String name = giftJson.optString("userName", "User");
                            giftData.setName(name);

                            String receivername = giftJson.optString("receiverUserName", "User");
                            giftData.setReceiverUserName(Collections.singletonList(receivername));

                            Log.d(TAG, "processNextGift: ====" + giftData);
                            Log.d(TAG, "processNextGift: Displaying gift: " + giftData.getName() + " (Type: " + giftData.getType() + "), Link: " + finalGiftLink);

                            if (giftData.getType() == 2) {
                                if (finalGiftLink != null && (finalGiftLink.toLowerCase().endsWith(".png") || finalGiftLink.toLowerCase().endsWith(".jpg") || finalGiftLink.toLowerCase().endsWith(".jpeg") || finalGiftLink.toLowerCase().endsWith(".webp") || finalGiftLink.toLowerCase().endsWith(".gif"))) {
                                    handleImageGift(finalGiftLink, giftData);
                                    return;
                                } else {
                                    handleSVGAGift(finalGiftLink, giftJson, giftObj, giftData);
                                    return;
                                }
                            } else {
                                handleImageGift(finalGiftLink, giftData);
                                return;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        isGiftDisplaying = false;
    }



    private void handleImageGift(String giftLink, GiftRoot.GiftItem giftData) {

        if (isFinishing()) return;

        Log.d(TAG, "handleImageGift: ========" + giftData);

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

        if (giftLink != null && giftLink.contains("one_to_one")) {
            handleGlobalGiftAnimation(giftLink, jsonObject, giftData);
            return;
        }



        Log.d(TAG, "handleSVGAGift: ========call this");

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
                            Glide.with(WatchAudioLiveActivity.this)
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
                        String finalUserImage = userImage;
                        if (!finalUserImage.startsWith("http")) {
                            finalUserImage = com.app.eveninglive.retrofit.Const.IMAGE_URL + finalUserImage;
                        }
                        Glide.with(WatchAudioLiveActivity.this).load(finalUserImage).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftSender);
                    }

                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty()) {
                        String finalReceiverImage = receiverImage;
                        if (!finalReceiverImage.startsWith("http")) {
                            finalReceiverImage = com.app.eveninglive.retrofit.Const.IMAGE_URL + finalReceiverImage;
                        }
                        Glide.with(WatchAudioLiveActivity.this).load(finalReceiverImage).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftReceiver);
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

                    // Clean receiver name
                    receivername = receivername.replace("[", "").replace("]", "").replace("\"", "");

                    if (binding.tvGlobalGiftSender != null) binding.tvGlobalGiftSender.setText(name);
                    if (binding.tvGlobalGiftReceiver != null) binding.tvGlobalGiftReceiver.setText(receivername);

                    // Load Sender Image
                    String userImage = jsonObject.optString("userImage", "");
                    if (userImage.isEmpty()) userImage = jsonObject.optString("image", "");

                    if (!userImage.isEmpty()) {
                        String finalUserImage = userImage;
                        if (!finalUserImage.startsWith("http")) {
                            finalUserImage = com.app.eveninglive.retrofit.Const.IMAGE_URL + finalUserImage;
                        }
                        Glide.with(WatchAudioLiveActivity.this).load(finalUserImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftSender);
                    }

                    // Load Receiver Image
                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty()) {
                        String finalReceiverImage = receiverImage;
                        if (!finalReceiverImage.startsWith("http")) {
                            finalReceiverImage = com.app.eveninglive.retrofit.Const.IMAGE_URL + finalReceiverImage;
                        }
                        Glide.with(WatchAudioLiveActivity.this).load(finalReceiverImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftReceiver);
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
}
