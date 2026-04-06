package com.app.eveninglive.bottomsheets;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import com.bumptech.glide.Glide;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.chat.ChatActivity;
import com.app.eveninglive.user.FollowrsListActivity;
import com.app.eveninglive.user.guestUser.GuestActivity;
import com.app.eveninglive.databinding.BottomSheetUserProfileBinding;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.ViewGroup;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

public class UserProfileBottomSheet {
    private final BottomSheetDialog bottomSheetDialog;
    private final BottomSheetUserProfileBinding sheetDilogBinding;
    private final UserApiCall userApiCall;
    OnUserTapListner onUserTapListner;
    private Context context;
    SessionManager sessionManager;

    public UserProfileBottomSheet(Context context) {
        bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
        this.context = context;
        sessionManager = new SessionManager(context);
        bottomSheetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            FrameLayout bottomSheet = (FrameLayout) d.findViewById(R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet)
                    .setState(BottomSheetBehavior.STATE_EXPANDED);
        });
        userApiCall = new UserApiCall(context);

        sheetDilogBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottom_sheet_user_profile, null, false);
        bottomSheetDialog.setContentView(sheetDilogBinding.getRoot());
    }

    private void loadFrame(String framePath, SVGAImageView svgaImageView) {
        if (framePath.endsWith(".svga")) {
            try {
                SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                String fullUrl = framePath.startsWith("http") ? framePath : com.app.eveninglive.retrofit.Const.IMAGE_URL + framePath;
                parser.decodeFromURL(new URL(fullUrl), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                            svgaImageView.setImageDrawable(drawable);
                            svgaImageView.startAnimation();
                        });
                    }
                    @Override
                    public void onError() {}
                }, null);
            } catch (MalformedURLException e) {
                e.printStackTrace();
            }
        } else {
            String fullUrl = framePath.startsWith("http") ? framePath : "https://admin.cutelive.site/" + framePath;
            Glide.with(context).load(fullUrl).into(svgaImageView);
        }
    }

    public OnUserTapListner getOnUserTapListner() {
        return onUserTapListner;
    }

    public void setOnUserTapListner(OnUserTapListner onUserTapListner) {
        this.onUserTapListner = onUserTapListner;
    }

    public void show(boolean isHost, GuestProfileRoot.User userDummy, String liveStreamingId, boolean isWatchAudioActivity) {

        // Guard: userDummy must not be null
        if (userDummy == null) return;
        if (sessionManager == null || sessionManager.getUser() == null) return;

        // Reset and set tag early to prevent bleeding
        final String currentProfileId = userDummy.getUserId();
        sheetDilogBinding.tagsContainer.setTag(currentProfileId);
        
        sheetDilogBinding.avatarBadge.setImageDrawable(null);
        sheetDilogBinding.avatarBadge.stopAnimation();
        sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
        sheetDilogBinding.avatarBorder.setImageDrawable(null);
        sheetDilogBinding.avatarBorder.stopAnimation();
        sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
        sheetDilogBinding.avatarFrame.setImageDrawable(null);
        sheetDilogBinding.avatarFrame.stopAnimation();
        sheetDilogBinding.avatarFrame.setVisibility(View.GONE);
        sheetDilogBinding.ivOwnerTag.setImageDrawable(null);
        sheetDilogBinding.ivOwnerTag.stopAnimation();
        sheetDilogBinding.ivOwnerTag.setVisibility(View.GONE);
        sheetDilogBinding.tagsContainer.removeAllViews();

        if (isWatchAudioActivity || sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getUserId())) {
            sheetDilogBinding.btnBlock.setVisibility(View.GONE);
        } else {
            sheetDilogBinding.btnBlock.setVisibility(View.VISIBLE);
        }

        Glide.with(context).load(R.drawable.dummy_user)
                .apply(MainApplication.requestOptions)
                .circleCrop().into(sheetDilogBinding.imgUser);
        sheetDilogBinding.btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        sheetDilogBinding.ivGuestProfile.setOnClickListener(v -> {
            context.startActivity(new Intent(context, GuestActivity.class).putExtra(Const.USERID, userDummy.getUserId()));
        });
        if (isHost) {
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
            Log.d("TAG", "show: is host " + isHost);
        } else {
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
            Log.d("TAG", "show: not host " + isHost);
        }
        if (sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getUserId())) {
            sheetDilogBinding.btnMessage.setVisibility(View.GONE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.GONE);
            sheetDilogBinding.lytButtons.setVisibility(View.GONE);
        } else {
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
        }
        
        loadTags(userDummy.getUserId());

        Glide.with(context).load(userDummy.getImage()).apply(MainApplication.requestOptions).circleCrop().into(sheetDilogBinding.imgUser);
        String name = userDummy.getName();
        if (name == null || name.isEmpty() || name.equals("null")) {
            name = userDummy.getUsername();
            if (name == null || name.isEmpty() || name.equals("null")) {
                name = "User";
            }
        }
        sheetDilogBinding.tvName.setText(name);

        // Set height based on VIP plan
        boolean hasVip = (userDummy.isIsVIP() || userDummy.isSvip());
        ViewGroup.LayoutParams params = sheetDilogBinding.bottomSheetBg.getLayoutParams();
        if (hasVip) {
            params.height = (int) (450 * context.getResources().getDisplayMetrics().density);
        } else {
            params.height = (int) (400 * context.getResources().getDisplayMetrics().density);
        }
        sheetDilogBinding.bottomSheetBg.setLayoutParams(params);

        // ivOwnerTag must only be shown via API (loadTags) when admin assigns an SVGA tag.
        // No local default — always hide here.
        sheetDilogBinding.ivOwnerTag.setVisibility(View.GONE);
        
        // Set and Show User ID
        if (userDummy.getUniqueId() != null && !userDummy.getUniqueId().isEmpty()) {
            sheetDilogBinding.tvUserId.setText("ID : " + userDummy.getUniqueId());
            sheetDilogBinding.tvUserId.setVisibility(View.VISIBLE);
        } else {
            sheetDilogBinding.tvUserId.setText(userDummy.getUsername());
            sheetDilogBinding.tvUserId.setVisibility(View.VISIBLE);
        }

        if (isHost) {
            sheetDilogBinding.ivHostWheat.setVisibility(View.VISIBLE);
        } else {
            sheetDilogBinding.ivHostWheat.setVisibility(View.GONE);
        }

        sheetDilogBinding.tvAge.setText(String.valueOf(userDummy.getAge()));
        sheetDilogBinding.tvCountry.setText(userDummy.getCountry() != null ? userDummy.getCountry() : "");
        sheetDilogBinding.tvPosts.setText(String.valueOf(userDummy.getPost()));
        sheetDilogBinding.tvFollowrs.setText(String.valueOf(userDummy.getFollowers()));
        sheetDilogBinding.tvVideos.setText(String.valueOf(userDummy.getVideo()));

        // Open followers list when followers section is tapped
        sheetDilogBinding.lytFollowrs.setOnClickListener(v -> {

            Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show();

            bottomSheetDialog.dismiss();

            Intent intent = new Intent(context, FollowrsListActivity.class);
            intent.putExtra(Const.TYPE, 2);
            intent.putExtra(Const.USERID, userDummy.getUserId());
            context.startActivity(intent);
        });
        SVipPlanRoot.SVipPlanItem svipItem = userDummy.getSvipItem();
        if (svipItem == null && userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty()) {
            List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
            for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
                if (plan.getId() != null && plan.getId().equals(userDummy.getActiveSvipId())) {
                    svipItem = plan;
                    break;
                }
            }
        }

        if (svipItem != null) {
            boolean isPurchase = (svipItem.getisPurchase() != null && svipItem.getisPurchase()) || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty());
            boolean isSelected = (svipItem.getisSelected() != null && svipItem.getisSelected()) || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty());

            if (hasVip) {
                sheetDilogBinding.ivBg.setVisibility(View.VISIBLE);
                if (svipItem != null && svipItem.getprofileCard() != null && !svipItem.getprofileCard().isEmpty()) {
                    Glide.with(context).load(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getprofileCard()).into(sheetDilogBinding.ivBg);
                } else {
                    sheetDilogBinding.ivBg.setBackgroundColor(
                            ContextCompat.getColor(context, R.color.cardview_light_background)
                    );
                }
                
                if (isPurchase && isSelected) {
                    sheetDilogBinding.bottomSheetBg.setBackground(null); // Transparent container for overlay
                } else {
                    sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                            ContextCompat.getColor(context, R.color.white)
                    );
                }
            } else {
                sheetDilogBinding.ivBg.setVisibility(View.GONE);
                sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.white)
                );
            }

            if (isPurchase && isSelected) {
                try {
                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                    parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getBadge()), new SVGAParser.ParseCompletion() {
                        @Override
                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                            new Handler(Looper.getMainLooper()).post(() -> {
                                if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                    sheetDilogBinding.avatarBadge.setImageDrawable(drawable);
                                    sheetDilogBinding.avatarBadge.startAnimation();
                                    sheetDilogBinding.avatarBadge.setVisibility(View.VISIBLE);
                                }
                            });
                        }
                        @Override
                        public void onError() {}
                    }, null);
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                }
                try {
                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                    parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getborderFinal()), new SVGAParser.ParseCompletion() {
                        @Override
                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                            new Handler(Looper.getMainLooper()).post(() -> {
                                if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                    sheetDilogBinding.avatarBorder.setImageDrawable(drawable);
                                    sheetDilogBinding.avatarBorder.startAnimation();
                                    sheetDilogBinding.avatarBorder.setVisibility(View.VISIBLE);
                                }
                            });
                        }
                        @Override
                        public void onError() {}
                    }, null);
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                }
                try {
                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                    parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getFrame()), new SVGAParser.ParseCompletion() {
                        @Override
                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                            new Handler(Looper.getMainLooper()).post(() -> {
                                if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                    sheetDilogBinding.avatarFrame.setImageDrawable(drawable);
                                    sheetDilogBinding.avatarFrame.startAnimation();
                                }
                            });
                        }
                        @Override
                        public void onError() {}
                    }, null);
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                }
            } else {
                sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
                sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
                if (userDummy.getAvatarFrameImage() != null && !userDummy.getAvatarFrameImage().isEmpty()) {
                    loadFrame(userDummy.getAvatarFrameImage(), sheetDilogBinding.avatarFrame);
                }
            }
        } else {
            // No SVIP: ensure default background and frame
            if (hasVip) {
                sheetDilogBinding.ivBg.setVisibility(View.VISIBLE);
                sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.white)
                );
            } else {
                sheetDilogBinding.ivBg.setVisibility(View.GONE);
                sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.white)
                );
            }
            sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
            sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
            if (userDummy.getAvatarFrameImage() != null && !userDummy.getAvatarFrameImage().isEmpty()) {
                loadFrame(userDummy.getAvatarFrameImage(), sheetDilogBinding.avatarFrame);
            }
        }
        if (userDummy.getLevel() != null) {
            sheetDilogBinding.tvLevel.setVisibility(View.GONE);
            Glide.with(context)
                    .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + userDummy.getLevel().getImage())
                    .apply(MainApplication.requestOptions)
                    .into(sheetDilogBinding.avatarFrameLevel);
            sheetDilogBinding.avatarFrameLevel.setVisibility(View.VISIBLE);
        } else {
            sheetDilogBinding.tvLevel.setVisibility(View.GONE);
            sheetDilogBinding.avatarFrameLevel.setVisibility(View.GONE);
        }

        updateFollowUI(userDummy.isFollow());
        sheetDilogBinding.lytFollowUnfollowTop.setOnClickListener(v -> handleFollowClick(userDummy, liveStreamingId));
        sheetDilogBinding.lytFollowUnfollow.setOnClickListener(v -> handleFollowClick(userDummy, liveStreamingId));

