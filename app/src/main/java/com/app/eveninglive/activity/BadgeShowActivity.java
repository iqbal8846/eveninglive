package com.app.eveninglive.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ActivityBadgeShowBinding;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import com.bumptech.glide.Glide;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.URL;
import java.util.List;

public class BadgeShowActivity extends BaseActivity {

    ActivityBadgeShowBinding binding;
    UserApiCall userApiCall;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_badge_show);

        sessionManager = new SessionManager(this);
        userApiCall = new UserApiCall(this);

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        loadBadges();
    }

    private void loadBadges() {
        if (sessionManager.getUser() == null) return;

        userApiCall.getUserBadges(sessionManager.getUser().getId(), new UserApiCall.OnGuestUserApiListner() {
            @Override
            public void onTagsGetted(List<GuestProfileRoot.UploadTag> tags) {
                if (tags != null && !tags.isEmpty()) {
                    binding.badgeContainer.removeAllViews();
                    for (GuestProfileRoot.UploadTag tag : tags) {
                        displayBadge(tag);
                    }
                }
            }

            @Override
            public void onUserGetted(GuestProfileRoot.User user) {
                if (user != null && user.getUploadTags() != null) {
                    onTagsGetted(user.getUploadTags());
                }
            }

            @Override
            public void onFailure() {
                Log.e("BadgeShowActivity", "onFailure: Failed to load badges");
            }
        });
    }

    private void displayBadge(GuestProfileRoot.UploadTag tag) {
        String type = tag.getType() != null ? tag.getType() : "";
        String frame = tag.getFrame() != null ? tag.getFrame() : "";
        String text = tag.getText() != null ? tag.getText() : "";

        if ("svga".equalsIgnoreCase(type)) {
            SVGAImageView svgaView = new SVGAImageView(this);
            int size = (int) (150 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(0, 20, 0, 20);
            svgaView.setLayoutParams(lp);
            svgaView.setLoops(0);
            try {
                SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
                parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                        svgaView.setImageDrawable(drawable);
                        svgaView.startAnimation();
                    }
                    @Override
                    public void onError() {}
                }, null);
            } catch (Exception e) {}
            binding.badgeContainer.addView(svgaView);
        } else if ("image".equalsIgnoreCase(type) || !frame.isEmpty()) {
            ImageView iv = new ImageView(this);
            int size = (int) (120 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(0, 20, 0, 20);
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            String url = frame.startsWith("http") ? frame : (Const.IMAGE_URL + frame);
            Glide.with(this).load(url).into(iv);
            binding.badgeContainer.addView(iv);
        }

        if (text != null && !text.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText(text);
            tv.setTextColor(getResources().getColor(R.color.white));
            tv.setTextSize(18);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 10, 0, 30);
            tv.setLayoutParams(lp);
            binding.badgeContainer.addView(tv);
        }
    }
}
