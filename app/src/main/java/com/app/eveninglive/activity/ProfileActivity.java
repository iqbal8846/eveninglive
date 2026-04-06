package com.app.eveninglive.activity;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ActivityProfile11Binding;
import com.app.eveninglive.databinding.ActivityReelsBinding;
import com.app.eveninglive.fragments.PostFragment;
import com.app.eveninglive.modelclass.BlockedUserListRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.posts.UploadPostActivity;
import com.app.eveninglive.reels.ReelsActivity;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.user.EditProfileActivity;
import com.app.eveninglive.user.FollowrsListActivity;
import com.app.eveninglive.user.FollowrsUsersAdapter;
import com.app.eveninglive.user.MyLevelListActivity;
import com.app.eveninglive.user.MyRecordsActivity;
import com.app.eveninglive.user.complain.ComplainListActivity;
import com.app.eveninglive.user.complain.CreateComplainActivity;
import com.app.eveninglive.user.freeCoins.FreeDimondsActivity;
import com.app.eveninglive.user.wallet.CoinSellerListActivity;
import com.app.eveninglive.user.wallet.MyWalletActivity;
import com.app.eveninglive.user.wallet.coinseller.SellerRechargeActivity;
import com.app.eveninglive.viewModel.ProfileViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.bumptech.glide.Glide;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import com.app.eveninglive.modelclass.GuestProfileRoot;

