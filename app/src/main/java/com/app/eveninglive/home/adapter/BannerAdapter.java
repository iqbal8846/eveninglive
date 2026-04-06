package com.app.eveninglive.home.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.eveninglive.R;
import com.app.eveninglive.activity.WebActivity;
import com.app.eveninglive.databinding.ItemBannerBinding;
import com.app.eveninglive.modelclass.BannerRoot;

import java.util.ArrayList;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private Context context;
    private List<BannerRoot.BannerItem> banner = new ArrayList<>();

    @Override
    public BannerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new BannerViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_banner, parent, false));
    }

    @Override
    public void onBindViewHolder(BannerAdapter.BannerViewHolder holder, int position) {
        Glide.with(context).load("https://admin.cutelive.site/" + banner.get(position).getImage())
                .centerCrop().into(holder.bannerBinding.imageview);

        String url = banner.get(position).getURL();
        if (url != null && !url.isEmpty()) {
            holder.bannerBinding.imageview.setOnClickListener(v -> WebActivity.open(context, "",url, false));
        }
    }

    @Override
    public int getItemCount() {
        return banner.size();
    }

    public void addData(List<BannerRoot.BannerItem> banner) {

        this.banner = banner;
        notifyDataSetChanged();
    }

    public class BannerViewHolder extends RecyclerView.ViewHolder {
        ItemBannerBinding bannerBinding;

        public BannerViewHolder(View itemView) {
            super(itemView);
            bannerBinding = ItemBannerBinding.bind(itemView);

        }
    }
}
