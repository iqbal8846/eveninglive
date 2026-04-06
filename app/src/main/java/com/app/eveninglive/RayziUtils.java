package com.app.eveninglive;

import android.text.TextUtils;
import android.widget.TextView;

import com.app.eveninglive.modelclass.StickerRoot;

import java.util.ArrayList;
import java.util.List;

public class RayziUtils {


    public static void incriseDecriseCount(TextView tvFollowrs, boolean isFollow) {
        if (!tvFollowrs.getText().toString().isEmpty()) {
            int followrs = Integer.parseInt(tvFollowrs.getText().toString());
            if (isFollow) {
                followrs = followrs + 1;
                tvFollowrs.setText(String.valueOf(followrs));
            } else {
                if (followrs > 0) {
                    followrs = followrs - 1;
                    tvFollowrs.setText(String.valueOf(followrs));
                }
            }
        }
    }
    public static String convertSecondsToHMmSs(long seconds) {
        long s = seconds % 60;
        long m = (seconds / 60) % 60;
        long h = (seconds / (60 * 60)) % 24;
        return String.format("%d:%02d:%02d", h, m, s);
    }


    public static String getTimeFromSeconds(int seconds) {
        int p1 = seconds % 60;
        int p2 = seconds / 60;
        int p3 = p2 % 60;
        p2 = p2 / 60;

        String sec;
        String hour;
        String min;
        if (p1 < 10) {
            sec = "0" + p1;
        } else {
            sec = String.valueOf(p1);
        }
        if (p2 < 10) {
            hour = "0" + p2;
        } else {
            hour = String.valueOf(p2);
        }
        if (p3 < 10) {
            min = "0" + p3;
        } else {
            min = String.valueOf(p3);
        }
        return hour + ":" + min + ":" + sec;

    }

    public static int getImageFromNumber(int count) {
        if (count == 10) {
            return R.drawable.x10;
        } else if (count == 9) {
            return R.drawable.x9;
        } else if (count == 8) {
            return R.drawable.x8;
        } else if (count == 7) {
            return R.drawable.x7;
        } else if (count == 6) {
            return R.drawable.x6;
        } else if (count == 5) {
            return R.drawable.x5;
        } else if (count == 4) {
            return R.drawable.x4;
        } else if (count == 3) {
            return R.drawable.x3;
        } else if (count == 2) {
            return R.drawable.x2;
        } else {
            return R.drawable.x1;
        }

    }
    public static void marqueeText(TextView tvName) {
        tvName.setSelected(true);
        tvName.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        tvName.setSingleLine(true);
        tvName.setMarqueeRepeatLimit(-1); // Set -1 for infinite marquee
        tvName.setFocusable(true);
        tvName.setFocusableInTouchMode(true);
        tvName.setWidth(150);
    }

    private static List<StickerRoot.StickerItem> sticker = new ArrayList<>();

    public static List<StickerRoot.StickerItem> getSticker() {
        return sticker;
    }

    public static void setstickers(List<StickerRoot.StickerItem> sticker) {
        RayziUtils.sticker = sticker;
    }

    public enum Privacy {
        PUBLIC, FOLLOWRS, PRIVATE
    }

    public static String format(long n) {
        if (n < 1000) return String.valueOf(n);
        if (n >= 1_000_000_000) {
            double val = (double) n / 1_000_000_000.0;
            return val % 1 == 0 ? String.format("%.0fB", val) : String.format("%.1fB", val);
        } else if (n >= 1_000_000) {
            double val = (double) n / 1_000_000.0;
            return val % 1 == 0 ? String.format("%.0fM", val) : String.format("%.1fM", val);
        } else if (n >= 1_000) {
            double val = (double) n / 1_000.0;
            return val % 1 == 0 ? String.format("%.0fK", val) : String.format("%.1fK", val);
        } else {
            return String.valueOf(n);
        }
    }
}
