package com.app.eveninglive.activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory;
import com.bumptech.glide.load.engine.cache.LruResourceCache;
import com.app.eveninglive.BuildConfig;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.audioLive.LiveStreamRoot;
import com.app.eveninglive.modelclass.BannerRoot;
import com.app.eveninglive.modelclass.GiftCategoryRoot;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.modelclass.IpAddressRoot_e;
import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.app.eveninglive.modelclass.SettingRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.modelclass.VipPlanRoot;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.utils.SvgaCacheManager;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.branch.referral.Branch;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SplashActivity extends BaseActivity {
    private static final String TAG = "spleshact";
    SessionManager sessionManager;
    private String branchData = "";
    private String type = "";
    private int totalCategories;
    private int currentIndex;

    @Override
    public void onStart() {
        super.onStart();
        Branch branch = Branch.getInstance();

        // Branch init
        branch.initSession((referringParams, error) -> {
            if (error == null) {
                Log.i("BRANCH SDK1", referringParams.toString());
                try {
                    boolean isLinkClicked = referringParams.getBoolean("+clicked_branch_link");
                    Log.d(TAG, "onStart:is link clicked   " + isLinkClicked);

                    if (isLinkClicked) {
                        branchData = referringParams.getString(Const.DATA);
                        type = referringParams.getString(Const.TYPE);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            } else {
                Log.i("BRANCH SDK2", error.getMessage());
            }
        }, this.getIntent().getData(), this);
    }

    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.setIntent(intent);
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splesh);


        ((TextView)findViewById(R.id.tvVersion)).setText("version " + BuildConfig.VERSION_CODE);

        try {
            GlideBuilder builder = new GlideBuilder();
            builder.setMemoryCache(new LruResourceCache(20 * 1024 * 1024)) // 20 MB memory cache
                    .setDiskCache(new InternalCacheDiskCacheFactory(this, 100 * 1024 * 1024)); // 100 MB disk cache
            Glide.init(this, builder);
        } catch (IllegalStateException e) {
            // Glide already initialized, skip
            Log.d(TAG, "onCreate: Glide already initialized");
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        sessionManager = new SessionManager(this);

        MobileAds.initialize(this, initializationStatus -> {
        });
        String s = Build.SERIAL;
        Log.d(TAG, "onCreate: serial " + s);
        //  getIp();
        FirebaseMessaging.getInstance().subscribeToTopic("CHAPI").addOnCompleteListener(task -> Log.d("TAG", "onCreate: init msg"));

        checkNetwork();
        getBanner();
        getGiftCategory();
        getFakeLiveList();
        getVipPlan();
        if (sessionManager.getUser() != null) {
            getSVipPlan(sessionManager.getUser().getId());
        } else {
            getSVipPlan("");
        }
    }


    public void getBanner() {

        Call<BannerRoot> call = RetrofitBuilder.create().getBanner("hello");
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<BannerRoot> call, Response<BannerRoot> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus() && response.body().getBanner() != null && !response.body().getBanner().isEmpty()) {
                        sessionManager.saveBannerList(response.body().getBanner());
                    }
                }
            }

            @Override
            public void onFailure(Call<BannerRoot> call, Throwable t) {

                t.printStackTrace();
            }
        });

    }

    private void getFakeLiveList() {
        Log.d(TAG, "getFakeLiveList: fetching...");
        Call<PkAudioLiveUserRoot> call = RetrofitBuilder.create().getFakeLiveList(0, Const.LIMIT30);
        call.enqueue(new Callback<PkAudioLiveUserRoot>() {
            @Override
            public void onResponse(@NonNull Call<PkAudioLiveUserRoot> call, @NonNull Response<PkAudioLiveUserRoot> response) {
                if (response.code() == 200) {
                    assert response.body() != null;
                    if (response.body().isStatus()) {
                        if (response.body().getUsers() != null && !response.body().getUsers().isEmpty()) {
                            Log.d(TAG, "onResponse: saved " + response.body().getUsers().size() + " fake users");
                            sessionManager.saveFakeLiveList(response.body().getUsers());
                        } else {
                            Log.d(TAG, "onResponse: fake users list is empty");
                        }
                    } else {
                        Log.d(TAG, "onResponse: status is false");
                    }
                } else {
                    Log.d(TAG, "onResponse: failed code " + response.code());
                }
            }

            @Override
            public void onFailure(Call<PkAudioLiveUserRoot> call, Throwable t) {
                Log.e(TAG, "onFailure: fake live list failed", t);
            }
        });
    }

    public void getGiftCategory() {
        Call<GiftCategoryRoot> call = RetrofitBuilder.create().getGiftCategory();
        call.enqueue(new Callback<GiftCategoryRoot>() {
            @Override
            public void onResponse(Call<GiftCategoryRoot> call, Response<GiftCategoryRoot> response) {
                Log.d(TAG, "getGiftCategory: Response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isStatus() && response.body().getCategory() != null) {
                        if (!response.body().getCategory().isEmpty()) {
                            sessionManager.saveGiftCategories(response.body().getCategory());
                            totalCategories = response.body().getCategory().size();
                            currentIndex = 0;

                            Log.d(TAG, "getGiftCategory: Success - " + totalCategories + " categories loaded");
                            for (GiftCategoryRoot.CategoryItem item : response.body().getCategory()) {
                                Log.d(TAG, "Category: " + item.getName() + " ID: " + item.getId());
                            }
                            fetchNextGiftList(currentIndex, totalCategories, response.body().getCategory());
                        } else {
                            Log.w(TAG, "getGiftCategory: No categories found");
                        }
                    } else {
                        Log.e(TAG, "getGiftCategory: API returned false status");
                    }
                } else {
                    Log.e(TAG, "getGiftCategory: Response not successful - Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GiftCategoryRoot> call, Throwable t) {
                Log.e(TAG, "getGiftCategory: API call failed", t);
                String errorMsg = "Gift API Failed: ";
                if (t.getMessage() != null) {
                    errorMsg += t.getMessage();
                } else {
                    errorMsg += "Network connection failed";
                }
                showToast(errorMsg);
            }
        });
    }
    private void showToast(String message) {
        runOnUiThread(() -> {
            Toast.makeText(SplashActivity.this, message, Toast.LENGTH_LONG).show();
        });
    }
    public void getVipPlan(){
        Call<VipPlanRoot> call = RetrofitBuilder.create().getVipPlan();
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<VipPlanRoot> call, Response<VipPlanRoot> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus() && response.body().getVipPlan() != null && !response.body().getVipPlan().isEmpty()) {
                        sessionManager.saveVipPlan(response.body().getVipPlan());
                    }
                }
            }
            @Override
            public void onFailure(Call<VipPlanRoot> call, Throwable t) {
                t.printStackTrace();
            }
        });

    }

    public void getSVipPlan(String userId){
        Log.d(TAG, "getSVipPlan: fetching for user: " + userId);
        Call<SVipPlanRoot> call = RetrofitBuilder.create().getSVipList(userId);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<SVipPlanRoot> call, Response<SVipPlanRoot> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus() && response.body().getVipPlan() != null && !response.body().getVipPlan().isEmpty()) {
                        Log.d(TAG, "getSVipPlan: size " + response.body().getVipPlan().size());
                        sessionManager.saveSvipPlanList(response.body().getVipPlan());
                    } else {
                        Log.d(TAG, "getSVipPlan: status false or list empty");
                    }
                } else {
                    Log.d(TAG, "getSVipPlan: failed code " + response.code());
                }
            }

            @Override
            public void onFailure(Call<SVipPlanRoot> call, Throwable t) {
                Log.e(TAG, "getSVipPlan: failure", t);
            }
        });

    }

    private void fetchNextGiftList(final int currentIndex, final int totalCategories, List<GiftCategoryRoot.CategoryItem> category) {
        if (currentIndex >= totalCategories) {
            // All requests are done
            return;
        }
        Log.d(TAG, "fetchNextGiftList: currentIndex ==== " + currentIndex);
        String categoryId = category.get(currentIndex).getId();
        getGiftsList(categoryId, currentIndex, new GiftListCallback() {
            @Override
            public void onGiftListFetched(int currentIndex) {
                // Gift list for the current category fetched
                // You can perform any processing with the response here

                // Continue to the next category
                fetchNextGiftList(currentIndex + 1, totalCategories, category);
            }

            @Override
            public void onError(String errorMessage) {
                // Handle the error
            }
        });
    }

    private void getGiftsList(String id, int currentIndex, final GiftListCallback callback) {
        String mongoId = (sessionManager.getUser() != null) ? sessionManager.getUser().getId() : "null";
        String uniqueId = (sessionManager.getUser() != null) ? sessionManager.getUser().getUniqueId() : "null";
        Log.d(TAG, "getGiftsList: Fetching gifts using MongoID: " + mongoId + " and UniqueID: " + uniqueId);

        Call<GiftRoot> call = RetrofitBuilder.create().getGiftsByCategory(id, mongoId);
        call.enqueue(new Callback<GiftRoot>() {
            @Override
            public void onResponse(Call<GiftRoot> call, Response<GiftRoot> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isStatus()
                            && response.body().getGift() != null
                            && !response.body().getGift().isEmpty()) {

                        Log.d(TAG, "RAW_GIFT_RESPONSE for " + id + ": " + new Gson().toJson(response.body()));

                        String savedKey = response.body().getGift().get(0).getCategory();
                        Log.d(TAG, "getGiftsList: Saving gifts for ID: " + id + " using key from first gift: " + savedKey + " count: " + response.body().getGift().size());

                        sessionManager.saveGiftsList(id, response.body().getGift());
                        Log.d(TAG, "onResponse: getGiftsList saved successfully for ID: " + id);

                        // SVGA Preloading
                        ExecutorService svgaExecutor = Executors.newFixedThreadPool(4);
                        List<GiftRoot.GiftItem> gifts = response.body().getGift();
                        for (GiftRoot.GiftItem gift : gifts) {
                            if (gift.getType() == 2) { // 2 is SVGA
                                String svgaUrl = "https://admin.cutelive.site/" + gift.getImage();
                                svgaExecutor.execute(() -> {
                                    SvgaCacheManager.downloadAndCacheSvga(svgaUrl, SplashActivity.this);
                                });
                            }
                        }
                        svgaExecutor.shutdown();

                        callback.onGiftListFetched(currentIndex);
                    } else {
                        String msg = response.body().getMessage() != null ? response.body().getMessage() : "Unknown error";
                        Log.e(TAG, "getGiftsList: FAILED for ID: " + id + " Message: " + msg);
                        callback.onGiftListFetched(currentIndex); // Continue chain
                    }
                } else {
                    Log.e(TAG, "getGiftsList: response not successful for ID: " + id + " code: " + response.code());
                    callback.onGiftListFetched(currentIndex); // Continue chain
                }
            }

            @Override
            public void onFailure(Call<GiftRoot> call, Throwable t) {
                Log.e(TAG, "getGiftsList: failure for ID: " + id + " error: " + t.getMessage());
                callback.onGiftListFetched(currentIndex); // Continue chain
            }
        });
    }

    public interface GiftListCallback {
        void onGiftListFetched(int currentIndex);

        void onError(String errorMessage);
    }

    private void getIp() {
        Call<IpAddressRoot_e> call = RetrofitBuilder.getIp().getIp(getWifiIpAddress(getApplicationContext()));
        call.enqueue(new Callback<IpAddressRoot_e>() {
            @Override
            public void onResponse(Call<IpAddressRoot_e> call, Response<IpAddressRoot_e> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().getCountry() != null) {
                        Log.d("TAG", "onResponse: get ip");

                        sessionManager.saveStringValue(Const.COUNTRY, response.body().getCountry());
                        sessionManager.saveStringValue(Const.CURRENT_CITY, response.body().getCity());
                        if (response.body().getQuery() != null) {
                            sessionManager.saveStringValue(Const.IPADDRESS, response.body().getQuery());
                        }
                        getSetting();
                    } else {

                    }
                } else {

                }

            }

            @Override
            public void onFailure(Call<IpAddressRoot_e> call, Throwable t) {
                Log.d("TAG", "onFailure: " + t.getMessage());

            }
        });
    }

    private void getSetting() {
        Log.d(TAG, "getSetting: getSettings =======================================");
        Call<SettingRoot> call = RetrofitBuilder.create().getSettings();
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<SettingRoot> call, Response<SettingRoot> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus()) {
                        sessionManager.saveSetting(response.body().getSetting());
                        ((MainApplication) getApplication()).initAgora(SplashActivity.this);
                        Const.setCurrency(sessionManager.getSetting().getCurrency().getSymbol());

                        if (updateApp()) return;

                        if (sessionManager.getSetting().isIsAppActive()) {
                            gotoMainPage();
                        } else {
                            new PopupBuilder(SplashActivity.this).showSimplePopup(getString(R.string.we_are_under_maintenance_text), getString(R.string.dismiss), () -> finishAffinity());
                        }
                    } else {
                        Log.e(TAG, "getSetting: status false: " + response.body().getMessage());
                        //Toast.makeText(SplashActivity.this, "Settings Status False: " + response.body().getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Log.e(TAG, "getSetting: Failed Code " + response.code());
                    // Toast.makeText(SplashActivity.this, "Settings Response Failed: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<SettingRoot> call, Throwable t) {
                Log.e(TAG, "onFailure: getSettings =================================================  " + t.getMessage());
                //Toast.makeText(SplashActivity.this, "Settings Network Failure: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });


    }

    private boolean updateApp() {
        if (sessionManager.getSetting().getLetestVersonCode() > BuildConfig.VERSION_CODE) {
            new PopupBuilder(SplashActivity.this).updatePopup(SplashActivity.this, getString(R.string.continue_text), getString(R.string.go_back), getString(R.string.new_update_available), new PopupBuilder.OnMultButtonPopupLister() {
                @Override
                public void onClickCountinue() {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
                    finishAffinity();
                }

                @Override
                public void onClickCancel() {
                    finishAffinity();
                }
            });
            return true;
        }
        return false;
    }

    private void gotoMainPage() {
        new Handler(Looper.myLooper()).postDelayed(() -> {
            if (sessionManager.getBooleanValue(Const.ISLOGIN)) {
                UserRoot.User localUser = sessionManager.getUser();
                if (localUser == null) {
                    Log.e(TAG, "gotoMainPage: local user is null but ISLOGIN is true");
                    startActivity(new Intent(SplashActivity.this, LoginActivityActivity.class));
                    finish();
                    return;
                }

                Log.d(TAG, "gotoMainPage: verifying user " + localUser.getId());
                UserApiCall userApiCall = new UserApiCall(this);
                userApiCall.getUser(new UserApiCall.OnUserApiListner() {
                    @Override
                    public void onUserGetted(UserRoot.User user) {
                        Log.d(TAG, "onUserGetted: success");
                        if (user.isIsBlock()) {
                            new PopupBuilder(SplashActivity.this).showBlockPopup(getString(R.string.you_are_blocked_by_admin_text), getString(R.string.dismiss), () -> finishAffinity());
                        } else {
                            checkUser(user);
                        }
                    }

                    @Override
                    public void onUserStatusFailed(String message) {
                        Log.e(TAG, "onUserStatusFailed: " + message);
                        //Toast.makeText(SplashActivity.this, "User Validation Failed: " + message, Toast.LENGTH_LONG).show();
                        if (message != null && message.contains("User does not Exist")) {
                            startActivity(new Intent(SplashActivity.this, LoginActivityActivity.class));
                            finish();
                        } else {
                            // If it's a network error or something else, maybe retry or allow entry if local session exists?
                            // For now, let's just go to main page if it's a network error, or stay on splash if critical.
                            if (message != null && message.contains("Network Failure")) {
                                //Toast.makeText(SplashActivity.this, "Network error, entering offline mode...", Toast.LENGTH_SHORT).show();
                                checkUser(localUser); // Proceed with local data
                            } else {
                                new PopupBuilder(SplashActivity.this).showBlockPopup("Error: " + message, getString(R.string.cancel), () -> finishAffinity());
                            }
                        }
                    }
                });
            } else {
                Log.d(TAG, "gotoMainPage: not logged in");
                startActivity(new Intent(SplashActivity.this, LoginActivityActivity.class));
                finish();
            }
        }, 500);
    }

    private void checkUser(UserRoot.User user) {
        Log.d(TAG, "checkUser: local Id " + sessionManager.getUser().getIdentity());
        Log.d(TAG, "checkUser: remote Id " + user.getIdentity());
        if (user.getIdentity().equals(sessionManager.getUser().getIdentity())) {
            sessionManager.saveUser(user);
            checkHostLiveOrNot();
            startActivity(new Intent(SplashActivity.this, MainActivity.class)
                    .putExtra(Const.DATA, branchData).putExtra(Const.TYPE, type));
        } else {
            new PopupBuilder(this).showSimplePopup(getString(R.string.you_are_logged_in_other_devices), getString(R.string.dismiss), () -> {
                GoogleSignInOptions gso = new GoogleSignInOptions.
                        Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).
                        build();

                GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, gso);
                googleSignInClient.signOut();

                //Toast.makeText(this, getString(R.string.log_out), Toast.LENGTH_SHORT).show();

                sessionManager.saveUser(null);
                sessionManager.saveBooleanValue(Const.ISLOGIN, false);
                startActivity(new Intent(SplashActivity.this, LoginActivityActivity.class));
                finish();

            });
        }

    }

    private void checkNetwork() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        NetworkInfo activeNetInfo2 = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        boolean isConnected = activeNetInfo != null && activeNetInfo.isConnectedOrConnecting();
        boolean isConnected2 = activeNetInfo2 != null && activeNetInfo2.isConnectedOrConnecting();
        showHideInternet(isConnected || isConnected2);
    }

    private void showHideInternet(Boolean isOnline) {
        Log.d(TAG, "showHideInternet: " + isOnline);
        final TextView tvInternetStatus = findViewById(R.id.tv_internet_status);

        if (isOnline) {
            getIp();
            getSetting();
            if (tvInternetStatus != null && tvInternetStatus.getVisibility() == View.VISIBLE && tvInternetStatus.getText().toString().equalsIgnoreCase(getString(R.string.no_internet_connection))) {
                tvInternetStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
                tvInternetStatus.setText(R.string.back_online);
                new Handler().postDelayed(() -> {
                    Animation animation = AnimationUtils.loadAnimation(this, R.anim.enter_up);
                    animation.setAnimationListener(new Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(Animation animation) {
                        }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            tvInternetStatus.setVisibility(View.GONE);
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) {
                        }
                    });
                    tvInternetStatus.startAnimation(animation);
                }, 200);
            }
        } else {
            if (tvInternetStatus != null) {
                tvInternetStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.red));
                tvInternetStatus.setText(R.string.no_internet_connection);
                if (tvInternetStatus.getVisibility() == View.GONE) {
                    Animation animation = AnimationUtils.loadAnimation(this, R.anim.enter_down);
                    animation.setAnimationListener(new Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(Animation animation) {
                        }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            tvInternetStatus.setVisibility(View.VISIBLE);
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) {
                        }
                    });

                    tvInternetStatus.startAnimation(animation);
                }
            }
        }
    }

    private void checkHostLiveOrNot() {
        if (sessionManager.getUser() != null) {
            Call<LiveStreamRoot> call = RetrofitBuilder.create().checkUserLiveOrNot(sessionManager.getUser().getId());
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<LiveStreamRoot> call, Response<LiveStreamRoot> response) {
                    if (response.code() == 200 && response.body() != null) {
                        if (response.body().isStatus() && response.body().getLiveUser() != null) {
                            sessionManager.setIsAudioRoomBackground(true);
                            String data = new Gson().toJson(response.body().getLiveUser());
                            sessionManager.saveLiveUserForBackground(new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class));
                        } else {
                            sessionManager.setIsAudioRoomBackground(false);
                        }
                    }
                }

                @Override
                public void onFailure(Call<LiveStreamRoot> call, Throwable t) {
                    t.printStackTrace();
                }

            });
        }
    }

    public String getWifiIpAddress(Context context) {
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            int ipAddress = wifiInfo.getIpAddress();
            return Formatter.formatIpAddress(ipAddress);
        }
        return null; // Or handle the case where WifiManager is not available
    }
}
