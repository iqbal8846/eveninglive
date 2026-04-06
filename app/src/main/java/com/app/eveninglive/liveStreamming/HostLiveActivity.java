package com.app.eveninglive.liveStreamming;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;

import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameCasino;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameList;
import com.app.eveninglive.liveGame.bottomsheet.BottomSheetGameTeenPatti;
import com.app.eveninglive.liveGame.dialog.DialogGame;
import com.app.eveninglive.socket.MySocketManager;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.agora.AgoraBaseActivity;
import com.app.eveninglive.agora.stats.LocalStatsData;
import com.app.eveninglive.agora.stats.RemoteStatsData;
import com.app.eveninglive.agora.stats.StatsData;
import com.app.eveninglive.agora.ui.VideoGridContainer;
import com.app.eveninglive.bottomsheets.UserProfileBottomSheet;
import com.app.eveninglive.databinding.ActivityHostLiveBinding;
import com.app.eveninglive.databinding.HostMoreOptionsSheetBinding;
import com.app.eveninglive.emoji.EmojiBottomsheetFragment;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.LiveStramComment;
import com.app.eveninglive.modelclass.LiveStreamRoot;
import com.app.eveninglive.modelclass.UpdateLiveTime;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.utils.Filters.FilterRoot;
import com.app.eveninglive.utils.Filters.FilterUtils;
import com.app.eveninglive.viewModel.EmojiSheetViewModel;
import com.app.eveninglive.viewModel.HostLiveViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.app.eveninglive.bottomsheets.BottomSheetAudioPlayer;
import io.agora.rtc.Constants;
import io.agora.rtc.IRtcEngineEventHandler;
import io.agora.rtc.video.VideoCanvas;
import io.agora.rtc.video.VideoEncoderConfiguration;
import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.ContentMetadata;
import io.branch.referral.util.LinkProperties;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import jp.wasabeef.glide.transformations.BlurTransformation;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.Queue;
import java.util.LinkedList;
import static android.view.View.VISIBLE;
import static android.view.View.GONE;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAVideoEntity;
import androidx.annotation.NonNull;
import java.net.URL;


public class HostLiveActivity extends AgoraBaseActivity {
    public static final String TAG = "hostliveactivity";
    ActivityHostLiveBinding binding;
    SessionManager sessionManager;
    EmojiBottomsheetFragment emojiBottomsheetFragment;
    UserProfileBottomSheet userProfileBottomSheet;
    JSONArray blockedUsersList = new JSONArray();
    private HostLiveViewModel viewModel;
    private VideoGridContainer mVideoGridContainer;
    private EmojiSheetViewModel giftViewModel;

    // Audio Player variables
    private boolean isAudioPlaying = false;
    private String currentAudioPath = "";
    private int currentAudioVolume = 50;
    private static final int PICK_AUDIO_REQUEST = 1001;

    private LiveStreamRoot.LiveUser liveUser;
    private int[] guestUids = new int[3];
    private String[] guestUserIds = new String[3];
    private Emitter.Listener simpleFilterListner = args -> {
        if (args[0] != null) {
            runOnUiThread(() -> {

                String filtertype = null;

                filtertype = args[0].toString();
                FilterRoot filterRoot = new Gson().fromJson(filtertype, FilterRoot.class);
                if (filterRoot != null) {
                    if (filterRoot.getTitle().equalsIgnoreCase("None")) {
                        Log.d(TAG, "initLister: null");
                        binding.imgFilter.setImageDrawable(null);
                    } else {
                        Log.d(TAG, "initLister: ffff");
                        Glide.with(binding.imgFilter).load(FilterUtils.getDraw(filterRoot.getTitle())).into(binding.imgFilter);
                        //  Glide.with(this).asGif().load(selectedFilter.getFilter()).into(binding.imgFilter);
                    }

                }

            });

        }


    };
    Handler handler = new Handler(Looper.myLooper());

