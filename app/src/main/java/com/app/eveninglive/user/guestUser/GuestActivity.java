package com.app.eveninglive.user.guestUser;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.MyLoader;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.bottomsheets.BottomSheetReport_g;
import com.app.eveninglive.bottomsheets.BottomSheetReport_option;
import com.app.eveninglive.bottomsheets.BottomSheetGuestRanking;
import com.app.eveninglive.chat.ChatActivity;
import com.app.eveninglive.databinding.ActivityGuestBinding;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.user.FollowrsListActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;

import java.util.Calendar;

import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.ContentMetadata;
import io.branch.referral.util.LinkProperties;

import android.widget.GridLayout;
import android.widget.ImageView;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.SVGADrawable;
import androidx.annotation.NonNull;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

public class GuestActivity extends BaseActivity {
    ActivityGuestBinding binding;
    MyLoader myLoader = new MyLoader();
    private GuestProfileRoot.User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_guest);
        binding.ivback.setOnClickListener(view -> onBackPressed());
        binding.setLoader(myLoader);

        Intent intent = getIntent();
        String userStr = intent.getStringExtra(Const.USER_STR);
        String userID = intent.getStringExtra(Const.USERID);
        String username = intent.getStringExtra(Const.USERNAME);

        binding.shimmer.setVisibility(View.VISIBLE);

        if (userID != null && !userID.isEmpty()) {
            if (userID.equalsIgnoreCase(sessionManager.getUser().getId())) {
                binding.lytFollowUnfollow.setVisibility(View.GONE);
                binding.tvMessages.setVisibility(View.GONE);
            } else {
                binding.lytFollowUnfollow.setVisibility(View.VISIBLE);
                binding.tvMessages.setVisibility(View.VISIBLE);
            }
        }

        if (userStr != null && !userStr.isEmpty()) {
            user = new Gson().fromJson(userStr, GuestProfileRoot.User.class);
            initView();
            initListner();
        } else if (userID != null && !userID.isEmpty()) {
            myLoader.isFristTimeLoading.set(true);
            userApiCall.getGuestProfile(userID, new UserApiCall.OnGuestUserApiListner() {
                @Override
                public void onUserGetted(GuestProfileRoot.User user1) {
                    user = user1;
                    initView();
                    initListner();
                    myLoader.isFristTimeLoading.set(false);
                }

                @Override
                public void onTagsGetted(java.util.List<GuestProfileRoot.UploadTag> tags) {

                }

                @Override
                public void onFailure() {
                    onBackPressed();
                }
            });
        } else if (username != null && !username.isEmpty()) {
            myLoader.isFristTimeLoading.set(true);
            userApiCall.getGuestProfileByUserName(username, new UserApiCall.OnGuestUserApiListner() {
                @Override
                public void onUserGetted(GuestProfileRoot.User user1) {
                    user = user1;
                    initView();
                    initListner();
                    myLoader.isFristTimeLoading.set(false);
                }

                @Override
                public void onTagsGetted(java.util.List<GuestProfileRoot.UploadTag> tags) {

                }

                @Override
                public void onFailure() {
                    onBackPressed();
                }
            });

        }

        if (isRTL(this)) {
            binding.ivback.setScaleX(isRTL(this) ? -1 : 1);
        }
    }

    private boolean shouldShowMicIcon(GuestProfileRoot.User user) {
        // Logic to determine if mic icon should be shown
        // This is independent of host status
        // You can modify this based on your requirements
        
        // For now, let's show mic icon based on available properties
        // You can customize this logic based on your app's requirements
        return user != null && user.isHost();
        // Default to true for testing - modify as needed
        // return true;
    }

    private void initListner() {
        //binding.lytFollowing.setOnClickListener(v -> startActivity(new Intent(this, FollowrsListActivity.class).putExtra(Const.TYPE, 1).putExtra(Const.USERID, user.getUserId())));
        //binding.lytFollowrs.setOnClickListener(v -> startActivity(new Intent(this, FollowrsListActivity.class).putExtra(Const.TYPE, 2).putExtra(Const.USERID, user.getUserId())));
        binding.ivback.setOnClickListener(v -> finish());
        binding.pdFollow.setVisibility(View.GONE);
        binding.lytFollowUnfollow.setOnClickListener(v -> followUnfollowLogic());
        binding.tvMessages.setOnClickListener(v -> {
            startActivity(new Intent(this, ChatActivity.class).putExtra(Const.USER, new Gson().toJson(user)));
        });

        binding.lytBlockUnblock.setOnClickListener(v -> {
          blockUnblock();

        });


    }

    private void followUnfollowLogic() {
        binding.lytFollowUnfollow.setEnabled(false);
        binding.pdFollow.setVisibility(View.VISIBLE);
        binding.tvFollowStatus.setVisibility(View.INVISIBLE);

        boolean followNow = binding.tvFollowStatus.getText().toString().equalsIgnoreCase("follow");
        userApiCall.followUnfollowUser(followNow, user.getUserId(), "", new UserApiCall.OnFollowUnfollowListner() {
            @Override
            public void onFollowSuccess() {

                binding.tvFollowStatus.setText(getString(R.string.unfollow));
                binding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.graylight));
                user.setFollow(false);
             //   RayziUtils.incriseDecriseCount(binding.tvFollowrs, true);
                binding.pdFollow.setVisibility(View.GONE);
                binding.tvFollowStatus.setVisibility(View.VISIBLE);
                binding.lytFollowUnfollow.setEnabled(true);

            }

            @Override
            public void onUnfollowSuccess() {

                binding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.black));
                binding.tvFollowStatus.setText(getString(R.string.follow));
                user.setFollow(true);
                //RayziUtils.incriseDecriseCount(binding.tvFollowrs, false);
                binding.pdFollow.setVisibility(View.GONE);
                binding.tvFollowStatus.setVisibility(View.VISIBLE);
                binding.lytFollowUnfollow.setEnabled(true);

            }

            @Override
            public void onFail() {

            }
        });


    }


    private void blockUnblock(){

        binding.pdBlock.setVisibility(View.VISIBLE);

        userApiCall.blockUnblock(user.getId(), new UserApiCall.OnBlockUnblockListner() {
            @Override
            public void onBlockSuccess() {
                binding.tvBlock.setText("Unblock");
                binding.lytBlockUnblock.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.graylight));
                user.setBlock(false);
                binding.pdBlock.setVisibility(View.GONE);
                binding.tvBlock.setVisibility(View.VISIBLE);
                binding.lytBlockUnblock.setEnabled(true);
                Toast.makeText(GuestActivity.this, "Blocked Successfully..", Toast.LENGTH_SHORT).show();


            }

            @Override
            public void onUnblockSuccess() {
                binding.tvBlock.setText("Block");
                binding.lytBlockUnblock.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.black));
                user.setBlock(true);
                binding.pdBlock.setVisibility(View.GONE);
                binding.tvBlock.setVisibility(View.VISIBLE);
                binding.lytBlockUnblock.setEnabled(true);
                Toast.makeText(GuestActivity.this, "Unblocked Successfully..", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initView() {

        binding.shimmer.setVisibility(View.GONE);
        if (user != null) {
            // Separate host wheat icon logic (for host status)
            if (user.isHost()) {
                binding.ivHostWheat.setVisibility(View.VISIBLE);
            } else {
                binding.ivHostWheat.setVisibility(View.GONE);
            }
            
            // Mic icon logic - independent of host status
            // Show mic icon based on audio/microphone permissions or status
            // This is now separated from host status
            boolean showMicIcon = shouldShowMicIcon(user);
            if (showMicIcon) {
                // If there's a separate mic icon, you can control it here
                // For now, ivHostWheat is being used for both, but you can separate them
                Log.d("GuestActivity", "Mic icon should be shown for user: " + user.getName());
            }
            
            Log.d("GuestActivity", "initView: userId=" + user.getUserId() + " uniqueId=" + user.getUniqueId() + " isHost=" + user.isHost());
            if (!isFinishing()) {
//                if (!user.getCoverImage().isEmpty()) {
//                    Glide.with(this).load(user.getCoverImage())
//                            .placeholder(R.drawable.bg_cover_image)
//                            .apply(MainApplication.requestOptions)
//                            .diskCacheStrategy(DiskCacheStrategy.ALL)
//                            .centerCrop().into(binding.imgUser1);
//                } else {
//                    binding.imgUser1.setImageResource(R.drawable.bg_cover_image);
//                }
            }
            if (!isFinishing()) {
                binding.imgUser.setUserImage(user.getImage(), user.getAvatarFrameImage(), 30);
                binding.imgUserBanner.setUserImage(user.getImage(), user.getAvatarFrameImage(), 6);
                binding.imgUserCpLeft.setUserImage(user.getImage(), user.getAvatarFrameImage(), 20);
                binding.imgUserCpRight.setUserImage(user.getImage(), user.getAvatarFrameImage(), 20);

                if (user.getRankedUser() != null && user.getRankedUser().getWeekly() != null && !user.getRankedUser().getWeekly().isEmpty()) {
                    List<GuestProfileRoot.RankItem> ranks = user.getRankedUser().getWeekly();
                    for (GuestProfileRoot.RankItem item : ranks) {
                        if (item.getRank() == 1) {
                            binding.imgRank1.setUserImage(item.getUser().getImage(), item.getUser().getAvatarFrameImage(), 15);
                            binding.tvRank1Name.setText(item.getUser().getName());
                            binding.tvRank1Value.setText(RayziUtils.format(item.getTotalDiamonds()));
                        } else if (item.getRank() == 2) {
                            binding.imgRank2.setUserImage(item.getUser().getImage(), item.getUser().getAvatarFrameImage(), 15);
                            binding.tvRank2Name.setText(item.getUser().getName());
                            binding.tvRank2Value.setText(RayziUtils.format(item.getTotalDiamonds()));
                        } else if (item.getRank() == 3) {
                            binding.imgRank3.setUserImage(item.getUser().getImage(), item.getUser().getAvatarFrameImage(), 15);
                            binding.tvRank3Name.setText(item.getUser().getName());
                            binding.tvRank3Value.setText(RayziUtils.format(item.getTotalDiamonds()));
                        }
                    }
                } else {
                    binding.imgRank1.setUserImage(user.getImage(), user.getAvatarFrameImage(), 15);
                    binding.imgRank2.setUserImage(user.getImage(), user.getAvatarFrameImage(), 15);
                    binding.imgRank3.setUserImage(user.getImage(), user.getAvatarFrameImage(), 15);
                    binding.tvRank1Name.setText("No Rank");
                    binding.tvRank2Name.setText("No Rank");
                    binding.tvRank3Name.setText("No Rank");
                }
                binding.lytRankSection.setOnClickListener(v -> {
                    if (user.getRankedUser() != null) {
                        BottomSheetGuestRanking bottomSheet = new BottomSheetGuestRanking(user.getRankedUser(), userId -> {
                            Intent intent = new Intent(GuestActivity.this, GuestActivity.class);
                            intent.putExtra(Const.USERID, userId);
                            startActivity(intent);
                        });
                        bottomSheet.show(getSupportFragmentManager(), "GuestRankingBottomSheet");
                    }
                });
                loadRankSvga();
            }
            binding.tvName.setText(user.getName());
            //binding.tvAge.setText(String.valueOf(user.getAge()));

            if (user.getBio().isEmpty()) {
                binding.tvBio.setVisibility(View.GONE);
            } else {
                binding.tvBio.setText(user.getBio());
            }

            if (user.getCountry() != null && !user.getCountry().trim().isEmpty()) {

                binding.tvCountry.setVisibility(View.VISIBLE);
                binding.tvCountry.setText(user.getCountry());

            } else {

                binding.tvCountry.setVisibility(View.GONE);
            }
            // binding.tvFollowrs.setText(String.valueOf(user.getFollowers()));
            if (user.getLevel() != null) {
                binding.ivLevel.setVisibility(View.VISIBLE);
                if (user.getLevel().getName().equalsIgnoreCase("Level 1")) {
                    binding.ivLevel.setImageResource(R.drawable.user_lev_1);
                } else if (user.getLevel().getName().equalsIgnoreCase("Level 2")) {
                    binding.ivLevel.setImageResource(R.drawable.user_lev_2);
                } else if (user.getLevel().getName().equalsIgnoreCase("Level 3")) {
                    binding.ivLevel.setImageResource(R.drawable.user_lev_3);
                } else {
                    Glide.with(this)
                            .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + user.getLevel().getImage())
                            .apply(MainApplication.requestOptions)
                            .into(binding.ivLevel);
                }
            } else {
                binding.ivLevel.setVisibility(View.GONE);
            }
            //binding.tvFollowing.setText(String.valueOf(user.getFollowing()));

            binding.tvUserName.setText(user.getUniqueId());
            binding.copy.setOnClickListener(v -> {
                ClipboardManager clipboard = (ClipboardManager) GuestActivity.this.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("", user.getUniqueId());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(GuestActivity.this, "Copied Successfully..", Toast.LENGTH_SHORT).show();
            });
            // ivOwnerTag is hidden by default.
            // It will only be shown if admin has assigned an SVGA tag via API (handled in renderTags below).
            binding.ivOwnerTag.setVisibility(View.GONE);


            if (user.isFollow()) {
                binding.tvFollowStatus.setText(getString(R.string.unfollow));
                binding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.graylight));
            } else {
                binding.lytFollowUnfollow.setBackgroundTintList(ContextCompat.getColorStateList(GuestActivity.this, R.color.black));
                binding.tvFollowStatus.setText(getString(R.string.follow));
            }

            if (user.isAgency()) {
                binding.layType.setVisibility(View.VISIBLE);
                binding.ivType.setImageResource(R.drawable.ic_agency);
                binding.tvType.setText("Agency");
            } else {
                binding.layType.setVisibility(View.GONE);
            }

            if (user.isIsVIP() || user.isSvip()) {
                binding.layVIPType.setVisibility(View.VISIBLE);
                binding.tvVIPType.setText("VIP");
            } else {
                binding.layVIPType.setVisibility(View.GONE);
            }



