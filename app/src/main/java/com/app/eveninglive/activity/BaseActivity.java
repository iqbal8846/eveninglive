package com.app.eveninglive.activity;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.os.Looper;
import android.widget.RelativeLayout;
import android.widget.LinearLayout;
import com.app.eveninglive.socket.GlobalGiftHandler;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGADynamicEntity;
import java.util.Queue;
import java.util.LinkedList;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONObject;
import org.json.JSONException;
import com.app.eveninglive.socket.MySocketManager;
import android.text.TextPaint;
import com.app.eveninglive.socket.LuckyGiftHandler;
import com.google.android.material.imageview.ShapeableImageView;
import com.bumptech.glide.Glide;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.app.eveninglive.MainApplication;
import com.app.eveninglive.NetWorkChangeReceiver;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.agora.rtc.EventHandler;
import com.app.eveninglive.dilog.CustomDialogClass;
import com.app.eveninglive.modelclass.AdsRoot;
import com.app.eveninglive.modelclass.RestResponse;
import com.app.eveninglive.modelclass.StickerRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.socket.CallHandler;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.utils.FloatingButtonService;
import com.app.eveninglive.videocall.CallIncomeActivity;
import com.google.gson.JsonObject;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;
import com.yalantis.ucrop.UCrop;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.engineio.client.transports.Polling;
import io.socket.engineio.client.transports.WebSocket;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public abstract class BaseActivity extends AppCompatActivity implements GlobalGiftHandler, LuckyGiftHandler {
    public static final String TAG = "baseactivirty";
    public static boolean STATUS_VIDEO_CALL = false;
    public static boolean STATUS_LIVE = false;
    public static boolean isPKRunning = false;
    protected SessionManager sessionManager;
    protected UserApiCall userApiCall;
    private NetWorkChangeReceiver netWorkChangeReceiver;
    private static final String SAMPLE_CROPPED_IMAGE_NAME = "cropimage";
    public CustomDialogClass customDialogClass;
    protected final java.util.Queue<JSONObject> luckyGiftQueue = new java.util.LinkedList<>();
    protected boolean isLuckyGiftPlaying = false;
    protected String lastLuckyGiftId = "";
    protected long lastLuckyGiftTime = 0;
    protected final java.util.Set<String> processedGiftIds = new java.util.HashSet<>();
    protected boolean isLuckyGiftEnabled = false; // Set to true in live room activities
    protected SVGAImageView svgaGlobalGiftOverlay;
    protected SVGAImageView svgaSecondaryLuckyOverlay;
    protected SVGAImageView svgaGiftBackgroundOverlay;
    protected View lytGlobalGiftOverlay;
    private ShapeableImageView imgGlobalGiftSenderOverlay;
    private ShapeableImageView imgGlobalGiftReceiverOverlay;
    private TextView tvGlobalGiftSenderOverlay;
    private TextView tvGlobalGiftReceiverOverlay;
    private TextView tvGlobalGiftCount;

    private View lytCpGiftOverlay;
    private SVGAImageView svgaCpGiftBackground;
    private ShapeableImageView imgCpGiftSenderOverlay;
    private ShapeableImageView imgCpGiftReceiverOverlay;
    private TextView tvCpGiftSenderOverlay;
    private TextView tvCpGiftReceiverOverlay;
    private TextView tvCpGiftCount;

    private View lytGlobalAnnouncement;
    private SVGAImageView svgaAnnouncementBackground;
    private TextView tvAnnouncementText;
    private final Handler announcementHandler = new Handler();
    private Runnable announcementRunnable;

    // Lucky Gift Overlay views
    protected View lytLuckyGiftOverlay;
    protected ShapeableImageView imgLuckyGiftUser;
    protected TextView tvLuckyGiftUserName;

    // Lucky Gift Boom notification container (Hayuki style)
    private android.widget.LinearLayout lytLuckyBoomContainer;
    private final Handler luckyBoomHandler = new Handler(Looper.getMainLooper());
    private static final int MAX_LUCKY_BOOM_ROWS = 10;

    private static int announcementIndex = 0;

    CallHandler callHandler = new CallHandler() {
        @Override
        public void onCallRequest(Object[] args1) {
            if (args1 != null) {
                Log.d(TAG, "EVENT_CALL_REQUEST  : " + args1.toString());
                try {

                    JSONObject jsonObject = new JSONObject(args1[0].toString());
                    String userId1 = jsonObject.getString(Const.USERID1);
                    String userId2 = jsonObject.getString(Const.USERID2);
                    String user2Name = jsonObject.getString(Const.USER2_NAME);
                    String user2Image = jsonObject.getString(Const.USER2_IMAGE);
                    String callRoomId = jsonObject.getString(Const.CALL_ROOM_ID);
                    if (userId1.equals(sessionManager.getUser().getId())) {
                        Log.d(TAG, "getGlobalSocket: is In CALl   " + BaseActivity.STATUS_VIDEO_CALL);
                        if (!BaseActivity.STATUS_VIDEO_CALL && !BaseActivity.STATUS_LIVE) {
                            BaseActivity.STATUS_VIDEO_CALL = true;
                            Log.d(TAG, "getGlobalSocket:call Object " + jsonObject);
                            startActivity(new Intent(BaseActivity.this, CallIncomeActivity.class).putExtra(Const.DATA, jsonObject.toString()));
                        } else {
                            // logic here   he is in other call
                        }
                    }
                } catch (JSONException e) {
                    Log.d(TAG, "getGlobalSocket: err " + e.toString());
                    e.printStackTrace();
                }


            }
        }

        @Override
        public void onCallConform(Object[] args) {

        }

        @Override
        public void onCallAnswer(Object[] args) {

        }

        @Override
        public void onCallRecieve(Object[] args) {

        }

        @Override
        public void onCallCancel(Object[] args) {

        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View decorView = getWindow().getDecorView();
        sessionManager = new SessionManager(this);
        userApiCall = new UserApiCall(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        decorView.setOnApplyWindowInsetsListener((v, insets) -> {
            WindowInsets defaultInsets = v.onApplyWindowInsets(insets);
            return defaultInsets.replaceSystemWindowInsets(defaultInsets.getSystemWindowInsetLeft(), 0, defaultInsets.getSystemWindowInsetRight(), defaultInsets.getSystemWindowInsetBottom());
        });
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        setWindowFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);

        MySocketManager.getInstance().addCallHandler(callHandler);
        MySocketManager.getInstance().addGlobalGiftHandler(this);
        MySocketManager.getInstance().addCpGiftHandler(this); // REMOVED redundant handler
        // MySocketManager.getInstance().addLuckyGiftHandler(this); // REMOVED from BaseActivity to stop global lucky gift animations

        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.layout_no_internet, null);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.gravity = Gravity.BOTTOM;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        params.width = WindowManager.LayoutParams.WRAP_CONTENT;
        params.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
        final WindowManager mWindowManager = getWindow().getWindowManager();
        getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        //   mWindowManager.addView(layout, params);
        getWindow().addContentView(layout, params);
        customDialogClass = new CustomDialogClass(this, R.style.customStyle);
        customDialogClass.setCancelable(false);
        customDialogClass.setCanceledOnTouchOutside(false);

    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        LayoutInflater inflater = getLayoutInflater();
        View globalGiftView = inflater.inflate(R.layout.layout_global_gift_overlay, null);
        
        // Use addContentView to layer on top of existing content (from subclass setContentView)
        getWindow().addContentView(globalGiftView, new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT));
        
        lytGlobalGiftOverlay = globalGiftView.findViewById(R.id.lytGlobalGiftOverlay);
        svgaGlobalGiftOverlay = globalGiftView.findViewById(R.id.svgaGlobalGiftOverlay);
        svgaSecondaryLuckyOverlay = globalGiftView.findViewById(R.id.svgaSecondaryLuckyOverlay);
        
        // Lucky Gift Overlay Views
        lytLuckyGiftOverlay = globalGiftView.findViewById(R.id.lytLuckyGiftOverlay);
        imgLuckyGiftUser = globalGiftView.findViewById(R.id.imgLuckyGiftUser);
        tvLuckyGiftUserName = globalGiftView.findViewById(R.id.tvLuckyGiftUserName);
        svgaGiftBackgroundOverlay = globalGiftView.findViewById(R.id.svga_gift_one_to_one_background);
        imgGlobalGiftSenderOverlay = globalGiftView.findViewById(R.id.imgGlobalGiftSenderOverlay);
        imgGlobalGiftReceiverOverlay = globalGiftView.findViewById(R.id.imgGlobalGiftReceiverOverlay);
        tvGlobalGiftSenderOverlay = globalGiftView.findViewById(R.id.tvGlobalGiftSenderOverlay);
        tvGlobalGiftReceiverOverlay = globalGiftView.findViewById(R.id.tvGlobalGiftReceiverOverlay);
        tvGlobalGiftCount = globalGiftView.findViewById(R.id.tvGlobalGiftCount);

        lytCpGiftOverlay = globalGiftView.findViewById(R.id.lytCpGiftOverlay);
        svgaCpGiftBackground = globalGiftView.findViewById(R.id.svga_cp_gift_background);
        imgCpGiftSenderOverlay = globalGiftView.findViewById(R.id.imgCpGiftSenderOverlay);
        imgCpGiftReceiverOverlay = globalGiftView.findViewById(R.id.imgCpGiftReceiverOverlay);
        tvCpGiftSenderOverlay = globalGiftView.findViewById(R.id.tvCpGiftSenderOverlay);
        tvCpGiftReceiverOverlay = globalGiftView.findViewById(R.id.tvCpGiftReceiverOverlay);
        tvCpGiftCount = globalGiftView.findViewById(R.id.tvCpGiftCount);

        lytGlobalAnnouncement = globalGiftView.findViewById(R.id.lytGlobalAnnouncement);
        svgaAnnouncementBackground = globalGiftView.findViewById(R.id.svgaAnnouncementBackground);
        tvAnnouncementText = globalGiftView.findViewById(R.id.tvAnnouncementText);

        // Initialize Lucky Gift Overlay views
        lytLuckyGiftOverlay = globalGiftView.findViewById(R.id.lytLuckyGiftOverlay);
        imgLuckyGiftUser = globalGiftView.findViewById(R.id.imgLuckyGiftUser);
        tvLuckyGiftUserName = globalGiftView.findViewById(R.id.tvLuckyGiftUserName);

        // Lucky Boom Container
        lytLuckyBoomContainer = globalGiftView.findViewById(R.id.lytLuckyBoomContainer);

        startAnnouncementLoop();
    }

    private void startAnnouncementLoop() {

        if (announcementRunnable != null) {
            announcementHandler.removeCallbacks(announcementRunnable);
        }

        announcementRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) {
                    showGlobalAnnouncement();
                    announcementHandler.postDelayed(this, 30000); // Repeat every 3 sec instead of 30
                }
            }
        };

        announcementHandler.postDelayed(announcementRunnable, 5000); // Start sooner
    }


    private void showGlobalAnnouncement() {
        if (isFinishing() || lytGlobalAnnouncement == null) return;

        String[] texts = {
                "Robot jeef win 20k",
                "NJ-Nirob(Official) win 10K",
                "Rubaiya khan win 30k",
                "আতঙ্ক (Official) win 1k",
                "King Malaysia win 40k",
                "Apon (official) win 20K",
                "Global manager win 10K",
                "CS official win 20K",
                "SB samim win 60k",
                "অফিসিয়াল কয়েন সেলার win 25k",
        };

        String[] svgas = {"game_banner.svga"};

        String text = texts[announcementIndex % texts.length];
        String svga = svgas[announcementIndex % svgas.length];
        announcementIndex++;

        tvAnnouncementText.setText(text);
        lytGlobalAnnouncement.setVisibility(View.VISIBLE);

        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        parser.decodeFromAssets(svga, new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoItem) {

                svgaAnnouncementBackground.setVideoItem(videoItem);
                svgaAnnouncementBackground.startAnimation();

                // Sync text animation with SVGA frames
                svgaAnnouncementBackground.setCallback(new com.opensource.svgaplayer.SVGACallback() {
                    @Override
                    public void onFinished() {
                        lytGlobalAnnouncement.setVisibility(View.GONE);
                        svgaAnnouncementBackground.stopAnimation();
                        tvAnnouncementText.setScaleX(1.0f);
                        tvAnnouncementText.setScaleY(1.0f);
                        tvAnnouncementText.setAlpha(1.0f);
                    }

                    @Override
                    public void onPause() {}

                    @Override
                    public void onRepeat() {}

                    @Override
                    public void onStep(int frame, double percentage) {
                        // Create a simple zoom/fade effect for the text that follows the SVGA progress
                        if (percentage < 0.2) {
                            // First 20% - Zoom in and fade in
                            float scale = (float) (percentage / 0.2);
                            tvAnnouncementText.setScaleX(scale);
                            tvAnnouncementText.setScaleY(scale);
                            tvAnnouncementText.setAlpha(scale);
                        } else if (percentage > 0.8) {
                            // Last 20% - Fade out
                            float alpha = (float) ((1.0 - percentage) / 0.2);
                            tvAnnouncementText.setAlpha(alpha);
                        } else {
                            // Middle - Full visible
                            tvAnnouncementText.setScaleX(1.1f); // Pop out slightly
                            tvAnnouncementText.setScaleY(1.1f);
                            tvAnnouncementText.setAlpha(1.0f);
                        }
                    }
                });
            }

            @Override
            public void onError() {
                Log.e(TAG, "SVGA Load Error");
            }
        }, null);
    }



    public static void setWindowFlag(Activity activity, final int bits, boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParams = win.getAttributes();
        if (on) {
            winParams.flags |= bits;
        } else {
            winParams.flags &= ~bits;
        }
        win.setAttributes(winParams);
    }
    public String getDate(long milliSeconds, String dateFormat) {
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }


    public MainApplication getApp() {
        return ((MainApplication) getApplication());
    }

    public void doTransition(int type) {
        if (type == Const.BOTTOM_TO_UP) {

            overridePendingTransition(R.anim.enter_from_bottom, R.anim.exit_none);
        } else if (type == Const.UP_TO_BOTTOM) {
            overridePendingTransition(R.anim.exit_none, R.anim.enter_from_up);

        }

    }

    public void getAdsKeys() {
        Call<AdsRoot> call = RetrofitBuilder.create().getAds();
        call.enqueue(new Callback<AdsRoot>() {
            @Override
            public void onResponse(Call<AdsRoot> call, Response<AdsRoot> response) {
                if (response.code() == 200 && response.body().isStatus()) {
                    if (response.body().getAdvertisement() != null) {
                        sessionManager.saveAds(response.body().getAdvertisement());
                    }
                }
            }

            @Override
            public void onFailure(Call<AdsRoot> call, Throwable t) {
                Log.d(TAG, "onFailure: " + t.getMessage());
            }
        });
    }

    public void getStrickers() {
        Call<StickerRoot> call = RetrofitBuilder.create().getStickers();
        call.enqueue(new Callback<StickerRoot>() {
            @Override
            public void onResponse(Call<StickerRoot> call, Response<StickerRoot> response) {
                if (response.code() == 200 && response.body().isStatus()) {
                    if (!response.body().getSticker().isEmpty()) {
                        RayziUtils.setstickers(response.body().getSticker());
                    }
                }
            }

            @Override
            public void onFailure(Call<StickerRoot> call, Throwable t) {
                Log.d(TAG, "onFailure: " + t.getMessage());
            }
        });
    }

    public boolean isMyServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (FloatingButtonService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    public Socket getGlobalSocket() {
        Log.d(TAG, "getGlobalSocket: start");
        IO.Options options = IO.Options.builder()
                // IO factory options
                .setForceNew(false)
                .setMultiplex(true)

                // low-level engine options
                .setTransports(new String[]{Polling.NAME, WebSocket.NAME})
                .setUpgrade(true)
                .setRememberUpgrade(false)
                .setPath("/socket.io/")
                .setQuery("globalRoom=12021")
                .setExtraHeaders(null)

                // Manager options
                .setReconnection(true)
                .setReconnectionAttempts(Integer.MAX_VALUE)
                .setReconnectionDelay(1_000)
                .setReconnectionDelayMax(5_000)
                .setRandomizationFactor(0.5)
                .setTimeout(20_000)

                // Socket options
                .setAuth(null)
                .build();

        URI uri = URI.create("https://admin.cutelive.site/");
        Socket callSocket = IO.socket(uri, options);
        callSocket.connect();

        callSocket.on(Socket.EVENT_CONNECT, args -> {
            runOnUiThread(() -> {
                if (args != null) {
                    Log.d(TAG, "connected: globelSoket");

                    callSocket.on(Const.EVENT_CALL_REQUEST, args1 -> {
                        if (args1 != null) {
                            Log.d(TAG, "EVENT_CALL_REQUEST  : " + args1.toString());
                            try {

                                JSONObject jsonObject = new JSONObject(args1[0].toString());
                                String userId1 = jsonObject.getString(Const.USERID1);
                                String userId2 = jsonObject.getString(Const.USERID2);
                                String user2Name = jsonObject.getString(Const.USER2_NAME);
                                String user2Image = jsonObject.getString(Const.USER2_IMAGE);
                                String callRoomId = jsonObject.getString(Const.CALL_ROOM_ID);
                                if (userId1.equals(sessionManager.getUser().getId())) {
                                    Log.d(TAG, "getGlobalSocket: is In CALl   " + BaseActivity.STATUS_VIDEO_CALL);
                                    if (!BaseActivity.STATUS_VIDEO_CALL) {
                                        BaseActivity.STATUS_VIDEO_CALL = true;
                                        Log.d(TAG, "getGlobalSocket:call Object " + jsonObject);
                                        startActivity(new Intent(BaseActivity.this, CallIncomeActivity.class).putExtra(Const.DATA, jsonObject.toString()));
                                    } else {
                                        // logic here   he is in other call
                                    }
                                }
                            } catch (JSONException e) {
                                Log.d(TAG, "getGlobalSocket: err " + e.toString());
                                e.printStackTrace();
                            }


                        }
                    });
                }
            });
        });
        return callSocket;
    }


    public void makeOnlineUser() {
        if (sessionManager.getBooleanValue(Const.ISLOGIN)) {
            try {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("userId", sessionManager.getUser().getId());
                Call<RestResponse> call = RetrofitBuilder.create().makeOnlineUser(jsonObject);
                call.enqueue(new Callback<RestResponse>() {
                    @Override
                    public void onResponse(Call<RestResponse> call, Response<RestResponse> response) {
                        if (response.code() == 200) {
                            if (response.body().isStatus()) {
                                Log.d(TAG, "onResponse: user online now");
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<RestResponse> call, Throwable t) {
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    protected MainApplication application() {
        return (MainApplication) getApplication();
    }

    protected void registerRtcEventHandler(EventHandler handler) {
        application().registerEventHandler(handler);
    }

    protected void removeRtcEventHandler(EventHandler handler) {
        application().removeEventHandler(handler);
    }

    public void onClickBack(View view) {
        onBackPressed();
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
        Log.d(TAG, "showHideInternet: " + isOnline);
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

    public void startCropActivity(@androidx.annotation.NonNull Uri uri) {
        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), SAMPLE_CROPPED_IMAGE_NAME + System.currentTimeMillis() + ".png"))).useSourceImageAspectRatio();
        UCrop.Options options = new UCrop.Options();
        options.setActiveControlsWidgetColor(ContextCompat.getColor(this, R.color.pink));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.pink));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.blacklight));
        options.setToolbarColor(ContextCompat.getColor(this, R.color.blacklight));
        options.setCropFrameColor(ContextCompat.getColor(this, R.color.blackpure));
        options.setDimmedLayerColor(ContextCompat.getColor(this, R.color.blackpure));
        options.setCompressionFormat(Bitmap.CompressFormat.PNG);
        uCrop.withOptions(options);
        uCrop.start(this);
    }

    public void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(this).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.permission_explain_camera);
                } else if (deniedList.contains(Manifest.permission.READ_MEDIA_IMAGES)) {
                    message = this.getString(R.string.permission_explain_gallery);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.permission_explain_camera);
                    } else if (deniedList.contains(Manifest.permission.READ_MEDIA_IMAGES)) {
                        message = this.getString(R.string.permission_explain_gallery);
                    } else if (deniedList.contains(Manifest.permission.READ_MEDIA_IMAGES)) {
                        message = this.getString(R.string.permission_explain_gallery);
                    }
                } else {
                    message = this.getString(R.string.permission_explain_camera_mic);
                }
            }
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.settings_camera);
                } else if (deniedList.contains(Manifest.permission.READ_MEDIA_IMAGES)) {
                    message = this.getString(R.string.settings_images);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.settings_camera);
                    } else if (deniedList.contains(Manifest.permission.READ_MEDIA_IMAGES)) {
                        message = this.getString(R.string.settings_images);
                    }
                } else {
                    message = this.getString(R.string.settings_camera_mic);
                }
            }
            scope.showForwardToSettingsDialog(deniedList, message, getString(R.string.settings),
                    getString(R.string.cancel));
        }).request(new RequestCallback() {
            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList);
                }
            }
        });
    }

    public String getRealPathFromURI(Uri contentURI) {
        String result = null;
        try {
            Cursor cursor = getContentResolver().query(contentURI, null, null, null, null);
            if (cursor == null) {
                result = contentURI.getPath();
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        int idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA);
                        // idx == -1 means column doesn't exist (Android 10+ scoped storage)
                        if (idx >= 0) {
                            result = cursor.getString(idx);
                        }
                    }
                } finally {
                    cursor.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static boolean isRTL(Context context) {

        Configuration config = context.getResources().getConfiguration();
        if (config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            return true;
        } else {
            return false;
        }
    }

    public double getFileSizeInMB(Uri fileUri) {
        Cursor returnCursor = getContentResolver().query(fileUri, null, null, null, null);
        int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
        returnCursor.moveToFirst();
        long size = returnCursor.getLong(sizeIndex);
        returnCursor.close();
        double sizeInMB = (double) size / (1024 * 1024); // Divide by 1,048,576 to get size in MB
        return sizeInMB;
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (announcementRunnable != null) {
            announcementHandler.removeCallbacks(announcementRunnable);
        }

        MySocketManager.getInstance().removeCallHandler(callHandler);
        MySocketManager.getInstance().removeGlobalGiftHandler(this);
        MySocketManager.getInstance().removeCpGiftHandler(this);
        MySocketManager.getInstance().removeLuckyGiftHandler(this);
        
        // Force hide all lucky gift overlays when destroying activity
        hideLuckyGiftOverlay();
        if (lytLuckyGiftOverlay != null) {
            lytLuckyGiftOverlay.setVisibility(View.GONE);
        }
        if (svgaGlobalGiftOverlay != null) {
            svgaGlobalGiftOverlay.setVisibility(View.GONE);
            svgaGlobalGiftOverlay.clearAnimation();
        }
        if (svgaSecondaryLuckyOverlay != null) {
            svgaSecondaryLuckyOverlay.setVisibility(View.GONE);
            svgaSecondaryLuckyOverlay.clearAnimation();
        }
        Log.d(TAG, "onDestroy: Force hid all lucky gift overlays including text");
    }

    @Override
    protected void onStop() {
        super.onStop();
        
        // Force hide all lucky gift overlays when stopping activity
        hideLuckyGiftOverlay();
        if (lytLuckyGiftOverlay != null) {
            lytLuckyGiftOverlay.setVisibility(View.GONE);
        }
        if (svgaGlobalGiftOverlay != null) {
            svgaGlobalGiftOverlay.setVisibility(View.GONE);
            svgaGlobalGiftOverlay.clearAnimation();
        }
        if (svgaSecondaryLuckyOverlay != null) {
            svgaSecondaryLuckyOverlay.setVisibility(View.GONE);
            svgaSecondaryLuckyOverlay.clearAnimation();
        }
        Log.d(TAG, "onStop: Force hid all lucky gift overlays including text");
    }


    @Override
    protected void onResume() {
        super.onResume();
        MySocketManager.getInstance().addGlobalGiftHandler(this);
        MySocketManager.getInstance().addCpGiftHandler(cpGiftHandler);
        MySocketManager.getInstance().addLuckyGiftHandler(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MySocketManager.getInstance().removeGlobalGiftHandler(this);
        MySocketManager.getInstance().removeCpGiftHandler(cpGiftHandler);
        MySocketManager.getInstance().removeLuckyGiftHandler(this);
        
        // Force hide all lucky gift overlays when leaving room
        hideLuckyGiftOverlay();
        if (lytLuckyGiftOverlay != null) {
            lytLuckyGiftOverlay.setVisibility(View.GONE);
        }
        if (svgaGlobalGiftOverlay != null) {
            svgaGlobalGiftOverlay.setVisibility(View.GONE);
            svgaGlobalGiftOverlay.clearAnimation();
        }
        if (svgaSecondaryLuckyOverlay != null) {
            svgaSecondaryLuckyOverlay.setVisibility(View.GONE);
            svgaSecondaryLuckyOverlay.clearAnimation();
        }
        Log.d(TAG, "onPause: Force hid all lucky gift overlays including text");
    }

    @Override
    public void onGlobalGift(Object[] args) {
        if (isFinishing() || isDestroyed()) return;
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (args != null && args[0] != null) {
                try {
                     Log.d(TAG, "onGlobalGift: Received global gift event: " + args[0].toString());
                     JSONObject jsonObject = new JSONObject(args[0].toString());
                     
                     JSONObject giftObjG = jsonObject.optJSONObject("gift");
                     boolean isCPGiftG = jsonObject.optBoolean("isCPGift", false) || 
                                          jsonObject.optBoolean("isCP", false) || 
                                          jsonObject.optString("giftType", "").equalsIgnoreCase("cp") ||
                                          (giftObjG != null && (giftObjG.optString("categoryName", "").toLowerCase().contains("cp") || 
                                          giftObjG.optString("categoryName", "").toLowerCase().contains("couple")));
                     
                     if (isCPGiftG) {
                         cpGiftHandler.onGlobalGift(args);
                         return;
                     }

                     // Show overlay
                     if (lytCpGiftOverlay != null) lytCpGiftOverlay.setVisibility(View.GONE);
                     if (lytGlobalGiftOverlay != null) lytGlobalGiftOverlay.setVisibility(View.VISIBLE);
                     Log.d(TAG, "onGlobalGift: Banner set to VISIBLE");
                     
                     // Parse data - matching actual server format from logcat and fallback keys
                     String senderName = jsonObject.optString("senderName", jsonObject.optString("userName", "User"));
                     String receiverName = jsonObject.optString("receiverName", jsonObject.optString("receiverUserName", "User"));
                     String senderImage = jsonObject.optString("senderImage", jsonObject.optString("image", ""));
                     String receiverImage = jsonObject.optString("receiverImage", "");
                     
                     // Try giftCount first, fallback to coin value
                     int giftCount = jsonObject.optInt("giftCount", 0);
                     if (giftCount == 0) {
                         giftCount = jsonObject.optInt("coin", 1);
                     }
                     
                     // Load sender image
                     if (!senderImage.isEmpty() && !isFinishing() && !isDestroyed()) {
                         String imageUrl = senderImage.startsWith("http") ? senderImage : Const.IMAGE_URL + senderImage;
                         
                         Glide.with(this)
                             .load(imageUrl)
                             .placeholder(R.drawable.a_profile)
                             .error(R.drawable.a_profile)
                             .circleCrop()
                             .diskCacheStrategy(DiskCacheStrategy.ALL)
                             .into(imgGlobalGiftSenderOverlay);
                     } else if (imgGlobalGiftSenderOverlay != null) {
                         imgGlobalGiftSenderOverlay.setImageResource(R.drawable.a_profile);
                     }

                     // Load receiver image
                     if (!receiverImage.isEmpty() && !isFinishing() && !isDestroyed()) {
                         String imageUrl = receiverImage.startsWith("http") ? receiverImage : Const.IMAGE_URL + receiverImage;

                         Glide.with(this)
                             .load(imageUrl)
                             .placeholder(R.drawable.a_profile)
                             .error(R.drawable.a_profile)
                             .circleCrop()
                             .diskCacheStrategy(DiskCacheStrategy.ALL)
                             .into(imgGlobalGiftReceiverOverlay);
                     } else if (imgGlobalGiftReceiverOverlay != null) {
                         imgGlobalGiftReceiverOverlay.setImageResource(R.drawable.a_profile);
                     }
                     
                     if (tvGlobalGiftSenderOverlay != null) tvGlobalGiftSenderOverlay.setText(senderName);
                     if (tvGlobalGiftReceiverOverlay != null) tvGlobalGiftReceiverOverlay.setText(receiverName);
                     if (tvGlobalGiftCount != null) {
                        tvGlobalGiftCount.setText("x" + giftCount);

                        // Apply Gradient to Gift Count
                        Shader textShader = new LinearGradient(0, 0, 0, tvGlobalGiftCount.getTextSize(),
                                new int[]{
                                        Color.parseColor("#FFEB3B"),
                                        Color.parseColor("#FF9800"),
                                        Color.parseColor("#F44336")
                                }, null, Shader.TileMode.CLAMP);
                        tvGlobalGiftCount.getPaint().setShader(textShader);
                     }
                     
                     // Load and play background SVGA
                     if (!isFinishing() && !isDestroyed()) {
                         SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                         parser.decodeFromAssets("svga_gift_one_to_one.svga", new SVGAParser.ParseCompletion() {
                             @Override
                             public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                                 if (isFinishing() || isDestroyed()) return;
                                 svgaGiftBackgroundOverlay.setVideoItem(videoItem);
                                 svgaGiftBackgroundOverlay.stepToFrame(0, true);
                                 svgaGiftBackgroundOverlay.startAnimation();
                             }

                             @Override
                             public void onError() {
                                 Log.e(TAG, "onError: Failed to load global gift background SVGA");
                             }
                         }, null);
                     }

                     Log.d(TAG, "onGlobalGift Displayed: " + senderName + " -> " + receiverName + " x" + giftCount);
                     
                     // Hide after 8 seconds
                     new Handler().postDelayed(() -> {
                         if (isFinishing() || isDestroyed()) return;
                         if (lytGlobalGiftOverlay != null) lytGlobalGiftOverlay.setVisibility(View.GONE);
                         if (svgaGiftBackgroundOverlay != null) {
                             svgaGiftBackgroundOverlay.stepToFrame(0, false);
                             svgaGiftBackgroundOverlay.pauseAnimation();
                         }
                     }, 8000);
                     
                } catch (Exception e) {
                    Log.e(TAG, "onGlobalGift: Error processing gift", e);
                }
            } else {
                Log.w(TAG, "onGlobalGift: Received null or empty args");
            }
        });
    }

    @Override
    public void onLuckyGift(Object[] args) {
        runOnUiThread(() -> {
            if (args != null && args[0] != null) {
                try {
                    String rawJson = args[0].toString();
                    Log.d(TAG, "onLuckyGift: Received raw data: " + rawJson);
                    JSONObject jsonObject = new JSONObject(rawJson);

                    // Robust totalSent parsing
                    double totalSentVal = jsonObject.optDouble("totalSent", 0.0);
                    int totalSent = (int) totalSentVal;
                    Log.d(TAG, "onLuckyGift: Parsed totalSent=" + totalSent + " (from " + totalSentVal + ")");

                    // Rule: Permit AR series (>= 250) AND reback series (5, 10, 20, 50, 100) to play as Lucky Gifts via global socket.
                    boolean isGlobalLucky = totalSent >= 250 || totalSent == 5 || totalSent == 10 || totalSent == 20 || totalSent == 50 || totalSent == 100;
                    if (!isGlobalLucky) {
                        Log.d(TAG, "onLuckyGift: Skipping non-global lucky gift (" + totalSent + "). Only AR and reback series are global.");
                        return;
                    }

                    String eventHash = String.valueOf(rawJson.hashCode());

                    if (eventHash.equals(lastLuckyGiftId) && (System.currentTimeMillis() - lastLuckyGiftTime < 1500)) {
                        Log.d(TAG, "onLuckyGift: Skipping rapid socket duplicate: " + eventHash);
                        return;
                    }

                    lastLuckyGiftId = eventHash;
                    lastLuckyGiftTime = System.currentTimeMillis();

                    luckyGiftQueue.add(jsonObject);
                    Log.d(TAG, "onLuckyGift: Added to queue (size=" + luckyGiftQueue.size() + "). Triggering process...");
                    processNextLuckyGift();
                } catch (JSONException e) {
                    Log.e(TAG, "onLuckyGift: JSON Exception: " + e.getMessage());
                }
            }
        });
    }


    private void processNextLuckyGift() {
        if (isLuckyGiftPlaying) {
            Log.d(TAG, "processNextLuckyGift: Already playing, waiting for finish.");
            return;
        }
        if (luckyGiftQueue.isEmpty()) {
            Log.d(TAG, "processNextLuckyGift: Queue is empty.");
            return;
        }
        
        isLuckyGiftPlaying = true;
        JSONObject jsonObject = luckyGiftQueue.poll();
        if (jsonObject == null) {
            isLuckyGiftPlaying = false;
            return;
        }

        try {
            int totalSent = (int) jsonObject.optDouble("totalSent", 0.0);
            String name = jsonObject.optString("name", "");
            String image = jsonObject.optString("image", "");
            
            Log.d(TAG, "processNextLuckyGift: STARTING -> totalSent=" + totalSent + ", user=" + name);

            String svgaName = "";
            String secondarySvgaName = "";
            
            if (totalSent == 5) svgaName = "hel_reback_gift_multiple5.svga";
            else if (totalSent == 10) svgaName = "hel_reback_gift_multiple10.svga";
            else if (totalSent == 20) svgaName = "hel_reback_gift_multiple20.svga";
            else if (totalSent == 50) svgaName = "hel_reback_gift_multiple50.svga";
            else if (totalSent == 100) svgaName = "hel_reback_gift_multiple100.svga";
            else if (totalSent == 250) {
                svgaName = "ar250.svga";
                secondarySvgaName = "hel_reback_gift_multiple250.svga";
            }
            else if (totalSent == 500) {
                svgaName = "ar500.svga";
                secondarySvgaName = "hel_reback_gift_multiple500.svga";
            }
            else if (totalSent == 1000) {
                svgaName = "ar1000.svga";
                secondarySvgaName = "hel_reback_gift_multiple1000.svga";
            }
            else if (totalSent == 2000) {
                // If 2000 exists in future, it can be handled similarly
                svgaName = "ar1000.svga"; // Fallback
                secondarySvgaName = "hel_reback_gift_multiple1000.svga"; 
            }
            else {
                Log.d(TAG, "processNextLuckyGift: No matching SVGA for totalSent=" + totalSent);
                isLuckyGiftPlaying = false;
                processNextLuckyGift();
                return;
            }
            
            Log.d(TAG, "processNextLuckyGift: Selected SVGAs: " + svgaName + " | " + secondarySvgaName);

            // Directly play main AR gift
            playMainLuckyGift(svgaName, secondarySvgaName, name, image, totalSent);

        } catch (Exception e) {
            Log.e(TAG, "processNextLuckyGift: Error: " + e.getMessage());
            isLuckyGiftPlaying = false;
            processNextLuckyGift();
        }
    }



    private void playMainLuckyGift(String svgaName, String secondarySvgaName, String name, String image, int totalSent) {
        if (isFinishing() || isDestroyed()) return;
        Log.d(TAG, "playMainLuckyGift: Loading Primary=" + svgaName + ", Secondary=" + secondarySvgaName);
        
        if (svgaGlobalGiftOverlay == null) {
            Log.e(TAG, "playMainLuckyGift: svgaGlobalGiftOverlay is null!");
            isLuckyGiftPlaying = false;
            processNextLuckyGift();
            return;
        }

        svgaGlobalGiftOverlay.setVisibility(View.VISIBLE);
        svgaGlobalGiftOverlay.bringToFront();
        svgaGlobalGiftOverlay.setLoops(1);

        if (totalSent >= 250) {
            showLuckyGiftOverlay(name, image);
        }

        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        
        // Play Secondary if exists (e.g. Reback series on top of AR series)
        if (secondarySvgaName != null && !secondarySvgaName.isEmpty() && svgaSecondaryLuckyOverlay != null) {
            svgaSecondaryLuckyOverlay.setVisibility(View.VISIBLE);
            svgaSecondaryLuckyOverlay.bringToFront();
            svgaSecondaryLuckyOverlay.setLoops(1);
            
            parser.decodeFromAssets(secondarySvgaName, new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                    getLuckyDynamicEntity(name, image, (dynamicEntity) -> {
                        SVGADrawable drawable = new SVGADrawable(videoItem, dynamicEntity);
                        svgaSecondaryLuckyOverlay.setImageDrawable(drawable);
                        svgaSecondaryLuckyOverlay.startAnimation();
                    });
                    
                    svgaSecondaryLuckyOverlay.setCallback(new com.opensource.svgaplayer.SVGACallback() {
                        @Override public void onPause() {}
                        @Override public void onStep(int i, double v) {}
                        @Override public void onRepeat() {}
                        @Override public void onFinished() {
                            svgaSecondaryLuckyOverlay.setVisibility(View.GONE);
                        }
                    });
                }
                @Override public void onError() {
                    svgaSecondaryLuckyOverlay.setVisibility(View.GONE);
                }
            }, null);
        }

        // Play Primary
        parser.decodeFromAssets(svgaName, new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                Log.d(TAG, "playMainLuckyGift: " + svgaName + " onComplete");
                getLuckyDynamicEntity(name, image, (dynamicEntity) -> {
                    SVGADrawable drawable = new SVGADrawable(videoItem, dynamicEntity);
                    svgaGlobalGiftOverlay.setImageDrawable(drawable);
                    svgaGlobalGiftOverlay.startAnimation();
                });

                svgaGlobalGiftOverlay.setCallback(new com.opensource.svgaplayer.SVGACallback() {
                    @Override public void onPause() {}
                    @Override public void onStep(int i, double v) {}
                    @Override public void onRepeat() {}
                    @Override public void onFinished() {
                        Log.d(TAG, "playMainLuckyGift: " + svgaName + " onFinished");
                        svgaGlobalGiftOverlay.setVisibility(View.GONE);
                        hideLuckyGiftOverlay();
                        isLuckyGiftPlaying = false;
                        processNextLuckyGift();
                    }
                });
            }

            @Override
            public void onError() {
                Log.e(TAG, "playMainLuckyGift: Failed to load " + svgaName);
                svgaGlobalGiftOverlay.setVisibility(View.GONE);
                hideLuckyGiftOverlay();
                isLuckyGiftPlaying = false;
                processNextLuckyGift();
            }
        }, null);
    }



    protected void showLuckyGiftOverlay(String name, String image) {
        if (isFinishing() || isDestroyed()) return;
        Log.d(TAG, "showLuckyGiftOverlay: Called with name=" + name + ", image=" + image);
        if (lytLuckyGiftOverlay != null) {
            // Force visibility
            lytLuckyGiftOverlay.setVisibility(View.VISIBLE);
            lytLuckyGiftOverlay.bringToFront();
            
            // Set text with logging
            tvLuckyGiftUserName.setText(name);
            Log.d(TAG, "showLuckyGiftOverlay: Text set to: " + tvLuckyGiftUserName.getText());
            
            // Load image
            if (!isFinishing() && !isDestroyed()) {
                String imageUrl = image.startsWith("http") ? image : Const.IMAGE_URL + image;
                try {
                    Glide.with(this).load(imageUrl).circleCrop().into(imgLuckyGiftUser);
                } catch (Exception e) {
                    Log.e(TAG, "showLuckyGiftOverlay: Glide error: " + e.getMessage());
                }
            }
            
            // Check visibility after setting
            Log.d(TAG, "showLuckyGiftOverlay: Overlay visibility=" + lytLuckyGiftOverlay.getVisibility());
            Log.d(TAG, "showLuckyGiftOverlay: Text visibility=" + tvLuckyGiftUserName.getVisibility());
            Log.d(TAG, "showLuckyGiftOverlay: Image visibility=" + imgLuckyGiftUser.getVisibility());
            Log.d(TAG, "showLuckyGiftOverlay: Overlay set to VISIBLE for " + name);
        } else {
            Log.e(TAG, "showLuckyGiftOverlay: lytLuckyGiftOverlay is null!");
        }
    }

    protected void hideLuckyGiftOverlay() {
        if (lytLuckyGiftOverlay != null) {
            lytLuckyGiftOverlay.setVisibility(View.GONE);
            Log.d(TAG, "hideLuckyGiftOverlay: Hiding overlay");
        }
    }

    /**
     * Shows a Hayuki-style Lucky Gift Boom row:
     * background=super_boom_banner | senderImg -> receiverImg | giftImg | x<count>
     * Up to MAX_LUCKY_BOOM_ROWS rows simultaneously, each auto-removed after 1 second.
     */
    protected void showLuckyBoom(String senderImg, String receiverImg, String giftImg, int count) {
        if (isFinishing() || isDestroyed() || lytLuckyBoomContainer == null) return;
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;

            // Limit to MAX rows
            while (lytLuckyBoomContainer.getChildCount() >= MAX_LUCKY_BOOM_ROWS) {
                lytLuckyBoomContainer.removeViewAt(0);
            }

            // Inflate a new boom row
            View row = LayoutInflater.from(this).inflate(R.layout.item_lucky_gift_boom, lytLuckyBoomContainer, false);

            com.google.android.material.imageview.ShapeableImageView imgSender = row.findViewById(R.id.imgBoomSender);
            com.google.android.material.imageview.ShapeableImageView imgReceiver = row.findViewById(R.id.imgBoomReceiver);
            android.widget.ImageView imgGiftView = row.findViewById(R.id.imgBoomGift);
            android.widget.TextView tvCount = row.findViewById(R.id.tvBoomCount);

            // Sender image
            if (!senderImg.isEmpty()) {
                String url = senderImg.startsWith("http") ? senderImg : Const.IMAGE_URL + senderImg;
                Log.d(TAG, "showLuckyBoom: Sender URL: " + url);
                Glide.with(this).load(url).placeholder(R.drawable.a_profile).circleCrop().into(imgSender);
            }

            // Receiver image
            if (!receiverImg.isEmpty()) {
                String url = receiverImg.startsWith("http") ? receiverImg : Const.IMAGE_URL + receiverImg;
                Log.d(TAG, "showLuckyBoom: Receiver URL: " + url);
                Glide.with(this).load(url).placeholder(R.drawable.a_profile).circleCrop().into(imgReceiver);
            } else {
                imgReceiver.setImageResource(R.drawable.a_profile);
            }

            // Gift image
            if (!giftImg.isEmpty()) {
                String url = giftImg.startsWith("http") ? giftImg : Const.IMAGE_URL + giftImg;
                Log.d(TAG, "showLuckyBoom: Gift URL: " + url);
                Glide.with(this).load(url).placeholder(R.drawable.a_profile).into(imgGiftView);
            } else {
                imgGiftView.setImageResource(R.drawable.a_profile);
            }

            // Count
            tvCount.setText("x " + count);

            // Slide-in animation from left
            android.view.animation.TranslateAnimation slideIn = new android.view.animation.TranslateAnimation(
                    -400f, 0f, 0f, 0f);
            slideIn.setDuration(250);
            row.startAnimation(slideIn);

            lytLuckyBoomContainer.addView(row);
            lytLuckyBoomContainer.setVisibility(View.VISIBLE);

            // Auto-remove after 1 second
            luckyBoomHandler.postDelayed(() -> {
                if (isFinishing() || isDestroyed() || lytLuckyBoomContainer == null) return;
                android.view.animation.AlphaAnimation fadeOut = new android.view.animation.AlphaAnimation(1f, 0f);
                fadeOut.setDuration(200);
                fadeOut.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
                    @Override public void onAnimationStart(android.view.animation.Animation a) {}
                    @Override public void onAnimationRepeat(android.view.animation.Animation a) {}
                    @Override public void onAnimationEnd(android.view.animation.Animation a) {
                        lytLuckyBoomContainer.removeView(row);
                        if (lytLuckyBoomContainer.getChildCount() == 0) {
                            lytLuckyBoomContainer.setVisibility(View.GONE);
                        }
                    }
                });
                row.startAnimation(fadeOut);
            }, 1000);
        });
    }

    protected SVGADynamicEntity getLuckyDynamicEntity(String name, String image, DynamicEntityCallback callback) {
        SVGADynamicEntity dynamicEntity = new SVGADynamicEntity();
        if (isFinishing() || isDestroyed()) {
            callback.onReady(dynamicEntity);
            return dynamicEntity;
        }
        
        TextPaint textPaint = new TextPaint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(44);
        textPaint.setFakeBoldText(true);
        textPaint.setAntiAlias(true);
        textPaint.setShadowLayer(5, 2, 2, Color.BLACK);

        // Debug log to check data
        Log.d(TAG, "getLuckyDynamicEntity: name=" + name + ", image=" + image);

        // Try more possible keys for AR series
        String[] nameKeys = {"1", "name", "userName", "username", "prop_name", "txt_name", "text_name", "user_name", "nick_name", "lucky_name", "text", "user", "sender", "player"};
        for (String key : nameKeys) {
            dynamicEntity.setDynamicText(name, textPaint, key);
        }

        if (!isFinishing() && !isDestroyed()) {
            String imageUrl = image.startsWith("http") ? image : Const.IMAGE_URL + image;
            Log.d(TAG, "Loading image from URL: " + imageUrl);
            
            try {
                Glide.with(getApplicationContext()).asBitmap().load(imageUrl).circleCrop().into(new com.bumptech.glide.request.target.CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable com.bumptech.glide.request.transition.Transition<? super Bitmap> transition) {
                        if (isFinishing() || isDestroyed()) return;
                        String[] imgKeys = {"2", "avatar", "userAvatar", "user_avatar", "prop_avatar", "img_avatar", "image_avatar", "img_user", "user_icon", "head_image", "lucky_avatar", "pic", "photo", "profile", "userpic"};
                        for (String key : imgKeys) {
                            dynamicEntity.setDynamicImage(resource, key);
                        }
                        callback.onReady(dynamicEntity);
                    }
                    @Override
                    public void onLoadCleared(@Nullable android.graphics.drawable.Drawable p) {}
                    @Override
                    public void onLoadFailed(@Nullable android.graphics.drawable.Drawable e) {
                        callback.onReady(dynamicEntity);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "getLuckyDynamicEntity Glide error: " + e.getMessage());
                callback.onReady(dynamicEntity);
            }
        } else {
            callback.onReady(dynamicEntity);
        }
        return dynamicEntity;
    }

    protected interface DynamicEntityCallback {
        void onReady(SVGADynamicEntity dynamicEntity);
    }

    private GlobalGiftHandler cpGiftHandler = args -> {
        if (isFinishing() || isDestroyed()) return;
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (args != null && args[0] != null) {
                try {
                    Log.d(TAG, "onCpGift: Received CP gift event: " + args[0].toString());
                    JSONObject jsonObject = new JSONObject(args[0].toString());

                    // Show overlay
                    if (lytGlobalGiftOverlay != null) lytGlobalGiftOverlay.setVisibility(View.GONE);
                    if (lytCpGiftOverlay != null) lytCpGiftOverlay.setVisibility(View.VISIBLE);
                    Log.d(TAG, "onCpGift: Banner set to VISIBLE");

                    // Parse data
                    String senderName = jsonObject.optString("senderName", jsonObject.optString("userName", "User"));
                    String receiverName = jsonObject.optString("receiverName", jsonObject.optString("receiverUserName", "User"));
                    String senderImage = jsonObject.optString("senderImage", jsonObject.optString("image", ""));
                    String receiverImage = jsonObject.optString("receiverImage", "");

                    int giftCount = jsonObject.optInt("giftCount", 0);
                    if (giftCount == 0) {
                        giftCount = jsonObject.optInt("coin", 1);
                    }

                    // Load sender image
                    if (!senderImage.isEmpty() && !isFinishing() && !isDestroyed()) {
                        String imageUrl = senderImage.startsWith("http") ? senderImage : Const.IMAGE_URL + senderImage;

                        Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.a_profile)
                                .error(R.drawable.a_profile)
                                .circleCrop()
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .into(imgCpGiftSenderOverlay);
                    } else if (imgCpGiftSenderOverlay != null) {
                        imgCpGiftSenderOverlay.setImageResource(R.drawable.a_profile);
                    }

                    // Load receiver image
                    if (!receiverImage.isEmpty() && !isFinishing() && !isDestroyed()) {
                        String imageUrl = receiverImage.startsWith("http") ? receiverImage : Const.IMAGE_URL + receiverImage;

                        Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.a_profile)
                                .error(R.drawable.a_profile)
                                .circleCrop()
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .into(imgCpGiftReceiverOverlay);
                    } else if (imgCpGiftReceiverOverlay != null) {
                        imgCpGiftReceiverOverlay.setImageResource(R.drawable.a_profile);
                    }

                    if (tvCpGiftSenderOverlay != null) tvCpGiftSenderOverlay.setText(senderName);
                    if (tvCpGiftReceiverOverlay != null) tvCpGiftReceiverOverlay.setText(receiverName);
                    if (tvCpGiftCount != null) {
                        tvCpGiftCount.setText("x" + giftCount);

                        // Apply Gradient to Gift Count
                        Shader textShader = new LinearGradient(0, 0, 0, tvCpGiftCount.getTextSize(),
                                new int[]{
                                        Color.parseColor("#FFEB3B"),
                                        Color.parseColor("#FF9800"),
                                        Color.parseColor("#F44336")
                                }, null, Shader.TileMode.CLAMP);
                        tvCpGiftCount.getPaint().setShader(textShader);
                    }

                    // Load and play background SVGA for CP Gift
                    if (!isFinishing() && !isDestroyed()) {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromAssets("gift_cp_banner_2.svga", new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                                if (isFinishing() || isDestroyed()) return;
                                svgaCpGiftBackground.setVideoItem(videoItem);
                                svgaCpGiftBackground.stepToFrame(0, true);
                                svgaCpGiftBackground.startAnimation();
                            }

                            @Override
                            public void onError() {
                                Log.e(TAG, "onError: Failed to load CP gift background SVGA");
                            }
                        }, null);
                    }

                    Log.d(TAG, "onCpGift Displayed: " + senderName + " -> " + receiverName + " x" + giftCount);

                    // Hide after 8 seconds
                    new Handler().postDelayed(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (lytCpGiftOverlay != null) lytCpGiftOverlay.setVisibility(View.GONE);
                        if (svgaCpGiftBackground != null) {
                            svgaCpGiftBackground.stepToFrame(0, false);
                            svgaCpGiftBackground.pauseAnimation();
                        }
                    }, 8000);

                } catch (Exception e) {
                    Log.e(TAG, "onCpGift: Error processing gift", e);
                }
            }
        });
    };

}