    private Emitter.Listener animatedFilterListner = args -> {
        if (args[0] != null) {
            runOnUiThread(() -> {

                String filtertype = null;

                filtertype = args[0].toString();
                FilterRoot filterRoot = new Gson().fromJson(filtertype, FilterRoot.class);
                if (filterRoot != null) {
                    if (filterRoot.getTitle().equalsIgnoreCase("None")) {
                        binding.imgFilter2.setImageDrawable(null);
                    } else {
                        Glide.with(binding.imgFilter2).load(FilterUtils.getDraw(filterRoot.getTitle()))
                                .placeholder(R.drawable.placeholder)
                                .error(R.drawable.placeholder)
                                .into(binding.imgFilter2);
                    }
                }

            });
        }
    };
    private Emitter.Listener gifListner = args -> {

    };
    private Emitter.Listener commentListner = args -> {
        if (args[0] != null) {
            runOnUiThread(() -> {

                Log.d(TAG, "commentlister : " + args[0]);

                String data = args[0].toString();
                if (!data.isEmpty()) {
                    try {
                        JSONObject jsonObject = new JSONObject(data.toString());

                        LiveStramComment liveStramComment = new Gson().fromJson(jsonObject.toString(), LiveStramComment.class);

                        if (liveStramComment != null) {
                            viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment);
                            binding.rvComments.smoothScrollToPosition(viewModel.liveStramCommentAdapter.getItemCount() - 1);
//                            scrollAdapterLogic();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });
        }

    };
    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            Call<UpdateLiveTime> call = RetrofitBuilder.create().updateLiveTime(sessionManager.getUser().getId(), liveUser.getLiveStreamingId());
            call.enqueue(new Callback<UpdateLiveTime>() {
                @Override
                public void onResponse(Call<UpdateLiveTime> call, Response<UpdateLiveTime> response) {

                    Log.e(TAG, "onResponse: " + response.body());

                }

                @Override
                public void onFailure(Call<UpdateLiveTime> call, Throwable t) {

                }
            });

            Log.e(TAG, "run: live================================");

            handler.postDelayed(this, 30000);
        }
    };
    private Queue<JSONObject> giftQueue = new LinkedList<>();
    private boolean isGiftDisplaying = false;

    private Emitter.Listener giftListner = args -> {
        if (isFinishing()) return;
        runOnUiThread(() -> {
            if (isFinishing()) return;
            if (args[0] != null) {
                try {
                    Log.d(TAG, "giftListner: Received gift event: " + args[0].toString());
                    JSONObject jsonObject = new JSONObject(args[0].toString());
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

            if (args.length > 2 && args[2] != null) {   // host
                try {
                    JSONObject jsonObject = new JSONObject(args[2].toString());
                    UserRoot.User host = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);
                    if (host != null && sessionManager.getUser().getId().equals(host.getId())) {
                        sessionManager.saveUser(host);
                        binding.tvRcoins.setText(String.valueOf(host.getRCoin()));
                        giftViewModel.localUserCoin.setValue(host.getDiamond());
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };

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
                JSONObject giftObj = giftJson.optJSONObject("gift");
                if (giftObj != null) {
                    GiftRoot.GiftItem giftData = new Gson().fromJson(giftObj.toString(), GiftRoot.GiftItem.class);
                    if (giftData != null) {
                        String finalGiftLink = giftData.getImage();
                        if (finalGiftLink != null && !finalGiftLink.startsWith("http")) {
                            finalGiftLink = Const.IMAGE_URL + finalGiftLink;
                        }

                        if (giftData.getType() == 2) { // SVGA
                            handleSVGAGift(finalGiftLink, giftJson, giftData);
                            return;
                        } else { // Image
                            handleImageGift(finalGiftLink, giftJson, giftData);
                            return;
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "processNextGift: Error: " + e.getMessage());
            }
        }
        isGiftDisplaying = false;
    }

    private void handleImageGift(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;
        binding.lytGift.setVisibility(VISIBLE);
        Glide.with(this).load(giftLink).into(binding.imgGift);
        Glide.with(this).load(RayziUtils.getImageFromNumber(giftData.getCount())).into(binding.imgGiftCount);

        String name = jsonObject.optString("userName", "User");
        binding.tvGiftUserName.setText(name + getString(R.string.send_a_gift));
        binding.tvGiftUserName.setVisibility(VISIBLE);

        makeSound();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing()) {
                binding.lytGift.setVisibility(GONE);
                binding.tvGiftUserName.setVisibility(GONE);
                binding.imgGift.setImageDrawable(null);
                binding.imgGiftCount.setImageDrawable(null);
                processNextGift();
            }
        }, 3000);
    }

    private void handleSVGAGift(String giftLink, JSONObject jsonObject, GiftRoot.GiftItem giftData) {
        if (isFinishing()) return;

        // Check for Global (One-to-One) Gift
        if (giftLink != null && giftLink.contains("one_to_one")) {
            handleGlobalGiftAnimation(giftLink, jsonObject, giftData);
            return;
        }

        // Check for CP Gift
        JSONObject giftObj = jsonObject.optJSONObject("gift");
        boolean isCP = jsonObject.optBoolean("isCPGift", false) ||
                jsonObject.optBoolean("isCP", false) ||
                jsonObject.optString("giftType", "").equalsIgnoreCase("cp");

        if (!isCP && giftObj != null) {
            isCP = giftObj.optBoolean("isCPGift", false) ||
                    giftObj.optBoolean("isCP", false) ||
                    giftObj.optString("giftType", "").equalsIgnoreCase("cp") ||
                    giftObj.optString("categoryName", "").toLowerCase().contains("cp") ||
                    giftObj.optString("categoryName", "").toLowerCase().contains("couple");
        }

        if (!isCP && giftLink != null) {
            String linkLower = giftLink.toLowerCase();
            if (linkLower.contains("cp_banner") || linkLower.contains("cp_gift") || linkLower.contains("couple_gift")) {
                isCP = true;
            }
        }

        Log.d(TAG, "handleSVGAGift: isCP=" + isCP + " links=" + giftLink);

        if (isCP) {
            handleCpGiftAnimation(giftLink, jsonObject, giftData);
            return;
        }

        binding.svgaImage.setVisibility(VISIBLE);
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL(giftLink), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                        binding.svgaImage.setImageDrawable(drawable);
                        binding.svgaImage.startAnimation();

                        binding.tvSvgaGiftUserName.setText(jsonObject.optString("userName", "User") + " Sent a gift");
                        binding.lytSvgagift.setVisibility(VISIBLE);
                        Glide.with(HostLiveActivity.this).load(RayziUtils.getImageFromNumber(giftData.getCount())).into(binding.imgSvgaGiftCount);

                        long duration = svgaVideoEntity.getFrames() / svgaVideoEntity.getFPS() * 1000L;
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (!isFinishing()) {
                                binding.svgaImage.setVisibility(GONE);
                                binding.lytSvgagift.setVisibility(GONE);
                                binding.svgaImage.clear();
                                processNextGift();
                            }
                        }, duration);
                    });
                }

                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            processNextGift();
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
        binding.lytGlobalGift.setVisibility(VISIBLE);
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        parser.decodeFromAssets("svga_gift_one_to_one.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    binding.svgaGlobalGift.setImageDrawable(drawable);
                    binding.svgaGlobalGift.startAnimation();

                    String name = jsonObject.optString("userName", "User");
                    String receivername = jsonObject.optString("receiverUserName", "User");
                    receivername = receivername.replace("[", "").replace("]", "").replace("\"", "");

                    binding.tvGlobalGiftSender.setText(name);
                    binding.tvGlobalGiftReceiver.setText(receivername);

                    String userImage = jsonObject.optString("userImage", jsonObject.optString("image", ""));
                    if (!userImage.isEmpty() && !isFinishing()) {
                        String finalImg = userImage.startsWith("http") ? userImage : Const.IMAGE_URL + userImage;
                        Glide.with(HostLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftSender);
                    }

                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty() && !isFinishing()) {
                        String finalImg = receiverImage.startsWith("http") ? receiverImage : Const.IMAGE_URL + receiverImage;
                        Glide.with(HostLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftReceiver);
                    }

