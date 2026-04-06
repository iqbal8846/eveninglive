package com.app.eveninglive.videocall;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.agora.rtc.EventHandler;

import io.agora.rtc.RtcEngine;

public abstract class VideoCallBaseActivity extends BaseActivity implements EventHandler {

    private static final String TAG = "callBaseact";

    @Override
    protected void onStart() {
        super.onStart();
        BaseActivity.STATUS_VIDEO_CALL = true;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BaseActivity.STATUS_VIDEO_CALL = true;
        registerRtcEventHandler(this);
    }

    protected RtcEngine rtcEngine() {
        return application().rtcEngine();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        removeRtcEventHandler(this);

    }
}