//        if (userDummy.isHost()) {
//
//            sheetDilogBinding.layType.setVisibility(View.VISIBLE);
//
//            String imageUrl = "https://admin.cutelive.site/storage/mic.jpeg";
//
//            // Text hide kar do
//            sheetDilogBinding.tvType.setVisibility(View.GONE);
//
//            // ImageView me image load karo
//            Glide.with(context)
//                    .load(imageUrl)
//                    .placeholder(R.drawable.ic_user_place)  // optional
//                    .error(R.drawable.ic_user_place)        // optional
//                    .into(sheetDilogBinding.ivType);
//
//        } else if (userDummy.isAgency()) {
//
//            sheetDilogBinding.layType.setVisibility(View.VISIBLE);
//
//            sheetDilogBinding.tvType.setVisibility(View.VISIBLE);
//            sheetDilogBinding.tvType.setText("Agency");
//            sheetDilogBinding.ivType.setImageResource(R.drawable.ic_agency);
//
//        } else {
//            sheetDilogBinding.layType.setVisibility(View.GONE);
//        }

//        if (userDummy.isVIP() || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty())) {
//            sheetDilogBinding.layVIPType.setVisibility(View.VISIBLE);
//            sheetDilogBinding.ivVIPType.setImageResource(R.drawable.crown);
//            // Update VIP tag text with the SVIP plan name if available
//            SVipPlanRoot.SVipPlanItem vipPlan = userDummy.getSvipItem();
//            if (vipPlan == null && userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty()) {
//                List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
//                if (allPlans != null) {
//                    for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
//                        if (plan.getId() != null && plan.getId().equals(userDummy.getActiveSvipId())) {
//                            vipPlan = plan;
//                            break;
//                        }
//                    }
//                }
//            }
//            if (vipPlan != null && vipPlan.getName() != null && !vipPlan.getName().isEmpty()) {
//                sheetDilogBinding.tvVIPType.setText(vipPlan.getName());
//                if (vipPlan.getBadge() != null && !vipPlan.getBadge().isEmpty()) {
//                    sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.VISIBLE);
//                    Glide.with(context)
//                            .load("https://admin.cutelive.site/" + vipPlan.getBadge())
//                            .into(sheetDilogBinding.ivSvipBadgeSheet);
//                } else {
//                    sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//                }
//            } else {
//                sheetDilogBinding.tvVIPType.setText("VIP");
//                sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//            }
//        } else {
//            sheetDilogBinding.layVIPType.setVisibility(View.GONE);
//            sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//        }

        // Agency Tag
        if (userDummy.isAgency()) {
            sheetDilogBinding.layType.setVisibility(View.VISIBLE);
            sheetDilogBinding.ivType.setImageResource(R.drawable.ic_agency);
            sheetDilogBinding.tvType.setText("Agency");
        } else {
            sheetDilogBinding.layType.setVisibility(View.GONE);
        }


        // VIP Tag
        if (userDummy.isIsVIP() || userDummy.isSvip()) {
            sheetDilogBinding.layVIPType.setVisibility(View.VISIBLE);
            sheetDilogBinding.tvVIPType.setText("VIP");
        } else {
            sheetDilogBinding.layVIPType.setVisibility(View.GONE);
        }

        sheetDilogBinding.lytFollowUnfollowTop.setVisibility(sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getUserId()) ? View.GONE : View.VISIBLE);
        sheetDilogBinding.btnMessage.setOnClickListener(view -> {
            context.startActivity(new Intent(context, ChatActivity.class).putExtra(Const.USER, new Gson().toJson(userDummy)));
        });
        sheetDilogBinding.btnBlock.setOnClickListener(v -> {
            if (onUserTapListner != null) onUserTapListner.onBlockClick(userDummy);
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    public void showHost(boolean isHost, UserRoot.User userDummy, String liveStreamingId, boolean isWatchAudioActivity) {
        if (userDummy == null) return;
        
        // Reset and set tag early
        final String currentProfileId = String.valueOf(userDummy.getId());
        sheetDilogBinding.tagsContainer.setTag(currentProfileId);
        
        sheetDilogBinding.avatarBadge.setImageDrawable(null);
        sheetDilogBinding.avatarBadge.stopAnimation();
        sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
        sheetDilogBinding.avatarBorder.setImageDrawable(null);
        sheetDilogBinding.avatarBorder.stopAnimation();
        sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
        sheetDilogBinding.avatarFrame.setImageDrawable(null);
        sheetDilogBinding.avatarFrame.stopAnimation();
        sheetDilogBinding.avatarFrame.setVisibility(View.GONE);
        sheetDilogBinding.ivOwnerTag.setImageDrawable(null);
        sheetDilogBinding.ivOwnerTag.stopAnimation();
        sheetDilogBinding.ivOwnerTag.setVisibility(View.GONE);
        sheetDilogBinding.tagsContainer.removeAllViews();

        sheetDilogBinding.btnBlock.setVisibility(View.GONE);
//        if (isWatchAudioActivity || sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getUserId())) {
//            sheetDilogBinding.btnBlock.setVisibility(View.GONE);
//        }else {
//            sheetDilogBinding.btnBlock.setVisibility(View.VISIBLE);
//        }

        Glide.with(context).load(R.drawable.dummy_user)
                .apply(MainApplication.requestOptions)
                .circleCrop().into(sheetDilogBinding.imgUser);
        sheetDilogBinding.btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        sheetDilogBinding.ivGuestProfile.setOnClickListener(v -> {
            context.startActivity(new Intent(context, GuestActivity.class).putExtra(Const.USERID, String.valueOf(userDummy.getId())));
        });
        if (isHost) {
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
            Log.d("TAG", "show: is host" + isHost);
        } else {
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
            Log.d("TAG", "show: is host" + isHost);
        }
        sheetDilogBinding.btnMessage.setVisibility(View.GONE);
        if (sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getId())) {
            sheetDilogBinding.btnMessage.setVisibility(View.GONE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.GONE);
            sheetDilogBinding.lytButtons.setVisibility(View.GONE);
        } else {
            sheetDilogBinding.btnMessage.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytFollowUnfollow.setVisibility(View.VISIBLE);
            sheetDilogBinding.lytButtons.setVisibility(View.VISIBLE);
        }
        
        loadTags(String.valueOf(userDummy.getId()));

        if (userDummy != null) {
            Glide.with(context).load(userDummy.getImage()).apply(MainApplication.requestOptions).circleCrop().into(sheetDilogBinding.imgUser);
            if (userDummy.getUniqueId() != null && !userDummy.getUniqueId().isEmpty()) {
                sheetDilogBinding.tvUserId.setText("ID : " + userDummy.getUniqueId());
                sheetDilogBinding.tvUserId.setVisibility(View.VISIBLE);
            } else {
                sheetDilogBinding.tvUserId.setText(userDummy.getUsername());
                sheetDilogBinding.tvUserId.setVisibility(View.VISIBLE);
            }
            sheetDilogBinding.tvName.setText(userDummy.getName());

            // Set height based on VIP plan for host
            boolean hasVipHost = (userDummy.isIsVIP() || userDummy.isSvip());
            ViewGroup.LayoutParams paramsHost = sheetDilogBinding.bottomSheetBg.getLayoutParams();
            if (hasVipHost) {
                paramsHost.height = (int) (450 * context.getResources().getDisplayMetrics().density);
            } else {
                paramsHost.height = (int) (400 * context.getResources().getDisplayMetrics().density);
            }
            sheetDilogBinding.bottomSheetBg.setLayoutParams(paramsHost);
            sheetDilogBinding.tvAge.setText(String.valueOf(userDummy.getAge()));
            sheetDilogBinding.tvCountry.setText(userDummy.getCountry());

            // Tags for Host
            if (userDummy.isAgency()) {
                sheetDilogBinding.layType.setVisibility(View.VISIBLE);
                sheetDilogBinding.ivType.setImageResource(R.drawable.ic_agency);
                sheetDilogBinding.tvType.setText("Agency");
            } else {
                sheetDilogBinding.layType.setVisibility(View.GONE);
            }



            if (userDummy.isIsVIP() || userDummy.isSvip()) {
                sheetDilogBinding.layVIPType.setVisibility(View.VISIBLE);
                sheetDilogBinding.tvVIPType.setText("VIP");
            } else {
                sheetDilogBinding.layVIPType.setVisibility(View.GONE);
            }
//            sheetDilogBinding.tvLevel.setText(userDummy.getLevel().getName());
            sheetDilogBinding.tvPosts.setText(String.valueOf(userDummy.getPost()));
            sheetDilogBinding.tvFollowrs.setText(String.valueOf(userDummy.getFollowers()));
            sheetDilogBinding.tvVideos.setText(String.valueOf(userDummy.getVideo()));
            sheetDilogBinding.lytFollowrs.setOnClickListener(v -> {
                Intent intent = new Intent(context, FollowrsListActivity.class);
                intent.putExtra(Const.TYPE, 2);
                intent.putExtra(Const.USERID, String.valueOf(userDummy.getId()));
                context.startActivity(intent);

                bottomSheetDialog.dismiss();
            });


            SVipPlanRoot.SVipPlanItem svipItemHost = userDummy.getSvipItem();
            if (svipItemHost == null && userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty()) {
                List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
                for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
                    if (plan.getId() != null && plan.getId().equals(userDummy.getActiveSvipId())) {
                        svipItemHost = plan;
                      //  Toast.makeText(context, "SVIP Resolved by ID: " + plan.getName(), Toast.LENGTH_SHORT).show();
                        break;
                    }
                }
            }

            if (svipItemHost != null) {
                boolean isPurchase = (svipItemHost.getisPurchase() != null && svipItemHost.getisPurchase()) || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty());
                boolean isSelected = (svipItemHost.getisSelected() != null && svipItemHost.getisSelected()) || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty());
                //Toast.makeText(context, "SVIP Host: " + isPurchase + ", Selected: " + isSelected, Toast.LENGTH_SHORT).show();

                if (isPurchase && isSelected) {
                    if (svipItemHost.getprofileCard() != null && !svipItemHost.getprofileCard().isEmpty()) {
                        Glide.with(context).load(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItemHost.getprofileCard()).into(sheetDilogBinding.ivBg);
                        sheetDilogBinding.ivBg.setVisibility(View.VISIBLE);
                        sheetDilogBinding.bottomSheetBg.setBackground(null); // Remove default background
                    } else {
                        sheetDilogBinding.ivBg.setVisibility(View.GONE);
                        ContextCompat.getColor(context, R.color.cardview_light_background)
                        ;
                    }
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItemHost.getBadge()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        sheetDilogBinding.avatarBadge.setImageDrawable(drawable);
                                        sheetDilogBinding.avatarBadge.startAnimation();
                                        sheetDilogBinding.avatarBadge.setVisibility(View.VISIBLE);
                                    }
                                });
                            }

                            @Override
                            public void onError() {
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItemHost.getborderFinal()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        sheetDilogBinding.avatarBorder.setImageDrawable(drawable);
                                        sheetDilogBinding.avatarBorder.startAnimation();
                                        sheetDilogBinding.avatarBorder.setVisibility(View.VISIBLE);
                                    }
                                });
                            }

                            @Override
                            public void onError() {
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItemHost.getFrame()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (currentProfileId != null && currentProfileId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        sheetDilogBinding.avatarFrame.setImageDrawable(drawable);
                                        sheetDilogBinding.avatarFrame.startAnimation();
                                    }
                                });
                            }

                            @Override
                            public void onError() {
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    sheetDilogBinding.ivBg.setVisibility(View.GONE);
                    sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                            ContextCompat.getColor(context, R.color.white)
                    );
                    sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
                    sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
                    if (userDummy.getAvatarFrameImage() != null && !userDummy.getAvatarFrameImage().isEmpty()) {
                        try {
                            SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                            parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + userDummy.getAvatarFrameImage()), new SVGAParser.ParseCompletion() {
                                @Override
                                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                    sheetDilogBinding.avatarFrame.setImageDrawable(drawable);
                                    sheetDilogBinding.avatarFrame.startAnimation();
                                }

                                @Override
                                public void onError() {
                                }
                            }, null);
                        } catch (MalformedURLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            } else {
               // Toast.makeText(context, "Host No SVIP Plan! isVIP: " + userDummy.isIsVIP() + ", isSvip+: " + userDummy.isSvip() + ", ID: " + userDummy.getActiveSvipId(), Toast.LENGTH_SHORT).show();
                sheetDilogBinding.ivBg.setVisibility(View.GONE);
                sheetDilogBinding.bottomSheetBg.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.white)
                );
                sheetDilogBinding.avatarBadge.setVisibility(View.GONE);
                sheetDilogBinding.avatarBorder.setVisibility(View.GONE);
                if (userDummy.getAvatarFrameImage() != null && !userDummy.getAvatarFrameImage().isEmpty()) {
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + userDummy.getAvatarFrameImage()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                sheetDilogBinding.avatarFrame.setImageDrawable(drawable);
                                sheetDilogBinding.avatarFrame.startAnimation();
                            }

                            @Override
                            public void onError() {
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            if (userDummy.getLevel() != null) {
                Glide.with(context)
                        .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + userDummy.getLevel().getImage())
                        .apply(MainApplication.requestOptions)
                        .into(sheetDilogBinding.avatarFrameLevel);
                sheetDilogBinding.avatarFrameLevel.setVisibility(View.VISIBLE);
            }
        }


        updateFollowUI(userDummy.isFollow() == 1);
        sheetDilogBinding.lytFollowUnfollowTop.setOnClickListener(v -> handleFollowClickHost(userDummy, liveStreamingId));
        sheetDilogBinding.lytFollowUnfollow.setOnClickListener(v -> handleFollowClickHost(userDummy, liveStreamingId));

        if (userDummy.isHost()) {

            // Host hai → wheat icon show
            sheetDilogBinding.ivHostWheat.setVisibility(View.VISIBLE);

        } else {

            // Host nahi hai → hide
            sheetDilogBinding.ivHostWheat.setVisibility(View.GONE);
        }