                    long duration = svgaVideoEntity.getFrames() / svgaVideoEntity.getFPS() * 1000L;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!isFinishing()) {
                            binding.lytGlobalGift.setVisibility(GONE);
                            binding.svgaGlobalGift.clear();
                            processNextGift();
                        }
                    }, duration);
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
        binding.lytCpGift.setVisibility(VISIBLE);
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        parser.decodeFromAssets("gift_cp_banner_2.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    binding.svgaCpGift.setImageDrawable(drawable);
                    binding.svgaCpGift.startAnimation();

                    String name = jsonObject.optString("userName", "User");
                    String receivername = jsonObject.optString("receiverUserName", "User");
                    receivername = receivername.replace("[", "").replace("]", "").replace("\"", "");

                    binding.tvCpGiftSender.setText(name);
                    binding.tvCpGiftReceiver.setText(receivername);

                    String userImg = jsonObject.optString("userImage", jsonObject.optString("image", ""));
                    if (!userImg.isEmpty() && !isFinishing()) {
                        String finalImg = userImg.startsWith("http") ? userImg : Const.IMAGE_URL + userImg;
                        Glide.with(HostLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftSender);
                    }

                    String receiverImg = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImg.isEmpty() && !isFinishing()) {
                        String finalImg = receiverImg.startsWith("http") ? receiverImg : Const.IMAGE_URL + receiverImg;
                        Glide.with(HostLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftReceiver);
                    }

                    long duration = svgaVideoEntity.getFrames() / svgaVideoEntity.getFPS() * 1000L;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!isFinishing()) {
                            binding.lytCpGift.setVisibility(GONE);
                            binding.svgaCpGift.clear();
                            processNextGift();
                        }
                    }, duration);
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

    private void scrollAdapterLogic() {
        if (binding.rvComments.canScrollVertically(1)) {
        } else {
            binding.rvComments.scrollToPosition(0);
        }
    }

    private Emitter.Listener liveEndByEnd = args -> {
        if (args[0] != null) {
            runOnUiThread(() -> {
                Log.d(TAG, "liveEndByEnd: liveEndByEnd" + args[0].toString());
                removeRtcVideo(0, true);
                mVideoGridContainer.removeUserVideo(0, true);

                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("liveRoom", liveUser.getLiveStreamingId());
                    jsonObject.put("liveHostRoom", sessionManager.getUser().getId());
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                MultiTransformation<Bitmap> transformations = new MultiTransformation<>(
                        new BlurTransformation(50),
                        new CenterCrop()
                );
                Glide.with(this).load(sessionManager.getUser().getImage())
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .placeholder(R.drawable.twoplaceholder)
                        .transform(transformations).into(binding.bgMainIvWhenLiveEnd);
                if (getSocket() != null) {
                    getSocket().emit("liveHostEnd", jsonObject);
                }
//                Log.d(TAG, ": +"https://admin.cutelive.site/"+sessionManager.getUser().getImage() ============== " + sessionManager.getUser().getImage());

                binding.bgMainIvWhenLiveEnd.setVisibility(View.VISIBLE);


                statsManager().clearAllData();
//                handler.removeCallbacksAndMessages(null);

                PopupBuilder popupBuilder = new PopupBuilder(HostLiveActivity.this);
                popupBuilder.showLiveEndPopup(getString(R.string.you_are_blocked_by_admin_text), getString(R.string.dismiss), () -> {
                    binding.bgMainIvWhenLiveEnd.setVisibility(View.GONE);
                    startActivity(new Intent(this, LiveSummaryActivity.class).putExtra(Const.DATA, liveUser.getLiveStreamingId()));
                    finish();
                    Toast.makeText(this, getString(R.string.end_live_video), Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "liveEndByEnd: liveEndByEnd" + args[0].toString());

                });

            });
        }
    };
    private Emitter.Listener viewListner = data -> {
        if (data[0] != null) {
            Object args = data[0];
            Log.d(TAG, "viewListner : " + args.toString());

            new Thread(() -> {
                try {
                    JSONArray jsonArray = new JSONArray(args.toString());
                    JSONArray newFinalArray = new JSONArray();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.optBoolean("isAdd", true)) {
                            newFinalArray.put(jsonObject);
                        }
                    }

                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            viewModel.liveViewUserAdapter.addData(newFinalArray);
                            binding.tvViewUserCount.setText(String.valueOf(newFinalArray.length()));
                            Log.d(TAG, "views2 : " + jsonArray);
                            binding.tvNoOneJoined.setVisibility(viewModel.liveViewUserAdapter.getItemCount() > 0 ? View.GONE : View.VISIBLE);
                        }

                        try {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("blocked", blockedUsersList);
                            if (getSocket() != null) {
                                getSocket().emit(Const.EVENT_BLOCK, jsonObject);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    });
                } catch (JSONException e) {
                    Log.d(TAG, "207: ");
                    e.printStackTrace();
                }
            }).start();
        }
    };
    private Emitter.Listener removeCroneListener = args -> {

        Log.d(TAG, "remove by crone: ===============");

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(HostLiveActivity.this, R.string.network_error, Toast.LENGTH_SHORT).show();
                onBackPressed();
            }
        });

    };

    private Emitter.Listener joinWaitingListListener = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    showAcceptRejectDialog(jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };

    private Emitter.Listener guestAttendCallListener = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    Log.d(TAG, "guestAttendCallListener: " + args[0]);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_host_live);

        giftViewModel = ViewModelProviders.of(this, new ViewModelFactory(new EmojiSheetViewModel()).createFor()).get(EmojiSheetViewModel.class);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new HostLiveViewModel()).createFor()).get(HostLiveViewModel.class);
        sessionManager = new SessionManager(this);
        binding.setViewModel(viewModel);
        giftViewModel.initEmojiSheet(this);
        giftViewModel.getGiftCategory();

        handler.postDelayed(runnable, 30000);

        Intent intent = getIntent();
        if (intent != null) {
            String data = intent.getStringExtra(Const.DATA);
            String privacy = intent.getStringExtra(Const.PRIVACY);
            binding.tvPrivacy.setText(privacy);
            if (privacy.equalsIgnoreCase("Private")) {
                binding.imgPrivacyk.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.lock));
            }
            if (data != null && !data.isEmpty()) {
                liveUser = new Gson().fromJson(data, LiveStreamRoot.LiveUser.class);
                initSoketIo(liveUser.getLiveStreamingId(), true);
                getSocket().on(Socket.EVENT_CONNECT, args -> runOnUiThread(() -> {
                    getSocket().on(Const.LIVEENDBYEND, liveEndByEnd);
                    getSocket().on(Const.EVENT_SIMPLEFILTER, simpleFilterListner);
                    getSocket().on(Const.EVENT_ANIMFILTER, animatedFilterListner);
                    getSocket().on(Const.EVENT_GIF, gifListner);
                    getSocket().on(Const.EVENT_COMMENT, commentListner);
                    getSocket().on(Const.EVENT_GIFT, giftListner);
                    getSocket().on(Const.EVENT_VIEW, viewListner);
                    getSocket().on(Const.EVENT_REMOVE_CRONE, removeCroneListener);
                    getSocket().on(Const.EVENT_JOIN_WAITING_LIST, joinWaitingListListener);
                    getSocket().on(Const.EVENT_ATTEND_CALL, guestAttendCallListener);
                    getSocket().on(Const.EVENT_LEAVE_CALL, argsLeave -> {
                        runOnUiThread(() -> {
                            try {
                                JSONObject jsonObject = new JSONObject(argsLeave[0].toString());
                                int uid = jsonObject.has("agoraId") ? jsonObject.getInt("agoraId") : 0;
                                if (uid != 0) {
                                    for (int i = 0; i < guestUids.length; i++) {
                                        if (guestUids[i] == uid) {
                                            guestUids[i] = 0;
                                            guestUserIds[i] = null;
                                            getGuestViewByIndex(i).setVisibility(View.GONE);
                                            break;
                                        }
                                    }
                                }
                            } catch (Exception e) {}
                        });
                    });

                }));

                Log.d(TAG, "onCreate: live room id " + liveUser.getLiveStreamingId());
            }
        }

        viewModel.initLister();
        initView();

        joinChannel();
        startBroadcast();

        initLister();


      /*  SVGAImageView imageView = binding.svgaImage;r
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL("https://github.com/yyued/SVGA-Samples/blob/master/posche.svga?raw=true"), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    imageView.setImageDrawable(drawable);
                    imageView.startAnimation();
                }

                @Override
                public void onError() {

                }
            }, new SVGAParser.PlayCallback() {
                @Override
                public void onPlay(@NonNull List<? extends File> list) {

                }
            });
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }*/

    }

    @Override
    public void onBackPressed() {
        endLive();
    }

    private void endLive() {
        Log.d(TAG, "endLive: 111111111111111");
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveRoom", liveUser.getLiveStreamingId());
            jsonObject.put("liveHostRoom", liveUser.getId());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        if (getSocket() != null) {
            getSocket().emit("liveHostEnd", jsonObject);
        }
        removeRtcVideo(0, true);
        mVideoGridContainer.removeUserVideo(0, true);

        if (rtcEngine() != null) {
            rtcEngine().stopAudioMixing();
        }
        startActivity(new Intent(this, LiveSummaryActivity.class).putExtra(Const.DATA, liveUser.getLiveStreamingId()));
        finish();

    }

    private void joinChannel() {
        try {
            rtcEngine().setChannelProfile(io.agora.rtc.Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);
            rtcEngine().enableVideo();
            rtcEngine().enableAudio();
            rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);


            configVideo();
            Log.d("TAG", "joinChannel:tkn " + liveUser.getToken());
            Log.d("TAG", "joinChannel:chanel " + liveUser.getChannel());
            rtcEngine().joinChannel(liveUser.getToken(), liveUser.getChannel(), "", 0);
            rtcEngine().setDefaultAudioRoutetoSpeakerphone(true);
            rtcEngine().setEnableSpeakerphone(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startBroadcast() {
        try {
            rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
            rtcEngine().enableAudio();
            rtcEngine().muteLocalAudioStream(false);   // 🔥 জোর করে আনমিউট
            SurfaceView surface = prepareRtcVideo(0, true);
            mVideoGridContainer.addUserVideoSurface(0, surface, true);
            rtcEngine().setupLocalVideo(new VideoCanvas(surface, VideoCanvas.RENDER_MODE_HIDDEN, 0));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void initView() {
        //  binding.tvDiamonds.setText(String.valueOf(sessionManager.getUser().getDiamond()));
        binding.tvRcoins.setText(String.valueOf(sessionManager.getUser().getRCoin()));

        binding.tvName.setText(sessionManager.getUser().getName());
        binding.tvUniqueId.setText("ID: " + sessionManager.getUser().getUniqueId());
        String imgUrl = sessionManager.getUser().getImage();
        if (imgUrl != null && !imgUrl.startsWith("http")) {
            imgUrl = "https://admin.cutelive.site/" + imgUrl;
        }
        Glide.with(this).load(imgUrl)
                .apply(MainApplication.requestOptions)
                .circleCrop().into(binding.imgProfile);
        binding.btnFollow.setVisibility(View.GONE);
        mVideoGridContainer = binding.liveVideoGridLayout;
        mVideoGridContainer.setStatsManager(statsManager());
        emojiBottomsheetFragment = new EmojiBottomsheetFragment();
        userProfileBottomSheet = new UserProfileBottomSheet(this);


    }

    private void initLister() {
        viewModel.isShowFilterSheet.observe(this, aBoolean -> {
            Log.d(TAG, "initLister:filter sheet  " + aBoolean);
            if (aBoolean) {
                binding.lytFilters.setVisibility(View.VISIBLE);
            } else {
                binding.lytFilters.setVisibility(View.GONE);
            }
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
            if (selectedFilter.getTitle().equalsIgnoreCase("None")) {
                Log.d(TAG, "initLister: null");
                binding.imgFilter.setImageDrawable(null);
            } else {
                Log.d(TAG, "initLister: ffff");
//                  Glide.with(this).asGif().load(FilterUtils.getDraw(selectedFilter.getTitle())).into(binding.imgFilter);
            }
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_ANIMFILTER, new Gson().toJson(selectedFilter));
            }
            Log.d(HostLiveActivity.TAG + " ", "onBindViewHolder: 11===========" + selectedFilter.getTitle());
        });
        viewModel.selectedFilter2.observe(this, selectedFilter -> {
            if (selectedFilter.getTitle().equalsIgnoreCase("None")) {
                Log.d(TAG, "initLister: null");
                binding.imgFilter.setImageDrawable(null);
            } else {
                Log.d(TAG, "initLister: ffff");

                //  Glide.with(this).asGif().load(selectedFilter.getFilter()).into(binding.imgFilter);
            }
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_SIMPLEFILTER, new Gson().toJson(selectedFilter));
            }
            Log.d(HostLiveActivity.TAG + " ", "onBindViewHolder: 11===========" + selectedFilter.getTitle());
        });
        viewModel.selectedSticker.observe(this, selectedSticker -> {
            binding.imgSticker.setImageURI(selectedSticker.getSticker());

            binding.imgSticker.setVisibility(View.VISIBLE);
            new Handler(Looper.myLooper()).postDelayed(() -> binding.imgSticker.setVisibility(View.GONE), 2000);
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_GIF, new Gson().toJson(selectedSticker));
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

        binding.btnClose.setOnClickListener(v -> endLive());
        giftViewModel.finelGift.observe(this, giftItem -> {
            if (giftItem != null) {

                int totalCoin = giftItem.getCoin() * giftItem.getCount();
                if (sessionManager.getUser().getDiamond() < totalCoin) {
                    Toast.makeText(HostLiveActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();
                    return;
                }


                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("userId", sessionManager.getUser().getId());
                    jsonObject.put("coin", giftItem.getCoin() * giftItem.getCount());
                    jsonObject.put("gift", new Gson().toJson(giftItem));
                    jsonObject.put("userName", sessionManager.getUser().getName());
                    if (getSocket() != null) {
                        getSocket().emit(Const.EVENT_LIVEUSER_GIFT, jsonObject);
                    }

                    // Show local boom notification (not global)
                    String senderImg = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";
                    String receiverImg = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : ""; // Host sends to themselves? Or the room.
                    String giftImg = giftItem.getImage() != null ? giftItem.getImage() :
                            (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");
                    Log.d(TAG, "HostLive showLuckyBoom Local: " + senderImg + " -> " + receiverImg);
                    showLuckyBoom(senderImg, receiverImg, giftImg, giftItem.getCount());

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        userProfileBottomSheet.setOnUserTapListner(new UserProfileBottomSheet.OnUserTapListner() {
            @Override
            public void onBlockClick(GuestProfileRoot.User user) {
                blockedUsersList.put(user.getUserId());
                Log.d(TAG, "initLister: blocked " + blockedUsersList.toString());

                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("blocked", blockedUsersList);
                    if (getSocket() != null) {
                        getSocket().emit(Const.EVENT_BLOCK, jsonObject);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFollowStatusChanged(boolean isFollow) {
                // Host following a user - no UI to update on host screen normally
            }
        });

        binding.btnAudioPicker.setOnClickListener(v -> openAudioBottomSheet());
        setupAudioPlayerControls();
    }

    private void getUser(String userId) {
        if (getSocket() != null) {
            getSocket().on(Const.EVENT_GET_USER, args1 -> {
                runOnUiThread(() -> {
                    if (args1[0] != null) {
                        String data = args1[0].toString();
                        Log.d(TAG, "initLister: usr sty1 " + data);
                        JsonParser parser = new JsonParser();
                        JsonElement mJson = parser.parse(data);
                        Log.d(TAG, "initLister: usr sty2 " + mJson);
                        Gson gson = new Gson();
                        GuestProfileRoot.User userData = gson.fromJson(mJson, GuestProfileRoot.User.class);
                        Log.d(TAG, "initLister: user  " + userData.toString());
                        if (userData != null) {
                            userProfileBottomSheet.show(true, userData, "",false);

                        }
                    }
                });

                if (getSocket() != null) {
                    getSocket().off(Const.EVENT_GET_USER);
                }
            });
        }
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fromUserId", sessionManager.getUser().getId());
            jsonObject.put("toUserId", userId);
            Log.d(TAG, "getUser:request  " + jsonObject);
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_GET_USER, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {

            return;
        }

    }


    public void onClickFilter(View view) {
        viewModel.isShowFilterSheet.setValue(true);
        binding.rvFilters.setAdapter(viewModel.filterAdapter_tt);

    }

    public void onSwitchCameraClicked(View view) {
        rtcEngine().switchCamera();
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

    public void onClickGifIcon(View view) {
        viewModel.isShowFilterSheet.setValue(true);
        binding.rvFilters.setAdapter(viewModel.filterAdapter2);
    }

    public void onClickStickerIcon(View view) {
        viewModel.isShowFilterSheet.setValue(true);
        binding.rvFilters.setAdapter(viewModel.stickerAdapter);
    }

    public void onClickEmojiIcon(View view) {
    }

    public void onClickMore(View view) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        HostMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.host_more_options_sheet, null, false);
        bottomSheetDialog.setContentView(moreBinding.getRoot());

        moreBinding.lytFilter.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onClickGifIcon(v);
        });
        moreBinding.lytEffect.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onClickFilter(v);
        });
        moreBinding.lytCamera.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onSwitchCameraClicked(v);
        });
        moreBinding.lytMute.setOnClickListener(v -> {
            onLocalAudioMuteClicked(v);
            if (viewModel.isMuted) {
                moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
            } else {
                moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
            }
        });
        moreBinding.lytPK.setVisibility(View.GONE); // Hide PK in normal live if not supported
        moreBinding.lytAudio.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            openAudioBottomSheet();
        });

        if (viewModel.isMuted) {
            moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
        } else {
            moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
        }

        bottomSheetDialog.show();
    }

    public void onLocalAudioMuteClicked(View view) {
        viewModel.isMuted = !viewModel.isMuted;
        rtcEngine().muteLocalAudioStream(viewModel.isMuted);
        if (viewModel.isMuted) {
            binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));

            Toast.makeText(this, R.string.muted, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.unmuted, Toast.LENGTH_SHORT).show();
            binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
        }
    }

    public void onclickGiftIcon(View view) {
        if (!emojiBottomsheetFragment.isAdded()) {
            emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveRoom", liveUser.getLiveStreamingId());
            jsonObject.put("liveHostRoom", liveUser.getId());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        if (getSocket() != null) {
            getSocket().emit("liveHostEnd", jsonObject);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        statsManager().clearAllData();
        handler.removeCallbacksAndMessages(null);
    }

    public void onClickSendComment(View view) {
        String comment = binding.etComment.getText().toString();
        if (!comment.isEmpty()) {
            binding.etComment.setText("");
            LiveStramComment liveStramComment = new LiveStramComment(comment, sessionManager.getUser(), false, liveUser.getLiveStreamingId(), "", "comment", "");
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(liveStramComment));
            }

            Log.d(TAG, "onClickSendComment: " + liveStramComment.toString());


//            try {
//                JSONObject jsonObject = new JSONObject();
//                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
//                jsonObject.put("comment", new Gson().toJson(liveStramComment));
//                getSocket().emit(Const.EVENT_COMMENT, jsonObject);
//            } catch (JSONException e) {
//                e.printStackTrace();
//            }
        }
    }

    public void onclickShare(View view) {
        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("content/12345")
                .setTitle(getString(R.string.watch_my_live_video))
                .setContentDescription("By : " + sessionManager.getUser().getName())
                .setContentImageUrl(sessionManager.getUser().getImage())
                .setContentMetadata(new ContentMetadata().addCustomMetadata("type", "LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(liveUser)));

        LinkProperties lp = new LinkProperties()
                .setChannel("facebook")
                .setFeature("sharing")
                .setCampaign("content 123 launch")
                .setStage("new user")

                .addControlParameter("", "")
                .addControlParameter("", Long.toString(Calendar.getInstance().getTimeInMillis()));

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
    public void onFirstRemoteVideoDecoded(int uid, int width, int height, int elapsed) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                renderRemoteUser(uid);
            }
        });
    }

    private void renderRemoteUser(int uid) {
        Log.d(TAG, "renderRemoteUser: " + uid);

        int slotIndex = findFreeGuestSlot();
        if (slotIndex != -1) {
            guestUids[slotIndex] = uid;
            renderGuestInSlot(slotIndex, uid);
            return;
        }

        SurfaceView surface = prepareRtcVideo(uid, false);
        mVideoGridContainer.addUserVideoSurface(uid, surface, false);
    }

    private void removeRemoteUser(int uid) {
        // removeRtcVideo(uid, false);
        //  mVideoGridContainer.removeUserVideo(uid, false);
    }

    @Override
    public void onLeaveChannel(IRtcEngineEventHandler.RtcStats stats) {
        Log.d(TAG, "onLeaveChannel: stts " + stats);
    }

    @Override
    public void onJoinChannelSuccess(String channel, int uid, int elapsed) {
        Log.d(TAG, "onJoinChannelSuccess: chanel " + channel + " uid" + uid + "  elapsed " + elapsed);
    }

    @Override
    public void onUserOffline(int uid, int reason) {
        Log.d(TAG, "onUserOffline: " + uid + " reason" + reason);

    }

    @Override
    public void onUserJoined(int uid, int elapsed) {
        Log.d(TAG, "onUserJoined: " + uid + "  elapsed" + elapsed);
    }

    private void showAcceptRejectDialog(JSONObject data) {
        try {
            String userName = data.getString("userName");
            String userId = data.getString("userId");
            String type = data.getString("type");

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Call Request")
                    .setMessage(userName + " wants to join as a " + type + " guest")
                    .setPositiveButton("Accept", (dialog, which) -> answerCall(userId, true))
                    .setNegativeButton("Reject", (dialog, which) -> answerCall(userId, false))
                    .show();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void answerCall(String userId, boolean isAccept) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", userId);
            jsonObject.put("isAccept", isAccept);
            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_CALL_ANSWER, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void renderGuestInSlot(int index, int uid) {
        View guestView = getGuestViewByIndex(index);
        if (guestView != null) {
            guestView.setVisibility(View.VISIBLE);
            guestView.findViewById(R.id.btnCloseGuest).setVisibility(View.VISIBLE);
            guestView.findViewById(R.id.btnCloseGuest).setOnClickListener(v -> disconnectGuest(index));

            FrameLayout container = guestView.findViewById(R.id.videoContainer);
            container.removeAllViews();
            SurfaceView surface = prepareRtcVideo(uid, false);
            container.addView(surface);
        }
    }

    private View getGuestViewByIndex(int index) {
        if (index == 0) return binding.guestSlot1.getRoot();
        if (index == 1) return binding.guestSlot2.getRoot();
        if (index == 2) return binding.guestSlot3.getRoot();
        return null;
    }

    private int findFreeGuestSlot() {
        for (int i = 0; i < guestUids.length; i++) {
            if (guestUids[i] == 0) return i;
        }
        return -1;
    }

    private void disconnectGuest(int index) {
        int uid = guestUids[index];
        if (uid != 0) {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("userId", guestUserIds[index]);
                jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                if (getSocket() != null) {
                    getSocket().emit(Const.EVENT_LEAVE_CALL, jsonObject);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            guestUids[index] = 0;
            guestUserIds[index] = null;
            getGuestViewByIndex(index).setVisibility(View.GONE);
        }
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

        LocalStatsData data = (LocalStatsData) statsManager().getStatsData(0);
        if (data == null) return;

        VideoEncoderConfiguration.VideoDimensions mVideoDimension = VideoEncoderConfiguration.VD_960x720;
        data.setWidth(mVideoDimension.width);
        data.setHeight(mVideoDimension.height);
        data.setFramerate(stats.sentFrameRate);
    }

    @Override
    public void onRtcStats(IRtcEngineEventHandler.RtcStats stats) {
        if (!statsManager().isEnabled()) return;

        LocalStatsData data = (LocalStatsData) statsManager().getStatsData(0);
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

    }

    @Override
    public void onUserMuteAudio(int uid, boolean muted) {

    }

    @Override
    public void onAudioVolumeIndication(IRtcEngineEventHandler.AudioVolumeInfo[] speakers, int totalVolume) {

    }

    @Override
    public void onActiveSpeaker(int uid) {

    }

    @Override
    public void onAudioMixingStateChanged(int state, int reason) {

    }

    @Override
    public void onTokenPrivilegeWillExpire(String token) {

    }

    @Override
    public void onRequestToken() {

    }

    @Override
    public void onAudioRouteChanged(int routing) {

    }

    @Override
    public void finish() {
        super.finish();
        statsManager().clearAllData();
    }

    ///   filter  gift sticker emoji

    private void openAudioPicker() {
        String permission = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU ? Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{permission}, 100);
            return;
        }

        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("audio/*");
        startActivityForResult(Intent.createChooser(intent, "Select Audio"), PICK_AUDIO_REQUEST);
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
                        binding.lytAudioPlayer.setVisibility(VISIBLE);
                        binding.tvAudioName.setText(fileName);
                        binding.btnAudioPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                    } else {
                        Toast.makeText(HostLiveActivity.this, "Audio Mixing failed: " + res, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(HostLiveActivity.this, "Agora Engine not ready", Toast.LENGTH_SHORT).show();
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
            if (rtcEngine() != null) {
                rtcEngine().stopAudioMixing();
            }
            isAudioPlaying = false;
            currentAudioPath = "";
            binding.lytAudioPlayer.setVisibility(GONE);
        });

        binding.btnAudioNext.setOnClickListener(v -> openAudioBottomSheet());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @androidx.annotation.Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_AUDIO_REQUEST && resultCode == RESULT_OK && data != null) {
            android.net.Uri uri = data.getData();
            if (uri != null) {
                try {
                    String path = getAudioPathFromUri(uri);
                    if (path != null) {
                        java.io.File file = new java.io.File(path);
                        String name = file.getName();
                        long sizeBytes = file.length();
                        String sizeStr;
                        if (sizeBytes >= 1024 * 1024) {
                            sizeStr = String.format("%.2fM", sizeBytes / (1024.0 * 1024.0));
                        } else {
                            sizeStr = String.format("%.2fKB", sizeBytes / 1024.0);
                        }

                        BottomSheetAudioPlayer.addSelectedSong(this, new BottomSheetAudioPlayer.SongItem(name, "<Device>", sizeStr, path));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String getAudioPathFromUri(android.net.Uri uri) {
        try {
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
}