import kotlin.io.path.LinkFollowing;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends BaseActivity {
    ActivityProfile11Binding binding;
    SessionManager sessionManager;
    UserApiCall userApiCall;
    private UserRoot.User user;
    private ProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_profile_11);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new ProfileViewModel()).createFor()).get(ProfileViewModel.class);
        binding.setViewModel(viewModel);
    }

    @Override
    public void onResume() {
        super.onResume();
        getData();
    }

    private void getData() {
        sessionManager = new SessionManager(ProfileActivity.this);
        userApiCall = new UserApiCall(ProfileActivity.this);
        user = sessionManager.getUser();
        if (user == null) {
            Log.e("TAG", "getData: User is NULL in SessionManager");
            return;
        }
        Log.d("TAG", "getData: Fetching data for userId: " + user.getId());
        viewModel.isLoading.set(true);

        retrofit2.Call<BlockedUserListRoot> call = RetrofitBuilder.create().getBlockUser(user.getId());
        call.enqueue(new Callback<BlockedUserListRoot>() {

            @Override
            public void onResponse(retrofit2.Call<BlockedUserListRoot> call, Response<BlockedUserListRoot> response) {
                if (response.body() != null && response.isSuccessful()){
//                   binding.tvBlock.setText(String.valueOf(response.body().getTotal()));
                }
            }

            @Override
            public void onFailure(Call<BlockedUserListRoot> call, Throwable t) {

            }
        });


        userApiCall.getUser(new UserApiCall.OnUserApiListner() {
            @Override
            public void onUserGetted(UserRoot.User user) {
                Log.d("TAG", "onUserGetted: User data fetched successfully: " + user.getName());
                ProfileActivity.this.user = user;
                sessionManager.saveUser(user);
                initView();
                loadTags(user.getId());
                viewModel.isLoading.set(false);
            }

            @Override
            public void onUserStatusFailed(String message) {
                Log.e("TAG", "onUserStatusFailed: " + message);
              //  Toast.makeText(ProfileActivity.this, "Failed to load profile: " + message, Toast.LENGTH_LONG).show();
                viewModel.isLoading.set(false);
            }
        });



    }

    private void initListener() {
        binding.ivUserLvl.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, MyLevelListActivity.class)));
        binding.copy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) ProfileActivity.this.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("", user.getUniqueId());
            clipboard.setPrimaryClip(clip);
           // Toast.makeText(ProfileActivity.this, R.string.copied_successfully, Toast.LENGTH_SHORT).show();
        });
        binding.btnSetting.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, SettingActivity.class)));
        binding.btnEditProfile.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        // Stats Clicks
        binding.tvFriends.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, FollowrsListActivity.class).putExtra(Const.TYPE, 1).putExtra(Const.USERID, user.getId())));
        binding.tvFollowrs.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, FollowrsListActivity.class).putExtra(Const.TYPE, 2).putExtra(Const.USERID, user.getId())));

        // Grid Actions
        binding.layWallet.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, MyWalletActivity.class)));
        binding.layInformation.setOnClickListener(v -> handleProfileClick("Reels"));
        binding.layBeans.setOnClickListener(v -> handleProfileClick("Record"));
        binding.layMall.setOnClickListener(v -> handleProfileClick("Store"));

        // Menu Items
        binding.layInvitation.getRoot().setOnClickListener(v -> handleProfileClick("uploadpost"));
        binding.layEarning.getRoot().setOnClickListener(v -> handleProfileClick("Earning"));
        binding.layVIP.getRoot().setOnClickListener(v -> handleProfileClick("VIP"));
        binding.layLevel.getRoot().setOnClickListener(v -> handleProfileClick("My Level"));
        binding.layBadge.getRoot().setOnClickListener(v -> handleProfileClick("My Badge"));
        binding.layMyEvents.getRoot().setOnClickListener(v -> handleProfileClick("My Task"));
        binding.layHistory.getRoot().setOnClickListener(v -> handleProfileClick("Watch History"));
        binding.layMarket.getRoot().setOnClickListener(v -> handleProfileClick("My Market"));
        binding.layAgency.getRoot().setOnClickListener(v -> handleProfileClick("Agency"));
        binding.layCoinSeller.getRoot().setOnClickListener(v -> handleProfileClick("Coin Seller"));

        // Card 2
        binding.layTask.getRoot().setOnClickListener(v -> handleProfileClick("My Task"));
        binding.layFeedback.getRoot().setOnClickListener(v -> handleProfileClick("My Badge"));
        binding.layAbout.getRoot().setOnClickListener(v -> {
            // About us logic
        });
    }

    private void handleProfileClick(String type) {
        switch (type) {
            case "Offline Recharge":
            case "Earning":
                startActivity(new Intent(ProfileActivity.this, LeaderboardActivity.class));
                break;
            case "Store":
                startActivity(new Intent(ProfileActivity.this, StoreActivity.class));
                break;
            case "Free Coins":
            case "My Task":
                startActivity(new Intent(ProfileActivity.this, FreeDimondsActivity.class));
                break;
            case "Become VIP":
            case "VIP":
                startActivity(new Intent(ProfileActivity.this, SvipActivity.class));
                break;
            case "User Level":
            case "My Level":
                startActivity(new Intent(ProfileActivity.this, MyLevelListActivity.class));
                break;
            case "My Badge":
                startActivity(new Intent(ProfileActivity.this, CreateComplainActivity.class));
                break;
            case "uploadpost":
                startActivity(new Intent(ProfileActivity.this, UploadPostActivity.class));
                break;
            case "My Market":
                if (user.getHostLoginString() != null && !user.getHostLoginString().isEmpty()) {
                    WebActivity.open(ProfileActivity.this, "Host Request", user.getHostLoginString(), true);
                } else {
                    startActivity(new Intent(ProfileActivity.this, HostRequestActivity.class));
                }
                break;
            case "Watch History":
            case "My Bag":
            case "Record":
                startActivity(new Intent(ProfileActivity.this, RecordActivity.class).putExtra("HIDE_DIAMONDS", type.equals("Record")));
                break;
            case "Reels":
                startActivity(new Intent(ProfileActivity.this, ReelsActivity.class).putExtra(Const.USERID, sessionManager.getUser().getId()));
                break;
            case "Agency":
                if (sessionManager.getUser().getAgencyLoginString() != null && !sessionManager.getUser().getAgencyLoginString().isEmpty()) {
                    WebActivity.open(ProfileActivity.this, "Agency", sessionManager.getUser().getAgencyLoginString(), true);
                } else {
                    Toast.makeText(ProfileActivity.this, "You need to register an agency", Toast.LENGTH_SHORT).show();
                }
                break;
            case "Coin Seller":
                startActivity(new Intent(ProfileActivity.this, SellerRechargeActivity.class));
                break;
        }

    }

    @SuppressLint("SetTextI18n")
    private void initView() {

        // Initialize Menu Rows
        binding.layInvitation.tvMenuLabel.setText("Invitation");
        binding.layInvitation.ivMenuIcon.setImageResource(R.drawable.my_bag);

        binding.layEarning.tvMenuLabel.setText("Gift Contribution");
        binding.layEarning.ivMenuIcon.setImageResource(R.drawable.trophy);

        binding.layVIP.tvMenuLabel.setText("VIP Center");
        binding.layVIP.ivMenuIcon.setImageResource(R.drawable.diamond);

        binding.layLevel.tvMenuLabel.setText("My Level");
        binding.layLevel.ivMenuIcon.setImageResource(R.drawable.my_level);

        binding.layBadge.tvMenuLabel.setText("Help Center");
        binding.layBadge.ivMenuIcon.setImageResource(R.drawable.my_badge);

        binding.layMyEvents.tvMenuLabel.setText("My Events");
        binding.layMyEvents.ivMenuIcon.setImageResource(R.drawable.event);

        binding.layHistory.tvMenuLabel.setText("Watch History");
        binding.layHistory.ivMenuIcon.setImageResource(R.drawable.history2);

        binding.layMarket.tvMenuLabel.setText("Host Verification");
        binding.layMarket.ivMenuIcon.setImageResource(R.drawable.ic_host_request);

        binding.layTask.tvMenuLabel.setText("Events Center");
        binding.layTask.ivMenuIcon.setImageResource(R.drawable.task);

        binding.layFeedback.tvMenuLabel.setText("Feedback");
        binding.layFeedback.ivMenuIcon.setImageResource(R.drawable.comment);

        binding.layAbout.tvMenuLabel.setText("About Us");
        binding.layAbout.ivMenuIcon.setImageResource(R.drawable.ic_about_us);

        // Agency Visibility
        if (user.isAgency()) {
            binding.layAgency.getRoot().setVisibility(View.VISIBLE);
            binding.layAgency.tvMenuLabel.setText("Agency Center");
            binding.layAgency.ivMenuIcon.setImageResource(R.drawable.ic_agency);
        } else {
            binding.layAgency.getRoot().setVisibility(View.GONE);
        }

        // Coin Seller Visibility
        if (user.isCoinSeller()) {
            binding.layCoinSeller.getRoot().setVisibility(View.VISIBLE);
            binding.layCoinSeller.tvMenuLabel.setText("Top-up Reseller");
            binding.layCoinSeller.ivMenuIcon.setImageResource(R.drawable.wallet);
        } else {
            binding.layCoinSeller.getRoot().setVisibility(View.GONE);
        }


        if (user.getSvipItem() != null) {
            boolean isPurchase = user.getSvipItem().getisPurchase() != null && user.getSvipItem().getisPurchase();
            boolean isSelected = user.getSvipItem().getisSelected() != null && user.getSvipItem().getisSelected();
          //   Toast.makeText(this, "Profile SVIP: " + isPurchase + ", Selected: " + isSelected, Toast.LENGTH_SHORT).show();

            if (isPurchase && isSelected) {
                binding.avatarLyt.setVisibility(View.VISIBLE);
                setAvatarFram(user.getSvipItem().getFrame());
                binding.layImg.setVisibility(View.VISIBLE);
                //binding.ivBg.setVisibility(View.GONE);

            } else if (user.getAvatarFrameImage() != null && !user.getAvatarFrameImage().isEmpty()) {
                binding.avatarLyt.setVisibility(View.VISIBLE);
                setAvatarFram(user.getAvatarFrameImage());
                binding.layImg.setVisibility(View.VISIBLE);
                //binding.ivBg.setVisibility(View.GONE);
            } else {
                binding.avatarLyt.setVisibility(View.GONE);
                binding.layImg.setVisibility(View.VISIBLE);
                //binding.ivBg.setVisibility(View.GONE);
            }
        } else {
        //     Toast.makeText(this, "Profile No SVIP Plan! isVIP: " + user.isIsVIP(), Toast.LENGTH_SHORT).show();
            if (user.getAvatarFrameImage() != null && !user.getAvatarFrameImage().isEmpty()) {
                binding.avatarLyt.setVisibility(View.VISIBLE);
                setAvatarFram(user.getAvatarFrameImage());
                binding.layImg.setVisibility(View.VISIBLE);
                //binding.ivBg.setVisibility(View.GONE);
            } else {
                binding.avatarLyt.setVisibility(View.GONE);
                binding.layImg.setVisibility(View.VISIBLE);
                //binding.ivBg.setVisibility(View.GONE);
            }
        }

//        Glide.with(getApplicationContext()).load(user.getCoverImage()).into(binding.imgUser1);
//        Glide.with(getApplicationContext()).load("https://admin.cutelive.site/"+user.getLevel().getImage()).into(binding.ivUserLvl);
        
        if (!isFinishing()) {
            Log.d(TAG, "initView: user.getAvatarFrameImage() ==== " + com.app.eveninglive.retrofit.Const.IMAGE_URL + user.getAvatarFrameImage());
            binding.imgUser.setUserImage(user.getImage(), "", 10);


            SVGAParser parser1 = com.app.eveninglive.MainApplication.getSharedParser();
            try {
                parser1.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + user.getLevel().getImage()), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
//                        SVGADynamicEntity dynamicEntity = new SVGADynamicEntity();
//                        dynamicEntity.setDynamicImage(com.app.eveninglive.retrofit.Const.IMAGE_URL + svgaItem.getImage(), "99");
                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                        binding.ivUserLvl.setImageDrawable(drawable);
                        binding.ivUserLvl.startAnimation();
                    }

                    @Override
                    public void onError() {

                    }
                }, null);
            } catch (MalformedURLException e) {
                // Remove redundant throw
                Log.e(TAG, "initView: Level SVG error", e);
            }
        }
        binding.tvName.setText(user.getName());
        String country = user.getCountry();
        if (country == null || country.trim().isEmpty()) {
            country = "Global";
        }
        binding.tvCountry.setText(country);
        binding.tvCoin.setText(String.valueOf(user.getDiamond()));
        binding.tvFollowrs.setText(String.valueOf(user.getFollowers()));
        binding.tvFriends.setText(String.valueOf(user.getFollowing()));
        binding.tvCharm.setText(String.valueOf(user.getRCoin()));

        if (user.getUniqueId() == null || user.getUniqueId().isEmpty()) {
            binding.tvUserId.setVisibility(View.GONE);
            binding.copy.setVisibility(View.GONE);
        } else {
            binding.tvUserId.setVisibility(View.VISIBLE);
            binding.copy.setVisibility(View.VISIBLE);
            binding.tvUserId.setText(getString(R.string.id) + " " + user.getUniqueId());

        }

        initListener();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);


    }

    private void setAvatarFram(String avatarUrl) {
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + avatarUrl), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                    binding.avatarFrame.setImageDrawable(drawable);
                    binding.avatarFrame.startAnimation();
                }

                @Override
                public void onError() {

                }
            }, null);
        } catch (MalformedURLException e) {
            Log.e(TAG, "setAvatarFram: Error", e);
        }
    }

    private void loadTags(String userId) {
        if (userId == null || userId.isEmpty()) return;

        // Immediate reset to prevent bleeding
        binding.layUserTags.setVisibility(View.GONE);
        binding.tagsContainer.removeAllViews();
        binding.ivOwnerTag.stopAnimation();
        binding.ivOwnerTag.setImageDrawable(null);
        binding.ivOwnerTag.setVisibility(View.GONE);
        binding.tagsContainer.setTag(userId);

        userApiCall.getUserTags(userId, new UserApiCall.OnGuestUserApiListner() {
            @SuppressLint("ResourceType")
            @Override
            public void onTagsGetted(java.util.List<GuestProfileRoot.UploadTag> tags) {
                // Verify this response is still for the current user ID
                if (!userId.equals(binding.tagsContainer.getTag())) return;

                if (tags != null && !tags.isEmpty()) {
                    binding.layUserTags.setVisibility(View.VISIBLE);
                    binding.tagsContainer.removeAllViews();
                    boolean ownerTagFound = false;

                    for (GuestProfileRoot.UploadTag tag : tags) {
                        String type = tag.getType() != null ? tag.getType() : "text";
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
                                            runOnUiThread(() -> {
                                              if (userId.equals(binding.tagsContainer.getTag())) {
                                                  SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                                  binding.ivOwnerTag.setImageDrawable(drawable);
                                                  binding.ivOwnerTag.startAnimation();
                                                  binding.ivOwnerTag.setVisibility(View.VISIBLE);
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
                                android.widget.TextView tv = new android.widget.TextView(ProfileActivity.this);
                                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                                lp.setMargins(8, 0, 8, 0);
                                tv.setLayoutParams(lp);
                                tv.setBackgroundResource(R.drawable.bg_5dp_radius);
                                tv.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FEAD2A")));
                                tv.setPadding(20, 10, 20, 10);
                                tv.setText(text);
                                tv.setTextColor(android.graphics.Color.WHITE);
                                tv.setTextSize(12);
                                binding.tagsContainer.addView(tv);
                            } else if ("svga".equalsIgnoreCase(type)) {
                                com.opensource.svgaplayer.SVGAImageView svgaView = new com.opensource.svgaplayer.SVGAImageView(ProfileActivity.this);
                                int svgaSize = (int) (80 * getResources().getDisplayMetrics().density);
                                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(svgaSize, svgaSize);
                                lp.setMargins(8, 0, 8, 0);
                                svgaView.setLayoutParams(lp);
                                svgaView.setLoops(0);
                                try {
                                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                                    String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                    parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                                        @Override
                                        public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                            runOnUiThread(() -> {
                                              if (userId.equals(binding.tagsContainer.getTag())) {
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
                                binding.tagsContainer.addView(svgaView);
                            } else {
                                android.widget.ImageView iv = new android.widget.ImageView(ProfileActivity.this);
                                int size = (int) (38 * getResources().getDisplayMetrics().density);
                                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, size);
                                lp.setMargins(8, 0, 8, 0);
                                iv.setLayoutParams(lp);
                                iv.setAdjustViewBounds(true);
                                iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                                String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                Glide.with(ProfileActivity.this).load(url).apply(com.app.eveninglive.MainApplication.requestOptions).into(iv);
                                binding.tagsContainer.addView(iv);
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                } else {
                    binding.layUserTags.setVisibility(android.view.View.GONE);
                }
            }

            @Override
            public void onUserGetted(GuestProfileRoot.User user) {}

            @Override
            public void onFailure() {
                binding.layUserTags.setVisibility(android.view.View.GONE);
            }
        });
    }
}
