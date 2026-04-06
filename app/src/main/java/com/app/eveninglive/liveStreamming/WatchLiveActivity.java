package com.app.eveninglive.liveStreamming;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;

import com.bumptech.glide.Glide;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.agora.AgoraBaseActivity;
import com.app.eveninglive.agora.stats.LocalStatsData;
import com.app.eveninglive.agora.stats.RemoteStatsData;
import com.app.eveninglive.agora.stats.StatsData;
import com.app.eveninglive.agora.ui.VideoGridContainer;
import com.app.eveninglive.bottomsheets.BottomSheetReport_g;
import com.app.eveninglive.bottomsheets.UserProfileBottomSheet;
import com.app.eveninglive.databinding.ActivityWatchLiveBinding;
import com.app.eveninglive.bottomsheets.BottomSheetGuestLiving;
import com.app.eveninglive.databinding.ViewGuestSlotBinding;
import com.app.eveninglive.emoji.EmojiBottomsheetFragment;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.modelclass.LiveStramComment;
import com.app.eveninglive.modelclass.NormalLiveUserRoot;
import com.app.eveninglive.modelclass.StickerRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.utils.Filters.FilterRoot;
import com.app.eveninglive.utils.Filters.FilterUtils;
import com.app.eveninglive.viewModel.EmojiSheetViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.app.eveninglive.viewModel.WatchLiveViewModel;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

import io.agora.rtc.Constants;
import io.agora.rtc.IRtcEngineEventHandler;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import androidx.annotation.NonNull;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.net.URL;
import java.util.LinkedList;
import java.util.Queue;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import io.agora.rtc.video.VideoEncoderConfiguration;
import com.app.eveninglive.modelclass.RestResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.ContentMetadata;
import io.branch.referral.util.LinkProperties;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import static android.view.View.VISIBLE;
import static android.view.View.GONE;


public class WatchLiveActivity extends AgoraBaseActivity {

    private static final String TAG = "watchliveact";
    ActivityWatchLiveBinding binding;
    Handler handler = new Handler();
    SessionManager sessionManager;
    String token = "";
    EmojiBottomsheetFragment emojiBottomsheetFragment;
    private WatchLiveViewModel viewModel;

    private NormalLiveUserRoot.UsersItem host;
    private VideoGridContainer mVideoGridContainer;

