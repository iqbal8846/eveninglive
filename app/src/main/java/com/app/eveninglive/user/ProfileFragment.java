package com.app.eveninglive.user;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.posts.UploadPostActivity;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.bumptech.glide.Glide;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.activity.ProfileStyle2Activity;
import com.app.eveninglive.activity.CpRankingActivity;
import com.app.eveninglive.activity.HostRequestActivity;
import com.app.eveninglive.activity.LeaderboardActivity;
import com.app.eveninglive.activity.ProfileActivity;
import com.app.eveninglive.activity.RecordActivity;
import com.app.eveninglive.activity.SettingActivity;
import com.app.eveninglive.activity.SvipActivity;
import com.app.eveninglive.activity.TopFamilyActivity;
import com.app.eveninglive.activity.StoreActivity;
import com.app.eveninglive.activity.WebActivity;
import com.app.eveninglive.reels.ReelsActivity;
import com.app.eveninglive.databinding.ActivityProfile11Binding;
import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.modelclass.GuestProfileRoot;

import java.util.List;
import com.app.eveninglive.user.complain.CreateComplainActivity;
import com.app.eveninglive.user.freeCoins.FreeDimondsActivity;
import com.app.eveninglive.user.wallet.CoinSellerListActivity;
import com.app.eveninglive.user.wallet.MyWalletActivity;
import com.app.eveninglive.user.wallet.coinseller.SellerRechargeActivity;
import com.app.eveninglive.viewModel.ProfileViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends BaseFragment {

    ActivityProfile11Binding binding;
    SessionManager sessionManager;
    private UserRoot.User user;
    private UserApiCall userApiCall;
    private ProfileViewModel viewModel;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.activity_profile_11, container, false);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new ProfileViewModel()).createFor()).get(ProfileViewModel.class);
        binding.setViewModel(viewModel);

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        getData();
    }

    private void getData() {
        sessionManager = new SessionManager(getActivity());
        userApiCall = new UserApiCall(getActivity());

        viewModel.isLoading.set(true);
        user = sessionManager.getUser();
        userApiCall.getUser(new UserApiCall.OnUserApiListner() {
            @Override
            public void onUserGetted(UserRoot.User user) {
                Log.d("TAG", "onUserGetted: Fragment user data fetched: " + user.getName());
                sessionManager.saveUser(user);
                ProfileFragment.this.user = user;
                initView();
                loadTags(user.getId());
                viewModel.isLoading.set(false);
            }

            @Override
            public void onUserStatusFailed(String message) {
                Log.e("TAG", "onUserStatusFailed: Fragment error: " + message);
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Failed to load profile fragment: " + message, Toast.LENGTH_LONG).show();
                }
                viewModel.isLoading.set(false);
            }
        });
    }

    private void initListner() {
        binding.ivUserLvl.setOnClickListener(v -> startActivity(new Intent(getActivity(), MyLevelListActivity.class)));
        binding.copy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("", user.getUniqueId());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getActivity(), R.string.copied_successfully, Toast.LENGTH_SHORT).show();
        });
        binding.btnSetting.setOnClickListener(v -> startActivity(new Intent(getActivity(), SettingActivity.class)));
        binding.btnEditProfile.setOnClickListener(v -> startActivity(new Intent(getActivity(), EditProfileActivity.class)));

        // Stats Clicks
        binding.tvFriends.setOnClickListener(v -> startActivity(new Intent(getActivity(), FollowrsListActivity.class).putExtra(Const.TYPE, 1).putExtra(Const.USERID, user.getId())));
        binding.tvFollowrs.setOnClickListener(v -> startActivity(new Intent(getActivity(), FollowrsListActivity.class).putExtra(Const.TYPE, 2).putExtra(Const.USERID, user.getId())));

        // Grid Actions
        binding.layWallet.setOnClickListener(v -> startActivity(new Intent(getActivity(), MyWalletActivity.class)));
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
                startActivity(new Intent(getActivity(),  RecordActivity.class));
                break;
            case "Store":
                startActivity(new Intent(getActivity(), StoreActivity.class));
                break;
            case "Free Coins":
            case "My Task":
                startActivity(new Intent(getActivity(), FreeDimondsActivity.class));
                break;
            case "Become VIP":
            case "VIP":
                startActivity(new Intent(getActivity(), SvipActivity.class));
                break;
            case "User Level":
            case "My Level":
                startActivity(new Intent(getActivity(), MyLevelListActivity.class));
                break;
            case "My Badge":
                startActivity(new Intent(getActivity(), CreateComplainActivity.class));
                break;
            case "uploadpost":
                startActivity(new Intent(getActivity(), UploadPostActivity.class));
                break;
            case "My Market":
                if (sessionManager.getUser().getHostLoginString() != null && !sessionManager.getUser().getHostLoginString().isEmpty()) {
                    WebActivity.open(getActivity(), "Host Request", sessionManager.getUser().getHostLoginString(), true);
                } else {
                    startActivity(new Intent(getActivity(), HostRequestActivity.class));
                }
                break;
            case "Watch History":
            case "My Bag":
            case "Record":
                startActivity(new Intent(getActivity(), RecordActivity.class).putExtra("HIDE_DIAMONDS", type.equals("Record")));
                break;
            case "Reels":
                startActivity(new Intent(getActivity(), ReelsActivity.class).putExtra(Const.USERID, sessionManager.getUser().getId()));
                break;
            case "Agency":
                if (sessionManager.getUser().getAgencyLoginString() != null && !sessionManager.getUser().getAgencyLoginString().isEmpty()) {
                    WebActivity.open(getActivity(), "Agency", sessionManager.getUser().getAgencyLoginString(), true);
                } else {
                    Toast.makeText(getActivity(), "You need to register an agency", Toast.LENGTH_SHORT).show();
                }
                break;
            case "Coin Seller":
                startActivity(new Intent(getActivity(), SellerRechargeActivity.class));
                break;
        }

    }

    @SuppressLint("SetTextI18n")
    private void initView() {
        if (getActivity() == null) return;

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


        SVipPlanRoot.SVipPlanItem svipItem = user.getSvipItem();
        if (svipItem == null && user.getActiveSvipId() != null && !user.getActiveSvipId().isEmpty()) {
            List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
            if (allPlans != null && !allPlans.isEmpty()) {
                for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
                    if (plan.getId() != null && plan.getId().equals(user.getActiveSvipId())) {
                        svipItem = plan;
                        break;
                    }
                }
            }

            if (svipItem == null) {
                // Still null? Try fetching.
                fetchSvipPlans();
            }
        }

        if (svipItem != null) {
            boolean isPurchase = (svipItem.getisPurchase() != null && svipItem.getisPurchase()) || (user.getActiveSvipId() != null && !user.getActiveSvipId().isEmpty());
            boolean isSelected = (svipItem.getisSelected() != null && svipItem.getisSelected()) || (user.getActiveSvipId() != null && !user.getActiveSvipId().isEmpty());

            // Show SVIP plan name and badge on VIP button
            if (svipItem.getName() != null && !svipItem.getName().isEmpty()) {
                binding.tvSvipName.setText(svipItem.getName());
            }

            if (isPurchase && isSelected) {
                binding.avatarLyt.setVisibility(View.VISIBLE);
                setAvatarFram(svipItem.getFrame());

                binding.layImg.setVisibility(View.VISIBLE);
                if (svipItem.getprofileCard() != null && !svipItem.getprofileCard().isEmpty()) {
                    //binding.ivBg.setVisibility(View.VISIBLE);
                    //Glide.with(this).load("https://admin.cutelive.site/" + svipItem.getprofileCard()).into(binding.ivBg);
                } else {
                   // binding.ivBg.setVisibility(View.GONE);
                }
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
            // No SVIP — reset VIP button to default state
            binding.tvSvipName.setText("Become SVIP");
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

        if (!getActivity().isFinishing()) {
            binding.imgUser.setUserImage(user.getImage(), "", 10);

            if (user.getLevel() != null) {
                binding.ivUserLvl.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + user.getLevel().getImage())
                        .apply(MainApplication.requestOptions)
                        .into(binding.ivUserLvl);
            } else {
                binding.ivUserLvl.setVisibility(View.GONE);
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
            binding.tvUserId.setText(getString(R.string.id) + user.getUniqueId());

        }

        initListner();
    }

    private void setAvatarFram(String avatarUrl) {
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + avatarUrl), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                        binding.avatarFrame.setImageDrawable(drawable);
                        binding.avatarFrame.startAnimation();
                    });
                }

                @Override
                public void onError() {

                }
            }, null);
        } catch (MalformedURLException e) {
            // Log error
        }
    }






    private void fetchSvipPlans() {
        if (getActivity() == null || sessionManager.getUser() == null) return;
        Call<SVipPlanRoot> call = RetrofitBuilder.create().getSVipList(sessionManager.getUser().getId());
        call.enqueue(new Callback<SVipPlanRoot>() {
            @Override
            public void onResponse(Call<SVipPlanRoot> call, Response<SVipPlanRoot> response) {
                if (getActivity() != null && response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus() && response.body().getVipPlan() != null && !response.body().getVipPlan().isEmpty()) {
                        sessionManager.saveSvipPlanList(response.body().getVipPlan());
                        // Retry initView once data is fetched
                        initView();
                    }
                }
            }

            @Override
            public void onFailure(Call<SVipPlanRoot> call, Throwable t) {
                Log.e("SVIP", "fetchSvipPlans failure", t);
            }
        });
    }
    private void loadTags(String userId) {
        if (getActivity() == null || userId == null || userId.isEmpty()) return;
        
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

                if (getActivity() != null && tags != null && !tags.isEmpty()) {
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
                                            if (getActivity() == null) return;
                                            getActivity().runOnUiThread(() -> {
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
                                android.widget.TextView tv = new android.widget.TextView(getActivity());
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
                                com.opensource.svgaplayer.SVGAImageView svgaView = new com.opensource.svgaplayer.SVGAImageView(getActivity());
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
                                            if (getActivity() == null) return;
                                            getActivity().runOnUiThread(() -> {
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
                                android.widget.ImageView iv = new android.widget.ImageView(getActivity());
                                int size = (int) (38 * getResources().getDisplayMetrics().density);
                                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, size);
                                lp.setMargins(8, 0, 8, 0);
                                iv.setLayoutParams(lp);
                                iv.setAdjustViewBounds(true);
                                iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                                String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                                Glide.with(getActivity()).load(url).apply(com.app.eveninglive.MainApplication.requestOptions).into(iv);
                                binding.tagsContainer.addView(iv);
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                } else {
                    binding.layUserTags.setVisibility(View.GONE);
                }
            }

            @Override
            public void onUserGetted(GuestProfileRoot.User user) {}

            @Override
            public void onFailure() {
                binding.layUserTags.setVisibility(View.GONE);
            }
        });
    }
}
