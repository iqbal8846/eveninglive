package com.app.eveninglive.pk;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.app.eveninglive.RayziUtils.convertSecondsToHMmSs;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

import com.app.eveninglive.bottomsheets.BottomSheetAudioPlayer;
import com.app.eveninglive.bottomsheets.BottomSheetGuestLiving;
import com.app.eveninglive.retrofit.UserApiCall;
import com.bumptech.glide.Glide;
import com.app.eveninglive.HostAPICall;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.agora.AgoraBaseActivity;
import com.app.eveninglive.agora.stats.LocalStatsData;
import com.app.eveninglive.agora.stats.RemoteStatsData;
import com.app.eveninglive.agora.stats.StatsData;
import com.app.eveninglive.agora.token.RtcTokenBuilderSample;
import com.app.eveninglive.agora.ui.VideoGridContainer;
import com.app.eveninglive.bottomsheets.BottomSheetBannedList;
import com.app.eveninglive.bottomsheets.BottomSheetBeautyOptions;
import com.app.eveninglive.bottomsheets.BottomSheetReport_g;
import com.app.eveninglive.bottomsheets.BottomSheetGuestInvitation;
import com.app.eveninglive.bottomsheets.UserProfileBottomSheet;
import com.app.eveninglive.databinding.ActivityHostPkliveBinding;
import com.app.eveninglive.databinding.HostMoreOptionsSheetBinding;
import com.app.eveninglive.dilog.CustomDialogClass;
import com.app.eveninglive.emoji.EmojiBottomsheetFragment;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameCasino;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameList;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameTeenPatti;
import com.app.eveninglive.liveGame.dialog.DialogGame;
import com.app.eveninglive.liveStreamming.LiveSummaryActivity;
import com.app.eveninglive.bottomsheets.BottomSheetRoomRanking;
import com.app.eveninglive.modelclass.RankedUserRoot;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.LiveStramComment;
import com.app.eveninglive.modelclass.PKLiveStramComment;
import com.app.eveninglive.modelclass.StickerRoot;
import com.app.eveninglive.modelclass.UpdateLiveTime;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.pk.BottomSheets.BottemSheetLiveHosts;
import com.app.eveninglive.pk.BottomSheets.PkInvitationBottomSheet;
import com.app.eveninglive.pk.BottomSheets.BottomSheetInviteAudience;
import com.app.eveninglive.pk.BottomSheets.PkWaitingForResponseBottomSheet;
import com.app.eveninglive.pk.BottomSheets.PkResultBottomSheet;
import com.app.eveninglive.pk.adapter.PKLiveStramCommentAdapter;
import com.app.eveninglive.pk.viewmodel.PKLiveViewModel;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.socket.LiveHandler;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.socket.SocketConnectHandler;
import com.app.eveninglive.utils.Filters.FilterUtils;
import com.app.eveninglive.viewModel.EmojiSheetViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.app.eveninglive.audioLive.BottomSheetViewersUsers;
import android.database.Cursor;
import android.provider.MediaStore;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;