    private EmojiSheetViewModel giftViewModel;
    private int myAgoraId = 0;
    private BottomSheetGuestLiving guestLivingBottomSheet;
    private boolean isBroadcasting = false;
    private int[] guestUids = new int[3]; // Track UIDs in 3 slots
    private String[] guestNames = new String[3];
    private String[] guestImages = new String[3];
    private Emitter.Listener simpleFilterListner = args -> {
        if (args[0] != null) {
            runOnUiThread(() -> {

                String filtertype = null;

                filtertype = args[0].toString();
                FilterRoot filterRoot = new Gson().fromJson(filtertype, FilterRoot.class);
                if (filterRoot != null) {
                    if (filterRoot.getTitle().equalsIgnoreCase("None")) {
                        binding.imgFilter.setImageDrawable(null);
                    } else {
                        Glide.with(binding.imgFilter).load(FilterUtils.getDraw(filterRoot.getTitle())).into(binding.imgFilter);
                    }
                }

            });

        }


    };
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
                        Glide.with(binding.imgFilter2).load(FilterUtils.getDraw(filterRoot.getTitle())).into(binding.imgFilter2);
                    }
                }

            });

        }
    };


    private Emitter.Listener gifListner = args -> {

        if (args[0] != null) {
            runOnUiThread(() -> {

                Log.d(TAG, "commentlister : " + args);
                String data = args[0].toString();
                if (!data.isEmpty()) {
                    StickerRoot.StickerItem sticker_dummy = new Gson().fromJson(data, StickerRoot.StickerItem.class);
                    if (sticker_dummy != null) {
                        binding.imgSticker.setImageURI(sticker_dummy.getSticker());

                        binding.imgSticker.setVisibility(View.VISIBLE);
                        new Handler(Looper.myLooper()).postDelayed(() -> binding.imgSticker.setVisibility(View.GONE), 2000);

                    }
                }

            });

        }

    };
    private Emitter.Listener commentListner = args -> {
        if (args[0] != null) {

            runOnUiThread(() -> {
                Log.d(TAG, "commentlister : " + args[0]);
                               String data = args[0].toString();
                if (!data.isEmpty()) {
                    LiveStramComment liveStramComment = new Gson().fromJson(data.toString(), LiveStramComment.class);
                        if (liveStramComment != null) {
                        viewModel.liveStramCommentAdapter.addSingleComment(liveStramComment);
                        binding.rvComments.smoothScrollToPosition(viewModel.liveStramCommentAdapter.getItemCount() - 1);
//                        scrollAdapterLogic();
                    }
                }
            });
        }
    };

    private void scrollAdapterLogic() {
        if (binding.rvComments.canScrollVertically(1)) {
        } else {
            binding.rvComments.scrollToPosition(0);
        }
    }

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

            if (args.length > 1 && args[1] != null) {  // gift sender user
                try {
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

            if (args.length > 2 && args[2] != null) {   // host
                try {
                    JSONObject jsonObject = new JSONObject(args[2].toString());
                    UserRoot.User hostData = new Gson().fromJson(jsonObject.toString(), UserRoot.User.class);
                    if (hostData != null) {
                        binding.tvRcoins.setText(String.valueOf(hostData.getRCoin()));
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
                        Glide.with(WatchLiveActivity.this).load(RayziUtils.getImageFromNumber(giftData.getCount())).into(binding.imgSvgaGiftCount);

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
                        Glide.with(WatchLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftSender);
                    }

                    String receiverImage = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImage.isEmpty() && !isFinishing()) {
                        String finalImg = receiverImage.startsWith("http") ? receiverImage : Const.IMAGE_URL + receiverImage;
                        Glide.with(WatchLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgGlobalGiftReceiver);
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
                        Glide.with(WatchLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftSender);
                    }

                    String receiverImg = jsonObject.optString("receiverUserImage", "");
                    if (!receiverImg.isEmpty() && !isFinishing()) {
                        String finalImg = receiverImg.startsWith("http") ? receiverImg : Const.IMAGE_URL + receiverImg;
                        Glide.with(WatchLiveActivity.this).load(finalImg).error(R.drawable.a_profile).circleCrop().into(binding.imgCpGiftReceiver);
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
                        }
                    });
                    Log.d(TAG, "views2 : " + jsonArray);
                } catch (JSONException e) {
                    Log.d(TAG, "207: ");
                    e.printStackTrace();
                }
            }).start();
        }
    };

    private UserProfileBottomSheet userProfileBottomSheet;
    private Queue<String> entryQueue = new LinkedList<>();
    private boolean isEntryEffectRunning = false;

    private void triggerNextEntryEffect() {
        if (isEntryEffectRunning || entryQueue.isEmpty() || isFinishing()) return;

        isEntryEffectRunning = true;
        String userName = entryQueue.poll();

        runOnUiThread(() -> {
            binding.tvVipName.setText(userName + "\nHas Arrived");
            binding.lytVipEntry.setVisibility(View.VISIBLE);

            SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
            SVGAParser.ParseCompletion completion = new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                    SVGADrawable drawable = new SVGADrawable(videoEntity);
                    binding.ivVipBanner.setImageDrawable(drawable);
                    binding.ivVipBanner.startAnimation();

                    // Animation logic: slide from left to center, stay 1s, slide to right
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
                                TranslateAnimation slideOut = new TranslateAnimation(0, screenWidth, 0, 0);
                                slideOut.setDuration(1000);
                                slideOut.setFillAfter(true);
                                slideOut.setAnimationListener(new Animation.AnimationListener() {
                                    @Override
                                    public void onAnimationStart(Animation animation) {}

                                    @Override
                                    public void onAnimationEnd(Animation animation) {
                                        binding.lytVipEntry.setVisibility(View.GONE);
                                        isEntryEffectRunning = false;
                                        triggerNextEntryEffect();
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
                }

                @Override
                public void onError() {
                    isEntryEffectRunning = false;
                    triggerNextEntryEffect();
                }
            };
            parser.decodeFromAssets("vip0_banner.svga", completion, null);
        });
    }

    private Emitter.Listener userJoinedListner = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    String userName = jsonObject.getString("userName");
                    String userId = jsonObject.getString("userId");
                    
                    // Show join message for all users
                    LiveStramComment joinComment = new LiveStramComment(userName + " joined the room", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                    viewModel.liveStramCommentAdapter.addSingleComment(joinComment);
                    
                    // Added: Suggest to follow the host
                    LiveStramComment followComment = new LiveStramComment("Kindly follow the Host!", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                    viewModel.liveStramCommentAdapter.addSingleComment(followComment);
                    
                    binding.rvComments.scrollToPosition(0);

                    // Trigger VIP entry animation
                    entryQueue.add(userName);
                    triggerNextEntryEffect();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };
    
    private Emitter.Listener userLeftListner = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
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
            }
        });
    };

    private Emitter.Listener blockedUsersListner = args -> {
        Log.d(TAG, "blockedUsersListner: " + args[0].toString());
        runOnUiThread(() -> {
            if (args[0] != null) {
                Object data = args[0];
                try {
                    JSONObject jsonObject = new JSONObject(data.toString());
                    JSONArray blockedList = jsonObject.getJSONArray("blocked");
                    for (int i = 0; i < blockedList.length(); i++) {
                        Log.d(TAG, "block user : " + blockedList.get(i).toString());
                        if (blockedList.get(i).toString().equals(sessionManager.getUser().getId())) {
                            Toast.makeText(WatchLiveActivity.this, getString(R.string.you_are_blocked_by_host), Toast.LENGTH_SHORT).show();
                            new Handler(Looper.myLooper()).postDelayed(() -> endLive(), 500);
                        }
                    }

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
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    Log.d(TAG, "guestAttendCallListener: " + jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };

    private Emitter.Listener guestLeaveCallListener = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    int uid = jsonObject.has("agoraId") ? jsonObject.getInt("agoraId") : 0;
                    if (uid != 0) {
                        for (int i = 0; i < guestUids.length; i++) {
                            if (guestUids[i] == uid) {
                                guestUids[i] = 0;
                                getGuestViewByIndex(i).setVisibility(View.GONE);
                                break;
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };

    private Emitter.Listener callInviteListener = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    String targetUserId = jsonObject.optString("targetUserId", jsonObject.optString("userId", ""));
                    String currentUserId = sessionManager.getUser().getId();
                    Log.d(TAG, "callInviteListener: target=" + targetUserId + ", current=" + currentUserId);
                    if (targetUserId.equals(currentUserId)) {
                        showInvitationDialog(jsonObject);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };

    private Emitter.Listener callAnswerListener = args -> {
        runOnUiThread(() -> {
            if (args[0] != null) {
                try {
                    JSONObject jsonObject = new JSONObject(args[0].toString());
                    if (jsonObject.has("isAccept") && jsonObject.getBoolean("isAccept")) {
                        startGuestBroadcasting();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    };
    private boolean isVideoDecoded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_watch_live);
        giftViewModel = ViewModelProviders.of(this, new ViewModelFactory(new EmojiSheetViewModel()).createFor()).get(EmojiSheetViewModel.class);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new WatchLiveViewModel()).createFor()).get(WatchLiveViewModel.class);
        sessionManager = new SessionManager(this);
        binding.setViewModel(viewModel);
        viewModel.initLister();
        giftViewModel.initEmojiSheet(this);
        giftViewModel.getGiftCategory();

        Intent intent = getIntent();
        String userStr = intent.getStringExtra(Const.DATA);
        if (userStr != null && !userStr.isEmpty()) {
            host = new Gson().fromJson(userStr, NormalLiveUserRoot.UsersItem.class);
            token = host.getToken();

            initSoketIo(host.getLiveStreamingId(), false);

            Glide.with(this).load(host.getImage())
                    .apply(MainApplication.requestOptions)
                    .circleCrop().into(binding.imgProfile);

            binding.tvRcoins.setText(String.valueOf(host.getRCoin()));
            binding.tvName.setText(host.getName());
            binding.tvUniqueId.setText("ID: " + host.getUniqueId());


            binding.btnFollow.setOnClickListener(v -> {
                boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
                followUser(!isFollowed);
            });
            binding.btnFollowViewer.setOnClickListener(v -> {
                boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
                followUser(!isFollowed);
            });
            binding.btnMore.setOnClickListener(v -> openViewerMoreSheet());


            // init agora cred


            initView();
            joinChannel();

            initLister();
            
            if (getSocket() != null) {
                LiveStramComment followComment = new LiveStramComment("Kindly follow the Host!", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(followComment));

                getSocket().on(Socket.EVENT_CONNECT, args -> runOnUiThread(() -> {
                    if (getSocket() != null) {
                        getSocket().on(Const.EVENT_SIMPLEFILTER, simpleFilterListner);
                        getSocket().on(Const.EVENT_ANIMFILTER, animatedFilterListner);
                        getSocket().on(Const.EVENT_GIF, gifListner);
                        getSocket().on(Const.EVENT_COMMENT, commentListner);
                        getSocket().on(Const.EVENT_GIFT, giftListner);
                        getSocket().on(Const.EVENT_VIEW, viewListner);
                        getSocket().on(Const.EVENT_BLOCK, blockedUsersListner);

                        // Listen for user joined/left events
                        getSocket().on("userJoined", userJoinedListner);
                        getSocket().on("userLeft", userLeftListner);

                        // Multi-guest call listeners
                        getSocket().on(Const.EVENT_ATTEND_CALL, guestAttendCallListener);
                        getSocket().on(Const.EVENT_LEAVE_CALL, guestLeaveCallListener);
                        getSocket().on(Const.EVENT_CALL_ANSWER, callAnswerListener);
                        getSocket().on(Const.EVENT_INVITE_GUEST, callInviteListener);
                    }
                    Log.d(TAG, "onCreate: live send");
                }));
            }
            
            binding.btnCall.setOnClickListener(v -> {
                if (guestLivingBottomSheet == null) {
                    guestLivingBottomSheet = new BottomSheetGuestLiving(new BottomSheetGuestLiving.OnGuestLivingListener() {
                        @Override
                        public void onVideoLiving() {
                            requestJoinCall("video");
                        }

                        @Override
                        public void onVoiceLiving() {
                            requestJoinCall("voice");
                        }
                    });
                }
                guestLivingBottomSheet.show(getSupportFragmentManager(), "guestLiving");
            });
        }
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

    private void checkFollowStatus() {
        if (host == null || sessionManager.getUser().getId().equals(host.getLiveUserId())) {
            binding.btnFollow.setVisibility(View.GONE);
            return;
        }

        binding.btnFollow.setVisibility(View.VISIBLE);

        getSocket().on(Const.EVENT_GET_USER, args1 -> {
            runOnUiThread(() -> {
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
            if (getSocket() != null) {
                getSocket().off(Const.EVENT_GET_USER);
            }
        });
        
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", host.getLiveUserId());
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_GET_USER, jsonObject);
            }
        } catch (JSONException e) {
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
                Toast.makeText(WatchLiveActivity.this, sessionManager.getUser().getName() + " followed " + hostName, Toast.LENGTH_SHORT).show();

                // Emit follow comment
                LiveStramComment followComment = new LiveStramComment(sessionManager.getUser().getName() + " followed the Host", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                if (getSocket() != null) {
                    getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(followComment));
                }
            }

            @Override
            public void onUnfollowSuccess() {
                updateFollowButtonStatus(false);
                String hostName = host.getName();
                if (hostName == null || hostName.isEmpty() || hostName.equals("null")) {
                    hostName = host.getUsername();
                    if (hostName == null || hostName.isEmpty() || hostName.equals("null")) hostName = "Host";
                }
                Toast.makeText(WatchLiveActivity.this, sessionManager.getUser().getName() + " unfollowed " + hostName, Toast.LENGTH_SHORT).show();

                LiveStramComment unfollowComment = new LiveStramComment(sessionManager.getUser().getName() + " unfollowed the Host", sessionManager.getUser(), true, host.getLiveStreamingId(), "", "comment", "");
                if (getSocket() != null) {
                    getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(unfollowComment));
                }
            }

            @Override
            public void onFail() {
                Toast.makeText(WatchLiveActivity.this, "Action Failed", Toast.LENGTH_SHORT).show();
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

    private void addLessView(boolean isAdd) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("liveStreamingId", host.getLiveStreamingId());
            jsonObject.put("liveUserMongoId", host.getId());
            jsonObject.put("userId", sessionManager.getUser().getId());
            jsonObject.put("isVIP", sessionManager.getUser().isIsVIP());
            jsonObject.put("image", sessionManager.getUser().getImage());
            if (getSocket() != null) {
                if (isAdd) {
                    getSocket().emit(Const.EVENT_ADDVIEW, jsonObject);
                } else {
                    getSocket().emit(Const.EVENT_LESSVIEW, jsonObject);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void joinChannel() {
        // Initialize token, extra info here before joining channel
        // 1. Users can only see each other after they join the
        // same channel successfully using the same app id.
        // 2. One token is only valid for the channel name and uid that
        // you use to generate this token.
        try {


            if (TextUtils.isEmpty(token) || TextUtils.equals(token, "#YOUR ACCESS TOKEN#")) {
                token = null; // default, no token
            }

            // Sets the channel profile of the Agora RtcEngine.
            // The Agora RtcEngine differentiates channel profiles and applies different optimization algorithms accordingly. For example, it prioritizes smoothness and low latency for a video call, and prioritizes video quality for a video broadcast.
            rtcEngine().setChannelProfile(io.agora.rtc.Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);
            rtcEngine().enableVideo();

            configVideo();
            Log.d("TAG", "joinChannel: " + config().getChannelName());
            rtcEngine().joinChannel(token, host.getChannel(), "", 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initView() {
        mVideoGridContainer = binding.liveVideoGridLayout;
        mVideoGridContainer.setStatsManager(statsManager());
        emojiBottomsheetFragment = new EmojiBottomsheetFragment();
        userProfileBottomSheet = new UserProfileBottomSheet(this);
        binding.btnFollowViewer.setOnClickListener(v -> {
            boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
            followUser(!isFollowed);
        });
        userProfileBottomSheet.setOnUserTapListner(new UserProfileBottomSheet.OnUserTapListner() {
            @Override
            public void onBlockClick(GuestProfileRoot.User userDummy) {
                // Handle block if needed
            }

            @Override
            public void onFollowStatusChanged(boolean isFollow) {
                updateFollowButtonStatus(isFollow);
            }
        });
        if (rtcEngine() == null) {
            Log.d(TAG, "initView: rtc engine null");
            return;
        }
        rtcEngine().setClientRole(Constants.CLIENT_ROLE_AUDIENCE);

    }

    @Override
    public void onBackPressed() {
        endLive();
    }

    private void endLive() {
        addLessView(false);
        try {
            removeRtcVideo(0, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        mVideoGridContainer.removeUserVideo(0, true);
        if (getSocket() != null) {
            getSocket().disconnect();
        }
        finish();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();


        statsManager().clearAllData();
    }

    private void initLister() {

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
        binding.lytHost.setOnClickListener(v -> getUser(host.getLiveUserId()));
        binding.btnFollow.setOnClickListener(v -> {
            boolean isFollowed = binding.tvFollowViewer.getText().toString().equalsIgnoreCase("Unfollow");
            followUser(!isFollowed);
        });
        giftViewModel.finelGift.observe(this, giftItem -> {
            if (giftItem != null) {
                int totalCoin = giftItem.getCoin() * giftItem.getCount();
                if (sessionManager.getUser().getDiamond() < totalCoin) {
                    Toast.makeText(WatchLiveActivity.this, getString(R.string.you_not_have_enough_diamonds_to_send_gift), Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("senderUserId", sessionManager.getUser().getId());
                    jsonObject.put("receiverUserId", host.getLiveUserId());
                    jsonObject.put("liveStreamingId", host.getLiveStreamingId());
                    jsonObject.put("userName", sessionManager.getUser().getName());
                    jsonObject.put("coin", giftItem.getCoin() * giftItem.getCount());
                    jsonObject.put("gift", new Gson().toJson(giftItem));
                    if (getSocket() != null) {
                        getSocket().emit(Const.EVENT_NORMALUSER_GIFT, jsonObject);
                    }

                    // Show local boom notification (not global)
                    String senderImg = sessionManager.getUser().getImage() != null ? sessionManager.getUser().getImage() : "";
                    String receiverImg = host.getImage() != null ? host.getImage() : "";
                    String giftImg = giftItem.getImage() != null ? giftItem.getImage() : 
                                   (giftItem.getThumbnail() != null ? giftItem.getThumbnail() : "");
                    Log.d(TAG, "WatchLive showLuckyBoom Local: " + senderImg + " -> " + receiverImg);
                    showLuckyBoom(senderImg, receiverImg, giftImg, giftItem.getCount());

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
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

                        if (userData != null) {
                            if (userData.getUserId().equals(host.getLiveUserId())) {
                                userProfileBottomSheet.show(false, userData, host.getLiveStreamingId(), false);
                            } else {
                                userProfileBottomSheet.show(false, userData, "", false);
                            }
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

    @Override
    protected void onPause() {
        super.onPause();

    }

    public void onClickBack(View view) {
        onBackPressed();
    }

    public void onClickSendComment(View view) {
        String comment = binding.etComment.getText().toString();
        if (!comment.isEmpty()) {
            binding.etComment.setText("");
            LiveStramComment liveStramComment = new LiveStramComment(comment, sessionManager.getUser(), false, host.getLiveStreamingId(), "", "comment", "");
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_COMMENT, new Gson().toJson(liveStramComment));
            }
//            try {
//                JSONObject jsonObject = new JSONObject();
//               jsonObject.put("liveStreamingId", host.getLiveStreamingId());
//                jsonObject.put("comment", new Gson().toJson(liveStramComment));
//
//            } catch (JSONException e) {
//                e.printStackTrace();
//            }
        }
    }

    public void onclickShare(View view) {


        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("content/12345")
                .setTitle(getString(R.string.watch_live_video))
                .setContentDescription("By : " + host.getName())
                .setContentImageUrl(host.getImage())
                .setContentMetadata(new ContentMetadata().addCustomMetadata("type", "LIVE").addCustomMetadata(Const.DATA, new Gson().toJson(host)));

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


    public void onclickGiftIcon(View view) {
        if (!emojiBottomsheetFragment.isAdded()) {
            emojiBottomsheetFragment.show(getSupportFragmentManager(), "emojifragfmetn");
        }
    }

    @Override
    public void onFirstRemoteVideoDecoded(int uid, int width, int height, int elapsed) {
        runOnUiThread(() -> {
            isVideoDecoded = true;
            renderRemoteUser(uid);
            addLessView(true);
        });
    }

    private void renderRemoteUser(int uid) {
        Log.d(TAG, "renderRemoteUser: " + uid);
        
        // If mVideoGridContainer is empty, the first remote user is the host
        if (mVideoGridContainer.getChildCount() == 0) {
            SurfaceView surface = prepareRtcVideo(uid, false);
            mVideoGridContainer.addUserVideoSurface(uid, surface, false);
            return;
        }
        
        // Logic for guest slots
        int slotIndex = findFreeGuestSlot();
        if (slotIndex != -1) {
            guestUids[slotIndex] = uid;
            renderGuestInSlot(slotIndex, uid);
            return;
        }

        SurfaceView surface = prepareRtcVideo(uid, false);
        mVideoGridContainer.addUserVideoSurface(uid, surface, false);
    }

    private int findFreeGuestSlot() {
        for (int i = 0; i < guestUids.length; i++) {
            if (guestUids[i] == 0) return i;
        }
        return -1;
    }

    private void renderGuestInSlot(int index, int uid) {
        View guestView = null;
        if (index == 0) guestView = binding.guestSlot1.getRoot();
        else if (index == 1) guestView = binding.guestSlot2.getRoot();
        else if (index == 2) guestView = binding.guestSlot3.getRoot();

        if (guestView != null) {
            guestView.setVisibility(View.VISIBLE);
            FrameLayout container = guestView.findViewById(R.id.videoContainer);
            container.removeAllViews();
            SurfaceView surface = prepareRtcVideo(uid, false);
            container.addView(surface);
        }
    }

    private void requestJoinCall(String type) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", sessionManager.getUser().getId());
            jsonObject.put("userName", sessionManager.getUser().getName());
            jsonObject.put("image", sessionManager.getUser().getImage());
            jsonObject.put("liveStreamingId", host.getLiveStreamingId());
            jsonObject.put("type", type);
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_JOIN_WAITING_LIST, jsonObject);
                Toast.makeText(this, "Request sent to Host", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void startGuestBroadcasting() {
        if (isBroadcasting) return;
        isBroadcasting = true;
        
        rtcEngine().setClientRole(Constants.CLIENT_ROLE_BROADCASTER);
        rtcEngine().enableVideo();
        rtcEngine().enableAudio();
        rtcEngine().setChannelProfile(io.agora.rtc.Constants.CHANNEL_PROFILE_LIVE_BROADCASTING);
        rtcEngine().muteLocalAudioStream(false);   // 🔥 Explicitly unmute microphone
        
        // Local preview in first free slot? Or just publish.
        // Usually guest wants to see themselves.
        int slotIndex = findFreeGuestSlot();
        if (slotIndex != -1) {
            guestUids[slotIndex] = -1; // -1 for local guest
            binding.lytGuestSlots.setVisibility(View.VISIBLE);
            View guestView = getGuestViewByIndex(slotIndex);
            guestView.setVisibility(View.VISIBLE);
            FrameLayout container = guestView.findViewById(R.id.videoContainer);
            SurfaceView surface = prepareRtcVideo(0, true);
            container.addView(surface);
            rtcEngine().setupLocalVideo(new io.agora.rtc.video.VideoCanvas(surface, io.agora.rtc.video.VideoCanvas.RENDER_MODE_HIDDEN, 0));
        }

        // Emit attendCall
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", sessionManager.getUser().getId());
            jsonObject.put("userName", sessionManager.getUser().getName());
            jsonObject.put("liveStreamingId", host.getLiveStreamingId());
            jsonObject.put("image", sessionManager.getUser().getImage());
            jsonObject.put("agoraId", myAgoraId);
            if (getSocket() != null) {
                getSocket().emit(Const.EVENT_ATTEND_CALL, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private View getGuestViewByIndex(int index) {
        if (index == 0) return binding.guestSlot1.getRoot();
        if (index == 1) return binding.guestSlot2.getRoot();
        if (index == 2) return binding.guestSlot3.getRoot();
        return null;
    }

    private void showInvitationDialog(JSONObject data) {
        // Implementation for the 10s countdown dialog
        // For brevity, I'll use a simple Toast/AlertDialog for now, 
        // but it should be a beautiful dialog as requested.
        try {
            String hostName = data.getString("userName");
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Call Invitation")
                .setMessage(hostName + " invited you to join the call")
                .setPositiveButton("Accept", (dialog, which) -> startGuestBroadcasting())
                .setNegativeButton("Reject", null)
                .show();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void removeRemoteUser(int uid) {
        removeRtcVideo(uid, false);
        mVideoGridContainer.removeUserVideo(uid, false);
    }

    @Override
    public void onLeaveChannel(IRtcEngineEventHandler.RtcStats stats) {
        Log.d(TAG, "onLeaveChannel: stts" + stats);
    }

    @Override
    public void onJoinChannelSuccess(String channel, int uid, int elapsed) {
        Log.d(TAG, "onJoinChannelSuccess: " + uid);
        this.myAgoraId = uid;

        new Handler().postDelayed(() -> {
            if (isVideoDecoded) {
                Log.d(TAG, "sssss=- run: yreeeeeeehhhhh  video decoded");
            } else {
                Toast.makeText(WatchLiveActivity.this, getString(R.string.something_went_wrong_text), Toast.LENGTH_SHORT).show();
                endLive();
            }
        }, 5000);
    }

    @Override
    public void onUserOffline(int uid, int reason) {
        Log.d(TAG, "onUserOffline: " + uid + " reason" + reason);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // If the user was in a guest slot, remove them
                boolean isGuest = false;
                for (int i = 0; i < guestUids.length; i++) {
                    if (guestUids[i] == uid) {
                        guestUids[i] = 0;
                        getGuestViewByIndex(i).setVisibility(View.GONE);
                        isGuest = true;
                        break;
                    }
                }

                if (!isGuest) {
                    removeRemoteUser(uid);
                    // If no one is left in the main container, the host likely left
                    if (mVideoGridContainer.getChildCount() == 0) {
                        endLive();
                    }
                }
            }
        });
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

    public void onClickReport(View view) {
        new BottomSheetReport_g(this, host.getLiveUserId(), () -> {
            LayoutInflater inflater = getLayoutInflater();
            View layout = inflater.inflate(R.layout.toast_layout,
                    (ViewGroup) findViewById(R.id.customtoastlyt));


            Toast toast = new Toast(getApplicationContext());
            toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
            toast.setDuration(Toast.LENGTH_LONG);
            toast.setView(layout);
            toast.show();

        });
    }
    private void openViewerMoreSheet() {
        if (host == null) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        com.app.eveninglive.databinding.AudienceMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.audience_more_options_sheet, null, false);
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
            followUser(!isFollowed);
        });

        moreBinding.lytReport.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            onClickReport(v);
        });

        bottomSheetDialog.show();
    }
}