//        // VIP Tag for host — show SVIP name if available
        SVipPlanRoot.SVipPlanItem svipItemForTag = userDummy.getSvipItem();
        if (svipItemForTag == null && userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty()) {
            List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
            if (allPlans != null) {
                for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
                    if (plan.getId() != null && plan.getId().equals(userDummy.getActiveSvipId())) {
                        svipItemForTag = plan;
                        break;
                    }
                }
            }
        }
//        if (svipItemForTag != null || (userDummy.getActiveSvipId() != null && !userDummy.getActiveSvipId().isEmpty())) {
//            sheetDilogBinding.layVIPType.setVisibility(View.VISIBLE);
//            sheetDilogBinding.ivVIPType.setImageResource(R.drawable.crown);
//            if (svipItemForTag != null && svipItemForTag.getName() != null && !svipItemForTag.getName().isEmpty()) {
//                sheetDilogBinding.tvVIPType.setText(svipItemForTag.getName());
//                if (svipItemForTag.getBadge() != null && !svipItemForTag.getBadge().isEmpty()) {
//                    sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.VISIBLE);
//                    Glide.with(context)
//                            .load("https://admin.cutelive.site/" + svipItemForTag.getBadge())
//                            .into(sheetDilogBinding.ivSvipBadgeSheet);
//                } else {
//                    sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//                }
//            } else {
//                sheetDilogBinding.tvVIPType.setText("VIP");
//                sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//            }
//        } else {
//            sheetDilogBinding.layVIPType.setVisibility(View.GONE);
//            sheetDilogBinding.ivSvipBadgeSheet.setVisibility(View.GONE);
//        }



        sheetDilogBinding.lytFollowUnfollowTop.setVisibility(sessionManager.getUser().getId().equalsIgnoreCase(userDummy.getId()) ? View.GONE : View.VISIBLE);
        sheetDilogBinding.btnMessage.setOnClickListener(view -> {
            context.startActivity(new Intent(context, ChatActivity.class).putExtra(Const.USER, new Gson().toJson(userDummy)));
        });
        bottomSheetDialog.show();
    }


    private void updateFollowUI(boolean isFollow) {
        if (isFollow) {
            // Unfollow state (since they are already following)
            sheetDilogBinding.tvFollowStatus.setText(R.string.unfollow);
            sheetDilogBinding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.yellow));
            
            sheetDilogBinding.tvFollowStatusTop.setText(R.string.unfollow);
            sheetDilogBinding.lytFollowUnfollowTop.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.yellow));
            sheetDilogBinding.ivFollowIconTop.setImageResource(R.drawable.minus);
        } else {
            // Follow state
            sheetDilogBinding.tvFollowStatus.setText(R.string.follow);
            sheetDilogBinding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.green));
            
            sheetDilogBinding.tvFollowStatusTop.setText(R.string.follow);
            sheetDilogBinding.lytFollowUnfollowTop.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.green));
            sheetDilogBinding.ivFollowIconTop.setImageResource(R.drawable.plus);
        }
        sheetDilogBinding.pdFollow.setVisibility(View.GONE);
        sheetDilogBinding.pdFollowTop.setVisibility(View.GONE);
        sheetDilogBinding.tvFollowStatus.setVisibility(View.VISIBLE);
        sheetDilogBinding.tvFollowStatusTop.setVisibility(View.VISIBLE);
        sheetDilogBinding.ivFollowIconTop.setVisibility(View.VISIBLE);
    }

    private void handleFollowClick(GuestProfileRoot.User userDummy, String liveStreamingId) {
        sheetDilogBinding.lytFollowUnfollow.setEnabled(false);
        sheetDilogBinding.lytFollowUnfollowTop.setEnabled(false);
        sheetDilogBinding.pdFollow.setVisibility(View.VISIBLE);
        sheetDilogBinding.pdFollowTop.setVisibility(View.VISIBLE);
        sheetDilogBinding.tvFollowStatus.setVisibility(View.INVISIBLE);
        sheetDilogBinding.tvFollowStatusTop.setVisibility(View.INVISIBLE);
        sheetDilogBinding.ivFollowIconTop.setVisibility(View.INVISIBLE);

        userApiCall.followUnfollowUser(!userDummy.isFollow(), userDummy.getUserId(), liveStreamingId, new UserApiCall.OnFollowUnfollowListner() {
            @Override
            public void onFollowSuccess() {
                userDummy.setFollow(true);
                updateFollowUI(true);
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
                if (onUserTapListner != null) onUserTapListner.onFollowStatusChanged(true);
            }

            @Override
            public void onUnfollowSuccess() {
                userDummy.setFollow(false);
                updateFollowUI(false) ;
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
                if (onUserTapListner != null) onUserTapListner.onFollowStatusChanged(false);
            }

            @Override
            public void onFail() {
                updateFollowUI(userDummy.isFollow());
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
            }
        });
    }

    private void handleFollowClickHost(UserRoot.User userDummy, String liveStreamingId) {
        sheetDilogBinding.lytFollowUnfollow.setEnabled(false);
        sheetDilogBinding.lytFollowUnfollowTop.setEnabled(false);
        sheetDilogBinding.pdFollow.setVisibility(View.VISIBLE);
        sheetDilogBinding.pdFollowTop.setVisibility(View.VISIBLE);
        sheetDilogBinding.tvFollowStatus.setVisibility(View.INVISIBLE);
        sheetDilogBinding.tvFollowStatusTop.setVisibility(View.INVISIBLE);
        sheetDilogBinding.ivFollowIconTop.setVisibility(View.INVISIBLE);

        userApiCall.followUnfollowUser(!(userDummy.isFollow() == 1), String.valueOf(userDummy.getId()), liveStreamingId, new UserApiCall.OnFollowUnfollowListner() {
            @Override
            public void onFollowSuccess() {
                userDummy.setFollow(1);
                updateFollowUI(true);
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
                if (onUserTapListner != null) onUserTapListner.onFollowStatusChanged(true);
            }

            @Override
            public void onUnfollowSuccess() {
                userDummy.setFollow(0);
                updateFollowUI(false);
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
                if (onUserTapListner != null) onUserTapListner.onFollowStatusChanged(false);
            }

            @Override
            public void onFail() {
                updateFollowUI(userDummy.isFollow() == 1);
                sheetDilogBinding.lytFollowUnfollow.setEnabled(true);
                sheetDilogBinding.lytFollowUnfollowTop.setEnabled(true);
            }
        });
    }

    private void loadTags(String userId) {
        if (userId == null || userId.isEmpty()) return;
        
        sheetDilogBinding.tagsContainer.removeAllViews();
        sheetDilogBinding.layUserTags.setVisibility(View.GONE);
        sheetDilogBinding.ivOwnerTag.setVisibility(View.GONE);
        // Reset containers immediately to prevent old tags showing on new users
        sheetDilogBinding.tagsContainer.removeAllViews();
        sheetDilogBinding.ivOwnerTag.stopAnimation();
        sheetDilogBinding.ivOwnerTag.setImageDrawable(null);
        sheetDilogBinding.ivOwnerTag.setVisibility(View.GONE);
        sheetDilogBinding.tagsContainer.setTag(userId);

        userApiCall.getUserTags(userId, new UserApiCall.OnGuestUserApiListner() {
            @Override
            public void onTagsGetted(java.util.List<GuestProfileRoot.UploadTag> tags) {
                // Verify this response is still for the current user
                if (!userId.equals(sheetDilogBinding.tagsContainer.getTag())) return;

                if (tags != null && !tags.isEmpty()) {
                    sheetDilogBinding.layUserTags.setVisibility(View.VISIBLE);
                    sheetDilogBinding.tagsContainer.removeAllViews();
                    boolean ownerTagFound = false;

                    for (GuestProfileRoot.UploadTag tag : tags) {
                        if (tag == null) continue;
                        String type = tag.getType() != null ? tag.getType() : "";
                        String frame = tag.getFrame() != null ? tag.getFrame() : "";
                        String text = tag.getText() != null ? tag.getText() : "";
                        try {
                            if ("svga".equalsIgnoreCase(type) && !ownerTagFound) {
                                ownerTagFound = true;
                                try {
                                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                                    String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                    parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                                        @Override
                                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                            new Handler(Looper.getMainLooper()).post(() -> {
                                                // Verify this response is still for the current user ID
                                                if (userId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                                    sheetDilogBinding.ivOwnerTag.setImageDrawable(drawable);
                                                    sheetDilogBinding.ivOwnerTag.startAnimation();
                                                    sheetDilogBinding.ivOwnerTag.setVisibility(View.VISIBLE);
                                                }
                                            });
                                        }

                                        @Override
                                        public void onError() {}
                                    }, null);
                                } catch (MalformedURLException e) {
                                    e.printStackTrace();
                                }
                                continue; 
                            }

                            if ("text".equalsIgnoreCase(type)) {
                                TextView tv = new TextView(context);
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                lp.setMargins(8, 0, 8, 0);
                                tv.setLayoutParams(lp);
                                tv.setBackgroundResource(R.drawable.bg_5dp_radius);
                                tv.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FEAD2A")));
                                tv.setPadding(20, 10, 20, 10);
                                tv.setText(text);
                                tv.setTextColor(android.graphics.Color.WHITE);
                                tv.setTextSize(12);
                                sheetDilogBinding.tagsContainer.addView(tv);
                            } else if ("svga".equalsIgnoreCase(type)) {
                                SVGAImageView svgaView = new SVGAImageView(context);
                                int svgaSize = (int) (80 * context.getResources().getDisplayMetrics().density); 
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(svgaSize, svgaSize);
                                lp.setMargins(8, 0, 8, 0);
                                svgaView.setLayoutParams(lp);
                                svgaView.setLoops(0); 
                                try {
                                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                                    String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                    parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                                        @Override
                                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                            new Handler(Looper.getMainLooper()).post(() -> {
                                                // Verify this view is still intended for the current profile
                                                if (userId.equals(sheetDilogBinding.tagsContainer.getTag())) {
                                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                                    svgaView.setImageDrawable(drawable);
                                                    svgaView.startAnimation();
                                                }
                                            });
                                        }

                                        @Override
                                        public void onError() {}
                                    }, null);
                                } catch (MalformedURLException e) {
                                    e.printStackTrace();
                                }
                                sheetDilogBinding.tagsContainer.addView(svgaView);
                            } else {
                                ImageView iv = new ImageView(context);
                                int size = (int) (38 * context.getResources().getDisplayMetrics().density);
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size);
                                lp.setMargins(8, 0, 8, 0);
                                iv.setLayoutParams(lp);
                                iv.setAdjustViewBounds(true);
                                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                Glide.with(context).load(url).apply(MainApplication.requestOptions).into(iv);
                                sheetDilogBinding.tagsContainer.addView(iv);
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                } else {
                    sheetDilogBinding.layUserTags.setVisibility(View.GONE);
                }
            }

            @Override
            public void onUserGetted(GuestProfileRoot.User userWithTags) {
                if (userWithTags == null) return;
                onTagsGetted(userWithTags.getUploadTags());
            }

            @Override
            public void onFailure() {
                sheetDilogBinding.layUserTags.setVisibility(View.GONE);
            }
        });
    }

    public interface OnUserTapListner {
        void onBlockClick(GuestProfileRoot.User userDummy);
        void onFollowStatusChanged(boolean isFollow);
    }
}
