package com.app.eveninglive.utils;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.request.RequestOptions;

/**
 * Custom Glide Module to configure image loading behavior
 * This module helps fix media decoding errors by:
 * 1. Setting preferred image format to RGB_565 (less memory, faster decoding)
 * 2. Enabling detailed logging for debugging
 */
@GlideModule
public class MyAppGlideModule extends AppGlideModule {
    
    @Override
    public void applyOptions(@NonNull Context context, @NonNull GlideBuilder builder) {
        // Use RGB_565 format for faster decoding and less memory usage
        builder.setDefaultRequestOptions(
            new RequestOptions()
                .format(DecodeFormat.PREFER_RGB_565)
                .disallowHardwareConfig() // Disable hardware bitmaps to avoid decoding issues
        );
        
        // Enable logging for debugging
        builder.setLogLevel(Log.DEBUG);
    }

    @Override
    public void registerComponents(@NonNull Context context, @NonNull Glide glide, @NonNull Registry registry) {
        // We don't need to register SVGA here - it's already registered via its own module
        // This method is kept for future custom decoders if needed
    }

    @Override
    public boolean isManifestParsingEnabled() {
        // Disable manifest parsing for better performance
        return false;
    }
}
