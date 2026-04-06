package com.app.eveninglive.liveStreamming;



import android.annotation.SuppressLint;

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

import com.app.eveninglive.modelclass.SVipPlanRoot;

import com.app.eveninglive.modelclass.LiveStramComment;

import com.app.eveninglive.modelclass.UserRoot;

import com.opensource.svgaplayer.SVGADrawable;

import com.opensource.svgaplayer.SVGAParser;

import com.opensource.svgaplayer.SVGAVideoEntity;



import java.net.MalformedURLException;

import java.net.URL;

import java.util.ArrayList;

import java.util.List;



import com.google.gson.Gson;

import com.google.gson.JsonElement;

import com.google.gson.JsonObject;

import android.widget.LinearLayout;

import android.os.Handler;

import android.os.Looper;

import android.widget.TextView;
import com.opensource.svgaplayer.SVGAImageView;
import com.app.eveninglive.retrofit.UserApiCall;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import java.util.HashMap;

public class LiveStramCommentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW1 = 1;

    private static final int VIEW2 = 2;

    List<LiveStramComment> comments = new ArrayList<>();
    private static HashMap<String, List<GuestProfileRoot.UploadTag>> userTagsCache = new HashMap<>();

    private Context context;



    @Override

    public int getItemViewType(int position) {

        if (comments.get(position) == null) return VIEW1;

        return VIEW2;

    }



    OnCommentClickListner onCommentClickListner;



    public OnCommentClickListner getOnCommentClickListner() {

        return onCommentClickListner;

    }



    public void setOnCommentClickListner(OnCommentClickListner onCommentClickListner) {

        this.onCommentClickListner = onCommentClickListner;

    }



    @Override

    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        context = parent.getContext();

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

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        try {
            if (holder instanceof CommentViewHOlder) {
                CommentViewHOlder vh = (CommentViewHOlder) holder;
                if (vh.binding != null && vh.binding.ivCommentBg != null) {
                    vh.binding.ivCommentBg.stopAnimation();
                    vh.binding.ivCommentBg.clear();
                    vh.binding.ivCommentBg.setImageDrawable(null);
                    vh.binding.ivCommentBg.setTag(null);
                }
                // imgUser is a custom ViewGroup (UserProfileImageView) — no direct Glide clear needed here
            }
        } catch (Exception e) {
            android.util.Log.e("LiveStramCommentAdapter", "onViewRecycled error: " + e.getMessage());
        }
    }



    public void addSingleComment(LiveStramComment liveStramCommentDummy) {
        this.comments.add(0, liveStramCommentDummy);
        notifyItemInserted(0);
        if (comments.size() > 50) {
            comments.remove(comments.size() - 1);
            notifyItemRemoved(comments.size());
        }
    }



    public class NoticeViewHOlder extends RecyclerView.ViewHolder {



        public NoticeViewHOlder(@NonNull View itemView) {

            super(itemView);

        }

    }



    public interface OnCommentClickListner {

        void onClickCommet(UserRoot.User userDummy);

    }



    public class CommentViewHOlder extends RecyclerView.ViewHolder {

        ItemLivestramCommentBinding binding;



        public CommentViewHOlder(@NonNull View itemView) {

            super(itemView);

            binding = ItemLivestramCommentBinding.bind(itemView);



        }

        @SuppressLint("SetTextI18n")

        public void setCommentData(int position) {

            binding.ivCommentBg.stopAnimation();

            binding.ivCommentBg.setImageDrawable(null);

            binding.ivCommentBg.setVisibility(View.GONE);



            binding.ivCommentStaticBg.setImageDrawable(null);

            binding.ivCommentStaticBg.setVisibility(View.GONE);



            binding.layTvComment.setBackgroundResource(R.drawable.bg_comment_item);
            binding.tagsContainer.removeAllViews();

            LiveStramComment comment = comments.get(position);




            if (comment.getUser() != null) {

                UserRoot.User user = comment.getUser();

                SVipPlanRoot.SVipPlanItem svipItem = user.getSvipItem();

                

                if (svipItem == null && user.getActiveSvipId() != null && !user.getActiveSvipId().isEmpty()) {

                    List<SVipPlanRoot.SVipPlanItem> allPlans = new SessionManager(context).getSvipPlanList();

                    if (allPlans != null) {

                        for (SVipPlanRoot.SVipPlanItem plan : allPlans) {

                            if (plan.getId() != null && plan.getId().equals(user.getActiveSvipId())) {

                                svipItem = plan;

                                break;

                            }

                        }

                    }

                }



                if (svipItem != null

                        && svipItem.getisPurchase() != null

                        && svipItem.getisPurchase()

                        && svipItem.getisSelected() != null

                        && svipItem.getisSelected()) {

                    // Load SVIP Badge

                    if (svipItem.getBadge() != null && !svipItem.getBadge().isEmpty()) {

                        binding.ivSvipBadge.setVisibility(View.VISIBLE);

                        Glide.with(context)

                                .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getmsgBox())

                                .into(binding.ivCommentBg);

                    } else {

                        binding.ivSvipBadge.setVisibility(View.GONE);

                    }



                    // Load SVIP Frame

                    try {

                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();

                        parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + svipItem.getFrame()), new SVGAParser.ParseCompletion() {

                            @Override

                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {

                                SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);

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

                                SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();

                                parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + msgBoxUrl), new SVGAParser.ParseCompletion() {

                                    @Override

                                    public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {

                                        SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);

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

                                    .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + msgBoxUrl)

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

                    

                    if (comment.getUser().getAvatarFrameImage() != null && !comment.getUser().getAvatarFrameImage().isEmpty()) {

                        try {

                            SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();

                            parser.decodeFromURL(new URL(com.app.eveninglive.retrofit.Const.IMAGE_URL + comment.getUser().getAvatarFrameImage()), new SVGAParser.ParseCompletion() {

                                @Override

                                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {

                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);

                                    binding.ivUserImg.setImageDrawable(drawable);

                                    binding.ivUserImg.startAnimation();

                                    binding.ivUserImg.setVisibility(View.VISIBLE);

                                }



                                @Override

                                public void onError() {}

                            }, null);

                        } catch (MalformedURLException e) {

                            e.printStackTrace();

                        }

                    } else {

                        binding.ivUserImg.setVisibility(View.GONE);

                    }

                }

            }



                // Level icon logic - same as UserProfileBottomSheet
                if (comment.getUser() != null && comment.getUser().getLevel() != null) {
                    Glide.with(context)
                            .load(com.app.eveninglive.retrofit.Const.IMAGE_URL + comment.getUser().getLevel().getImage())
                            .apply(MainApplication.requestOptions)
                            .into(binding.ivLevel);
                    binding.ivLevel.setVisibility(View.VISIBLE);
                } else {
                    binding.ivLevel.setVisibility(View.GONE);
                }

                // Render User Tags
                String currentUserId = comment.getUser().getId();
                if (currentUserId == null || currentUserId.isEmpty()) {
                    currentUserId = comment.getUser().getUniqueId();
                }

                // Store requested ID to prevent recycling mismatch
                binding.tagsContainer.setTag(currentUserId);

                if (currentUserId != null && !currentUserId.isEmpty()) {
                    if (userTagsCache.containsKey(currentUserId)) {
                        renderTags(userTagsCache.get(currentUserId), binding, context, comment);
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
                                         renderTags(tags, binding, context, comment);
                                         addIntrinsicTags(comment.getUser(), binding.tagsContainer, context);
                                     }
                                });
                            }

                            @Override
                            public void onFailure() {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (requestId.equals(binding.tagsContainer.getTag())) {
                                        hideTagsContainer(binding);
                                        addIntrinsicTags(comment.getUser(), binding.tagsContainer, context);
                                    }
                                });
                            }
                        });
                    }
                } else {
                    hideTagsContainer(binding);
                }
                
                // Intrinsic tags should always be tried if we have data now
                if (userTagsCache.containsKey(currentUserId)) {
                    addIntrinsicTags(comment.getUser(), binding.tagsContainer, context);
                }

                if (comment.getType() != null && comment.getType().equals("reaction")) {

                    binding.tvComment.setText(R.string.reacted);

                    binding.tvName.setText(comment.getUser().getName());

                    binding.tvJoined.setVisibility(View.GONE);

                    binding.imgReaction.setVisibility(View.VISIBLE);

                    binding.layTvComment.setVisibility(View.VISIBLE);

                    Glide.with(context)

                            .load(comment.getReaction())

                            .into(binding.imgReaction);

                } else if (comment.isJoined() && comment.getComment() != null && !comment.getComment().isEmpty()) {

                    binding.tvJoined.setText(comment.getComment());

                    binding.tvName.setVisibility(View.GONE);

                    binding.tvJoined.setVisibility(View.VISIBLE);

                    binding.imgReaction.setVisibility(View.GONE);

                    binding.layUserImage.setVisibility(View.GONE);

                    binding.layTvComment.setVisibility(View.GONE);

                    binding.tvJoined.setTextColor(context.getResources().getColor(R.color.green_light));

                } else if (comment.isJoined()) {

                    binding.tvJoined.setText(R.string.enter_a_room);

                    binding.tvName.setText(comment.getUser().getName() + " :");

                    binding.tvName.setVisibility(View.VISIBLE);

                    binding.tvJoined.setVisibility(View.VISIBLE);

                    binding.imgReaction.setVisibility(View.GONE);

                    binding.layTvComment.setVisibility(View.GONE);

                    binding.layUserImage.setVisibility(View.VISIBLE);

                    binding.tvJoined.setTextColor(context.getResources().getColor(R.color.white));

                } else if (comment.getType() != null && comment.getType().equals("dice")) {
                    binding.tvName.setText(comment.getUser().getName());
                    binding.tvJoined.setVisibility(View.GONE);
                    binding.imgReaction.setVisibility(View.VISIBLE);
                    binding.layTvComment.setVisibility(View.GONE);
                    int diceRes = context.getResources().getIdentifier(comment.getComment(), "drawable", context.getPackageName());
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

                    binding.tvComment.setText(comment.getComment());

                    binding.tvName.setText(comment.getUser().getName());

                }



                Log.e("TAG", "setCommentData: >>>>>>>>>>>>>> " + comment.getUser().getImage());

                binding.imgUser.setUserImage(comment.getUser().getImage(), comment.getUser().getAvatarFrameImage(), 10);



                // ivOwnerTag must only be shown when API returns an SVGA tag assigned by admin.
                // Do NOT load local owner_light.svga default — always hide here,
                // renderTags() will show it if admin has assigned a tag for this user.
                binding.ivOwnerTag.stopAnimation();
                binding.ivOwnerTag.setImageDrawable(null);
                binding.ivOwnerTag.setVisibility(View.GONE);

                binding.getRoot().setOnClickListener(v -> {
                    if (onCommentClickListner != null)
                        onCommentClickListner.onClickCommet(comment.getUser());
                });

            }

        private void setUserLevel(String image, ImageView buttomLevel) {

            Glide.with(context).load(com.app.eveninglive.retrofit.Const.IMAGE_URL + image)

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

        private void renderTags(List<GuestProfileRoot.UploadTag> tags, ItemLivestramCommentBinding binding, Context context, LiveStramComment comment) {
            hideTagsContainer(binding);

            if (tags == null || tags.isEmpty()) return;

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
                    final String tagUserId = comment.getUser().getId() != null ? comment.getUser().getId() : comment.getUser().getUniqueId();
                    try {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        String url = frame.startsWith("http") ? frame : (com.app.eveninglive.retrofit.Const.IMAGE_URL + frame);
                        parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    // Verify this ViewHolder is still for the same user
                                    if (tagUserId != null && tagUserId.equals(binding.tagsContainer.getTag())) {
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
                                    final String tagUserId = comment.getUser().getId() != null ? comment.getUser().getId() : comment.getUser().getUniqueId();
                                    if (tagUserId != null && tagUserId.equals(binding.tagsContainer.getTag())) {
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