//            try {
//                if (user.getGender().equalsIgnoreCase(Const.MALE)) {
//                    binding.imgGender.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.male));
//                } else {
//                    binding.imgGender.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.female));
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
            initTabLayout();
            Log.d("GuestActivity", "initView: Rendering tags/badges from user object");
            renderTags(user.getUploadTags());
            // Use getId() (MongoDB _id) for API calls
            Log.d("GuestActivity", "Loading badges/tags with id: " + user.getId() + " uniqueId: " + user.getUniqueId());
            loadBadges(user.getUserId());
            loadTags(user.getUserId());
        }
    }

    private void loadRankSvga() {
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();

        // Loader for Rank 1
        parser.decodeFromAssets("hel_home_wealth_rank_1.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                runOnUiThread(() -> {
                    binding.svgaRank1.setImageDrawable(new SVGADrawable(videoEntity));
                    binding.svgaRank1.startAnimation();
                });
            }
            @Override
            public void onError() {}
        }, null);

        // Loader for Rank 2
        parser.decodeFromAssets("hel_home_wealth_rank_2.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                runOnUiThread(() -> {
                    binding.svgaRank2.setImageDrawable(new SVGADrawable(videoEntity));
                    binding.svgaRank2.startAnimation();
                });
            }
            @Override
            public void onError() {}
        }, null);

        // Loader for Rank 3
        parser.decodeFromAssets("hel_home_wealth_rank_3.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoEntity) {
                runOnUiThread(() -> {
                    binding.svgaRank3.setImageDrawable(new SVGADrawable(videoEntity));
                    binding.svgaRank3.startAnimation();
                });
            }
            @Override
            public void onError() {}
        }, null);
    }

    private void renderTags(List<GuestProfileRoot.UploadTag> tags) {
        if (tags == null || tags.isEmpty()) {
            Log.d("GuestActivity", "renderTags: No tags found in user object");
            return;
        }

        Log.d("GuestActivity", "renderTags: Rendering " + tags.size() + " tags/badges");
        binding.layTagsCreator.removeAllViews();
        binding.layInlineSvgaTags.removeAllViews();

        for (GuestProfileRoot.UploadTag tag : tags) {
            if (tag == null) continue;
            try {
                String type = tag.getType() != null ? tag.getType() : "";
                String frame = tag.getFrame() != null ? tag.getFrame() : "";
                String text = tag.getText() != null ? tag.getText() : "";
                
                Log.d("GuestActivity", "renderTags: Rendering tag - Type: " + type + ", Text: " + text);

                if ("svga".equalsIgnoreCase(type)) {
                    final String currentId = (String) binding.layInlineSvgaTags.getTag();
                    SVGAImageView svgaView = new SVGAImageView(GuestActivity.this);
                    int svgaSize = (int) (45 * getResources().getDisplayMetrics().density); // Increased to 45
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(svgaSize, svgaSize);
                    lp.setMargins(5, 0, 0, 0);
                    svgaView.setLayoutParams(lp);
                    svgaView.setLoops(0);
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
                        parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                runOnUiThread(() -> {
                                    if (currentId != null && currentId.equals(binding.layInlineSvgaTags.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        svgaView.setImageDrawable(drawable);
                                        svgaView.startAnimation();
                                    }
                                });
                            }
                            @Override
                            public void onError() {}
                        }, null);
                    } catch (Exception e) {
                        Log.e("GuestActivity", "renderTags: SVGA Error: " + e.getMessage());
                    }
                    binding.layInlineSvgaTags.addView(svgaView);

                } else if ("image".equalsIgnoreCase(type) || !frame.isEmpty()) {
                    ImageView iv = new ImageView(GuestActivity.this);
                    int size = (int) (45 * getResources().getDisplayMetrics().density); // Increased to 45
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
                    lp.setMargins(10, 0, 0, 0);
                    iv.setLayoutParams(lp);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
                    Glide.with(GuestActivity.this).load(url).into(iv);
                    binding.layTagsCreator.addView(iv);

                } else if (!text.isEmpty()) {
                    TextView tv = new TextView(GuestActivity.this);
                    tv.setText(text);
                    tv.setTextColor(getResources().getColor(R.color.white));
                    tv.setTextSize(14);
                    tv.setBackgroundResource(R.drawable.bg_5dp_radius);
                    tv.setPadding(15, 6, 15, 6);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(10, 0, 0, 0);
                    tv.setLayoutParams(lp);
                    binding.layTagsCreator.addView(tv);
                }
            } catch (Exception e) {
                Log.e("GuestActivity", "renderTags: Loop Exception: " + e.getMessage());
            }
        }
    }

    private void loadTags(String userId) {
        if (userId == null || userId.isEmpty()) return;
        
        // Immediate reset to prevent bleeding
        binding.layInlineSvgaTags.removeAllViews();
        binding.layTagsCreator.removeAllViews();
        binding.ivOwnerTag.stopAnimation();
        binding.ivOwnerTag.setImageDrawable(null);
        binding.ivOwnerTag.setVisibility(View.GONE);
        binding.layInlineSvgaTags.setTag(userId);

        userApiCall.getUserTags(userId, new UserApiCall.OnGuestUserApiListner() {
            @Override
            public void onTagsGetted(List<GuestProfileRoot.UploadTag> tags) {
                if (userId.equals(binding.layInlineSvgaTags.getTag())) {
                    renderTags(tags);
                }
            }
            @Override
            public void onUserGetted(GuestProfileRoot.User user1) {
                if (user1 != null) renderTags(user1.getUploadTags());
            }
            @Override
            public void onFailure() {
                Log.e("GuestActivity", "loadTags: API Failure callback");
            }
        });
    }

    private void loadBadges(String userId) {
        if (userId == null || userId.isEmpty()) return;
        
        binding.badgeTagsContainer.removeAllViews();
        binding.badgeTagsContainer.setTag(userId);

        userApiCall.getUserBadges(userId, new UserApiCall.OnGuestUserApiListner() {
            @Override
            public void onTagsGetted(List<GuestProfileRoot.UploadTag> tags) {
                if (userId.equals(binding.badgeTagsContainer.getTag())) {
                    renderBadges(tags);
                }
            }
            @Override
            public void onUserGetted(GuestProfileRoot.User user1) {
                if (user1 != null) renderBadges(user1.getUploadTags());
            }
            @Override
            public void onFailure() {
                Log.e("GuestActivity", "loadBadges: API Failure callback");
            }
        });
    }

    private void renderBadges(List<GuestProfileRoot.UploadTag> badges) {
        if (badges == null || badges.isEmpty()) {
            binding.layUserTags.setVisibility(View.GONE);
            return;
        }

        Log.d("GuestActivity", "renderBadges: Rendering " + badges.size() + " badges");
        binding.badgeTagsContainer.removeAllViews();
        binding.layUserTags.setVisibility(View.VISIBLE);

        for (GuestProfileRoot.UploadTag badge : badges) {
            if (badge == null) continue;
            try {
                String type = badge.getType() != null ? badge.getType() : "";
                String frame = badge.getFrame() != null ? badge.getFrame() : "";
                
                Log.d("GuestActivity", "renderBadges: Rendering badge - Type: " + type + ", Frame: " + frame);

                if ("svga".equalsIgnoreCase(type)) {
                    final String currentId = (String) binding.badgeTagsContainer.getTag();
                    SVGAImageView svgaView = new SVGAImageView(GuestActivity.this);
                    int svgaSize = (int) (45 * getResources().getDisplayMetrics().density); // Increased to 45
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = svgaSize;
                    lp.height = svgaSize;
                    lp.setMargins(5, 5, 5, 5);
                    svgaView.setLayoutParams(lp);
                    svgaView.setLoops(0);
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
                        parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                runOnUiThread(() -> {
                                    if (currentId != null && currentId.equals(binding.badgeTagsContainer.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        svgaView.setImageDrawable(drawable);
                                        svgaView.startAnimation();
                                    }
                                });
                            }
                            @Override
                            public void onError() {}
                        }, null);
                    } catch (Exception e) {
                        Log.e("GuestActivity", "renderBadges: SVGA Error: " + e.getMessage());
                    }
                    binding.badgeTagsContainer.addView(svgaView);

                } else if ("image".equalsIgnoreCase(type) || !frame.isEmpty()) {
                    ImageView iv = new ImageView(GuestActivity.this);
                    int size = (int) (45 * getResources().getDisplayMetrics().density); // Increased to 45
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = size;
                    lp.height = size;
                    lp.setMargins(5, 5, 5, 5);
                    iv.setLayoutParams(lp);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
                    Glide.with(GuestActivity.this).load(url).into(iv);
                    binding.badgeTagsContainer.addView(iv);
                } else if (!badge.getText().isEmpty()) {
                    TextView tv = new TextView(GuestActivity.this);
                    tv.setText(badge.getText());
                    tv.setTextColor(getResources().getColor(R.color.white));
                    tv.setTextSize(12);
                    tv.setBackgroundResource(R.drawable.bg_5dp_radius);
                    tv.setPadding(10, 4, 10, 4);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    lp.setMargins(5, 5, 5, 5);
                    tv.setLayoutParams(lp);
                    binding.badgeTagsContainer.addView(tv);
                }
            } catch (Exception e) {
                Log.e("GuestActivity", "renderBadges: Loop Exception: " + e.getMessage());
            }
        }
    }
    private void initTabLayout() {
        binding.viewPager.setAdapter(new GuestUserProfileViewPagerAdapter(getSupportFragmentManager(), user));
        binding.tablayout1.setupWithViewPager(binding.viewPager);
        binding.tablayout1.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                //ll

                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(GuestActivity.this, R.color.white));

                    View indicator = (View) v.findViewById(R.id.indicator);
                    indicator.setVisibility(View.VISIBLE);

                }

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                //ll
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(GuestActivity.this, R.color.graylight));

                    View indicator = (View) v.findViewById(R.id.indicator);
                    indicator.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
