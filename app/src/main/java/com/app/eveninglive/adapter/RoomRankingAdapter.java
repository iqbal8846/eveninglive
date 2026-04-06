package com.app.eveninglive.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemRoomRankingBinding;
import com.app.eveninglive.modelclass.RankedUserRoot;
import com.app.eveninglive.retrofit.Const;

import java.util.ArrayList;
import java.util.List;

public class RoomRankingAdapter extends RecyclerView.Adapter<RoomRankingAdapter.ViewHolder> {

    private List<RankedUserRoot.RankedUser> list = new ArrayList<>();
    private OnRankingClickListener onRankingClickListener;

    public void setList(List<RankedUserRoot.RankedUser> list) {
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
        RankedUserRoot.RankedUser item = list.get(position);
        RankedUserRoot.User user = item.getUser();

        holder.binding.tvRank.setText(String.valueOf(item.getRank()));
        holder.binding.tvName.setText(user.getName());
        holder.binding.tvCoins.setText(String.valueOf(item.getTotalDiamonds()));
        
        if (user.getLevel() != null) {
            holder.binding.tvLevel.setText(user.getLevel().getName());
        } else {
            holder.binding.tvLevel.setText("Lv.0");
        }

        holder.binding.ivUser.setUserImage(user.getImage(), "", 10);

        if (onRankingClickListener != null) {
            holder.itemView.setOnClickListener(v -> onRankingClickListener.onUserClick(user.getId()));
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
