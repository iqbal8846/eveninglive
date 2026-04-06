package com.app.eveninglive.emoji;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemEmojiGridBinding;
import com.app.eveninglive.modelclass.GiftRoot;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class EmojiGridAdapter extends RecyclerView.Adapter<EmojiGridAdapter.EmojiViewHolder> {

    private Context context;
    OnEmojiSelectLister onEmojiSelectLister;
    List<GiftRoot.GiftItem> giftRootDummies = new ArrayList<>();

    public OnEmojiSelectLister getOnEmojiSelectLister() {
        return onEmojiSelectLister;
    }

    public void setOnEmojiSelectLister(OnEmojiSelectLister onEmojiSelectLister) {
        this.onEmojiSelectLister = onEmojiSelectLister;
    }

    @Override
    public EmojiViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new EmojiViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_emoji_grid, parent, false));
    }

    @Override
    public void onBindViewHolder(EmojiViewHolder holder, int position) {

        holder.setData(position);
    }

    @Override
    public int getItemCount() {
        return giftRootDummies.size();
    }

    public void addData(List<GiftRoot.GiftItem> giftRootDummy) {
        this.giftRootDummies.addAll(giftRootDummy);
        notifyItemRangeInserted(this.giftRootDummies.size(), giftRootDummy.size());
    }

    public class EmojiViewHolder extends RecyclerView.ViewHolder {
        ItemEmojiGridBinding binding;

        public EmojiViewHolder(View itemView) {
            super(itemView);
            binding = ItemEmojiGridBinding.bind(itemView);
        }

        public void setData(int position) {
            GiftRoot.GiftItem gift = giftRootDummies.get(position);
            binding.tvCoin.setText(String.valueOf(gift.getCoin()));

            binding.svgaImage.setVisibility(View.GONE);
            binding.imgEmoji.setVisibility(View.VISIBLE);

            String imageUrl = gift.getImage();
            if (gift.getThumbnail() != null && !gift.getThumbnail().isEmpty()) {
                imageUrl = gift.getThumbnail();
            }
            
            Glide.with(binding.getRoot()).load("https://admin.cutelive.site/" + imageUrl)
                    .apply(MainApplication.requestOptions)
                    .thumbnail(Glide.with(context).load(R.drawable.loadergif))
                    .into(binding.imgEmoji);


            binding.getRoot().setOnClickListener(v -> {
                //  binding.itememoji.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_selected_5dp));
                onEmojiSelectLister.onEmojiSelect(binding, giftRootDummies.get(position));
            });
        }
    }
}
