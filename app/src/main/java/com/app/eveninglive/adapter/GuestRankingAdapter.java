package com.app.eveninglive.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemRoomRankingBinding;
import com.app.eveninglive.modelclass.GuestProfileRoot;

import java.util.ArrayList;
import java.util.List;

public class GuestRankingAdapter extends RecyclerView.Adapter<GuestRankingAdapter.ViewHolder> {

    private List<GuestProfileRoot.RankItem> list = new ArrayList<>();
    private OnRankingClickListener onRankingClickListener;

    public void setList(List<GuestProfileRoot.RankItem> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void setOnRankingClickListener(OnRankingClickListener onRankingClickListener) {
        this.onRankingClickListener = onRankingClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int view) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room_ranking, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GuestProfileRoot.RankItem item = list.get(position);
        GuestProfileRoot.User user = item.getUser();

        holder.binding.tvRank.setText(String.valueOf(item.getRank()));
        holder.binding.tvName.setText(user.getName());
        holder.binding.tvCoins.setText(com.app.eveninglive.RayziUtils.format(item.getTotalDiamonds()));
        
        if (user.getLevel() != null) {
            holder.binding.tvLevel.setText(user.getLevel().getName());
        } else {
            holder.binding.tvLevel.setText("Lv.0");
        }

        holder.binding.ivUser.setUserImage(user.getImage(), user.getAvatarFrameImage(), 10);

        if (onRankingClickListener != null) {
            holder.itemView.setOnClickListener(v -> onRankingClickListener.onUserClick(user.getUserId()));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ItemRoomRankingBinding binding;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            binding = DataBindingUtil.bind(itemView);
        }
    }

    public interface OnRankingClickListener {
        void onUserClick(String userId);
    }
}