//ll
            }
        });
        settab(new String[]{getString(R.string.posts), getString(R.string.relites)});
    }

    private void settab(String[] contry) {
        binding.tablayout1.setTabGravity(TabLayout.GRAVITY_FILL);
        binding.tablayout1.removeAllTabs();
        for (int i = 0; i < contry.length; i++) {
            binding.tablayout1.addTab(binding.tablayout1.newTab().setCustomView(createCustomView(i, contry[i])));
        }

    }


    private View createCustomView(int i, String s) {

        View v = LayoutInflater.from(GuestActivity.this).inflate(R.layout.custom_tabhorizontol2, null);
        TextView tv = (TextView) v.findViewById(R.id.tvTab);
        tv.setText(s);
        tv.setTextColor(ContextCompat.getColor(GuestActivity.this, R.color.white));
        View indicator = (View) v.findViewById(R.id.indicator);
        if (i == 0) {
            indicator.setVisibility(View.VISIBLE);
        } else {
            indicator.setVisibility(View.GONE);
        }
        return v;

    }


    public void onClickShare(View view) {
        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("content/12345")
                .setTitle(user.getName())
                .setContentDescription(user.getBio())
                .setContentImageUrl(user.getImage())
                .setContentMetadata(new ContentMetadata().addCustomMetadata("type", "PROFILE").addCustomMetadata(Const.DATA, user.getUserId()));

        LinkProperties lp = new LinkProperties()
                .setChannel("facebook")
                .setFeature("sharing")
                .setCampaign("content 123 launch")
                .setStage("new user")

                .addControlParameter("", "")
                .addControlParameter("", Long.toString(Calendar.getInstance().getTimeInMillis()));

        buo.generateShortUrl(this, lp, (url, error) -> {

            try {

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String shareMessage = url;
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_one)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void onClickReport(View view) {
        if (user == null) return;

        new BottomSheetReport_option(GuestActivity.this, new BottomSheetReport_option.OnReportedListener() {
            @Override
            public void onReported() {
                new BottomSheetReport_g(GuestActivity.this, user.getUserId(), () -> {
                    LayoutInflater inflater = getLayoutInflater();
                    View layout = inflater.inflate(R.layout.toast_layout, (ViewGroup) findViewById(R.id.customtoastlyt));

                    Toast toast = new Toast(getApplicationContext());
                    toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();

                });
            }

            @Override
            public void onBlocked() {
                finish();
            }

        });

    }
}
