package com.app.eveninglive.posts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.bottomsheets.BottomSheetReport_g;
import com.app.eveninglive.bottomsheets.BottomSheetReport_option;
import com.app.eveninglive.databinding.ItemFeed1Binding;
import com.app.eveninglive.modelclass.PostRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.user.guestUser.GuestActivity;
import com.app.eveninglive.utils.like.LikeButton;
import com.app.eveninglive.utils.like.OnLikeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.FeedViewHolder> {

    private static final String TAG = "FeedAdapter";
    OnPostClickListner onPostClickListner;
    SessionManager sessionManager;
    private Context context;
    private List<PostRoot.PostItem> postDummies = new ArrayList<>();

    public OnPostClickListner getOnPostClickListner() {
        return onPostClickListner;
    }

    public void setOnPostClickListner(OnPostClickListner onPostClickListner) {
        this.onPostClickListner = onPostClickListner;
    }

    @Override
    public FeedViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        sessionManager = new SessionManager(context);
        return new FeedViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feed_1, parent, false));
    }

    @Override
    public void onBindViewHolder(FeedAdapter.FeedViewHolder holder, int position) {
        holder.setData(position);
    }

    @Override
    public int getItemCount() {
        return postDummies.size();
    }

    public void addData(List<PostRoot.PostItem> postDummies) {

        this.postDummies.addAll(postDummies);
        notifyItemRangeInserted(this.postDummies.size(), postDummies.size());
    }

    public void clear() {
        postDummies.clear();
        notifyDataSetChanged();
    }

    public interface OnPostClickListner {
        void onLikeClick(PostRoot.PostItem postDummy, int position, ItemFeed1Binding binding);

        void onCommentListClick(PostRoot.PostItem postDummy);

        void onLikeListClick(PostRoot.PostItem postDummy);

        void onShareClick(PostRoot.PostItem postDummy);

        void onMentionClick(String userName);

    }

    public class FeedViewHolder extends RecyclerView.ViewHolder {
        ItemFeed1Binding binding;

        public FeedViewHolder(View itemView) {
            super(itemView);
            binding = ItemFeed1Binding.bind(itemView);
        }

        @SuppressLint("SetTextI18n")
        public void setData(int position) {
            PostRoot.PostItem postDummy = postDummies.get(position);
            Glide.with(context).load("https://admin.cutelive.site/" + postDummy.getPost())
                    .apply(MainApplication.requestOptionsFeed)
                    .into(binding.imagepost);
            binding.btnShare.setScaleX(BaseActivity.isRTL(context) ? -1 : 1);
            binding.imgMessage.setScaleX(BaseActivity.isRTL(context) ? -1 : 1);
            Log.d(TAG, "setData: postDummy.getAvatarFrameImage() ==  " + postDummy.getAvatarFrameImage());
            binding.imgUser.setUserImage(postDummy.getUserImage(), postDummy.getAvatarFrameImage(), 16);

            if (postDummy.getLocation() == null) {
                binding.svgWebView.setVisibility(View.GONE);
            } else {
                binding.svgWebView.setVisibility(View.VISIBLE);
            }

            if (postDummy.getCaption().isEmpty()) {
                binding.tvCaption1.setVisibility(View.GONE);
            } else {
                binding.tvCaption1.setVisibility(View.VISIBLE);
            }

            binding.tvCaption1.setText(postDummy.getCaption());
            binding.tvCaption1.setHashtagEnabled(true);
            binding.tvCaption1.setMentionEnabled(true);
            binding.tvCaption1.setHashtagColor(ContextCompat.getColor(context, R.color.text_gray));
            binding.tvCaption1.setMentionColors(Objects.requireNonNull(ContextCompat.getColorStateList(context, R.color.pink)));
            binding.tvComments.setText(postDummy.getComment() +" "+context.getString(R.string.comments));
            binding.tvLikes.setText(postDummy.getLike() +" "+ context.getString(R.string.likes));
            binding.tvLocation.setText(postDummy.getLocation());
            binding.tvusername.setText(postDummy.getName());
            binding.tvtime.setText(postDummy.getTime());
            binding.imgUser.setOnClickListener(v -> context.startActivity(new Intent(context, GuestActivity.class).putExtra(Const.USERID, postDummy.getUserId())));

            binding.likeButton.setLiked(postDummy.isIsLike());
            if (postDummy.isAllowComment()) {
                binding.lytComments.setVisibility(View.VISIBLE);
            } else {
                binding.lytComments.setVisibility(View.GONE);
            }
            binding.lytComments.setOnClickListener(v -> onPostClickListner.onCommentListClick(postDummy));
            binding.tvLikes.setOnClickListener(v -> onPostClickListner.onLikeListClick(postDummy));
            binding.btnShare.setOnClickListener(v -> onPostClickListner.onShareClick(postDummy));

            binding.likeButton.setOnLikeListener(new OnLikeListener() {
                @Override
                public void liked(LikeButton likeButton) {
                    onPostClickListner.onLikeClick(postDummy, position, binding);
                }

                @Override
                public void unLiked(LikeButton likeButton) {
                    onPostClickListner.onLikeClick(postDummy, position, binding);
                }
            });

            binding.btnRepot.setOnClickListener(view -> {
                onClickReport(position);
            });

            binding.tvCaption1.setOnMentionClickListener((view, text) -> onPostClickListner.onMentionClick(text.toString()));
/*
            binding.likeButton.setOnLikeListener(new OnLikeListener() {
                @Override
                public void liked(LikeButton likeButton) {
                    int like = Integer.parseInt(binding.tvLikes.getText().toString()) + 1;
                    binding.tvLikes.setText(String.valueOf(like));
                    onPostClickListner.onLikeClick(postDummy,position, binding);
                }

                @Override
                public void unLiked(LikeButton likeButton) {
                    int like = Integer.parseInt(binding.tvLikes.getText().toString()) - 1;
                    binding.tvLikes.setText(String.valueOf(like));
                    onPostClickListner.onLikeClick(postDummy, position, binding);
                }
            });
*/


        }
    }

    public void onClickReport(int position) {
        if (postDummies.get(position) == null) return;
        new BottomSheetReport_option(context, new BottomSheetReport_option.OnReportedListener() {
            @Override
            public void onReported() {
                new BottomSheetReport_g(context, postDummies.get(position).getUserId(), () -> {
                    Toast.makeText(context, R.string.we_will_take_immediately_action_for_this_user_thank_you, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onBlocked() {
                notifyDataSetChanged();
            }
        });

    }

}
