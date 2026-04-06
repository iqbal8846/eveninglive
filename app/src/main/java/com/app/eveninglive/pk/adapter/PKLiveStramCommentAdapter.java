package com.app.eveninglive.pk.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ItemLivestramCommentBinding;
import com.app.eveninglive.modelclass.PKLiveStramComment;
import com.app.eveninglive.modelclass.SVipPlanRoot;
import com.app.eveninglive.modelclass.UserRoot;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.SVGADrawable;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.modelclass.GuestProfileRoot;

public class PKLiveStramCommentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = "PKLiveStramCommentAdapter";
    private static final int VIEW1 = 1;
    private static final int VIEW2 = 2;
    SessionManager sessionManager;
    List<PKLiveStramComment> comments = new ArrayList<>();
    private static HashMap<String, List<GuestProfileRoot.UploadTag>> userTagsCache = new HashMap<>();
    OnCommentClickListner onCommentClickListner;
    private Context context;
    private String hostLiveStreamingId;
    private boolean isPkOn;

    @Override
    public int getItemViewType(int position) {
        if (comments.get(position) == null) return VIEW1;
        return VIEW2;
    }

    public OnCommentClickListner getOnCommentClickListner() {
        return onCommentClickListner;
    }

    public void setOnCommentClickListner(OnCommentClickListner onCommentClickListner) {
        this.onCommentClickListner = onCommentClickListner;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        sessionManager = new SessionManager(context);
        if (viewType == VIEW1) {
            return new NoticeViewHOlder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livestream_comment_1, parent, false));
        }
        return new CommentViewHOlder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livestram_comment, parent, false));

    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        if (holder instanceof CommentViewHOlder) {
            ((CommentViewHOlder) holder).setCommentData(position);
        }
    }


    @Override
    public int getItemCount() {
        return comments.size();
    }

    public void addSingleComment(PKLiveStramComment liveStramCommentDummy, String liveHostId, boolean isPkOn) {
        this.comments.add(0, liveStramCommentDummy);
        this.hostLiveStreamingId = liveHostId;
        this.isPkOn = isPkOn;
        notifyItemInserted(0);
    }

    public interface OnCommentClickListner {
        void onClickCommet(UserRoot.User userDummy);
    }

    public class NoticeViewHOlder extends RecyclerView.ViewHolder {
        public NoticeViewHOlder(@NonNull View itemView) {
            super(itemView);
        }
    }

    public class CommentViewHOlder extends RecyclerView.ViewHolder {
        ItemLivestramCommentBinding binding;

        public CommentViewHOlder(@NonNull View itemView) {
            super(itemView);
            binding = ItemLivestramCommentBinding.bind(itemView);

        }

        public void setCommentData(int position) {
            PKLiveStramComment pkLiveComment = comments.get(position);

            if (pkLiveComment.getUser() != null) {
                UserRoot.User user = pkLiveComment.getUser();
                SVipPlanRoot.SVipPlanItem svipItem = user.getSvipItem();

                if (svipItem == null && user.getActiveSvipId() != null && !user.getActiveSvipId().isEmpty()) {
                    List<SVipPlanRoot.SVipPlanItem> allPlans = sessionManager.getSvipPlanList();
                    if (allPlans != null) {
                        for (SVipPlanRoot.SVipPlanItem plan : allPlans) {
                            if (plan.getId() != null && plan.getId().equals(user.getActiveSvipId())) {
                                svipItem = plan;
                                break;
                            }
                        }
                    }
                }

                if (svipItem != null) {
                    // Load SVIP Badge
                    if (svipItem.getBadge() != null && !svipItem.getBadge().isEmpty()) {
                        binding.ivSvipBadge.setVisibility(View.VISIBLE);
                        Glide.with(context)
                                .load("https://admin.cutelive.site/" + svipItem.getBadge())
                                .into(binding.ivSvipBadge);
                    } else {
                        binding.ivSvipBadge.setVisibility(View.GONE);
                    }

                    // Load SVIP Frame
                    try {
                        com.opensource.svgaplayer.SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        parser.decodeFromURL(new URL("https://admin.cutelive.site/" + svipItem.getFrame()), new com.opensource.svgaplayer.SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull com.opensource.svgaplayer.SVGAVideoEntity svgaVideoEntity) {
                                com.opensource.svgaplayer.SVGADrawable drawable = new com.opensource.svgaplayer.SVGADrawable(svgaVideoEntity);
                                binding.ivUserImg.setImageDrawable(drawable);
                                binding.ivUserImg.startAnimation();
                                binding.ivUserImg.setVisibility(View.VISIBLE);
                            }

                            @Override
                            public void onError() {
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        e.printStackTrace();
                    }

                    // Load comment background
                    String msgBoxUrl = svipItem.getmsgBox();
                    if (msgBoxUrl == null || msgBoxUrl.isEmpty()) {
                        msgBoxUrl = svipItem.getentryEffect();
                    }

                    if (msgBoxUrl != null && !msgBoxUrl.isEmpty()) {
                        binding.layTvComment.setBackground(null);
                        if (msgBoxUrl.endsWith(".svga")) {
                            binding.ivCommentStaticBg.setVisibility(View.GONE);
                            try {
                                com.opensource.svgaplayer.SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                                parser.decodeFromURL(new URL("https://admin.cutelive.site/" + msgBoxUrl), new com.opensource.svgaplayer.SVGAParser.ParseCompletion() {
                                    @Override
                                    public void onComplete(@NonNull com.opensource.svgaplayer.SVGAVideoEntity svgaVideoEntity) {
                                        com.opensource.svgaplayer.SVGADrawable drawable = new com.opensource.svgaplayer.SVGADrawable(svgaVideoEntity);
                                        binding.ivCommentBg.setImageDrawable(drawable);
                                        binding.ivCommentBg.startAnimation();
                                        binding.ivCommentBg.setVisibility(View.VISIBLE);
                                    }

                                    @Override
                                    public void onError() {
                                    }
                                }, null);
                            } catch (MalformedURLException e) {
                                e.printStackTrace();
                            }
                        } else {
                            binding.ivCommentStaticBg.setVisibility(View.VISIBLE);
                            binding.ivCommentBg.setVisibility(View.GONE);
                            Glide.with(context)
                                    .load("https://admin.cutelive.site/" + msgBoxUrl)
                                    .into(binding.ivCommentStaticBg);
                        }
                    } else {
                        binding.ivCommentStaticBg.setVisibility(View.GONE);
                        binding.ivCommentBg.setVisibility(View.GONE);
                        binding.layTvComment.setBackgroundResource(R.drawable.bg_comment_item);
                    }
                } else {
                    // FALLBACK: Non-SVIP User
                    binding.ivSvipBadge.setVisibility(View.GONE);
                    binding.ivCommentStaticBg.setVisibility(View.GONE);
                    binding.ivCommentBg.setVisibility(View.GONE);
                    binding.layTvComment.setBackgroundResource(R.drawable.bg_comment_item);
                }

                if (user.getLevel() != null) {
                    Glide.with(context)
                            .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + user.getLevel().getImage())
                            .apply(MainApplication.requestOptions)
                            .into(binding.ivLevel);
                    binding.ivLevel.setVisibility(View.VISIBLE);
                } else {
                    binding.ivLevel.setVisibility(View.GONE);
                }

                // Render User Tags
                String currentUserId = user.getId();
                if (currentUserId == null || currentUserId.isEmpty()) {
                    currentUserId = user.getUniqueId();
                }

                // Store requested ID to prevent recycling mismatch
                binding.tagsContainer.setTag(currentUserId);

                if (currentUserId != null && !currentUserId.isEmpty()) {
                    if (userTagsCache.containsKey(currentUserId)) {
                        renderTags(userTagsCache.get(currentUserId), binding, context);
                    } else {
                        // Fetch tags if not in cache
                        final String requestId = currentUserId;
                        UserApiCall userApiCall = new UserApiCall(context);
                        userApiCall.getUserTags(requestId, new UserApiCall.OnGuestUserApiListner() {
                            @Override
                            public void onUserGetted(GuestProfileRoot.User user) {}

                            @Override
                            public void onTagsGetted(List<GuestProfileRoot.UploadTag> tags) {
                                userTagsCache.put(requestId, tags != null ? tags : new ArrayList<>());
                                new Handler(Looper.getMainLooper()).post(() -> {
                                     // Check if this ViewHolder is still showing the same user
                                     if (requestId.equals(binding.tagsContainer.getTag())) {
                                         renderTags(tags, binding, context);
                                         addIntrinsicTags(user, binding.tagsContainer, context);
                                     }
                                });
                            }

                            @Override
                            public void onFailure() {
                                userTagsCache.put(requestId, new ArrayList<>());
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (requestId.equals(binding.tagsContainer.getTag())) {
                                        hideTagsContainer(binding);
                                        addIntrinsicTags(user, binding.tagsContainer, context);
                                    }
                                });
                            }
                        });
                    }
                } else {
                    hideTagsContainer(binding);
                }

                if (userTagsCache.containsKey(currentUserId)) {
                    addIntrinsicTags(user, binding.tagsContainer, context);
                }
            }

            if (pkLiveComment.isJoined()) {
                binding.tvComment.setText("Joined");
            } else {
                binding.tvComment.setText(pkLiveComment.getComment());
            }

            binding.imgReaction.setVisibility(View.GONE);

            Log.d(TAG, "setCommentData: isPkOn ====" + isPkOn);
            Log.d(TAG, "setCommentData: liveHostId " + hostLiveStreamingId + "=======================" + sessionManager.getUser().getId());
            Log.d(TAG, "setCommentData: getLiveStreamingId " + pkLiveComment.getLiveStreamingId());
            Log.d(TAG, "setCommentData: .getAvatarFrameImage() " + pkLiveComment.getUser().getAvatarFrameImage());

            binding.tvName.setText(pkLiveComment.getUser().getName());

            if (pkLiveComment.getType() != null && pkLiveComment.getType().equals("reaction")) {
                binding.tvComment.setText(R.string.reacted);
                binding.tvName.setText(pkLiveComment.getUser().getName());
                binding.tvJoined.setVisibility(View.GONE);
                binding.imgReaction.setVisibility(View.VISIBLE);
                Glide.with(context)
                        .load(pkLiveComment.getReaction())
                        .into(binding.imgReaction);
            } else {
                if (pkLiveComment.isJoined() && !pkLiveComment.getComment().isEmpty()) {
                    binding.tvJoined.setText(pkLiveComment.getComment());
                    binding.tvName.setVisibility(View.GONE);
                    binding.tvJoined.setVisibility(View.VISIBLE);
                    binding.imgReaction.setVisibility(View.GONE);
                    binding.layUserImage.setVisibility(View.GONE);
                    binding.layTvComment.setVisibility(View.GONE);
                    binding.tvJoined.setTextColor(context.getResources().getColor(R.color.green_light));
                } else if (pkLiveComment.isJoined()) {
                    binding.tvJoined.setText(R.string.enter_a_room);
                    binding.tvName.setText(pkLiveComment.getUser().getName() + " :");
                    binding.tvName.setVisibility(View.VISIBLE);
                    binding.tvJoined.setVisibility(View.VISIBLE);
                    binding.imgReaction.setVisibility(View.GONE);
                    binding.layTvComment.setVisibility(View.GONE);
                    binding.layUserImage.setVisibility(View.VISIBLE);
                    binding.tvJoined.setTextColor(context.getResources().getColor(R.color.white));
            } else if (pkLiveComment.getType() != null && pkLiveComment.getType().equals("dice")) {
                binding.tvName.setText(pkLiveComment.getUser().getName());
                binding.tvJoined.setVisibility(View.GONE);
                binding.imgReaction.setVisibility(View.VISIBLE);
                binding.layTvComment.setVisibility(View.GONE);
                int diceRes = context.getResources().getIdentifier(pkLiveComment.getComment(), "drawable", context.getPackageName());
                if (diceRes != 0) {
                    Glide.with(context)
                            .load(diceRes)
                            .into(binding.imgReaction);
                }
            } else {
                binding.tvJoined.setVisibility(View.GONE);
                binding.tvName.setVisibility(View.VISIBLE);
                binding.imgReaction.setVisibility(View.GONE);
                binding.layTvComment.setVisibility(View.VISIBLE);
                binding.layUserImage.setVisibility(View.VISIBLE);
                binding.tvComment.setText(pkLiveComment.getComment());
                binding.tvName.setText(pkLiveComment.getUser().getName());
            }
            }

            binding.imgUser.setUserImage(pkLiveComment.getUser().getImage(), pkLiveComment.getUser().getAvatarFrameImage(), 10);
            binding.getRoot().setOnClickListener(v -> onCommentClickListner.onClickCommet(pkLiveComment.getUser()));
        }

        private void setUserLevel(String image, ImageView buttomLevel) {
            Glide.with(context).load("https://admin.cutelive.site/" + image)
                    .apply(MainApplication.requestOptions)
                    .into(buttomLevel);
        }

        private void hideTagsContainer(ItemLivestramCommentBinding binding) {
            binding.tagsContainer.removeAllViews();
            binding.tagsContainer.setVisibility(View.GONE);
            // Also reset ivOwnerTag so it doesn't bleed across recycled ViewHolders
            binding.ivOwnerTag.stopAnimation();
            binding.ivOwnerTag.setImageDrawable(null);
            binding.ivOwnerTag.setVisibility(View.GONE);
        }

        private void renderTags(List<GuestProfileRoot.UploadTag> tags, ItemLivestramCommentBinding binding, Context context) {
            hideTagsContainer(binding);

            if (tags == null || tags.isEmpty()) return;

            final String currentUserId = (String) binding.tagsContainer.getTag();

            binding.tagsContainer.setVisibility(View.VISIBLE);
            if (binding.tagsContainer.getParent() instanceof View) {
                ((View) binding.tagsContainer.getParent()).setVisibility(View.VISIBLE);
            }

            int maxTags = 50;
            int tagCount = 0;
            boolean ownerTagFound = false;

            for (GuestProfileRoot.UploadTag tag : tags) {
                if (tag == null) continue;
                if (tagCount >= maxTags) break;

                String type = tag.getType() != null ? tag.getType() : "image";
                String frame = tag.getFrame() != null ? tag.getFrame() : "";
                String text = tag.getText() != null ? tag.getText() : "";

                if (frame.isEmpty()) continue;

                if ("svga".equalsIgnoreCase(type) && !ownerTagFound) {
                    ownerTagFound = true;
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        String url = frame.startsWith("http") ? frame : ("https://admin.cutelive.site/" + frame);
                        parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (currentUserId != null && currentUserId.equals(binding.tagsContainer.getTag())) {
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
                    } catch (Exception e) {}
                    continue; // Skip putting owner tag into tagsContainer
                }

                if ("svga".equalsIgnoreCase(type)) {
                    SVGAImageView svgaView = new SVGAImageView(context);
                    int svgaSize = (int) (25 * context.getResources().getDisplayMetrics().density);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(svgaSize, svgaSize);
                    lp.setMargins(0, 0, 5, 0);
                    svgaView.setLayoutParams(lp);
                    svgaView.setLoops(0);
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                        parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (currentUserId != null && currentUserId.equals(binding.tagsContainer.getTag())) {
                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                        svgaView.setImageDrawable(drawable);
                                        svgaView.startAnimation();
                                        svgaView.setVisibility(View.VISIBLE);
                                    }
                                });
                            }
                            @Override
                            public void onError() {}
                        }, null);
                    } catch (Exception e) {}
                    binding.tagsContainer.addView(svgaView);
                    tagCount++;
                } else if ("text".equalsIgnoreCase(type)) {
                    TextView tv = new TextView(context);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(5, 0, 5, 0);
                    tv.setLayoutParams(lp);
                    tv.setBackgroundResource(R.drawable.bg_5dp_radius);
                    tv.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FEAD2A")));
                    tv.setPadding(10, 5, 10, 5);
                    tv.setText(text);
                    tv.setTextColor(android.graphics.Color.WHITE);
                    tv.setTextSize(9);
                    binding.tagsContainer.addView(tv);
                    tagCount++;
                } else if ("image".equalsIgnoreCase(type) || type == null || type.isEmpty()) {
                    ImageView iv = new ImageView(context);
                    int size = (int) (18 * context.getResources().getDisplayMetrics().density);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size);
                    lp.setMargins(2, 0, 2, 0);
                    iv.setLayoutParams(lp);
                    String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                    Glide.with(context).load(url).into(iv);
                    binding.tagsContainer.addView(iv);
                    tagCount++;
                }
            }
        }


    private void addIntrinsicTags(UserRoot.User user, LinearLayout tagsContainer, Context context) {
        if (user == null) return;

        // Agency Tag
        if (user.isAgency()) {
            ImageView iv = new ImageView(context);
            int size = (int) (18 * context.getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size);
            lp.setMargins(2, 0, 2, 0);
            iv.setLayoutParams(lp);
            iv.setImageResource(R.drawable.ic_agency);
            tagsContainer.addView(iv);
        }
        // VIP Tag
        if (user.isIsVIP() || user.isSvip()) {
            ImageView iv = new ImageView(context);
            int size = (int) (18 * context.getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size);
            lp.setMargins(2, 0, 2, 0);
            iv.setLayoutParams(lp);
            iv.setImageResource(R.drawable.crown); // Crown icon for VIP
            tagsContainer.addView(iv);
        }
    }
}
}
