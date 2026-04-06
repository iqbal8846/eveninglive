package com.app.eveninglive.audioLive;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.modelclass.GiftCount;
import com.bumptech.glide.Glide;
import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ItemSeatBinding;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.agora.rtc.IRtcEngineEventHandler;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatHolder> {
    private static final Object PAYLOAD_ANIMATION = new Object();


    private static final String TAG = "SeatAdapter";
    private Context context;
    private List<PkAudioLiveUserRoot.UsersItem.SeatItem> seatList = new ArrayList<>();

    private List<GiftCount> giftCounts = new ArrayList<>();
    private List<PkAudioLiveUserRoot.UsersItem> userList = new ArrayList<>();
    private SessionManager sessionManager;
    private onSeatClick onSeatClick;

    public SeatAdapter(Context context, SessionManager sessionManager) {
        this.context = context;
        this.sessionManager = sessionManager;
    }

    public void setOnSeatClick(onSeatClick onSeatClick) {
        this.onSeatClick = onSeatClick;
    }

    @NonNull
    @Override
    public SeatHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSeatBinding binding = ItemSeatBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SeatHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatHolder holder, int position) {
        onBindViewHolder(holder, position, new ArrayList<>());
    }

    @Override
    public void onBindViewHolder(@NonNull SeatHolder holder, int position, @NonNull List<Object> payloads) {
        PkAudioLiveUserRoot.UsersItem.SeatItem seatItem = seatList.get(position);

        if (!payloads.isEmpty()) {
            for (Object payload : payloads) {
                if (payload == PAYLOAD_ANIMATION) {
                    if (seatItem.isAnimate()) {
                        startAnimation(holder.binding, seatItem);
                    } else {
                        stopAnimation(holder.binding);
                    }
                }
            }
            return;
        }

        Log.d(TAG, "onBindViewHolder: seatItem.isMute() " + seatItem.isMute());

        // Set the seat image
        setImage(seatItem, holder.binding);

        // Set the seat name
        holder.binding.nameCount.setText(getNameText(seatItem));
        RayziUtils.marqueeText(holder.binding.nameCount);

        // Handle speaking animation (Removed handleSpeakingAnimation call as it was redundant/conflicting)
        if (seatItem.isAnimate()) {
            startAnimation(holder.binding, seatItem);
        } else {
            stopAnimation(holder.binding);
        }

        // Set click listeners
        holder.binding.image.setOnClickListener(view -> {
            onSeatClick.OnClickSeat(seatItem, position);
        });
    }


    @Override
    public int getItemCount() {
        return seatList.size();
    }

    public void onAudioVolumeIndication(IRtcEngineEventHandler.AudioVolumeInfo[] speakers) {
        for (IRtcEngineEventHandler.AudioVolumeInfo info : speakers) {
            onAudioVolumeIndicationSingle(info);
        }
    }

    public void onAudioVolumeIndicationSingle(IRtcEngineEventHandler.AudioVolumeInfo info) {
        for (int i = 0; i < seatList.size(); i++) {
            if (info.uid == seatList.get(i).getAgoraUid()) {
                // If already animating, just let the existing timer handle it or we can refresh it.
                // To prevent excessive notifyItemChanged, we only notify if it's currently false
                // or after some interval.
                if (!seatList.get(i).isAnimate()) {
                    seatList.get(i).setAnimate(true);
                    notifyItemChanged(i, PAYLOAD_ANIMATION);
                }
                return; // Found and handled
            }
        }
    }



    private void setImage(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, ItemSeatBinding binding) {
        Log.d(TAG, "setImage: " + seatItem.toString());

        boolean isMuted = seatItem.isMute() == 1 || seatItem.isMute() == 2;

        if (seatItem.isReserved()) {
            Glide.with(context).load(seatItem.getImage()).circleCrop().into(binding.userImage);

            // Show avatar frame
            String frameUrl = seatItem.getAvatarFrame();
            if (frameUrl != null && !frameUrl.isEmpty()) {
                binding.userImage.setPadding(5, 5, 5, 5);
                binding.avatarFrameImage.setVisibility(View.VISIBLE);
                
                String fullUrl = frameUrl.startsWith("http") ? frameUrl : com.app.eveninglive.retrofit.Const.IMAGE_URL + frameUrl;
                
                if (frameUrl.endsWith(".svga")) {
                    setSvg(frameUrl, binding.avatarFrameImage, context);
                } else {
                    // Check if already loading/showing this URL via Glide
                    if (binding.avatarFrameImage.getTag() == null || !binding.avatarFrameImage.getTag().equals(fullUrl)) {
                        binding.avatarFrameImage.setTag(fullUrl);
                        // Clear SVGA animation if switching from SVGA to Glide
                        binding.avatarFrameImage.stopAnimation();
                        binding.avatarFrameImage.setImageDrawable(null);
                        Glide.with(context).load(fullUrl).into(binding.avatarFrameImage);
                    }
                }
            } else {
                binding.userImage.setPadding(0, 0, 0, 0);
                binding.avatarFrameImage.setVisibility(View.GONE);
                binding.avatarFrameImage.setTag(null);
                binding.avatarFrameImage.setImageDrawable(null);
                binding.avatarFrameImage.stopAnimation();
            }


            binding.lnLike.setVisibility(View.VISIBLE);
            
            try {
                long coins = Long.parseLong(seatItem.getCoins());
                binding.likeCount.setText(formatNumber(coins));
            } catch (Exception e) {
                binding.likeCount.setText(seatItem.getCoins());
            }

            // Show mute icon in center for reserved seats (including host seat)
            binding.muteMicSeat.setVisibility(isMuted ? View.VISIBLE : View.GONE);
            binding.ivMute.setVisibility(View.GONE);
        } else if (!seatItem.isReserved() && !seatItem.isLock()) {
            Glide.with(context).load(R.drawable.popup_mic_mode).into(binding.userImage);
            binding.avatarFrameImage.setVisibility(View.GONE);
            binding.lnLike.setVisibility(View.GONE);
            binding.muteMicSeat.setVisibility(View.GONE);
            binding.userImage.setPadding(0, 0, 0, 0);
            
            // Show mute icon in bottom right for empty seats if muted
            binding.ivMute.setVisibility(isMuted ? View.VISIBLE : View.GONE);
        } else if (seatItem.isLock()) {
            Glide.with(context).load(R.drawable.audio_lock).into(binding.userImage);
            binding.avatarFrameImage.setVisibility(View.GONE);
            binding.ivMute.setVisibility(View.GONE);
            binding.lnLike.setVisibility(View.GONE);
            binding.muteMicSeat.setVisibility(View.GONE);
            binding.userImage.setPadding(0, 0, 0, 0);
        }


        if (seatItem.isReactionRunning()) {
            Glide.with(context).load(seatItem.getReactionImage()).into(binding.imgHostReaction);
        } else {
            binding.imgHostReaction.setImageDrawable(null);
        }
    }

    private void startAnimation(ItemSeatBinding binding, PkAudioLiveUserRoot.UsersItem.SeatItem seatItem) {
        if (binding.animationView1.getVisibility() != View.VISIBLE) {
            binding.animationView1.setVisibility(View.VISIBLE);
        }
        
        // Remove existing callbacks to reset the timer if we are still speaking
        new Handler(Looper.getMainLooper()).removeCallbacksAndMessages(seatItem);
        
        Runnable hideRunnable = () -> {
            binding.animationView1.setVisibility(View.GONE);
            seatItem.setAnimate(false);
        };
        
        // Use the seatItem as a token so we can cancel this specific animation
        new Handler(Looper.getMainLooper()).postAtTime(hideRunnable, seatItem, android.os.SystemClock.uptimeMillis() + 1500);
    }


    private void stopAnimation(ItemSeatBinding binding) {
        binding.animationView1.setVisibility(View.GONE);
    }

    public String getNameText(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem) {
        if (seatItem.isReserved()) {
            String name = seatItem.getName();
            if (name == null || name.isEmpty() || name.equalsIgnoreCase("null")) {
                return String.valueOf(seatItem.getPosition() + 1);
            }
            return name;
        } else {
            // For empty seats, display position + 1
            int displayNumber = seatItem.getPosition() + 1;
            Log.d(TAG, "getNameText: position=" + seatItem.getPosition() + ", displayNumber=" + displayNumber);
            
            return String.valueOf(displayNumber);
        }
    }

    public void addData(List<PkAudioLiveUserRoot.UsersItem.SeatItem> seat) {
        seatList.clear();
        seatList.addAll(seat);
        notifyDataSetChanged();
    }

    public List<PkAudioLiveUserRoot.UsersItem.SeatItem> getList() {
        return seatList;
    }

    @Override
    public void onViewRecycled(@NonNull SeatHolder holder) {
        super.onViewRecycled(holder);
        try {
            if (holder.binding != null && holder.binding.avatarFrameImage != null) {
                holder.binding.avatarFrameImage.stopAnimation();
                holder.binding.avatarFrameImage.clear();
                holder.binding.avatarFrameImage.setImageDrawable(null);
                holder.binding.avatarFrameImage.setTag(null);
            }
            if (holder.binding != null && holder.binding.userImage != null) {
                Glide.with(context).clear(holder.binding.userImage);
            }
        } catch (Exception e) {
            Log.e(TAG, "onViewRecycled: " + e.getMessage());
        }
    }

    public void addGift(String id, String coins) {
        for (PkAudioLiveUserRoot.UsersItem.SeatItem seatItem : seatList) {
            if (seatItem.getUserId() != null) {
                if (seatItem.getUserId().equals(id)) {
                    seatItem.setCoins(coins);
                    notifyDataSetChanged();
                }
            }
        }
    }

    public void addGiftCount(List<GiftCount> gifts) {
        giftCounts.addAll(gifts);
        notifyDataSetChanged();
    }

    public void updateData(List<PkAudioLiveUserRoot.UsersItem.SeatItem> seat) {
        seatList.clear();
        
        // Remove duplicates based on userId and position
        Set<String> seenUserIds = new HashSet<>();
        Set<Integer> seenPositions = new HashSet<>();
        
        for (PkAudioLiveUserRoot.UsersItem.SeatItem seatItem : seat) {
            String userId = seatItem.getUserId();
            Integer position = seatItem.getPosition();
            
            boolean isUserIdValid = userId != null && !userId.trim().isEmpty() && !userId.equalsIgnoreCase("null") && !userId.equals("0");

            // Skip if we've already seen this valid userId or this position
            if ((isUserIdValid && seenUserIds.contains(userId)) || 
                (position != null && seenPositions.contains(position))) {
                Log.d(TAG, "updateData: Skipping duplicate seat - userId: " + userId + ", position: " + position);
                continue;
            }
            
            if (isUserIdValid) {
                seenUserIds.add(userId);
            }
            if (position != null) {
                seenPositions.add(position);
            }
            
            seatList.add(seatItem);
            
            // User requested to see toast for seat 1 (position 0)
            if (position != null && position == 0) {
                try {
                    //Toast.makeText(context, "Seat 1 loaded, userId: " + userId, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                  //  Log.e(TAG, "Toast error: ", e);
                }
            }
        }
        
        checkMuteValues();
        notifyDataSetChanged();
    }

    public void checkMuteValues() {
        for (int i = 0; i < seatList.size(); i++) {
            PkAudioLiveUserRoot.UsersItem.SeatItem seatItem = seatList.get(i);
            Log.d(TAG, "Position: " + i + " | isMute: " + seatItem.isMute());
        }
    }

    private String formatNumber(long num) {
        if (num >= 1_000_000_000) {
            double val = (double) num / 1_000_000_000.0;
            return val % 1 == 0 ? String.format("%.0fB", val) : String.format("%.1fB", val);
        } else if (num >= 1_000_000) {
            double val = (double) num / 1_000_000.0;
            return val % 1 == 0 ? String.format("%.0fM", val) : String.format("%.1fM", val);
        } else if (num >= 1_000) {
            double val = (double) num / 1_000.0;
            return val % 1 == 0 ? String.format("%.0fK", val) : String.format("%.1fK", val);
        } else {
            return String.valueOf(num);
        }
    }

    private void setSvg(String avatar, SVGAImageView svgImage, Context context) {
        if (avatar == null || avatar.isEmpty() || svgImage == null) {
            if (svgImage != null) {
                svgImage.setTag(null);
                svgImage.setImageDrawable(null);
                svgImage.stopAnimation();
                svgImage.setVisibility(View.GONE);
            }
            return;
        }
        
        String fullUrl = avatar.startsWith("http") ? avatar : com.app.eveninglive.retrofit.Const.IMAGE_URL + avatar;
        
        // Prevent flickering: check if already loading/playing this URL
        if (svgImage.getTag() != null && svgImage.getTag().equals(fullUrl)) {
            if (svgImage.getVisibility() != View.VISIBLE) svgImage.setVisibility(View.VISIBLE);
            return;
        }
        
        svgImage.setTag(fullUrl);
        svgImage.setVisibility(View.VISIBLE);
        
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        try {
            parser.decodeFromURL(new URL(fullUrl), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        // Double check if the tag matches in case of recycling
                        if (fullUrl.equals(svgImage.getTag())) {
                            SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                            svgImage.setImageDrawable(drawable);
                            svgImage.startAnimation();
                        }
                    });
                }

                @Override
                public void onError() {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (fullUrl.equals(svgImage.getTag())) {
                            svgImage.setTag(null);
                            svgImage.setVisibility(View.GONE);
                        }
                    });
                }
            }, null);
        } catch (MalformedURLException e) {
            svgImage.setTag(null);
            svgImage.setVisibility(View.GONE);
            Log.e(TAG, "setSvg: Malformed URL: " + fullUrl);
        }
    }


    public static class SeatHolder extends RecyclerView.ViewHolder {
        ItemSeatBinding binding;

        public SeatHolder(ItemSeatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public interface onSeatClick {
        void OnClickSeat(PkAudioLiveUserRoot.UsersItem.SeatItem seatItem, int position);
    }
}
