
package com.app.eveninglive.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.app.eveninglive.MainApplication;
import com.app.eveninglive.NetWorkChangeReceiver;
import com.app.eveninglive.R;
import com.app.eveninglive.adapter.ScreenSlidePagerAdapter;
import com.app.eveninglive.ads.MyRewardAds;
import com.app.eveninglive.audioLive.LiveStreamRoot;
import com.app.eveninglive.audioLive.ThemeRoot;
import com.app.eveninglive.audioLive.WatchAudioLiveActivity;
import com.app.eveninglive.databinding.ActivityMainBinding;
import com.app.eveninglive.modelclass.PostRoot;
import com.app.eveninglive.modelclass.ReliteRoot;
import com.app.eveninglive.modelclass.RestResponse;
import com.app.eveninglive.pk.HostPKLiveActivity;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.popups.PrivacyPopup_g;
import com.app.eveninglive.posts.FeedListActivity;
import com.app.eveninglive.reels.ReelsActivity;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.user.guestUser.GuestActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.branch.referral.Branch;
import io.branch.referral.BranchError;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends BaseActivity implements MyRewardAds.RewardAdListnear {
    public static final String TAG = "MainActivity";
    ActivityMainBinding binding;
    boolean result = false;
    private NetWorkChangeReceiver netWorkChangeReceiver;

    public static int position;
    private ScreenSlidePagerAdapter screenSlidePagerAdapter;
    private BroadcastReceiver uploadProgressReceiver;
    private boolean isUploadingLytShown = false;
    MyRewardAds myRewardAds;

    @Override
    protected void onStart() {
        super.onStart();
        MainApplication.isAppOpen = true;
        Branch branch = Branch.getInstance();
        branch.initSession(new Branch.BranchReferralInitListener() {
            @Override
            public void onInitFinished(JSONObject referringParams, BranchError error) {
                if (error == null) {
                    Log.i("BRANCH SDK", referringParams.toString());
                } else {
                    Log.i("BRANCH SDK", error.getMessage());
                }
            }
        }, this.getIntent().getData(), this);

        if (uploadProgressReceiver != null) {
            LocalBroadcastManager.getInstance(this).registerReceiver(uploadProgressReceiver, new IntentFilter(Const.UPLOAD_PROGRESS));
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (uploadProgressReceiver != null) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(uploadProgressReceiver);
        }
    }

    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.setIntent(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        Log.e(TAG, "onCreate: globalConnecting" + MySocketManager.getInstance().globalConnecting);
        Log.e(TAG, "onCreate: globalConnected" + MySocketManager.getInstance().globalConnected);
        if (!MySocketManager.getInstance().globalConnecting || !MySocketManager.getInstance().globalConnected) {
            getApp().initGlobalSocket();
        }

        checkPermission();
        initBottomBar();
        getStrickers();
        getAdsKeys();
        handleProgressReceiver();

        myRewardAds = new MyRewardAds(this, this);


    }

    private void checkUserPlan() {
        Call<RestResponse> call = RetrofitBuilder.create().checkUserPlan(sessionManager.getUser().getId());
        call.enqueue(new Callback<RestResponse>() {
            @Override
            public void onResponse(Call<RestResponse> call, Response<RestResponse> response) {

            }

            @Override
            public void onFailure(Call<RestResponse> call, Throwable t) {

            }
        });
    }


    @RequiresApi(api = Build.VERSION_CODES.O_MR1)
    private void initMain() {
        startReceiver();
        handleProgressReceiver();
        handleBranchData();
        getBackgroundTheme();
        makeOnlineUser();
        initView();
        screenSlidePagerAdapter = new ScreenSlidePagerAdapter(MainActivity.this);
        binding.viewpagerMain.setAdapter(screenSlidePagerAdapter);
        binding.viewpagerMain.setUserInputEnabled(false);
        binding.ivLive.setOnClickListener(v1 -> {
            startActivity(new Intent(this, GlobalVideoActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            v1.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_PRESS);
        });
        
        // TEST: Long press to trigger global gift notification
        binding.ivLive.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            testGlobalGift();
            return true;
        });


        DatabaseReference reference ;
        reference = FirebaseDatabase.getInstance().getReference("IsExpired");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if(Boolean.parseBoolean(snapshot.getValue().toString())){
                    finishAffinity();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private void getBackgroundTheme() {
        Call<ThemeRoot> call = RetrofitBuilder.create().getTheme(sessionManager.getUser().getId());

        call.enqueue(new Callback<ThemeRoot>() {
            @Override
            public void onResponse(Call<ThemeRoot> call, Response<ThemeRoot> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ThemeRoot themeRoot = response.body();
                    List<ThemeRoot.ThemeItem> themeList = themeRoot.getTheme();

                    if (themeList!=null) {
                        for (ThemeRoot.ThemeItem item : themeList) {
                            if (item.isDefault()) {
                                String defaultThemePath = item.getTheme();
                                Log.d("ThemeDebug", "Default theme saved: " + defaultThemePath);

                                sessionManager.saveStringValue("isDefaultBackground", defaultThemePath);
                                break;
                            }
                        }
                    }
                } else {
                    Log.e("ThemeDebug", "Response error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ThemeRoot> call, Throwable t) {
                Log.e("ThemeDebug", "API call failed: " + t.getMessage());
            }
        });
    }
    private void handleProgressReceiver() {
        uploadProgressReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction() != null && intent.getAction().equals(Const.UPLOAD_PROGRESS)) {
                    if (!isUploadingLytShown) {
                        isUploadingLytShown = true;
                        Animation animation = AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_down);
                        binding.uploadingImageLyt.setAnimation(animation);
                        binding.uploadingImageLyt.setVisibility(View.VISIBLE);
                    }
                    int progress = intent.getIntExtra("progress", 0);
                    Log.d(TAG, "onMessageEvent: progress== " + progress);
                    binding.progressPercentage.setText(progress + "%");
                    binding.uploadingProgress.setProgress(progress);
                    if (progress >= 96) {
                        isUploadingLytShown = false;
                        Animation animation = AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_up);
                        binding.uploadingImageLyt.setAnimation(animation);
                        binding.uploadingImageLyt.setVisibility(View.GONE);
                    }
                }
            }
        };
    }

    private void initView() {
        checkUserPlan();
    }


    private boolean showPrivacyPopup() {
        if (!sessionManager.getBooleanValue(Const.POLICY_ACCEPTED)) {
            new PrivacyPopup_g(this, new PrivacyPopup_g.OnSubmitClickListnear() {
                @Override
                public void onAccept() {
                    result = true;
                    sessionManager.saveBooleanValue(Const.POLICY_ACCEPTED, true);
                    checkPermission();
                }

                @Override
                public void onDeny() {
                    result = false;
                    finishAffinity();
                }
            });
        } else result = true;
        return result;
    }

    public void checkPermission() {
        List<String> strings = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            strings = Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS);
        } else {
            strings = Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO);
        }
        requestPermissionIfNeeded(strings, (allGranted, grantedList, deniedList) -> {
            if (allGranted) {
                if (showPrivacyPopup()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                        initMain();
                    }
                }
            } else finishAffinity();
        });
    }

    private void handleBranchData() {
        Intent intent = getIntent();
        String branchData = intent.getStringExtra(Const.DATA);
        String type = intent.getStringExtra(Const.TYPE);
        if (branchData != null && !branchData.isEmpty()) {
            if (type.equals("POST")) {
                PostRoot.PostItem post = new Gson().fromJson(branchData, PostRoot.PostItem.class);
                List<PostRoot.PostItem> list = new ArrayList<>();
                list.add(post);
                startActivity(new Intent(this, FeedListActivity.class)

                        .putExtra(Const.POSITION, 0)
                        .putExtra(Const.DATA, new Gson().toJson(list)));
            } else if (type.equals("RELITE")) {
                ReliteRoot.VideoItem post = new Gson().fromJson(branchData, ReliteRoot.VideoItem.class);
                List<ReliteRoot.VideoItem> list = new ArrayList<>();
                list.add(post);
                startActivity(new Intent(this, ReelsActivity.class).putExtra(Const.POSITION, 0).putExtra(Const.DATA, new Gson().toJson(list)));
            } else if (type.equals("PROFILE")) {
                String userId = branchData;
                startActivity(new Intent(this, GuestActivity.class).putExtra(Const.USERID, userId));

            } else if (type.equals("LIVE")) {
                LiveStreamRoot.LiveUser usersItem = new Gson().fromJson(branchData, LiveStreamRoot.LiveUser.class);      // this is for pk
                Log.d("TAG", "handleBranchData: live  " + usersItem.toString());
                startActivity(new Intent(this, HostPKLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(usersItem)));
            } else if (type.equals("AUDIO_LIVE")) {
                PkAudioLiveUserRoot.UsersItem usersItem = new Gson().fromJson(branchData, PkAudioLiveUserRoot.UsersItem.class);
                startActivity(new Intent(this, WatchAudioLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(usersItem)));
            }
        }
    }

    private void setUpFragment(int position) {
        binding.viewpagerMain.setCurrentItem(position);
    }

    @SuppressLint("NonConstantResourceId")
    private void initBottomBar() {
        binding.bottomNavigationView.setItemIconTintList(null);
        binding.bottomNavigationView.setSelectedItemId(R.id.miHome);

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.miHome) {
                position = 0;
                setUpFragment(0);
                return true;
            } else if (itemId == R.id.miFeed) {
                position = 1;
                setUpFragment(1);
                return true;
            } else if (itemId == R.id.miMessage) {
                position = 2;
                setUpFragment(2);
                return true;
            } else if (itemId == R.id.miProfile) {
                position = 3;
                setUpFragment(3);
                return true;
            }
            return false;
        });

    }


    protected void startReceiver() {
        netWorkChangeReceiver = new NetWorkChangeReceiver(this::showHideInternet);
        registerNetworkBroadcastForNougat();
    }

    private void registerNetworkBroadcastForNougat() {
        registerReceiver(netWorkChangeReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    protected void unregisterNetworkChanges() {
        try {
            unregisterReceiver(netWorkChangeReceiver);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }

    }

    private void showHideInternet(Boolean isOnline) {
        Log.d("TAG", "showHideInternet: " + isOnline);
        final TextView tvInternetStatus = findViewById(R.id.tv_internet_status);

        if (isOnline) {
            if (tvInternetStatus != null && tvInternetStatus.getVisibility() == View.VISIBLE && tvInternetStatus.getText().toString().equalsIgnoreCase(getString(R.string.no_internet_connection))) {
                tvInternetStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
                tvInternetStatus.setText(R.string.back_online);
                new Handler().postDelayed(() -> slideToTop(tvInternetStatus), 200);
            }
        } else {
            if (tvInternetStatus != null) {
                tvInternetStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.red));
                tvInternetStatus.setText(R.string.no_internet_connection);
                if (tvInternetStatus.getVisibility() == View.GONE) {
                    slideToBottom(tvInternetStatus);
                }
            }
        }
    }

    private void slideToTop(View view) {
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.enter_up);

       /* TranslateAnimation animation = new TranslateAnimation(0f, 0f,  0f,view.getHeight());
        animation.setDuration(1000);
        view.startAnimation(animation);*/
        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                view.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }

        });
        view.startAnimation(animation);
    }

    private void slideToBottom(final View view) {
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.enter_down);

       /* TranslateAnimation animation = new TranslateAnimation(0f, 0f,  0f,view.getHeight());
        animation.setDuration(1000);
        view.startAnimation(animation);*/
        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                view.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }

        });
        view.startAnimation(animation);
    }

    public void changeFragment(int position, int id) {
        this.position = position;
        binding.bottomNavigationView.setSelectedItemId(id);
        setUpFragment(position);
    }

    @Override
    public void onBackPressed() {
        // Check if the user is on the home fragment (position 0)
        if (binding.viewpagerMain.getCurrentItem() == 0) {
            // Show exit dialog
            new PopupBuilder(this).showExitPopup(super::onBackPressed);
        } else {
            // Navigate back to the home fragment
            binding.viewpagerMain.setCurrentItem(0, true);
            binding.bottomNavigationView.setSelectedItemId(R.id.miHome);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (isPKRunning) binding.pkLayout.setVisibility(View.VISIBLE);
        else binding.pkLayout.setVisibility(View.GONE);
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(uploadProgressReceiver, new IntentFilter("UPLOAD_PROGRESS"));
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(uploadProgressReceiver);
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkChanges();
        MainApplication.isAppOpen = false;
        super.onDestroy();
    }

    /**
     * TEST METHOD: Simulates a global gift notification
     * Long press the Live button (center button) to trigger this
     */
    private void testGlobalGift() {
        try {
            // Create sample gift data
            JSONObject testData = new JSONObject();
            testData.put("senderImage", sessionManager.getUser().getImage());
            testData.put("senderName", sessionManager.getUser().getName());
            testData.put("receiverName", "Test User");
            testData.put("receiverImage", sessionManager.getUser().getImage());
            testData.put("giftCount", 5);
            
            // Trigger the global gift handler
            Object[] args = new Object[]{testData.toString()};
            onGlobalGift(args);
            
            Log.d(TAG, "testGlobalGift: Test gift triggered!");
        } catch (Exception e) {
            Log.e(TAG, "testGlobalGift: Error", e);
        }
    }

    @Override
    public void onAdClosed() {

    }

    @Override
    public void onEarned() {

    }
}
