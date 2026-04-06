package com.app.eveninglive.user;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.databinding.ItemLevelNewBinding;
import com.app.eveninglive.modelclass.LevelRoot;

import java.util.List;

public class NewLevelGridAdapter extends RecyclerView.Adapter<NewLevelGridAdapter.LevelViewHolder> {

    private final List<LevelRoot.LevelItem> list;
    private Context context;

    public NewLevelGridAdapter(List<LevelRoot.LevelItem> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public LevelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new LevelViewHolder(ItemLevelNewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull LevelViewHolder holder, int position) {
        holder.setData(list.get(position));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class LevelViewHolder extends RecyclerView.ViewHolder {
        ItemLevelNewBinding binding;

        public LevelViewHolder(ItemLevelNewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void setData(LevelRoot.LevelItem item) {
            Glide.with(context).load("https://admin.cutelive.site/" + item.getImage())
                    .apply(MainApplication.requestOptions)
                    .into(binding.ivLevelBadge);

            binding.tvExp.setText(String.format("Exp: %,d", item.getCoin()));
        }
    }
}
