package com.app.eveninglive.utils;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;

import com.bumptech.glide.Glide;
import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemUserprofileImageviewBinding;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;

public class UserProfileImageView extends RelativeLayout {

    ItemUserprofileImageviewBinding binding;

    public UserProfileImageView(Context context) {
        super(context);
        init();
    }

    public UserProfileImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }


    public UserProfileImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    public UserProfileImageView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.item_userprofile_imageview, null, false);
        binding.imguser.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_round_pink));
        addView(binding.getRoot());
    }

    private void init() {
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.item_userprofile_imageview, null, false);
        addView(binding.getRoot());
    }

    public void setUserImage(String profileImage, String avatarFrame, int padding) {
        android.util.Log.d("UserProfileImageView", "==================== setUserImage CALLED ====================");
        android.util.Log.d("UserProfileImageView", "Profile Image URL: '" + profileImage + "'");
        android.util.Log.d("UserProfileImageView", "Avatar Frame: '" + avatarFrame + "'");
        android.util.Log.d("UserProfileImageView", "Padding: " + padding);

        if (binding != null) {
            if (profileImage != null && !profileImage.isEmpty()) {
                String fullUrl = profileImage;

                if (!profileImage.startsWith("http")) {
                    fullUrl = com.app.eveninglive.retrofit.Const.IMAGE_URL + profileImage;
                }

                String encodedUrl = fullUrl;
                try {
                    // Handle special characters in URLs (like spaces or non-ASCII chars)
                    if (fullUrl.contains(" ") || !fullUrl.matches("^[\\x00-\\x7F]*$")) {
                        String baseUrlPart = fullUrl.substring(0, fullUrl.lastIndexOf("/") + 1);
                        String fileName = fullUrl.substring(fullUrl.lastIndexOf("/") + 1);
                        encodedUrl = baseUrlPart + java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
                        android.util.Log.d("UserProfileImageView", "Encoded URL: " + encodedUrl);
                    }
                } catch (Exception e) {
                    android.util.Log.e("UserProfileImageView", "URL Encoding failed", e);
                }

                android.util.Log.d("UserProfileImageView", "Loading: " + encodedUrl);
                boolean isValid = true;
                if (getContext() instanceof android.app.Activity) {
                    android.app.Activity activity = (android.app.Activity) getContext();
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        isValid = false;
                    }
                }

                if (isValid) {
                    Glide.with(getContext().getApplicationContext())
                            .asBitmap()
                            .load(encodedUrl)
                            .placeholder(R.drawable.profile_placeholder)
                            .error(R.drawable.profile_placeholder)
                            .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.DATA)
                            .circleCrop()
                            .listener(new com.bumptech.glide.request.RequestListener<android.graphics.Bitmap>() {
                                @Override
                                public boolean onLoadFailed(@Nullable com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.Bitmap> target, boolean isFirstResource) {
                                    android.util.Log.e("UserProfileImageView", "❌ FAILED: " + profileImage, e);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(android.graphics.Bitmap resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.Bitmap> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                                    android.util.Log.d("UserProfileImageView", "✅ SUCCESS from " + dataSource);
                                    return false;
                                }
                            })
                            .into(binding.imguser);
                }
            } else {
                android.util.Log.w("UserProfileImageView", "⚠️ Profile image is empty");
                binding.imguser.setImageResource(R.drawable.profile_placeholder);
            }
            if (avatarFrame != null && !avatarFrame.isEmpty()) {
                binding.imguser.setPadding(padding, padding, padding, padding);
                binding.imguser.setBackground(ContextCompat.getDrawable(getContext(), R.color.transparent));
                binding.imgvip.setVisibility(VISIBLE);
                
                String fullUrl = avatarFrame.startsWith("http") ? avatarFrame : com.app.eveninglive.retrofit.Const.IMAGE_URL + avatarFrame;

                if (avatarFrame.endsWith(".svga")) {
                    setSvg(avatarFrame, binding.imgvip, getContext());
                } else {
                    // Check tag to avoid redundant Glide load
                    if (binding.imgvip.getTag() == null || !binding.imgvip.getTag().equals(fullUrl)) {
                        binding.imgvip.setTag(fullUrl);
                        // Clean up SVGA animation if switching from SVGA to Glide
                        binding.imgvip.stopAnimation();
                        binding.imgvip.setImageDrawable(null);
                        
                        boolean isAvatarValid = true;
                        if (getContext() instanceof android.app.Activity) {
                            android.app.Activity activity = (android.app.Activity) getContext();
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                isAvatarValid = false;
                            }
                        }
                        if (isAvatarValid) {
                            Glide.with(getContext().getApplicationContext()).load(fullUrl).into(binding.imgvip);
                        }
                    }
                }
            } else {
                binding.imguser.setPadding(0, 0, 0, 0);
                binding.imgvip.setVisibility(GONE);
                binding.imgvip.setTag(null);
                binding.imgvip.setImageDrawable(null);
                binding.imgvip.stopAnimation();
            }

        } else {
            android.util.Log.e("UserProfileImageView", "❌ Binding is NULL!");
        }
        android.util.Log.d("UserProfileImageView", "========================================================");
    }

    private void setSvg(String avatar, SVGAImageView svgImage, Context context) {
        if (avatar == null || avatar.isEmpty() || svgImage == null) return;

        String fullUrl = avatar.startsWith("http") ? avatar : com.app.eveninglive.retrofit.Const.IMAGE_URL + avatar;

        // Prevent flickering: check if already loading/playing this URL
        if (svgImage.getTag() != null && svgImage.getTag().equals(fullUrl)) {
            return;
        }

        svgImage.setTag(fullUrl);
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL(fullUrl), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        // Double check if the tag matches
                        if (fullUrl.equals(svgImage.getTag())) {
                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                            svgImage.setImageDrawable(drawable);
                            svgImage.startAnimation();
                        }
                    });
                }

                @Override
                public void onError() {
                    if (fullUrl.equals(svgImage.getTag())) {
                        svgImage.setTag(null);
                    }
                }
            }, null);
        } catch (OutOfMemoryError oom) {
            System.gc(); // Hint GC to free memory
            svgImage.setTag(null);
            android.util.Log.e("UserProfileImageView", "setSvg: OutOfMemoryError loading SVGA: " + fullUrl);
        } catch (MalformedURLException e) {
            svgImage.setTag(null);
            android.util.Log.e("UserProfileImageView", "setSvg: Malformed URL: " + fullUrl);
        }
    }
}