import io.agora.rtc.Constants;
import io.agora.rtc.IRtcEngineEventHandler;
import io.agora.rtc.RtcEngine;
import io.agora.rtc.video.BeautyOptions;
import io.agora.rtc.video.ChannelMediaInfo;
import io.agora.rtc.video.ChannelMediaRelayConfiguration;
import io.agora.rtc.video.VideoCanvas;
import io.agora.rtc.video.VideoEncoderConfiguration;
import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.ContentMetadata;
import io.branch.referral.util.LinkProperties;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HostPKLiveActivity extends AgoraBaseActivity {

    private static final String TAG = "hostpkliveactivity";
    public static int LOCAL_HOST_AGORA_ID = 0;
    private static final int PICK_AUDIO_REQUEST = 1111;
    private boolean isAudioPlaying = false;
    private String currentAudioPath = "";
    private int currentAudioVolume = 50;
    PkAudioLiveUserRoot.UsersItem pkAnswerLiveUser;
    ActivityHostPkliveBinding binding;
    private int[] guestUids = new int[3];
    private String[] guestUserIds = new String[3];
    private String[] guestCallTypes = new String[3];
    private boolean isPkStart = false, isPkView = false, isGone = false;
    JSONArray blockedUsersList = new JSONArray();
    private SVGAParser svgaParser;
    private long lastOnViewUpdateTime = 0;
    private static final long ON_VIEW_UPDATE_INTERVAL = 1000;
    private JSONArray pendingFinalArray = null;

    Handler socketHandler = new Handler(Objects.requireNonNull(Looper.myLooper()));
    Handler timerHandler = new Handler(Objects.requireNonNull(Looper.myLooper()));
    Handler handler = new Handler(Objects.requireNonNull(Looper.myLooper()));
    // Single UI handler to manage delayed tasks
    private Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean isBottomSheetOpen = false;
    private Queue<String> vipEntryQueue = new LinkedList<>();
    private boolean isVipEntryRunning = false;

    private void triggerVipEntryEffect() {
        if (isVipEntryRunning || vipEntryQueue.isEmpty() || isFinishing()) return;

        isVipEntryRunning = true;
        String userName = vipEntryQueue.poll();

        runOnUiThread(() -> {
            if (isFinishing()) return;
            binding.tvVipName.setText(userName + "\nHas Arrived");
            binding.lytVipEntry.setVisibility(VISIBLE);

            svgaParser.decodeFromAssets("vip0_banner.svga", new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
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
                                uiHandler.postDelayed(() -> {
                                    if (isFinishing()) return;
                                    TranslateAnimation slideOut = new TranslateAnimation(0, screenWidth, 0, 0);
                                    slideOut.setDuration(1000);
                                    slideOut.setFillAfter(true);
                                    slideOut.setAnimationListener(new Animation.AnimationListener() {
                                        @Override
                                        public void onAnimationStart(Animation animation) {}
                                        @Override
                                        public void onAnimationEnd(Animation animation) {
                                            if (isFinishing()) return;
                                            binding.lytVipEntry.setVisibility(GONE);
                                            binding.ivVipBanner.stepToFrame(0, false);
                                            binding.ivVipBanner.stopAnimation();
                                            isVipEntryRunning = false;
                                            triggerVipEntryEffect();
                                        }
                                        @Override
                                        public void onAnimationRepeat(Animation animation) {}
                                    });
                                    binding.lytVipEntry.startAnimation(slideOut);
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
                        if (!isFinishing()) {
                            isVipEntryRunning = false;
                            triggerVipEntryEffect();
                        }
                    });
                }
            }, null);
        });
    }

    private boolean isVideoDecoded = true;
    private PkAudioLiveUserRoot.UsersItem liveUser;
    private PkAudioLiveUserRoot.UsersItem localLiveUser;
    private String hostLiveStreamingId;
    private CustomDialogClass customDialogClass;
    private BottomSheetDialog pkWaitingResponsePopup;
    private PkResultBottomSheet pkResultPopup;
    private BottomSheetDialog pkInvitationPopup;
    private PkAudioLiveUserRoot.UsersItem hostDetailsForAudienceModel;
    private VideoGridContainer mVideoGridContainer;
    long animationDurationMillis;
    JSONArray blockUserList = new JSONArray();
    private String token = "";
    private String channel = "";
    private boolean isHost = true;
    private EmojiSheetViewModel giftViewModel;
    private PKLiveStramCommentAdapter liveStramCommentAdapter;
    private List<RankedUserRoot.RankedUser> cachedRankedUsers = new java.util.ArrayList<>();
    private SessionManager sessionManager;
    JSONArray finalArray;
    HostAPICall hostAPICall;
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing()) return;
            Call<UpdateLiveTime> call = RetrofitBuilder.create().updateLiveTime(sessionManager.getUser().getId(), liveUser.getLiveStreamingId());
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<UpdateLiveTime> call, Response<UpdateLiveTime> response) {
                    Log.e(TAG, "onResponse: " + response.body());
                }
                @Override
                public void onFailure(Call<UpdateLiveTime> call, Throwable t) {}
            });
            handler.postDelayed(this, 30000);
        }
    };

    SocketConnectHandler socketConnectHandler = new SocketConnectHandler() {
        @Override
        public void onConnect() {}
        @Override
        public void onDisconnect() {}
        @Override
        public void onReconnecting() {}
        @Override
        public void onReconnected(Object[] args) {
            if (isFinishing()) return;
            Log.d(TAG, "onReconnected: " + args[0].toString());
            JSONObject jsonObject = new JSONObject();
            try {
                String liveId = "";
                if (liveUser != null) {
                    liveId = liveUser.getLiveStreamingId();
                } else if (localLiveUser != null) {
                    liveId = localLiveUser.getLiveStreamingId();
                }
                if (liveId != null && !liveId.isEmpty()) {
                    jsonObject.put("liveStreamingId", liveId);
                    jsonObject.put("userId", sessionManager.getUser().getId());
                    jsonObject.put("liveUserId", sessionManager.getUser().getId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.LIVEROOMCONNECT, jsonObject);
                        MySocketManager.getInstance().getSocket().emit(Const.LIVE_REJOIN, jsonObject);
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    };
    Runnable socketRunnable = () -> {
        if (isFinishing()) return;
        socketHandler.postDelayed(HostPKLiveActivity.this.socketRunnable, 3000);
    };
    private EmojiBottomsheetFragment emojiBottomsheetFragment;
    private UserProfileBottomSheet userProfileBottomSheet;
    private int seconds = 0;
    Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing()) return;
            seconds++;
            int p1 = seconds % 60;
            int p2 = seconds / 60;
            int p3 = p2 % 60;
            p2 = p2 / 60;
            String sec = (p1 < 10) ? "0" + p1 : String.valueOf(p1);
            String hour = (p2 < 10) ? "0" + p2 : String.valueOf(p2);
            String min = (p3 < 10) ? "0" + p3 : String.valueOf(p3);
            binding.tvtimer.setText(hour + ":" + min + ":" + sec);
            timerHandler.postDelayed(this, 1000);
        }
    };
    private String host1id;
    private CountDownTimer timer;
    BottomSheetRoomRanking bottomSheetRoomRanking;

    LiveHandler liveHandler = new LiveHandler() {
        @Override
        public void onTotalRoomcoins(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    binding.tvRcoins.setText(formatCoins(args[0].toString()));
                });
            }
        }

        @Override
        public void onRankedUser(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (args.length > 0 && args[0] != null && bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) {
                    try {
                        RankedUserRoot rankedUserRoot = new Gson().fromJson(args[0].toString(), RankedUserRoot.class);
                        if (rankedUserRoot != null && rankedUserRoot.getRankedUser() != null) {
                            cachedRankedUsers = rankedUserRoot.getRankedUser();
                            if (bottomSheetRoomRanking != null) {
                                bottomSheetRoomRanking.updateListFromSocket(cachedRankedUsers);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        @Override
        public void onInviteGuest(Object[] args) {
            if (isFinishing()) return;
            Log.d(TAG, "onInviteGuest: isHost=" + isHost + ", args=" + (args[0] != null ? args[0].toString() : "null"));
            if (!isHost && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        String targetUserId = jsonObject.optString("targetUserId", jsonObject.optString("userId", ""));
                        String currentUserId = sessionManager.getUser().getId();
                        String currentIdentity = sessionManager.getUser().getUserId();
                        if (targetUserId.equals(currentUserId) || targetUserId.equals(currentIdentity)) {
                            showInvitationDialog(jsonObject);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing invitation: " + e.getMessage());
                    }
                });
            }
        }

        private Queue<JSONObject> giftQueue = new LinkedList<>();
        private boolean isGiftDisplaying = false;

        @Override
        public void onGift(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (args.length > 0 && args[0] != null) {
                    String data = args[0].toString();
                    try {
                        JSONObject jsonObject = new JSONObject(data);
                        if (jsonObject.has("gift")) {
                            giftQueue.add(jsonObject);
                            if (!isGiftDisplaying) {
                                processNextGift();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                if (args.length > 1 && args[1] != null) {
                    try {
                        JSONObject giftData = new JSONObject(args[0].toString());
                        long coinsSent = giftData.optLong("coin", 0);
                        if (coinsSent > 0) {
                            UserRoot.User senderUser = new Gson().fromJson(args[1].toString(), UserRoot.User.class);
                            if (senderUser != null && senderUser.getId() != null) {
                                boolean found = false;
                                for (RankedUserRoot.RankedUser rUser : cachedRankedUsers) {
                                    if (rUser.getUser() != null && senderUser.getId().equals(rUser.getUser().getId())) {
                                        rUser.setTotalDiamonds(rUser.getTotalDiamonds() + coinsSent);
                                        found = true;
                                        break;
                                    }
                                }
                                if (!found) {
                                    RankedUserRoot.RankedUser newRankedUser = new RankedUserRoot.RankedUser();
                                    newRankedUser.setTotalDiamonds(coinsSent);
                                    RankedUserRoot.User rankUser = new RankedUserRoot.User();
                                    rankUser.setId(senderUser.getId());
                                    rankUser.setName(senderUser.getName());
                                    rankUser.setImage(senderUser.getImage());
                                    if (senderUser.getLevel() != null) {
                                        RankedUserRoot.Level lvl = new RankedUserRoot.Level();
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
                if (args.length > 2 && args[2] != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(args[2].toString());
                        UserRoot.User host = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);
                        if (host != null) {
                            if (sessionManager.getUser().getId().equals(host.getId())) {
                                sessionManager.saveUser(host);
                                giftViewModel.localUserCoin.setValue(host.getDiamond());
                                PkAudioLiveUserRoot.UsersItem usersItem = sessionManager.getLiveUserForBackground();
                                if (usersItem != null) {
                                    usersItem.setrCoin(host.getRCoin());
                                }
                                sessionManager.saveLiveUserForBackground(usersItem);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });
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
                try {
                    Object giftField = giftJson.get("gift");
                    JSONObject giftObj = null;
                    if (giftField instanceof String) {
                        try {
                            giftObj = new JSONObject((String) giftField);
                        } catch (JSONException e) { e.printStackTrace(); }
                    } else if (giftField instanceof JSONObject) {
                        giftObj = (JSONObject) giftField;
                    }
                    if (giftObj != null) {
                        GiftRoot.GiftItem giftData = new Gson().fromJson(giftObj.toString(), GiftRoot.GiftItem.class);
                        if (giftData != null) {
                            String finalGiftLink = null;
                            List<GiftRoot.GiftItem> giftItemList = sessionManager.getGiftsList(giftData.getCategory());
                            if (giftItemList != null) {
                                for (GiftRoot.GiftItem item : giftItemList) {
                                    if (giftData.getId().equals(item.getId())) {
                                        finalGiftLink = Const.IMAGE_URL + item.getImage();
                                        break;
                                    }
                                }
                            }
                            if (finalGiftLink == null) {
                                String image = giftObj.optString("image", "");
                                if (!image.isEmpty()) {
                                    finalGiftLink = image.startsWith("http") ? image : Const.IMAGE_URL + image;
                                }
                            }
                            if (finalGiftLink == null) continue;
                            if (giftData.getType() == 2) {
                                if (finalGiftLink.toLowerCase().endsWith(".png") || finalGiftLink.toLowerCase().endsWith(".jpg") ||
                                        finalGiftLink.toLowerCase().endsWith(".jpeg") || finalGiftLink.toLowerCase().endsWith(".webp") ||
                                        finalGiftLink.toLowerCase().endsWith(".gif")) {
                                    displayImageGift(finalGiftLink, giftJson, giftData);
                                    return;
                                } else {
                                    displaySVGAAnimation(finalGiftLink, giftJson, giftObj, giftData);
                                    return;
                                }
                            } else {
                                displayImageGift(finalGiftLink, giftJson, giftData);
                                return;
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            isGiftDisplaying = false;
        }

        private void displayImageGift(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                Glide.with(HostPKLiveActivity.this).load(giftLink).into(binding.imgGift);
                Glide.with(HostPKLiveActivity.this).load(RayziUtils.getImageFromNumber(giftData.getCount())).into(binding.imgGiftCount);
                String name = jsonObject.optString("userName", "User");
                binding.tvGiftUserName.setText(name + getString(R.string.send_a_gift));
                binding.lytGift.setVisibility(VISIBLE);
                binding.tvGiftUserName.setVisibility(VISIBLE);
                uiHandler.postDelayed(() -> {
                    if (isFinishing()) return;
                    binding.lytGift.setVisibility(GONE);
                    binding.tvGiftUserName.setVisibility(GONE);
                    binding.tvGiftUserName.setText("");
                    binding.imgGift.setImageDrawable(null);
                    binding.imgGiftCount.setImageDrawable(null);
                    processNextGift();
                }, 4000);
            });
        }

        private void displaySVGAAnimation(String giftLink, JSONObject jsonObject, JSONObject giftObj, GiftRoot.GiftItem giftData) {
            if (isFinishing()) return;
            if (giftLink != null && giftLink.contains("one_to_one")) {
                handleGlobalGiftAnimation(giftLink, jsonObject, giftData);
                return;
            }
            boolean isCP = jsonObject.optBoolean("isCPGift", false) || jsonObject.optBoolean("isCP", false) ||
                    jsonObject.optString("giftType", "").equalsIgnoreCase("cp");
            if (!isCP && giftObj != null) {
                isCP = giftObj.optBoolean("isCPGift", false) || giftObj.optBoolean("isCP", false) ||
                        giftObj.optString("giftType", "").equalsIgnoreCase("cp") ||
                        giftObj.optString("categoryName", "").toLowerCase().contains("cp") ||
                        giftObj.optString("categoryName", "").toLowerCase().contains("couple");
            }
            if (!isCP && giftLink != null && (giftLink.toLowerCase().contains("cp_banner") || giftLink.toLowerCase().contains("cp_gift") || giftLink.toLowerCase().contains("couple_gift"))) {
                isCP = true;
            }
            if (isCP) {
                handleCpGiftAnimation(giftLink, jsonObject, giftData);
                return;
            }
            binding.svgaImage.setVisibility(VISIBLE);
            try {
                svgaParser.decodeFromURL(new URL(giftLink), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            binding.svgaImage.setVideoItem(svgaVideoEntity);
                            binding.svgaImage.startAnimation();
                            Glide.with(HostPKLiveActivity.this).load(RayziUtils.getImageFromNumber(giftData.getCount())).into(binding.imgSvgaGiftCount);
                            String name = jsonObject.optString("userName", "User");
                            String receivername = jsonObject.optString("receiverUserName", "User").replace("[", "").replace("]", "").replace("\"", "");
                            binding.tvSvgaGiftUserName.setText(name + " Sent a gift to " + receivername);
                            binding.lytSvgagift.setVisibility(VISIBLE);
                            float fps = svgaVideoEntity.getFPS();
                            if (fps <= 0) fps = 20;
                            long duration = (long) ((float) svgaVideoEntity.getFrames() / fps * 1000L);
                            uiHandler.postDelayed(() -> {
                                if (isFinishing()) return;
                                binding.svgaImage.setVisibility(GONE);
                                binding.lytSvgagift.setVisibility(GONE);
                                binding.svgaImage.stepToFrame(0, false);
                                binding.svgaImage.stopAnimation();
                                processNextGift();
                            }, duration);
                        });
                    }
                    @Override
                    public void onError() {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            binding.svgaImage.setVisibility(GONE);
                            binding.lytSvgagift.setVisibility(GONE);
                            displayImageGift(giftLink, jsonObject, giftData);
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
                        String receivername = jsonObject.optString("receiverUserName", "User").replace("[", "").replace("]", "").replace("\"", "");
                        binding.tvCpGiftSender.setText(name);
                        binding.tvCpGiftReceiver.setText(receivername);
                        String userImg = jsonObject.optString("userImage", jsonObject.optString("image", ""));
                        if (!userImg.isEmpty()) {
                            String finalImg = userImg.startsWith("http") ? userImg : Const.IMAGE_URL + userImg;
                            Glide.with(HostPKLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftSender);
                        }
                        String receiverImg = jsonObject.optString("receiverUserImage", "");
                        if (!receiverImg.isEmpty()) {
                            String finalImg = receiverImg.startsWith("http") ? receiverImg : Const.IMAGE_URL + receiverImg;
                            Glide.with(HostPKLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftReceiver);
                        }
                        float fps = svgaVideoEntity.getFPS();
                        if (fps <= 0) fps = 20;
                        long duration = (long) ((float) svgaVideoEntity.getFrames() / fps * 1000L);
                        uiHandler.postDelayed(() -> {
                            if (isFinishing()) return;
                            binding.lytCpGift.setVisibility(GONE);
                            imageView.stopAnimation();
                            imageView.setImageDrawable(null);
                            processNextGift();
                        }, duration);
                    });
                }
                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        binding.lytCpGift.setVisibility(GONE);
                        processNextGift();
                    });
                }
            }, null);
        }

        private void handleGlobalGiftAnimation(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
            if (isFinishing()) return;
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
                        String receivername = jsonObject.optString("receiverUserName", "User").replace("[", "").replace("]", "").replace("\"", "");
                        binding.tvGlobalGiftSender.setText(name);
                        binding.tvGlobalGiftReceiver.setText(receivername);
                        String userImage = jsonObject.optString("userImage", "");
                        if (userImage.isEmpty()) userImage = jsonObject.optString("image", "");
                        if (!userImage.isEmpty()) {
                            String finalUserImage = userImage.startsWith("http") ? userImage : Const.IMAGE_URL + userImage;
                            Glide.with(HostPKLiveActivity.this).load(finalUserImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftSender);
                        }
                        String receiverImage = jsonObject.optString("receiverUserImage", "");
                        if (!receiverImage.isEmpty()) {
                            String finalReceiverImage = receiverImage.startsWith("http") ? receiverImage : Const.IMAGE_URL + receiverImage;
                            Glide.with(HostPKLiveActivity.this).load(finalReceiverImage).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftReceiver);
                        }
                        float fps = svgaVideoEntity.getFPS();
                        if (fps <= 0) fps = 20;
                        long duration = (long) ((float) svgaVideoEntity.getFrames() / fps * 1000L);
                        uiHandler.postDelayed(() -> {
                            if (isFinishing()) return;
                            binding.lytGlobalGift.setVisibility(GONE);
                            imageView.stopAnimation();
                            imageView.setImageDrawable(null);
                            processNextGift();
                        }, duration);
                    });
                }
                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        binding.lytGlobalGift.setVisibility(GONE);
                        processNextGift();
                    });
                }
            }, null);
        }

        @Override
        public void onComment(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    String data = args[0].toString();
                    if (!data.isEmpty()) {
                        try {
                            JSONObject jsonObject = new JSONObject(data);
                            if (jsonObject.has("comment")) {
                                PKLiveStramComment liveStramComment = null;
                                try {
                                    Object commentObj = jsonObject.get("comment");
                                    if (commentObj instanceof JSONObject) {
                                        liveStramComment = new Gson().fromJson(commentObj.toString(), PKLiveStramComment.class);
                                    } else if (commentObj instanceof String) {
                                        String commentStr = (String) commentObj;
                                        if (commentStr.trim().startsWith("{")) {
                                            liveStramComment = new Gson().fromJson(commentStr, PKLiveStramComment.class);
                                        }
                                    }
                                } catch (Exception e) { e.printStackTrace(); }
                                boolean isPkOn = jsonObject.optBoolean("isPkRunning", false);
                                if (liveStramComment != null) {
                                    String commentType = liveStramComment.getType();
                                    if ("guestInvite".equals(commentType)) {
                                        String targetUserId = "";
                                        try {
                                            Object commentObj2 = jsonObject.get("comment");
                                            JSONObject commentInner = new JSONObject(commentObj2.toString());
                                            targetUserId = commentInner.optString("targetUserId", "");
                                        } catch (Exception ignored) {}
                                        String myId = sessionManager.getUser().getId();
                                        String myIdentity = sessionManager.getUser().getUserId();
                                        if (!isHost && (targetUserId.equals(myId) || targetUserId.equals(myIdentity))) {
                                            try {
                                                JSONObject inviteData = new JSONObject();
                                                inviteData.put("targetUserId", targetUserId);
                                                inviteData.put("userId", targetUserId);
                                                if (liveStramComment.getUser() != null) {
                                                    inviteData.put("hostId", liveStramComment.getUser().getUserId());
                                                    inviteData.put("userName", liveStramComment.getUser().getName());
                                                    inviteData.put("image", liveStramComment.getUser().getImage());
                                                }
                                                Object commentObj3 = jsonObject.get("comment");
                                                JSONObject commentInner2 = new JSONObject(commentObj3.toString());
                                                inviteData.put("type", commentInner2.optString("callType", "video"));
                                                inviteData.put("liveStreamingId", liveStramComment.getLiveStreamingId());
                                                showInvitationDialog(inviteData);
                                            } catch (Exception e) { e.printStackTrace(); }
                                        }
                                        return;
                                    }
                                    if ("guestJoined".equals(commentType)) {
                                        try {
                                            Object commentObjJoin = jsonObject.get("comment");
                                            JSONObject commentInner = new JSONObject(commentObjJoin.toString());
                                            int agoraId = commentInner.optInt("agoraId", 0);
                                            String userId = commentInner.optString("userId", "");
                                            String userName = commentInner.optString("userName", "User");
                                            String image = commentInner.optString("image", "");
                                            if (agoraId != 0 && !userId.isEmpty()) {
                                                renderGuestInSlot(agoraId, userId, userName, image, commentInner.optString("callType", "video"));
                                            }
                                        } catch (Exception e) { e.printStackTrace(); }
                                        return;
                                    }
                                    if ("guestLeft".equals(commentType)) {
                                        try {
                                            Object commentObjLeft = jsonObject.get("comment");
                                            JSONObject commentInner = new JSONObject(commentObjLeft.toString());
                                            String userId = commentInner.optString("userId", "");
                                            if (!userId.isEmpty()) {
                                                removeGuestFromSlot(userId);
                                            }
                                        } catch (Exception e) { e.printStackTrace(); }
                                        return;
                                    }
                                    if (hostLiveStreamingId.equalsIgnoreCase(liveStramComment.getLiveStreamingId())) {
                                        if (liveStramComment.getUser() != null) {
                                            viewModel.liveViewUserAdapter.addUserName(liveStramComment.getUser().getUserId(), liveStramComment.getUser().getName());
                                        }
                                        viewModel.pkLiveStramCommentAdapter.addSingleComment(liveStramComment, liveUser.getLiveUserId(), isPkOn);
                                        binding.rvComments.scrollToPosition(0);
                                    }
                                }
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                });
            }
        }

        @Override
        public void onView(Object[] data) {
            if (isFinishing()) return;
            if (data.length > 0 && data[0] != null) {
                Object args = data[0];
                new Thread(() -> {
                    try {
                        JSONArray jsonArray = new JSONArray(args.toString());
                        JSONArray newFinalArray = new JSONArray();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            try {
                                JSONObject rawObject = jsonArray.getJSONObject(i);
                                JSONObject finalUserObject = new JSONObject(rawObject.toString());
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
                                boolean isAddStatus = rawObject.optBoolean("isAdd", finalUserObject.optBoolean("isAdd", true));
                                if (isAddStatus) {
                                    newFinalArray.put(finalUserObject);
                                }
                            } catch (JSONException e) { e.printStackTrace(); }
                        }
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            finalArray = newFinalArray;
                            viewModel.liveViewUserAdapter.addData(finalArray);
                            binding.tvViewUserCount.setText(String.valueOf(finalArray.length()));
                            binding.tvNoOneJoined.setVisibility(viewModel.liveViewUserAdapter.getItemCount() > 0 ? GONE : VISIBLE);
                        });
                    } catch (JSONException e) { e.printStackTrace(); }
                }).start();
            }
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (data.length > 1 && data[1] != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(data[1].toString());
                        if (jsonObject.has("viewUserData")) {
                            jsonObject = jsonObject.getJSONObject("viewUserData");
                        }
                        if (jsonObject.has("user") && jsonObject.optJSONObject("user") != null) {
                            JSONObject innerUser = jsonObject.getJSONObject("user");
                            JSONArray names = innerUser.names();
                            if (names != null) {
                                for (int j = 0; j < names.length(); j++) {
                                    String name = names.getString(j);
                                    if (!jsonObject.has(name)) {
                                        jsonObject.put(name, innerUser.get(name));
                                    }
                                }
                            }
                        }
                        String avatarFrame = jsonObject.optString("avatarFrame", jsonObject.optString("avatarFrameImage", ""));
                        String entrySvga = jsonObject.optString("entrySvga", "");
                        String userImage = jsonObject.optString("image", jsonObject.optString("profile", ""));
                        String userName = jsonObject.optString("userName", jsonObject.optString("name", jsonObject.optString("username", "User")));
                        String targetId = jsonObject.optString("userId", jsonObject.optString("_id", ""));
                        if (!targetId.isEmpty() && !userName.equalsIgnoreCase("User")) {
                            viewModel.liveViewUserAdapter.addUserName(targetId, userName);
                        }
                        if (!entrySvga.isEmpty() && !userImage.isEmpty()) {
                            binding.svgImage.clear();
                            binding.layEntry.setVisibility(VISIBLE);
                            SVGAImageView imageView = binding.svgImage;
                            try {
                                svgaParser.decodeFromURL(new URL(entrySvga != null && !entrySvga.isEmpty() ? "https://admin.cutelive.site/" + entrySvga : ""), new SVGAParser.ParseCompletion() {
                                    @Override
                                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                        runOnUiThread(() -> {
                                            if (isFinishing()) return;
                                            SVGADynamicEntity dynamicEntity = new SVGADynamicEntity();
                                            dynamicEntity.setDynamicImage("https://admin.cutelive.site/" + entrySvga, "99");
                                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity, dynamicEntity);
                                            imageView.setImageDrawable(drawable);
                                            imageView.startAnimation();
                                            long duration = svgaVideoEntity.getFrames() / svgaVideoEntity.getFPS() * 1000L;
                                            if (duration <= 0) duration = 3000;
                                            uiHandler.postDelayed(() -> {
                                                if (isFinishing()) return;
                                                binding.svgImage.setVisibility(GONE);
                                                binding.layEntry.setVisibility(GONE);
                                                binding.svgImage.stepToFrame(0, false);
                                                binding.svgImage.stopAnimation();
                                            }, duration);
                                        });
                                    }
                                    @Override
                                    public void onError() {
                                        runOnUiThread(() -> {
                                            if (isFinishing()) return;
                                            binding.layEntry.setVisibility(GONE);
                                        });
                                    }
                                }, null);
                            } catch (Exception e) {
                                e.printStackTrace();
                                uiHandler.postDelayed(() -> {
                                    if (isFinishing()) return;
                                    binding.layEntry.setVisibility(View.GONE);
                                }, 3000);
                            }
                            binding.userName.setText(userName);
                            Glide.with(HostPKLiveActivity.this).load(userImage).circleCrop().into(binding.userImage);
                            Glide.with(HostPKLiveActivity.this).load(avatarFrame != null && !avatarFrame.isEmpty() ? "https://admin.cutelive.site/" + avatarFrame : "").into(binding.avatarFrameImage);
                            Animation animation = AnimationUtils.loadAnimation(HostPKLiveActivity.this, R.anim.slide_in_right);
                            animation.setFillAfter(true);
                            binding.nameLyt.startAnimation(animation);
                            vipEntryQueue.add(userName);
                            triggerVipEntryEffect();
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
        }

        @Override
        public void onRemoveCrone(Object[] args) {}
        @Override
        public void onBlock(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        JSONArray blockedList = jsonObject.getJSONArray("blocked");
                        for (int i = 0; i < blockedList.length(); i++) {
                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {
                                uiHandler.postDelayed(() -> {
                                    if (!isFinishing()) {
                                        Toast.makeText(HostPKLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();
                                        endLive();
                                    }
                                }, 500);
                            }
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                });
            }
        }
        @Override
        public void onBlockuseralert(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    Toast.makeText(HostPKLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();
                    endLive();
                });
            }
        }
        @Override
        public void onBanned(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        JSONArray blockedList = jsonObject.getJSONArray("blocked");
                        for (int i = 0; i < blockedList.length(); i++) {
                            if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {
                                Toast.makeText(HostPKLiveActivity.this, R.string.you_are_blocked_by_host, Toast.LENGTH_SHORT).show();
                                uiHandler.postDelayed(() -> endLive(), 500);
                            }
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                });
            }
        }
        @Override
        public void onBannedUserlist(Object[] args) {
            if (isFinishing()) return;
            if (args.length > 0 && args[0] != null){
                try {
                    blockUserList = new JSONArray(args[0].toString());
                } catch (JSONException e) { e.printStackTrace(); }
            }
        }
        @Override
        public void onAnimationFilter(Object[] args) {
            if (isFinishing()) return;
            if (args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        String filtertype = jsonObject.getString("filter");
                        if (filtertype.equalsIgnoreCase("None")) {
                            binding.imgFilter2.setImageDrawable(null);
                        } else {
                            Glide.with(binding.imgFilter2).load(FilterUtils.getDraw(filtertype)).placeholder(R.drawable.placeholder).error(R.drawable.placeholder).into(binding.imgFilter2);
                        }
                    } catch (JSONException e) { throw new RuntimeException(e); }
                });
            }
        }
        @Override
        public void onSimpleFilter(Object[] args) {
            if (isFinishing()) return;
            if (args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        String filtertype = jsonObject.getString("filter");
                        if (filtertype != null) {
                            if (filtertype.equalsIgnoreCase("None")) {
                                binding.imgFilter.setImageDrawable(null);
                            } else {
                                Glide.with(HostPKLiveActivity.this).load(FilterUtils.getDraw(filtertype)).into(binding.imgFilter);
                            }
                        }
                    } catch (JSONException e) { throw new RuntimeException(e); }
                });
            }
        }
        @Override
        public void onGif(Object[] args) {
            if (isFinishing()) return;
            if (args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    String data = args[0].toString();
                    if (!data.isEmpty()) {
                        StickerRoot.StickerItem sticker_dummy = new Gson().fromJson(data, StickerRoot.StickerItem.class);
                    }
                });
            }
        }
        @Override
        public void onLiveEndByEnd(Object[] args) {}
        @Override
        public void onPkRequest(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (args[0] != null) {
                    String data = args[0].toString();
                    if (!data.isEmpty()) {
                        try {
                            JSONObject jsonObject = new JSONObject(data);
                            String host1_Id = jsonObject.getString(Const.HOST_1_ID);
                            String host1_Image = jsonObject.getString(Const.HOST_1_IMAGE);
                            String host1_AvatarFrame_Image = jsonObject.getString(Const.HOST_1_AVATARFRAME_IMAGE);
                            String host1_Name = jsonObject.getString(Const.HOST_1_NAME);
                            int host1_Agora_Id = jsonObject.getInt(Const.HOST_1_AGORA_ID);
                            String host1_live_Id = jsonObject.getString(Const.HOST_1_LIVEID);
                            String host1_Channel = jsonObject.getString(Const.HOST_1_CHANNEL);
                            String host1_UniqueId = jsonObject.getString(Const.HOST_1_UNIQUEID);
                            String host2_Id = jsonObject.getString(Const.HOST_2_ID);
                            String host2_live_Id = jsonObject.getString(Const.HOST_2_LIVEID);
                            String host2_UniqueId = jsonObject.getString(Const.HOST_2_UNIQUEID);
                            if (host2_Id.equals(sessionManager.getUser().getId())) {
                                if (!isBottomSheetOpen) {
                                    isBottomSheetOpen = true;
                                    pkInvitationPopup = new PkInvitationBottomSheet(HostPKLiveActivity.this).pkBottomSheet(host1_Name, host1_Image, host1_AvatarFrame_Image, new PkInvitationBottomSheet.OnPkInvitationClickLister() {
                                        @Override
                                        public void onClickCountinue() {
                                            try {
                                                JSONObject jsonObject2 = new JSONObject();
                                                jsonObject2.put(Const.HOST_1_ID, host1_Id);
                                                jsonObject2.put(Const.HOST_1_AGORA_ID, host1_Agora_Id);
                                                jsonObject2.put(Const.HOST_1_IMAGE, host1_Image);
                                                jsonObject2.put(Const.HOST_1_AVATARFRAME_IMAGE, host1_AvatarFrame_Image);
                                                jsonObject2.put(Const.HOST_1_NAME, host1_Name);
                                                jsonObject2.put(Const.HOST_1_CHANNEL, host1_Channel);
                                                jsonObject2.put(Const.HOST_1_LIVEID, host1_live_Id);
                                                jsonObject2.put(Const.HOST_1_UNIQUEID, host1_UniqueId);
                                                jsonObject2.put(Const.HOST_2_LIVEID, host2_live_Id);
                                                jsonObject2.put(Const.HOST_2_ID, host2_Id);
                                                jsonObject2.put(Const.HOST_2_AGORA_ID, 8);
                                                jsonObject2.put(Const.HOST_2_IMAGE, sessionManager.getUser().getImage());
                                                jsonObject2.put(Const.HOST_2_AVATARFRAME_IMAGE, sessionManager.getUser().getAvatarFrameImage());
                                                jsonObject2.put(Const.HOST_2_NAME, sessionManager.getUser().getName());
                                                jsonObject2.put(Const.HOST_2_CHANNEL, liveUser.getChannel());
                                                jsonObject2.put(Const.HOST_2_UNIQUEID, host2_UniqueId);
                                                jsonObject2.put(Const.ISACCEPT, true);
                                                if (MySocketManager.getInstance().getSocket() != null) {
                                                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_REQUEST_ANSWER, jsonObject2);
                                                }
                                            } catch (JSONException e) { e.printStackTrace(); }
                                        }
                                        @Override
                                        public void onClickCancel() {
                                            try {
                                                JSONObject jsonObject2 = new JSONObject();
                                                jsonObject2.put(Const.HOST_1_ID, host1_Id);
                                                jsonObject2.put(Const.HOST_1_AGORA_ID, host1_Agora_Id);
                                                jsonObject2.put(Const.HOST_1_IMAGE, host1_Image);
                                                jsonObject2.put(Const.HOST_1_AVATARFRAME_IMAGE, host1_AvatarFrame_Image);
                                                jsonObject2.put(Const.HOST_1_NAME, host1_Name);
                                                jsonObject2.put(Const.HOST_1_CHANNEL, host1_Channel);
                                                jsonObject2.put(Const.HOST_1_LIVEID, host1_live_Id);
                                                jsonObject2.put(Const.HOST_2_LIVEID, host2_live_Id);
                                                jsonObject2.put(Const.HOST_2_ID, host2_Id);
                                                jsonObject2.put(Const.HOST_2_AGORA_ID, 8);
                                                jsonObject2.put(Const.HOST_2_IMAGE, sessionManager.getUser().getImage());
                                                jsonObject2.put(Const.HOST_2_AVATARFRAME_IMAGE, sessionManager.getUser().getAvatarFrameImage());
                                                jsonObject2.put(Const.HOST_2_NAME, sessionManager.getUser().getName());
                                                jsonObject2.put(Const.HOST_2_CHANNEL, liveUser.getChannel());
                                                jsonObject2.put(Const.HOST_2_LIVEID, liveUser.getLiveStreamingId());
                                                jsonObject2.put(Const.ISACCEPT, false);
                                                if (MySocketManager.getInstance().getSocket() != null) {
                                                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_REQUEST_ANSWER, jsonObject2);
                                                }
                                            } catch (JSONException e) { e.printStackTrace(); }
                                        }
                                    });
                                    new Handler().postDelayed(() -> {
                                        if (pkInvitationPopup != null && !pkInvitationPopup.isShowing() && !isFinishing()) {
                                            pkInvitationPopup.show();
                                        }
                                    }, 800);
                                    if (pkInvitationPopup != null) {
                                        pkInvitationPopup.setOnDismissListener(dialogInterface -> isBottomSheetOpen = false);
                                    }
                                }
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                } else if (args[1] != null) {
                    String data1 = args[1].toString();
                    if (!data1.isEmpty()) {
                        try {
                            JSONObject jsonObject = new JSONObject(data1);
                            String host1Id = jsonObject.getString(Const.HOST_1_ID);
                            String host2Id = jsonObject.getString(Const.HOST_2_ID);
                            boolean isHostOwnerRequestCut = jsonObject.getBoolean(Const.DIRECTREQUESTCUTBYHOST);
                            if (isHost && isHostOwnerRequestCut && host2Id.equals(sessionManager.getUser().getId())) {
                                if (pkInvitationPopup != null) pkInvitationPopup.dismiss();
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                }
            });
        }
        @Override
        public void onUserCoinUpdate(Object[] args) {
            if (isFinishing()) return;
            if (args[0] != null) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    UserRoot.User user = sessionManager.getUser();
                    user.setDiamond(Integer.parseInt(args[0].toString()));
                    sessionManager.saveUser(user);
                });
            }
        }
        @Override
        public void onPkRequestAnswer(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                String data = args[0].toString();
                if (!data.isEmpty()) {
                    try {
                        JSONObject jsonObject = new JSONObject(data);
                        if (jsonObject.has("isAccept")) {
                            boolean isAccept = jsonObject.getBoolean("isAccept");
                            if (pkWaitingResponsePopup != null) pkWaitingResponsePopup.dismiss();
                        }
                        int type = jsonObject.getInt("type");
                        pkAnswerLiveUser = new Gson().fromJson(jsonObject.get("data").toString(), PkAudioLiveUserRoot.UsersItem.class);
                        try {
                            boolean ispkcon = jsonObject.getBoolean("pkContinue");
                            if (pkAnswerLiveUser.isIsPkMode()) {
                                binding.pkHostLayout.setPoints(pkAnswerLiveUser.getPkConfig().getLocalRank(), pkAnswerLiveUser.getPkConfig().getRemoteRank());
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                        binding.pkHostLayout.setUpHostsDetails(isHost, pkAnswerLiveUser.getPkConfig());
                        binding.singleLiveLay.setBackground(ContextCompat.getDrawable(HostPKLiveActivity.this, R.drawable.login_bg));
                        isPkStart = pkAnswerLiveUser.isIsPkMode();
                        isPkView = pkAnswerLiveUser.isIsPkMode();
                        if (sessionManager.getBooleanValue(Const.PKOWNERHOST)) {
                            if (pkWaitingResponsePopup != null) {
                                pkWaitingResponsePopup.dismiss();
                                sessionManager.clearBooleanValue(Const.PKOWNERHOST);
                            }
                        }
                        if (pkAnswerLiveUser.isIsPkMode()) {
                            binding.pkHostLayout.setPKbuttonGone();
                            setUpTimer(618);
                        }
                        if (type == 0) {
                            if (pkAnswerLiveUser != null) {
                                PkAudioLiveUserRoot.UsersItem.PkConfig pkCongig = pkAnswerLiveUser.getPkConfig();
                                if (pkCongig.getHost1Id().equals(sessionManager.getUser().getId())) {
                                    Toast.makeText(HostPKLiveActivity.this, "PK Accepted from " + pkCongig.getHost1Name(), Toast.LENGTH_SHORT).show();
                                }
                                setUpView(true, pkAnswerLiveUser);
                                isPkStart = true;
                                setUpPkBehaviour(pkCongig);
                                startMediaRelay2(pkCongig);
                            }
                        } else if (type == 1) {
                            if (pkAnswerLiveUser != null) {
                                localLiveUser = pkAnswerLiveUser;
                                setUpView(true, pkAnswerLiveUser);
                                isPkStart = true;
                                String host1image = pkAnswerLiveUser.getPkConfig().getHost1Details().getImage();
                                String host2image = pkAnswerLiveUser.getPkConfig().getHost2Details().getImage();
                                binding.pkHostLayout.setLeftUserImage(host1image);
                                binding.pkHostLayout.setRightUserImage(host2image);
                                SurfaceView surface = prepareRtcVideo(pkAnswerLiveUser.getPkConfig().getHost1AgoraUID(), false);
                                binding.pkHostLayout.getLeftVideoLayout().removeAllViews();
                                binding.pkHostLayout.getLeftVideoLayout().addView(surface);
                                SurfaceView remoteSurfaceView = prepareRtcVideo(pkAnswerLiveUser.getPkConfig().getHost2AgoraUID(), false);
                                binding.pkHostLayout.getRightVideoLayout().removeAllViews();
                                binding.pkHostLayout.getRightVideoLayout().addView(remoteSurfaceView);
                                remoteSurfaceView.setZOrderMediaOverlay(true);
                            }
                        } else {
                            binding.pkHostLayout.setPoints(pkAnswerLiveUser.getPkConfig().getLocalRank(), pkAnswerLiveUser.getPkConfig().getRemoteRank());
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
        }
        @Override
        public void onPkEnd(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                try {
                    if (args[0] != null) {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        PkAudioLiveUserRoot.UsersItem liveUser1 = new Gson().fromJson(jsonObject.get("data").toString(), PkAudioLiveUserRoot.UsersItem.class);
                        if (liveUser1.isDisconnect()) {
                            uiHandler.postDelayed(() -> {
                                if (!isFinishing()) {
                                    endLive();
                                }
                                if (isHost) {
                                    setUpView(false, liveUser1);
                                    isPkStart = false;
                                    isPkView = false;
                                    removeRtcVideo(LOCAL_HOST_AGORA_ID, true);
                                    mVideoGridContainer.removeUserVideo(LOCAL_HOST_AGORA_ID, true);
                                } else {
                                    addLessView(false);
                                    if (isPkStart) {
                                    } else {
                                        try { removeRtcVideo(LOCAL_HOST_AGORA_ID, true); } catch (Exception e) { e.printStackTrace(); }
                                        mVideoGridContainer.removeUserVideo(LOCAL_HOST_AGORA_ID, true);
                                    }
                                }
                            }, 1000);
                        } else {
                            uiHandler.postDelayed(() -> {
                                if (isFinishing()) return;
                                binding.pkHostLayout.setWinner(liveUser1.getPkConfig().getIsWinner());
                                isPkStart = false;
                                isPkView = false;
                                JSONObject jsonObject1 = new JSONObject();
                                try {
                                    jsonObject1.put(Const.HOST_1_ID, sessionManager.getUser().getId());
                                    jsonObject1.put(Const.HOST_2_ID, anOtherId);
                                } catch (JSONException e) { e.printStackTrace(); }
                                if (MySocketManager.getInstance().getSocket() != null) {
                                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_CONTINUE_PK, jsonObject1);
                                }
                                setUpView(false, liveUser1);
                                pkResultPopup.openPKResultSheet(liveUser1, isHost, jsonObject, () -> {
                                    if (binding.btnHostList != null) binding.btnHostList.performClick();
                                });
                                if (!isFinishing()) {
                                    uiHandler.postDelayed(() -> pkResultPopup.showDialog(), 800);
                                }
                                setUpNormalLiveBehaviour(liveUser1.getPkConfig());
                                binding.pkHostLayout.normalizePoints();
                                sessionManager.clearBooleanValue(Const.PKOWNERHOST);
                            }, 1000);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            });
        }
        @Override
        public void onPkStart(Object[] args) {}
        @Override
        public void onPkContinuePk(Object[] args) {}
        @Override
        public void onHostDetailsForAudience(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                String data = args[0].toString();
                if (!data.isEmpty()) {
                    hostDetailsForAudienceModel = new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class);
                    if (hostDetailsForAudienceModel.isIsPkMode() && !isHost) {
                        setUpTimer(559);
                        binding.pkHostLayout.setPoints(hostDetailsForAudienceModel.getPkConfig().getLocalRank(), hostDetailsForAudienceModel.getPkConfig().getRemoteRank());
                    }
                }
            });
        }
        @Override
        public void onHostLiveEnd(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                String data = args[0].toString();
                if (!isHost && !isFinishing()) {
                    endLive();
                }
            });
        }
        @Override
        public void onSingleLiveUser(Object[] args) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                try {
                    if (args[0] != null) {
                        PkAudioLiveUserRoot.UsersItem l = new Gson().fromJson(args[0].toString(), PkAudioLiveUserRoot.UsersItem.class);
                        isPkStart = l.isIsPkMode();
                        isPkView = l.isIsPkMode();
                    }
                } catch (JsonSyntaxException e) { e.printStackTrace(); }
            });
        }
        @Override
        public void onGetUser(Object[] args1) {
            if (isFinishing()) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (customDialogClass != null && customDialogClass.isShowing()) {
                    customDialogClass.dismiss();
                }
                if (args1 != null && args1.length > 0 && args1[0] != null) {
                    String data = args1[0].toString();
                    try {
                        JSONObject responseJson = new JSONObject(data);
                        GuestProfileRoot.User userData = null;
                        if (responseJson.has("user")) {
                            userData = new Gson().fromJson(responseJson.getJSONObject("user").toString(), GuestProfileRoot.User.class);
                        } else if (responseJson.has("viewUserData")) {
                            JSONObject viewData = responseJson.getJSONObject("viewUserData");
                            if (viewData.has("user")) {
                                userData = new Gson().fromJson(viewData.getJSONObject("user").toString(), GuestProfileRoot.User.class);
                            } else {
                                userData = new Gson().fromJson(viewData.toString(), GuestProfileRoot.User.class);
                            }
                        } else if (responseJson.has("data")) {
                            userData = new Gson().fromJson(responseJson.getJSONObject("data").toString(), GuestProfileRoot.User.class);
                        } else {
                            userData = new Gson().fromJson(data, GuestProfileRoot.User.class);
                        }
                        if (userData != null && userData.getId() != null) {
                            String liveStreamingId = "";
                            if (localLiveUser != null) {
                                liveStreamingId = localLiveUser.getLiveStreamingId();
                            } else if (liveUser != null) {
                                liveStreamingId = liveUser.getLiveStreamingId();
                            }
                            if (userProfileBottomSheet != null) {
                                userProfileBottomSheet.show(true, userData, liveStreamingId, !isHost);
                            } else {
                                Log.e(TAG, "userProfileBottomSheet is null");
                            }
                        } else {
                            Toast.makeText(HostPKLiveActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parse error", e);
                        Toast.makeText(HostPKLiveActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(HostPKLiveActivity.this, "No response from server", Toast.LENGTH_SHORT).show();
                }
            });
        }
    };

    private String anOtherId;
    private BottomSheetBeautyOptions bottomSheetBeautyOptions;
    private PKLiveViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_host_pklive);
        svgaParser = com.app.eveninglive.MainApplication.getSharedParser();

        MySocketManager.getInstance().addLiveHandler(liveHandler);
        MySocketManager.getInstance().addSocketConnectHandler(socketConnectHandler);

        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().on(Const.EVENT_JOIN_WAITING_LIST, args -> {
                if (isFinishing()) return;
                if (args[0] != null) {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        try {
                            JSONObject jsonObject = new JSONObject(args[0].toString());
                            showAcceptRejectDialog(jsonObject);
                        } catch (JSONException e) { e.printStackTrace(); }
                    });
                }
            });
            MySocketManager.getInstance().getSocket().on(Const.EVENT_CALL_ANSWER, args -> {
                if (isFinishing()) return;
                if (args[0] != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        boolean isAccept = jsonObject.getBoolean("isAccept");
                        String userName = jsonObject.optString("userName", "User");
                        if (isHost) {
                            runOnUiThread(() -> {
                                if (isFinishing()) return;
                                if (isAccept) {
                                    Toast.makeText(this, userName + " accepted the call.", Toast.LENGTH_SHORT).show();
                                    int agoraId = jsonObject.optInt("agoraId", 0);
                                    String userId = jsonObject.optString("userId", "");
                                    String image = jsonObject.optString("image", "");
                                    if (agoraId != 0) {
                                        renderGuestInSlot(agoraId, userId, userName, image, jsonObject.optString("callType", "video"));
                                    }
                                } else {
                                    Toast.makeText(this, userName + " rejected the call.", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            runOnUiThread(() -> {
                                if (isFinishing()) return;
                                if (isAccept) {
                                    Toast.makeText(this, "Host accepted your call request.", Toast.LENGTH_SHORT).show();
                                    if (rtcEngine() != null) {
                                        rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
                                    }
                                } else {
                                    Toast.makeText(this, "Host rejected your call request.", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
            MySocketManager.getInstance().getSocket().on(Const.EVENT_JOIN_LIVE_USER, args -> {
                if (isFinishing()) return;
                if (args[0] != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        int uid = jsonObject.getInt("agoraId");
                        String userId = jsonObject.getString("userId");
                        String name = jsonObject.getString("userName");
                        String image = jsonObject.getString("image");
                        String callType = jsonObject.optString("callType", "video");
                        renderGuestInSlot(uid, userId, name, image, callType);
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
            MySocketManager.getInstance().getSocket().on(Const.EVENT_LEAVE_CALL, args -> {
                if (isFinishing()) return;
                if (args[0] != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(args[0].toString());
                        String userId = jsonObject.getString("userId");
                        removeGuestFromSlot(userId);
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
        }

        binding.imggift2.setEnabled(false);
        giftViewModel = ViewModelProviders.of(this, new ViewModelFactory(new EmojiSheetViewModel()).createFor()).get(EmojiSheetViewModel.class);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new PKLiveViewModel()).createFor()).get(PKLiveViewModel.class);
        sessionManager = new SessionManager(this);
        hostAPICall = new HostAPICall(this,"video");
        sessionManager.clearBooleanValue(Const.PKOWNERHOST);
        binding.setViewModel(viewModel);

        binding.etComment.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().length() > 0) binding.lytbuttons.setVisibility(View.GONE);
                else binding.lytbuttons.setVisibility(View.VISIBLE);
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        binding.lytviewcount.setOnClickListener(v -> {
            new BottomSheetViewersUsers(this, viewModel.liveViewUserAdapter.getList(), userDummy -> {
                viewModel.clickedUser.setValue(userDummy);
            });
        });

        giftViewModel.initEmojiSheet(this);
        giftViewModel.getGiftCategory();
        bottomSheetBeautyOptions = new BottomSheetBeautyOptions(this, rtcEngine());
        socketHandler.postDelayed(socketRunnable, 3000);
        Intent intent = getIntent();
        isHost = intent.getBooleanExtra(Const.ISHOST, false);
        customDialogClass = new CustomDialogClass(this, R.style.customStyle);
        customDialogClass.setCanceledOnTouchOutside(false);
        if (intent != null) {
            if (isHost) {
                String data = intent.getStringExtra(Const.DATA);
                String privacy = intent.getStringExtra(Const.PRIVACY);
                if (data != null && !data.isEmpty()) {
                    liveUser = new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class);
                    localLiveUser = new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class);
                    liveRoomConnect();
                    LOCAL_HOST_AGORA_ID = liveUser.getAgoraUID();
                    if (!isFinishing()) {
                        binding.imgProfile.setUserImage(localLiveUser.getImage(), localLiveUser.getAvatarFrameImage(), 10);
                    }
                    binding.tvName.setText(localLiveUser.getName());
                    RayziUtils.marqueeText(binding.tvName);
                    binding.tvUniqueId.setText(localLiveUser.getUniqueId());
                    binding.hostProfileBig.setVisibility(GONE);
                    binding.mining.setVisibility(GONE);
                    token = liveUser.getToken();
                    channel = liveUser.getChannel();
                    BaseActivity.STATUS_LIVE = true;
                    timerHandler.postDelayed(timerRunnable, 1000);
                    hostLiveStreamingId = liveUser.getLiveStreamingId();
                    handler.postDelayed(runnable, 30000);
                    binding.imgblock.setVisibility(VISIBLE);
                    binding.tvPrivacy.setText(privacy);
                    binding.imggift2.setVisibility(VISIBLE);
                    binding.btnFollow.setVisibility(GONE);
                    if (privacy.equalsIgnoreCase("Private")) {
                        binding.imgPrivacyk.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.lock));
                    }
                    isPkStart = liveUser.isIsPkMode();
                    isPkView = liveUser.isIsPkMode();
                    viewModel.pkLiveStramCommentAdapter.addSingleComment(null, liveUser.getLiveUserId(), false);
                    PKLiveStramComment liveStramComment1 = new PKLiveStramComment(getString(R.string.announcement_welcome_to_room), sessionManager.getUser(), true, liveUser.getLiveStreamingId(), "", "comment", "");
                    viewModel.pkLiveStramCommentAdapter.addSingleComment(liveStramComment1, liveUser.getLiveUserId(), true);
                }
            } else {
                String userStr = intent.getStringExtra(Const.DATA);
                if (userStr != null && !userStr.isEmpty()) {
                    liveUser = new Gson().fromJson(userStr, PkAudioLiveUserRoot.UsersItem.class);
                    localLiveUser = new Gson().fromJson(userStr, PkAudioLiveUserRoot.UsersItem.class);
                    LOCAL_HOST_AGORA_ID = localLiveUser.getAgoraUID();
                    channel = localLiveUser.getChannel();
                    isPkStart = localLiveUser.isIsPkMode();
                    isPkView = localLiveUser.isIsPkMode();
                    try {
                        token = RtcTokenBuilderSample.main_Attendee(channel, sessionManager.getSetting().getAgoraKey(), sessionManager.getSetting().getAgoraCertificate(), 0);
                    } catch (Exception e) { e.printStackTrace(); }
                    binding.tvtimer.setVisibility(GONE);
                    addLessView(true);
                    if (!isFinishing()) {
                        binding.imgProfile.setUserImage(localLiveUser.getImage(), localLiveUser.getAvatarFrameImage(), 10);
                    }
                    binding.tvName.setText(localLiveUser.getName());
                    RayziUtils.marqueeText(binding.tvName);
                    binding.tvUniqueId.setText(localLiveUser.getUniqueId());
                    binding.imgblock.setVisibility(GONE);
                    hostLiveStreamingId = localLiveUser.getLiveStreamingId();
                    binding.tvRcoins.setText(String.valueOf(localLiveUser.getRCoin()));
                    binding.imggift2.setVisibility(VISIBLE);
                    binding.btnFollow.setVisibility(VISIBLE);
                    binding.btnFollowViewer.setVisibility(VISIBLE);
                    binding.btnAudioPicker.setVisibility(GONE);
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().on(Const.EVENT_GET_USER, args1 -> {
                            runOnUiThread(() -> {
                                if (isFinishing()) return;
                                if (args1[0] != null) {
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
                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().off(Const.EVENT_GET_USER);
                            }
                        });
                    }
                    try {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("fromUserId", sessionManager.getUser().getId());
                        jsonObject.put("toUserId", localLiveUser.getLiveUserId());
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER, jsonObject);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                    binding.btnFollow.setOnClickListener(v -> {
                        boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
                        followUser(!isFollowed);
                    });
                    binding.btnFollowViewer.setOnClickListener(v -> {
                        boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
                        followUser(!isFollowed);
                    });
                    if (localLiveUser.isIsPkMode()) {
                        setUpPkAudienceBehaviour(localLiveUser.getPkConfig());
                        startMediaRelay2(localLiveUser.getPkConfig());
                        binding.pkHostLayout.setUpHostsDetails(isHost, localLiveUser.getPkConfig());
                    }
                    viewModel.pkLiveStramCommentAdapter.addSingleComment(null, localLiveUser.getLiveUserId(), false);
                    PKLiveStramComment liveStramComment1 = new PKLiveStramComment(getString(R.string.announcement_welcome_to_room), sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), "", "comment", "");
                    viewModel.pkLiveStramCommentAdapter.addSingleComment(liveStramComment1, localLiveUser.getLiveUserId(), false);
                    PKLiveStramComment followComment = new PKLiveStramComment("Kindly follow the host!", sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), "", "comment", "");
                    viewModel.pkLiveStramCommentAdapter.addSingleComment(followComment, localLiveUser.getLiveUserId(), false);
                    PKLiveStramComment liveStramComment = new PKLiveStramComment("", sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), liveUser.getLiveUserId(), isPkStart);
                    try {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                        jsonObject.put("comment", new Gson().toJson(liveStramComment));
                        jsonObject.put("isPkRunning", isPkStart);
                        jsonObject.put("liveUserId", localLiveUser.getId());
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
                        }
                        JSONObject followObj = new JSONObject();
                        followObj.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                        followObj.put("comment", new Gson().toJson(followComment));
                        followObj.put("isPkRunning", isPkStart);
                        followObj.put("liveUserId", localLiveUser.getId());
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, followObj);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            }
            setUpView(isPkView, localLiveUser);
            initView();
            if (rtcEngine() != null) {
                rtcEngine().setAudioProfile(Constants.AUDIO_PROFILE_DEFAULT, Constants.AUDIO_SCENARIO_CHATROOM_ENTERTAINMENT);
            }
            configureAudioRouting(rtcEngine());
            joinChannel();
            pkResultPopup = new PkResultBottomSheet(HostPKLiveActivity.this);
            if (!isPkView) {
                if (isHost) startBroadcast();
                else renderRemoteUser(1);
            }
            initLister();
            binding.rvComments.scrollToPosition(0);
        }
    }

    private void setUpPkBehaviour(PkAudioLiveUserRoot.UsersItem.PkConfig pkCongig) {
        if (rtcEngine() != null) {
            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
            SurfaceView surface = prepareRtcVideo(pkCongig.getHost1AgoraUID(), true);
            binding.pkHostLayout.getLeftVideoLayout().removeAllViews();
            binding.pkHostLayout.getLeftVideoLayout().addView(surface);
            binding.pkHostLayout.setLeftUserImage(pkCongig.getHost2Details().getImage());
            binding.pkHostLayout.setRightUserImage(pkCongig.getHost1Details().getImage());
            SurfaceView remoteSurfaceView = prepareRtcVideo(pkCongig.getHost2AgoraUID(), false);
            binding.pkHostLayout.getRightVideoLayout().removeAllViews();
            binding.pkHostLayout.getRightVideoLayout().addView(remoteSurfaceView);
            rtcEngine().muteLocalAudioStream(viewModel.isMuted);
            remoteSurfaceView.setZOrderMediaOverlay(true);
        }
    }

    private void setUpPkAudienceBehaviour(PkAudioLiveUserRoot.UsersItem.PkConfig pkConfig) {
        if (rtcEngine() != null) {
            rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);
            binding.pkHostLayout.setLeftUserImage(pkConfig.getHost1Details().getImage());
            binding.pkHostLayout.setRightUserImage(pkConfig.getHost2Details().getImage());
            SurfaceView surface = prepareRtcVideo(pkConfig.getHost1AgoraUID(), false);
            binding.pkHostLayout.getLeftVideoLayout().removeAllViews();
            binding.pkHostLayout.getLeftVideoLayout().addView(surface);
            SurfaceView remoteSurfaceView = prepareRtcVideo(pkConfig.getHost2AgoraUID(), false);
            binding.pkHostLayout.getRightVideoLayout().removeAllViews();
            binding.pkHostLayout.getRightVideoLayout().addView(remoteSurfaceView);
            remoteSurfaceView.setZOrderMediaOverlay(true);
        }
    }

    private void setUpNormalLiveBehaviour(PkAudioLiveUserRoot.UsersItem.PkConfig pkCongig) {
        if (rtcEngine() != null) {
            rtcEngine().stopChannelMediaRelay();
            rtcEngine().stopAudioMixing();
            if (isHost) {
                rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
                SurfaceView surface = prepareRtcVideo(pkCongig.getHost1AgoraUID(), true);
                mVideoGridContainer.addView(surface);
            } else {
                SurfaceView surfaceView = RtcEngine.CreateRendererView(this);
                rtcEngine().setupRemoteVideo(new VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, LOCAL_HOST_AGORA_ID));
                mVideoGridContainer.removeAllViews();
                mVideoGridContainer.addView(surfaceView);
            }
            rtcEngine().muteLocalAudioStream(viewModel.isMuted);
        }
    }

    private void startMediaRelay2(PkAudioLiveUserRoot.UsersItem.PkConfig pkCongig) {
        try {
            ChannelMediaRelayConfiguration relayConfig = new ChannelMediaRelayConfiguration();
            relayConfig.setSrcChannelInfo(new ChannelMediaInfo(pkCongig.getHost1Channel(), pkCongig.getHost1Token(), 0));
            relayConfig.setDestChannelInfo(pkCongig.getHost2Channel(), new ChannelMediaInfo(pkCongig.getHost2Channel(), pkCongig.getHost2Token(), pkCongig.getHost2AgoraUID()));
            rtcEngine().stopChannelMediaRelay();
            rtcEngine().startChannelMediaRelay(relayConfig);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setUpTimer(int line) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        if (pkAnswerLiveUser != null) {
            timer = new CountDownTimer(pkAnswerLiveUser.getDuration() * 1000L, 1000) {
                public void onTick(long millisUntilFinished) {
                    if (isFinishing()) return;
                    long counter = millisUntilFinished / 1000;
                    binding.pkHostLayout.setTime(convertSecondsToHMmSs(counter));
                }
                public void onFinish() {
                    if (isHost && !isFinishing()) {
                        try {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put(Const.HOST_1_ID, pkAnswerLiveUser.getPkConfig().getHost1Id());
                            jsonObject.put(Const.HOST_2_ID, pkAnswerLiveUser.getPkConfig().getHost2Id());
                            jsonObject.put(Const.LIVECUTINBETWEEN, false);
                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_END, jsonObject);
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                }
            };
            timer.start();
        } else if (hostDetailsForAudienceModel != null) {
            timer = new CountDownTimer(hostDetailsForAudienceModel.getDuration() * 1000L, 1000) {
                public void onTick(long millisUntilFinished) {
                    if (isFinishing()) return;
                    long counter = millisUntilFinished / 1000;
                    binding.pkHostLayout.setTime(convertSecondsToHMmSs(counter));
                }
                public void onFinish() {
                    if (isHost && !isFinishing()) {
                        try {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put(Const.HOST_1_ID, pkAnswerLiveUser.getPkConfig().getHost1Id());
                            jsonObject.put(Const.HOST_2_ID, pkAnswerLiveUser.getPkConfig().getHost2Id());
                            jsonObject.put(Const.LIVECUTINBETWEEN, false);
                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_END, jsonObject);
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                }
            };
            timer.start();
        }
    }

    private void liveRoomConnect() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
            jsonObject.put("liveUserId", sessionManager.getUser().getId());
        } catch (JSONException e) { throw new RuntimeException(e); }
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().emit("liveRoomConnect", jsonObject);
        }
    }

    private void initLister() {
        binding.pkHostLayout.setOnClickSwitchPKRoom(v -> switchPkRoom());
        binding.imgblock.setOnClickListener(v -> {
            new BottomSheetBannedList(HostPKLiveActivity.this, blockUserList, new BottomSheetBannedList.OnclickListener() {
                @Override
                public void onUnblockclick(String id) {
                    try {
                        JSONObject jsonObject1 = new JSONObject();
                        jsonObject1.put("blocked", blockedUsersList);
                        jsonObject1.put("type", "unblock");
                        jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
                        jsonObject1.put("blockedUserId", id);
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
        });
        binding.imgshare.setOnClickListener(v -> {
            binding.imgshare.setEnabled(false);
            BranchUniversalObject buo = new BranchUniversalObject().setCanonicalIdentifier("content/12345").setTitle("Watch My Live Video").setContentDescription("By : " + sessionManager.getUser().getName()).setContentImageUrl(sessionManager.getUser().getImage()).setContentMetadata(new ContentMetadata().addCustomMetadata("type", "LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(liveUser)));
            LinkProperties lp = new LinkProperties().setChannel("facebook").setFeature("sharing").setCampaign("content 123 launch").setStage("new user");
            buo.generateShortUrl(this, lp, (url, error) -> {
                try {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_TEXT, url);
                    startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));
                    binding.imgshare.setEnabled(true);
                } catch (Exception e) { e.printStackTrace(); }
            });
        });
        binding.btnHostList.setOnClickListener(view -> {
            new BottemSheetLiveHosts(HostPKLiveActivity.this).openLiveHostListSheet((userDummy, itemPkInviteHostBinding) -> {
                if (!isPkView) {
                    if (userDummy.isIsPkMode()) {
                        Toast.makeText(HostPKLiveActivity.this, R.string.host_is_doing_pk_battle_with_someone_else, Toast.LENGTH_SHORT).show();
                    } else {
                        try {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put(Const.HOST_1_ID, sessionManager.getUser().getId());
                            jsonObject.put(Const.HOST_1_IMAGE, sessionManager.getUser().getImage());
                            jsonObject.put(Const.HOST_1_AVATARFRAME_IMAGE, sessionManager.getUser().getAvatarFrameImage());
                            jsonObject.put(Const.HOST_1_NAME, sessionManager.getUser().getName());
                            jsonObject.put(Const.HOST_1_AGORA_ID, localLiveUser.getAgoraUID());
                            jsonObject.put(Const.HOST_1_CHANNEL, localLiveUser.getChannel());
                            jsonObject.put(Const.HOST_1_LIVEID, localLiveUser.getLiveStreamingId());
                            jsonObject.put(Const.HOST_1_UNIQUEID, sessionManager.getUser().getUniqueId());
                            jsonObject.put(Const.HOST_2_ID, userDummy.getLiveUserId());
                            jsonObject.put(Const.HOST_2_IMAGE, userDummy.getImage());
                            jsonObject.put(Const.HOST_2_AVATARFRAME_IMAGE, userDummy.getAvatarFrameImage());
                            jsonObject.put(Const.HOST_2_LIVEID, userDummy.getLiveStreamingId());
                            jsonObject.put(Const.HOST_2_UNIQUEID, userDummy.getUniqueId());
                            anOtherId = userDummy.getLiveUserId();
                            host1id = sessionManager.getUser().getId();
                            jsonObject.put(Const.HOST_STR1, new Gson().toJson(liveUser));
                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_REQUEST, jsonObject);
                            }
                            sessionManager.saveBooleanValue(Const.PKOWNERHOST, true);
                            if (!isBottomSheetOpen) {
                                isBottomSheetOpen = true;
                                pkWaitingResponsePopup = new PkWaitingForResponseBottomSheet(HostPKLiveActivity.this).pkBottomSheet(liveUser, userDummy, () -> {
                                    JSONObject jsonObject1 = new JSONObject();
                                    try {
                                        jsonObject1.put(Const.HOST_1_ID, sessionManager.getUser().getId());
                                        jsonObject1.put(Const.HOST_2_ID, userDummy.getLiveUserId());
                                        jsonObject1.put(Const.DIRECTREQUESTCUTBYHOST, true);
                                    } catch (JSONException e) { throw new RuntimeException(e); }
                                    if (MySocketManager.getInstance().getSocket() != null) {
                                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_PK_REQUEST, jsonObject1);
                                    }
                                });
                                pkWaitingResponsePopup.setOnDismissListener(dialogInterface -> isBottomSheetOpen = false);
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                }
            });
        });
        binding.lytHost.setOnClickListener(v -> getUser(liveUser.getLiveUserId()));
        binding.rCoinLyt.setOnClickListener(v -> {
            if (bottomSheetRoomRanking != null && bottomSheetRoomRanking.isAdded()) return;
            if (liveUser == null) return;
            bottomSheetRoomRanking = new BottomSheetRoomRanking(liveUser.getLiveStreamingId(), userId -> getUser(userId));
            bottomSheetRoomRanking.setInitialCachedData(cachedRankedUsers);
            bottomSheetRoomRanking.show(getSupportFragmentManager(), "RoomRanking");
        });
        viewModel.isShowFilterSheet.observe(this, aBoolean -> {
            if (aBoolean) binding.lytFilters.setVisibility(VISIBLE);
            else binding.lytFilters.setVisibility(GONE);
        });
        binding.imgGame.setOnClickListener(v -> {
            new BottomSheetGameList(this, (gameItem, position) -> {
                if (position == 0) {
                    new BottomSheetGameCasino(this, gameItem.getLink(), () -> {
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                        }
                    });
                } else if (position == 1) {
                    new DialogGame(this, gameItem.getLink(), () -> {
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                        }
                    });
                } else {
                    new BottomSheetGameTeenPatti(this, gameItem.getLink(), () -> {
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.USER_COIN_UPDATE, sessionManager.getUser().getId());
                        }
                    });
                }
            });
        });
        viewModel.selectedFilter.observe(this, selectedFilter -> {
            viewModel.isShowFilterSheet.setValue(false);
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("filter", selectedFilter.getTitle());
                jsonObject.put("liveStreamingId", hostLiveStreamingId);
            } catch (JSONException e) { e.printStackTrace(); }
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_ANIMFILTER, jsonObject);
            }
        });
        viewModel.selectedFilter2.observe(this, selectedFilter -> {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("filter", selectedFilter.getTitle());
                jsonObject.put("liveStreamingId", hostLiveStreamingId);
            } catch (JSONException e) { e.printStackTrace(); }
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_SIMPLEFILTER, jsonObject);
            }
        });
        viewModel.selectedSticker.observe(this, selectedSticker -> {
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_GIF, new Gson().toJson(selectedSticker));
            }
        });
        viewModel.clickedComment.observe(this, user -> getUser(user.getId()));
        viewModel.clickedUser.observe(this, user -> {});
        binding.imgPhone.setOnClickListener(v -> {
            BottomSheetGuestLiving guestLivingSheet = new BottomSheetGuestLiving(new BottomSheetGuestLiving.OnGuestLivingListener() {
                @Override public void onVideoLiving() { openInviteAudienceSheet("video"); }
                @Override public void onVoiceLiving() { openInviteAudienceSheet("voice"); }
            });
            guestLivingSheet.show(getSupportFragmentManager(), "BottomSheetGuestLiving");
        });
        binding.btnClose.setOnClickListener(v -> showEndLivePopup(isHost));
        binding.btnMore.setOnClickListener(v -> onClickMore(v));
        giftViewModel.finelGift.observe(this, giftItem -> {
            if (giftItem != null) {
                int totalCoin = giftItem.getCoin() * giftItem.getCount();
                if (sessionManager.getUser().getDiamond() < totalCoin) {
                    Toast.makeText(HostPKLiveActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("coin", totalCoin);
                    jsonObject.put("gift", new Gson().toJson(giftItem));
                    jsonObject.put("giftCount", giftItem.getCount());
                    jsonObject.put("userName", sessionManager.getUser().getName());
                    if (isHost) {
                        jsonObject.put("userId", sessionManager.getUser().getId());
                        jsonObject.put("senderUserName", sessionManager.getUser().getName());
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_LIVEUSER_GIFT, jsonObject);
                        }
                        String senderImgH = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";
                        String receiverImgH = liveUser.getImage() != null ? liveUser.getImage() : "";
                        String giftImgH = giftItem.getImage() != null ? giftItem.getImage() : (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");
                        showLuckyBoom(senderImgH, receiverImgH, giftImgH, giftItem.getCount());
                    } else {
                        jsonObject.put("senderUserId", sessionManager.getUser().getId());
                        jsonObject.put("receiverUserId", liveUser.getLiveUserId());
                        jsonObject.put("hostId", liveUser.getLiveUserId());
                        jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                        jsonObject.put("senderUserName", sessionManager.getUser().getName());
                        jsonObject.put("liveType","video");
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_NORMALUSER_GIFT, jsonObject);
                        }
                        String senderImgV = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";
                        String receiverImgV = liveUser.getImage() != null ? liveUser.getImage() : "";
                        String giftImgV = giftItem.getImage() != null ? giftItem.getImage() : (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");
                        showLuckyBoom(senderImgV, receiverImgV, giftImgV, giftItem.getCount());
                    }
                    if (emojiBottomsheetFragment != null) emojiBottomsheetFragment.dismiss();
                } catch (JSONException e) { e.printStackTrace(); }
            }
        });
        userProfileBottomSheet = new UserProfileBottomSheet(this);
        userProfileBottomSheet.setOnUserTapListner(new UserProfileBottomSheet.OnUserTapListner() {
            @Override
            public void onBlockClick(GuestProfileRoot.User userDummy) {
                blockedUsersList.put(userDummy.getUserId());
                try {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put("blocked", blockedUsersList);
                    jsonObject1.put("type","block");
                    jsonObject1.put("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject1.put("blockedUserId",userDummy.getUserId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_UPDATEBLOCKEDLIST, jsonObject1);
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFollowStatusChanged(boolean isFollow) {}
        });
        binding.btnFollow.setOnClickListener(v -> {
            if (!isHost && liveUser != null) {
                new UserApiCall(HostPKLiveActivity.this).followUnfollowUser(true, liveUser.getLiveUserId(), liveUser.getLiveStreamingId(), new UserApiCall.OnFollowUnfollowListner() {
                    @Override public void onFollowSuccess() {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            binding.btnFollow.setVisibility(GONE);
                            Toast.makeText(HostPKLiveActivity.this, "Followed successfully", Toast.LENGTH_SHORT).show();
                            try {
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("userId", liveUser.getLiveUserId());
                                jsonObject.put("followerId", sessionManager.getUser().getId());
                                if (MySocketManager.getInstance().getSocket() != null) {
                                    MySocketManager.getInstance().getSocket().emit("userFollowed", jsonObject);
                                }
                            } catch (JSONException e) { e.printStackTrace(); }
                        });
                    }
                    @Override public void onUnfollowSuccess() {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            binding.btnFollow.setVisibility(VISIBLE);
                            Toast.makeText(HostPKLiveActivity.this, "Unfollowed successfully", Toast.LENGTH_SHORT).show();
                        });
                    }
                    @Override public void onFail() {
                        runOnUiThread(() -> Toast.makeText(HostPKLiveActivity.this, "Failed to update follow status", Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });
        binding.btnAudioPicker.setOnClickListener(v -> openAudioBottomSheet());
        setupAudioPlayerControls();
    }

    private void switchPkRoom() {
        customDialogClass.show();
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userId", localLiveUser.getPkConfig().getHost2Id());
            jsonObject.put("joinUserId", sessionManager.getUser().getId());
            jsonObject.put("liveStreamingId", localLiveUser.getPkConfig().getHost2LiveId());
            jsonObject.put("type", (liveUser.isAudio()) ? "audio" : "other");
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit("singleLiveUser", jsonObject);
            }
        } catch (JSONException e) { e.printStackTrace(); }
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().once(Const.DUMMY, args -> {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    if (args[0] != null) {
                        endLive();
                        overridePendingTransition(0, 0);
                        PkAudioLiveUserRoot.UsersItem socketLiveUser = new Gson().fromJson(args[0].toString(), PkAudioLiveUserRoot.UsersItem.class);
                        if (!isGone) {
                            isGone = true;
                            uiHandler.postDelayed(() -> {
                                startActivity(new Intent(HostPKLiveActivity.this, HostPKLiveActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION).putExtra(Const.ISHOST, false).putExtra(Const.DATA, new Gson().toJson(socketLiveUser)));
                                finish();
                            }, 1000);
                        }
                    }
                });
            });
        }
    }

    public void onClickReport(View view) {
        if (!isHost) {
            new BottomSheetReport_g(this, liveUser.getLiveUserId(), () -> {
                LayoutInflater inflater = getLayoutInflater();
                View layout = inflater.inflate(R.layout.toast_layout, (ViewGroup) findViewById(R.id.customtoastlyt));
                Toast toast = new Toast(getApplicationContext());
                toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
            });
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        showEndLivePopup(isHost);
    }

    private void showEndLivePopup(boolean isHost) {
        new PopupBuilder(this).showLiveEndPopup(new PopupBuilder.OnMultButtonPopupLister() {
            @Override public void onClickCountinue() { if (!isFinishing()) endLive(); }
            @Override public void onClickCancel() {}
        });
    }

    private void setUpView(boolean isPKMode, PkAudioLiveUserRoot.UsersItem liveUser) {
        binding.pkHostLayout.setHost(isHost);
        binding.pkHostLayout.playAnim();
        if (host1id != null && !isPkStart && host1id.equalsIgnoreCase(sessionManager.getUser().getId())) {
            binding.pkHostLayout.setPKbuttonVisible();
        }
        if (isPKMode) {
            binding.pkHostLayout.setVisibility(VISIBLE);
            binding.liveVideoGridLayout.setVisibility(GONE);
            binding.btnHostList.setVisibility(GONE);
            binding.rCoinLyt.setVisibility(GONE);
        } else {
            binding.btnHostList.setVisibility(VISIBLE);
            binding.singleLiveLay.setBackground(null);
            binding.pkHostLayout.setVisibility(GONE);
            binding.liveVideoGridLayout.setVisibility(VISIBLE);
            binding.rCoinLyt.setVisibility(VISIBLE);
            binding.tvRcoins.setText(formatCoins(String.valueOf(liveUser.getRCoin())));
        }
        if (isHost) {
            binding.lytHost.setVisibility(VISIBLE);
            binding.lytFilterFunctions.setVisibility(VISIBLE);
            binding.btnAudioPicker.setVisibility(VISIBLE);
            binding.imgPhone.setVisibility(VISIBLE);
            binding.btnRepot.setVisibility(GONE);
            binding.btnFollow.setVisibility(GONE);
        } else {
            binding.lytHost.setVisibility(VISIBLE);
            binding.lytFilterFunctions.setVisibility(GONE);
            binding.btnAudioPicker.setVisibility(GONE);
            binding.imgPhone.setVisibility(GONE);
            binding.btnRepot.setVisibility(VISIBLE);
            binding.btnFollow.setVisibility(VISIBLE);
        }
    }

    private void addLessView(boolean isAdd) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
            jsonObject.put("liveUserMongoId", localLiveUser.getId());
            jsonObject.put("userId", sessionManager.getUser().getId());
            jsonObject.put("isVIP", sessionManager.getUser().isIsVIP());
            jsonObject.put("image", sessionManager.getUser().getImage());
            jsonObject.put("userName", sessionManager.getUser().getName());
            jsonObject.put("avatarFrame", sessionManager.getUser().getAvatarFrameImage());
            jsonObject.put("entrySvga", sessionManager.getUser().getSvgaImage());
            if (MySocketManager.getInstance().getSocket() != null) {
                if (isAdd) MySocketManager.getInstance().getSocket().emit(Const.EVENT_ADDVIEW, jsonObject);
                else MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESSVIEW, jsonObject);
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private void getUser(String userId) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fromUserId", sessionManager.getUser().getId());
            jsonObject.put("toUserId", userId);
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_GET_USER, jsonObject);
            }
            customDialogClass.show();
        } catch (JSONException e) { e.printStackTrace(); }
    }

    public void onClickFilter(View view) {
        viewModel.isShowFilterSheet.setValue(true);
        binding.rvFilters.setAdapter(viewModel.filterAdapter_tt);
    }

    public void onSwitchCameraClicked(View view) {
        if (rtcEngine() != null) rtcEngine().switchCamera();
    }

    public void onClickGifIcon(View view) {
        bottomSheetBeautyOptions.show();
    }

    public void onClickStickerIcon(View view) {
        viewModel.isShowFilterSheet.setValue(true);
        binding.rvFilters.setAdapter(viewModel.stickerAdapter);
    }

    public void onClickEmojiIcon(View view) {}

    public void onClickMore(View view) {
        if (isHost) openHostMoreSheet();
        else openViewerMoreSheet();
    }

    private void openPKBoard() {
        if (binding.btnHostList != null) binding.btnHostList.performClick();
    }

    private void openHostMoreSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        HostMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.host_more_options_sheet, null, false);
        bottomSheetDialog.setContentView(moreBinding.getRoot());
        moreBinding.lytFilter.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onClickGifIcon(v); });
        moreBinding.lytEffect.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onClickFilter(v); });
        moreBinding.lytCamera.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onSwitchCameraClicked(v); });
        moreBinding.lytMute.setOnClickListener(v -> {
            onLocalAudioMuteClicked(v);
            if (viewModel.isMuted) moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
            else moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
        });
        moreBinding.lytPK.setOnClickListener(v -> { bottomSheetDialog.dismiss(); openPKBoard(); });
        moreBinding.lytAudio.setOnClickListener(v -> { bottomSheetDialog.dismiss(); openAudioBottomSheet(); });
        moreBinding.lytDice.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onDiceClick(); });
        moreBinding.lytGame.setOnClickListener(v -> { bottomSheetDialog.dismiss(); if (binding.imgGame != null) binding.imgGame.performClick(); });
        if (viewModel.isMuted) moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
        else moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
        bottomSheetDialog.show();
    }

    private void openViewerMoreSheet() {
        if (localLiveUser == null) return;
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        com.app.eveninglive.databinding.AudienceMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.audience_more_options_sheet, null, false);
        bottomSheetDialog.setContentView(moreBinding.getRoot());
        boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
        if (isFollowed) {
            moreBinding.imgFollow.setImageResource(R.drawable.ic_baseline_check_24);
            moreBinding.tvFollow.setText("Unfollow");
        } else {
            moreBinding.imgFollow.setImageResource(R.drawable.plus);
            moreBinding.tvFollow.setText("Follow");
        }
        moreBinding.lytFollow.setOnClickListener(v -> { bottomSheetDialog.dismiss(); followUser(!isFollowed); });
        moreBinding.lytReport.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onClickReport(v); });
        moreBinding.lytAudio.setOnClickListener(v -> { bottomSheetDialog.dismiss(); openAudioBottomSheet(); });
        moreBinding.lytDice.setOnClickListener(v -> { bottomSheetDialog.dismiss(); onDiceClick(); });
        bottomSheetDialog.show();
    }

    private void onDiceClick() {
        int random = new Random().nextInt(6) + 1;
        String diceName = "dice_" + random;
        PKLiveStramComment liveStramComment = new PKLiveStramComment(diceName, sessionManager.getUser(), false, hostLiveStreamingId, "", "dice", "");
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("liveStreamingId", hostLiveStreamingId);
            jsonObject.put("comment", new Gson().toJson(liveStramComment));
            jsonObject.put("isPkRunning", isPkStart);
            jsonObject.put("liveUserId", sessionManager.getUser().getId());
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
            }
        } catch (JSONException e) { e.printStackTrace(); }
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

    private void openAudioBottomSheet() {
        BottomSheetAudioPlayer audioSheet = new BottomSheetAudioPlayer();
        audioSheet.setPlayingState(isAudioPlaying, currentAudioPath, currentAudioPath != null ? new java.io.File(currentAudioPath).getName() : "", currentAudioVolume);
        audioSheet.setOnSongSelectedListener(new BottomSheetAudioPlayer.OnSongSelectedListener() {
            @Override
            public void onSongSelected(String path, String name) {
                if (path == null) { openAudioPicker(); return; }
                if (rtcEngine() != null) {
                    rtcEngine().stopAudioMixing();
                    int res = rtcEngine().startAudioMixing(path, false, false, -1);
                    if (res == 0) { currentAudioPath = path; isAudioPlaying = true; }
                    else Toast.makeText(HostPKLiveActivity.this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();
                } else Toast.makeText(HostPKLiveActivity.this, "Agora Engine not ready", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onPlayPauseToggle(boolean playing) {
                if (rtcEngine() == null) return;
                if (playing) { rtcEngine().resumeAudioMixing(); isAudioPlaying = true; }
                else { rtcEngine().pauseAudioMixing(); isAudioPlaying = false; }
            }
            @Override
            public void onStop() { if (rtcEngine() != null) rtcEngine().stopAudioMixing(); isAudioPlaying = false; currentAudioPath = ""; }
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_AUDIO_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                try {
                    String path = getAudioPathFromUri(uri);
                    if (path != null) {
                        java.io.File file = new java.io.File(path);
                        String name = file.getName();
                        long sizeBytes = file.length();
                        String sizeStr = (sizeBytes >= 1024 * 1024) ? String.format("%.2fM", sizeBytes / (1024.0 * 1024.0)) : String.format("%.2fKB", sizeBytes / 1024.0);
                        BottomSheetAudioPlayer.addSelectedSong(this, new BottomSheetAudioPlayer.SongItem(name, "<Device>", sizeStr, path));
                    } else Toast.makeText(this, "Failed to get audio path", Toast.LENGTH_SHORT).show();
                } catch (Exception e) { e.printStackTrace(); Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
            }
        }
    }

    private void setupAudioPlayerControls() {}

    private String getAudioPathFromUri(Uri uri) {
        try {
            String directPath = getRealPathFromURI(uri);
            if (directPath != null && !directPath.isEmpty()) {
                java.io.File f = new java.io.File(directPath);
                if (f.exists()) return directPath;
            }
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
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    public void onLocalAudioMuteClicked(View view) {
        viewModel.isMuted = !viewModel.isMuted;
        if (rtcEngine() != null) rtcEngine().muteLocalAudioStream(viewModel.isMuted);
        if (viewModel.isMuted) binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
        else binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
    }

    private void endLive() {
        BaseActivity.STATUS_LIVE = false;

        // Dismiss standard BottomSheetDialogs
        if (pkInvitationPopup != null && pkInvitationPopup.isShowing()) {
            pkInvitationPopup.dismiss();
        }
        if (pkWaitingResponsePopup != null && pkWaitingResponsePopup.isShowing()) {
            pkWaitingResponsePopup.dismiss();
        }

        // Custom bottom sheets – just nullify (they have no dismiss method)
        pkResultPopup = null;
        if (userProfileBottomSheet != null) {
            // If your custom class has a dismiss method, call it, otherwise just nullify
            // userProfileBottomSheet.dismiss(); // uncomment if available
            userProfileBottomSheet = null;
        }
        if (customDialogClass != null && customDialogClass.isShowing()) {
            customDialogClass.dismiss();
        }

        MySocketManager.getInstance().removeLiveHandler(liveHandler);
        MySocketManager.getInstance().removeSocketConnectHandler(socketConnectHandler);
        statsManager().clearAllData();
        finish();
        overridePendingTransition(0, 0);
    }

    private void liveEndFireEvent() {
        if (isHost) {
            if (rtcEngine() != null) {
                rtcEngine().stopChannelMediaRelay();
                rtcEngine().stopAudioMixing();
            }
            JSONObject jsonObject2 = new JSONObject();
            try {
                jsonObject2.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                jsonObject2.put("liveUserId", localLiveUser.getLiveUserId());
                jsonObject2.put("time", seconds);
                jsonObject2.put(Const.HOST_1_LIVEID, liveUser.getPkConfig().getHost1LiveId());
                jsonObject2.put(Const.HOST_2_LIVEID, liveUser.getPkConfig().getHost2LiveId());
                jsonObject2.put("HOST_1_ID", liveUser.getPkConfig().getHost1Id());
                jsonObject2.put("HOST_2_ID", liveUser.getPkConfig().getHost2Id());
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.HOSTLIVEEND, jsonObject2);
                }
            } catch (JSONException e) { throw new RuntimeException(e); }
            removeRtcVideo(LOCAL_HOST_AGORA_ID, true);
            mVideoGridContainer.removeUserVideo(LOCAL_HOST_AGORA_ID, true);
            if (rtcEngine() != null) rtcEngine().leaveChannel();
            if (!isFinishing()) {
                startActivity(new Intent(this, LiveSummaryActivity.class).putExtra(Const.DATA, localLiveUser.getLiveStreamingId()));
            }
        } else {
            addLessView(false);
            if (!isPkStart) {
                try { removeRtcVideo(LOCAL_HOST_AGORA_ID, false); } catch (Exception e) { e.printStackTrace(); }
                mVideoGridContainer.removeUserVideo(LOCAL_HOST_AGORA_ID, false);
            }
            if (rtcEngine() != null) rtcEngine().leaveChannel();
        }
    }

    public void onClickSendComment(View view) {
        String comment = binding.etComment.getText().toString();
        if (!comment.isEmpty()) {
            binding.etComment.setText("");
            PKLiveStramComment liveStramComment = new PKLiveStramComment(comment, sessionManager.getUser(), false, localLiveUser.getLiveStreamingId(), liveUser.getLiveUserId(), isPkStart);
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                jsonObject.put("comment", new Gson().toJson(liveStramComment));
                jsonObject.put("isPkRunning", isPkStart);
                jsonObject.put("liveUserId", localLiveUser.getId());
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }
    }

    private void joinChannel() {
        if (rtcEngine() == null) { Log.e(TAG, "joinChannel: rtcEngine is null!"); return; }
        try {
            rtcEngine().setDefaultAudioRoutetoSpeakerphone(true);
            rtcEngine().setEnableSpeakerphone(true);

            rtcEngine().setChannelProfile(Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);
            rtcEngine().enableVideo();
            BeautyOptions beautyOptions = new BeautyOptions();
            beautyOptions.lighteningContrastLevel = BeautyOptions.LIGHTENING_CONTRAST_HIGH;
            beautyOptions.lighteningLevel = 1;
            beautyOptions.smoothnessLevel = 1;
            beautyOptions.sharpnessLevel = 1;
            beautyOptions.rednessLevel = 0.8f;
            rtcEngine().setBeautyEffectOptions(true, beautyOptions);
            configVideo();
            if (isHost) rtcEngine().joinChannel(token, channel, "", LOCAL_HOST_AGORA_ID);
            else rtcEngine().joinChannel(token, channel, "", 0);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void startBroadcast() {
        if (rtcEngine() != null) {
            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
            rtcEngine().enableAudio();
            SurfaceView surface = prepareRtcVideo(LOCAL_HOST_AGORA_ID, true);
            mVideoGridContainer.addUserVideoSurface(LOCAL_HOST_AGORA_ID, surface, true);
        }
    }

    private void initView() {
        mVideoGridContainer = binding.liveVideoGridLayout;
        mVideoGridContainer.setStatsManager(statsManager());
        emojiBottomsheetFragment = new EmojiBottomsheetFragment();
        userProfileBottomSheet = new UserProfileBottomSheet(this);
        if (!isFinishing()) {
            Glide.with(binding.imgFilter2).load(FilterUtils.getDraw(localLiveUser.getFilter())).into(binding.imgFilter2);
        }
        if (rtcEngine() != null) {
            if (isHost) rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
            else rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);
        }
        binding.imggift2.setOnClickListener(view -> {
            if (!emojiBottomsheetFragment.isAdded()) {
                emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");
            }
        });
        giftViewModel.giftCategoryGetted.observe(this, aBoolean -> binding.imggift2.setEnabled(aBoolean));
        if (getIntent().getBooleanExtra(Const.CAMERAFACING, false) && rtcEngine() != null) {
            rtcEngine().switchCamera();
        }
        setupAudioPlayerControls();
    }

    @Override
    public void onFirstRemoteVideoDecoded(int uid, int width, int height, int elapsed) {
        runOnUiThread(() -> {
            if (isFinishing()) return;
            binding.hostProfileBig.setVisibility(GONE);
            binding.mining.setVisibility(GONE);
            isVideoDecoded = true;
        });
    }

    private void renderRemoteUser(int uid) {
        SurfaceView surface = prepareRtcVideo(uid, false);
        mVideoGridContainer.addUserVideoSurface(uid, surface, false);
        PKLiveStramComment liveStramComment = new PKLiveStramComment("", sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), liveUser.getLiveUserId(), isPkStart);
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
            jsonObject.put("comment", new Gson().toJson(liveStramComment));
            jsonObject.put("isPkRunning", isPkStart);
            jsonObject.put("liveUserId", localLiveUser.getId());
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    @Override public void onLeaveChannel(IRtcEngineEventHandler.RtcStats stats) {}
    @Override public void onLocalVideoStats(IRtcEngineEventHandler.LocalVideoStats stats) {
        if (!statsManager().isEnabled()) return;
        LocalStatsData data = (LocalStatsData) statsManager().getStatsData(LOCAL_HOST_AGORA_ID);
        if (data == null) return;
        VideoEncoderConfiguration.VideoDimensions mVideoDimension = VideoEncoderConfiguration.VD_960x720;
        data.setWidth(mVideoDimension.width);
        data.setHeight(mVideoDimension.height);
        data.setFramerate(stats.sentFrameRate);
    }
    @Override public void onRtcStats(IRtcEngineEventHandler.RtcStats stats) {
        if (!statsManager().isEnabled()) return;
        LocalStatsData data = (LocalStatsData) statsManager().getStatsData(LOCAL_HOST_AGORA_ID);
        if (data == null) return;
        data.setLastMileDelay(stats.lastmileDelay);
        data.setVideoSendBitrate(stats.txVideoKBitRate);
        data.setVideoRecvBitrate(stats.rxVideoKBitRate);
        data.setAudioSendBitrate(stats.txAudioKBitRate);
        data.setAudioRecvBitrate(stats.rxAudioKBitRate);
        data.setCpuApp(stats.cpuAppUsage);
        data.setCpuTotal(stats.cpuAppUsage);
        data.setSendLoss(stats.txPacketLossRate);
        data.setRecvLoss(stats.rxPacketLossRate);
    }
    @Override public void onNetworkQuality(int uid, int txQuality, int rxQuality) {
        if (!statsManager().isEnabled()) return;
        StatsData data = statsManager().getStatsData(uid);
        if (data == null) return;
        data.setSendQuality(statsManager().qualityToString(txQuality));
        data.setRecvQuality(statsManager().qualityToString(rxQuality));
    }
    @Override public void onRemoteVideoStats(IRtcEngineEventHandler.RemoteVideoStats stats) {
        if (!statsManager().isEnabled()) return;
        RemoteStatsData data = (RemoteStatsData) statsManager().getStatsData(stats.uid);
        if (data == null) return;
        data.setWidth(stats.width);
        data.setHeight(stats.height);
        data.setFramerate(stats.rendererOutputFrameRate);
        data.setVideoDelay(stats.delay);
    }
    @Override public void onRemoteAudioStats(IRtcEngineEventHandler.RemoteAudioStats stats) {
        if (!statsManager().isEnabled()) return;
        RemoteStatsData data = (RemoteStatsData) statsManager().getStatsData(stats.uid);
        if (data == null) return;
        data.setAudioNetDelay(stats.networkTransportDelay);
        data.setAudioNetJitter(stats.jitterBufferDelay);
        data.setAudioLoss(stats.audioLossRate);
        data.setAudioQuality(statsManager().qualityToString(stats.quality));
    }
    @Override public void onChannelMediaRelayStateChanged(int state, int code) { Log.d(TAG, "Media relay state changed: " + state + ", code: " + code); }
    @Override public void onChannelMediaRelayEvent(int code) { Log.d(TAG, "Media relay event: " + code); }
    @Override public void onFirstLocalAudioFramePublished(int elapsed) {}
    @Override public void onFirstRemoteAudioFrame(int uid, int elapsed) {}
    @Override public void onUserMuteAudio(int uid, boolean muted) {}
    @Override public void onAudioVolumeIndication(IRtcEngineEventHandler.AudioVolumeInfo[] speakers, int totalVolume) {}
    @Override public void onActiveSpeaker(int uid) {}
    @Override public void onAudioMixingStateChanged(int state, int reason) {
        runOnUiThread(() -> { if (state == 711) isAudioPlaying = false; });
    }
    @Override public void onTokenPrivilegeWillExpire(String token) {}
    @Override public void onRequestToken() {}
    @Override public void onAudioRouteChanged(int routing) {
        switch (routing) {
            case Constants.AUDIO_ROUTE_SPEAKERPHONE: Log.d("AudioRouting", "Audio routed to speakerphone"); break;
            case Constants.AUDIO_ROUTE_HEADSET: Log.d("AudioRouting", "Audio routed to wired headset"); break;
            case Constants.AUDIO_ROUTE_HEADSETBLUETOOTH: Log.d("AudioRouting", "Audio routed to Bluetooth headset"); break;
            case Constants.AUDIO_ROUTE_EARPIECE: Log.d("AudioRouting", "Audio routed to earpiece"); break;
            default: Log.d("AudioRouting", "Unknown audio route: " + routing); break;
        }
    }
    @Override public void finish() { super.finish(); statsManager().clearAllData(); }
    @Override public void onJoinChannelSuccess(String channel, int uid, int elapsed) {
        LOCAL_HOST_AGORA_ID = uid;
        if (!isHost) {
            runOnUiThread(() -> uiHandler.postDelayed(() -> {
                if (isFinishing()) return;
                if (!isVideoDecoded) {
                    Toast.makeText(HostPKLiveActivity.this, "Live has Ended.", Toast.LENGTH_SHORT).show();
                    endLive();
                }
            }, 4000));
        }
    }
    @Override public void onUserJoined(int uid, int elapsed) { Log.d(TAG, "onUserJoined: Agora user joined: " + uid); }
    @Override public void onUserOffline(int uid, int reason) {
        if (!isHost) {
            runOnUiThread(() -> { removeRemoteUser(uid); });
        }
    }
    private void removeRemoteUser(int uid) {
        if (!isHost) {
            removeRtcVideo(uid, false);
            mVideoGridContainer.removeUserVideo(uid, false);
            onBackPressed();
        }
    }
    @Override public void onLastmileQuality(int quality) {}
    @Override public void onErr(int err) { Log.d(TAG, "onErr: " + err); }
    @Override public void onConnectionLost() { Log.d(TAG, "onConnectionLost: "); }
    @Override public void onVideoStopped() { Log.d(TAG, "onVideoStopped: "); }
    @Override public void onLastmileProbeResult(IRtcEngineEventHandler.LastmileProbeResult result) { Log.d(TAG, "onLastmileProbeResult: "); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        BaseActivity.STATUS_LIVE = false;
        if (!isFinishing()) {
            pkLiveCutInBetweenFireEvent();
            MySocketManager.getInstance().removeLiveHandler(liveHandler);
        }
        hostAPICall.stopApiCallLoop();
        statsManager().clearAllData();
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.removeCallbacksAndMessages(null);
        handler.removeCallbacks(runnable);
        handler.removeCallbacksAndMessages(null);
        socketHandler.removeCallbacks(socketRunnable);
        socketHandler.removeCallbacksAndMessages(null);
        uiHandler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onStop() { super.onStop(); }

    private void pkLiveCutInBetweenFireEvent() {
        if (timer != null) timer.cancel();
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.removeCallbacksAndMessages(null);
        socketHandler.removeCallbacks(socketRunnable);
        socketHandler.removeCallbacksAndMessages(null);
        liveEndFireEvent();
    }

    @Override
    protected void onResume() { super.onResume(); if (sessionManager.getUser().isHost()) hostAPICall.startApiCallLoop(); }

    private void followUser(boolean isFollow) {
        if (localLiveUser == null) return;
        new UserApiCall(this).followUnfollowUser(isFollow, localLiveUser.getLiveUserId(), localLiveUser.getLiveStreamingId(), new UserApiCall.OnFollowUnfollowListner() {
            @Override public void onFollowSuccess() {
                updateFollowButtonStatus(true);
                String hostName = localLiveUser.getName();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = localLiveUser.getUsername();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = "Host";
                Toast.makeText(HostPKLiveActivity.this, sessionManager.getUser().getName() + " followed " + hostName, Toast.LENGTH_SHORT).show();
                PKLiveStramComment followComment = new PKLiveStramComment(sessionManager.getUser().getName() + " followed the Host", sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), "", "comment", "");
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                    jsonObject.put("comment", new Gson().toJson(followComment));
                    jsonObject.put("isPkRunning", isPkStart);
                    jsonObject.put("liveUserId", localLiveUser.getId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onUnfollowSuccess() {
                updateFollowButtonStatus(false);
                String hostName = localLiveUser.getName();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = localLiveUser.getUsername();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = "Host";
                Toast.makeText(HostPKLiveActivity.this, sessionManager.getUser().getName() + " unfollowed " + hostName, Toast.LENGTH_SHORT).show();
                PKLiveStramComment unfollowComment = new PKLiveStramComment(sessionManager.getUser().getName() + " unfollowed the Host", sessionManager.getUser(), true, localLiveUser.getLiveStreamingId(), "", "comment", "");
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                    jsonObject.put("comment", new Gson().toJson(unfollowComment));
                    jsonObject.put("isPkRunning", isPkStart);
                    jsonObject.put("liveUserId", localLiveUser.getId());
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, jsonObject);
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFail() { Toast.makeText(HostPKLiveActivity.this, "Action Failed", Toast.LENGTH_SHORT).show(); }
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
        } catch (Exception e) { return value; }
    }

    private void setSvg(String avatar, SVGAImageView svgImage) {
        if (avatar == null || avatar.isEmpty() || svgImage == null) {
            if (svgImage != null) { svgImage.setTag(null); svgImage.setImageDrawable(null); svgImage.stopAnimation(); svgImage.setVisibility(GONE); }
            return;
        }
        String fullUrl = avatar.startsWith("http") ? avatar : Const.IMAGE_URL + avatar;
        if (svgImage.getTag() != null && svgImage.getTag().equals(fullUrl)) {
            if (svgImage.getVisibility() != VISIBLE) svgImage.setVisibility(VISIBLE);
            return;
        }
        svgImage.setTag(fullUrl);
        svgImage.setVisibility(VISIBLE);
        try {
            svgaParser.decodeFromURL(new URL(fullUrl), new SVGAParser.ParseCompletion() {
                @Override public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        if (fullUrl.equals(svgImage.getTag())) {
                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                            svgImage.setImageDrawable(drawable);
                            svgImage.startAnimation();
                        }
                    });
                }
                @Override public void onError() {
                    runOnUiThread(() -> { if (fullUrl.equals(svgImage.getTag())) { svgImage.setTag(null); svgImage.setVisibility(GONE); } });
                }
            }, null);
        } catch (MalformedURLException e) { svgImage.setTag(null); e.printStackTrace(); }
    }

    private void showAcceptRejectDialog(JSONObject jsonObject) {
        try {
            String userId = jsonObject.getString("userId");
            String userName = jsonObject.getString("userName");
            String userImage = jsonObject.getString("image");
            int agoraId = jsonObject.getInt("agoraId");
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Incoming Call")
                    .setMessage(userName + " wants to join the call.")
                    .setPositiveButton("Accept", (dialog, which) -> answerCall(userId, true, agoraId))
                    .setNegativeButton("Reject", (dialog, which) -> answerCall(userId, false, agoraId))
                    .show();
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private void answerCall(String userId, boolean isAccept, int agoraId) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userId", userId);
            jsonObject.put("hostId", sessionManager.getUser().getId());
            jsonObject.put("isAccept", isAccept);
            jsonObject.put("agoraId", agoraId);
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_CALL_ANSWER, jsonObject);
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private void renderGuestInSlot(int uid, String userId, String name, String image, String callType) {
        if (userId == null || userId.isEmpty()) return;
        int index = -1;
        for (int i = 0; i < guestUserIds.length; i++) {
            if (userId.equals(guestUserIds[i])) { index = i; break; }
        }
        if (index == -1) {
            for (int i = 0; i < guestUids.length; i++) {
                if (guestUids[i] == 0) { index = i; break; }
            }
        }
        if (index != -1) {
            guestUids[index] = uid;
            guestUserIds[index] = userId;
            guestCallTypes[index] = callType;
            int finalIndex = index;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                com.app.eveninglive.databinding.ViewGuestSlotBinding slotBinding = null;
                if (finalIndex == 0) slotBinding = binding.guestSlot1;
                else if (finalIndex == 1) slotBinding = binding.guestSlot2;
                else if (finalIndex == 2) slotBinding = binding.guestSlot3;
                if (slotBinding != null) {
                    slotBinding.getRoot().setVisibility(VISIBLE);
                    slotBinding.lytUserInfo.setVisibility(VISIBLE);
                    slotBinding.tvGuestName.setText(name);
                    String finalImage = image;
                    if (finalImage != null && !finalImage.isEmpty() && !finalImage.startsWith("http")) {
                        finalImage = Const.IMAGE_URL + finalImage;
                    }
                    Glide.with(this).load(finalImage).placeholder(R.drawable.a_profile).error(R.drawable.a_profile).circleCrop().into(slotBinding.imgPlaceHolder);
                    if ("voice".equalsIgnoreCase(callType)) {
                        slotBinding.videoContainer.setVisibility(GONE);
                        slotBinding.imgPlaceHolder.setVisibility(VISIBLE);
                    } else {
                        slotBinding.videoContainer.setVisibility(VISIBLE);
                        slotBinding.imgPlaceHolder.setVisibility(GONE);
                        SurfaceView surfaceView = rtcEngine().CreateRendererView(this);
                        slotBinding.videoContainer.removeAllViews();
                        slotBinding.videoContainer.addView(surfaceView);
                        if (uid == 0 || uid == LOCAL_HOST_AGORA_ID) {
                            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
                            rtcEngine().enableAudio();
                            rtcEngine().enableVideo();
                            rtcEngine().muteLocalAudioStream(false);   // 🔥 এখানেও দিন
                            rtcEngine().setupLocalVideo(new VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0));
                        } else {
                            rtcEngine().enableVideo();
                            rtcEngine().setupRemoteVideo(new VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, uid));
                            if (uid != 0) rtcEngine().muteRemoteVideoStream(uid, false);
                        }
                    }
                    if (isHost || userId.equals(sessionManager.getUser().getId())) {
                        slotBinding.btnCloseGuest.setVisibility(VISIBLE);
                        slotBinding.btnCloseGuest.setOnClickListener(v -> disconnectGuest(userId));
                    } else {
                        slotBinding.btnCloseGuest.setVisibility(GONE);
                    }
                }
            });
        }
    }

    private void disconnectGuest(String userId) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userId", userId);
            jsonObject.put("hostId", sessionManager.getUser().getId());
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LEAVE_CALL, jsonObject);
                JSONObject commentPayload = new JSONObject();
                commentPayload.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                commentPayload.put("liveUserId", localLiveUser.getId());
                commentPayload.put("isPkRunning", isPkStart);
                JSONObject innerComment = new JSONObject();
                innerComment.put("type", "guestLeft");
                innerComment.put("userId", userId);
                commentPayload.put("comment", innerComment.toString());
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, commentPayload);
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private void removeGuestFromSlot(String userId) {
        int index = -1;
        for (int i = 0; i < guestUserIds.length; i++) {
            if (userId.equals(guestUserIds[i])) { index = i; break; }
        }
        if (index != -1) {
            guestUids[index] = 0;
            guestUserIds[index] = null;
            int finalIndex = index;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                com.app.eveninglive.databinding.ViewGuestSlotBinding slotBinding = null;
                if (finalIndex == 0) slotBinding = binding.guestSlot1;
                else if (finalIndex == 1) slotBinding = binding.guestSlot2;
                else if (finalIndex == 2) slotBinding = binding.guestSlot3;
                if (slotBinding != null) {
                    slotBinding.videoContainer.removeAllViews();
                    slotBinding.getRoot().setVisibility(GONE);
                }
            });
        }
    }

    private void openInviteAudienceSheet(String type) {
        BottomSheetInviteAudience inviteSheet = new BottomSheetInviteAudience(this, viewModel.liveViewUserAdapter, user -> {
            try {
                JSONObject jsonObject = new JSONObject();
                String targetUserId = user.optString("userId", user.optString("_id", ""));
                if ((targetUserId.isEmpty() || targetUserId.equalsIgnoreCase("null")) && user.has("user")) {
                    JSONObject inner = user.optJSONObject("user");
                    if (inner != null) targetUserId = inner.optString("userId", inner.optString("_id", ""));
                }
                jsonObject.put("userId", targetUserId);
                jsonObject.put("targetUserId", targetUserId);
                jsonObject.put("hostId", sessionManager.getUser().getId());
                jsonObject.put("userName", sessionManager.getUser().getName());
                jsonObject.put("image", sessionManager.getUser().getImage());
                jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                jsonObject.put("type", type);
                JSONObject hostViewData = new JSONObject();
                hostViewData.put("userName", sessionManager.getUser().getName());
                hostViewData.put("name", sessionManager.getUser().getName());
                hostViewData.put("image", sessionManager.getUser().getImage());
                hostViewData.put("userId", sessionManager.getUser().getId());
                jsonObject.put("viewUserData", hostViewData);
                if (MySocketManager.getInstance().getSocket() != null) {
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_INVITE_GUEST, jsonObject);
                    JSONObject commentPayload = new JSONObject();
                    commentPayload.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                    commentPayload.put("liveUserId", localLiveUser.getId());
                    commentPayload.put("isPkRunning", isPkStart);
                    JSONObject innerComment = new JSONObject();
                    innerComment.put("type", "guestInvite");
                    innerComment.put("callType", type);
                    innerComment.put("targetUserId", targetUserId);
                    innerComment.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                    JSONObject hostUser = new JSONObject();
                    hostUser.put("_id", sessionManager.getUser().getId());
                    hostUser.put("userId", sessionManager.getUser().getId());
                    hostUser.put("name", sessionManager.getUser().getName());
                    hostUser.put("image", sessionManager.getUser().getImage());
                    innerComment.put("user", hostUser);
                    commentPayload.put("comment", innerComment.toString());
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, commentPayload);
                    Toast.makeText(this, "Invitation sent to " + getViewerName(user), Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) { e.printStackTrace(); }
        });
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setView(inviteSheet.getView());
        builder.create().show();
    }

    private void showDirectInviteDialog(JSONObject user) {
        try {
            String userName = user.optString("name", "");
            if (userName.isEmpty() || userName.equalsIgnoreCase("null")) userName = user.optString("userName", "");
            if (userName.isEmpty() || userName.equalsIgnoreCase("null")) userName = user.optString("username", "");
            if (userName.isEmpty() || userName.equalsIgnoreCase("null")) userName = "User";
            BottomSheetGuestLiving guestLivingSheet = new BottomSheetGuestLiving(new BottomSheetGuestLiving.OnGuestLivingListener() {
                @Override public void onVideoLiving() { sendDirectInvitation(user, "video"); }
                @Override public void onVoiceLiving() { sendDirectInvitation(user, "voice"); }
            });
            guestLivingSheet.show(getSupportFragmentManager(), "BottomSheetGuestLiving");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void sendDirectInvitation(JSONObject user, String type) {
        try {
            JSONObject jsonObject = new JSONObject();
            String targetUserId = user.optString("userId", "");
            if (targetUserId.isEmpty() || targetUserId.equals("null")) targetUserId = user.optString("_id", "");
            jsonObject.put("userId", targetUserId);
            jsonObject.put("targetUserId", targetUserId);
            jsonObject.put("hostId", sessionManager.getUser().getId());
            jsonObject.put("userName", sessionManager.getUser().getName());
            jsonObject.put("image", sessionManager.getUser().getImage());
            jsonObject.put("type", type);
            jsonObject.put("liveStreamingId", localLiveUser.getLiveStreamingId());
            JSONObject hostViewData = new JSONObject();
            hostViewData.put("userName", sessionManager.getUser().getName());
            hostViewData.put("name", sessionManager.getUser().getName());
            hostViewData.put("image", sessionManager.getUser().getImage());
            hostViewData.put("userId", sessionManager.getUser().getId());
            jsonObject.put("viewUserData", hostViewData);
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit(Const.EVENT_INVITE_GUEST, jsonObject);
                Toast.makeText(this, "Invitation sent to " + getViewerName(user), Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private String getViewerName(JSONObject user) {
        String userName = user.optString("userName", "");
        String name = user.optString("name", "");
        String username = user.optString("username", "");
        String nickName = user.optString("nickName", "");
        if ((userName.isEmpty() || userName.equalsIgnoreCase("null")) && (name.isEmpty() || name.equalsIgnoreCase("null")) && user.has("user")) {
            JSONObject inner = user.optJSONObject("user");
            if (inner != null) {
                userName = inner.optString("userName", "");
                name = inner.optString("name", "");
                username = inner.optString("username", "");
                nickName = inner.optString("nickName", "");
            }
        }
        String finalName = userName;
        if (finalName.isEmpty() || finalName.equalsIgnoreCase("null")) finalName = name;
        if (finalName.isEmpty() || finalName.equalsIgnoreCase("null")) finalName = username;
        if (finalName.isEmpty() || finalName.equalsIgnoreCase("null")) finalName = nickName;
        if (finalName.isEmpty() || finalName.equalsIgnoreCase("null")) finalName = user.optString("user_name", "");
        if (finalName.isEmpty() || finalName.equalsIgnoreCase("null")) finalName = "User";
        return finalName;
    }

    private void showInvitationDialog(JSONObject jsonObject) {
        try {
            String type = jsonObject.optString("type", "voice");
            if (jsonObject.has("viewUserData")) {
                Object viewUserDataObj = jsonObject.get("viewUserData");
                if (viewUserDataObj instanceof String) jsonObject = new JSONObject((String) viewUserDataObj);
                else if (viewUserDataObj instanceof JSONObject) jsonObject = (JSONObject) viewUserDataObj;
            }
            String hostName = jsonObject.optString("userName", jsonObject.optString("name", "Host"));
            BottomSheetGuestInvitation bottomSheet = new BottomSheetGuestInvitation(hostName, type, new BottomSheetGuestInvitation.OnGuestInvitationListener() {
                @Override
                public void onAccept() {
                    try {
                        JSONObject acceptObj = new JSONObject();
                        acceptObj.put("userId", sessionManager.getUser().getId());
                        acceptObj.put("userName", sessionManager.getUser().getName());
                        acceptObj.put("image", sessionManager.getUser().getImage());
                        acceptObj.put("isAccept", true);
                        acceptObj.put("agoraId", LOCAL_HOST_AGORA_ID);
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_CALL_ANSWER, acceptObj);
                        }
                        if (rtcEngine() != null) {
                            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
                            rtcEngine().enableAudio();
                            rtcEngine().muteLocalAudioStream(false);   // 🔥 এই লাইনটি যোগ করুন
                            renderGuestInSlot(0, sessionManager.getUser().getId(), sessionManager.getUser().getName(), sessionManager.getUser().getImage(), type);
                            JSONObject commentPayload = new JSONObject();
                            commentPayload.put("liveStreamingId", localLiveUser.getLiveStreamingId());
                            commentPayload.put("liveUserId", localLiveUser.getId());
                            commentPayload.put("isPkRunning", isPkStart);
                            JSONObject innerComment = new JSONObject();
                            innerComment.put("type", "guestJoined");
                            innerComment.put("agoraId", LOCAL_HOST_AGORA_ID);
                            innerComment.put("userId", sessionManager.getUser().getId());
                            innerComment.put("userName", sessionManager.getUser().getName());
                            innerComment.put("image", sessionManager.getUser().getImage());
                            innerComment.put("callType", type);
                            commentPayload.put("comment", innerComment.toString());
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_COMMENT, commentPayload);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
                @Override
                public void onReject() {
                    try {
                        JSONObject rejectObj = new JSONObject();
                        rejectObj.put("userId", sessionManager.getUser().getId());
                        rejectObj.put("userName", sessionManager.getUser().getName());
                        rejectObj.put("isAccept", false);
                        if (MySocketManager.getInstance().getSocket() != null) {
                            MySocketManager.getInstance().getSocket().emit(Const.EVENT_CALL_ANSWER, rejectObj);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            });
            bottomSheet.show(getSupportFragmentManager(), "BottomSheetGuestInvitation");
        } catch (JSONException e) { e.printStackTrace(); }
    }



}