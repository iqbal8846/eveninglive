package com.app.eveninglive.user;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemLevelRangeBinding;

import java.util.List;

public class LevelRangeAdapter extends RecyclerView.Adapter<LevelRangeAdapter.RangeViewHolder> {

    private final List<String> ranges;
    private final OnRangeSelectedListener listener;
    private int selectedPosition = 0;
    private Context context;

    public LevelRangeAdapter(List<String> ranges, OnRangeSelectedListener listener) {
        this.ranges = ranges;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RangeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new RangeViewHolder(ItemLevelRangeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RangeViewHolder holder, int position) {
        holder.binding.tvRange.setText(ranges.get(position));

        if (selectedPosition == position) {
            holder.binding.tvRange.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.white)));
            holder.binding.tvRange.setTextColor(ContextCompat.getColor(context, R.color.black));
        } else {
            // Unselected state: semi-transparent white/blue
            holder.binding.tvRange.setBackgroundTintList(ColorStateList.valueOf(0x33FFFFFF)); // 20% White
            holder.binding.tvRange.setTextColor(ContextCompat.getColor(context, R.color.white));
        }

        holder.itemView.setOnClickListener(v -> {
            if (selectedPosition != holder.getAdapterPosition()) {
                int previous = selectedPosition;
                selectedPosition = holder.getAdapterPosition();
                notifyItemChanged(previous);
                notifyItemChanged(selectedPosition);
                listener.onRangeSelected(selectedPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return ranges.size();
    }

    static class RangeViewHolder extends RecyclerView.ViewHolder {
        ItemLevelRangeBinding binding;

        public RangeViewHolder(ItemLevelRangeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public interface OnRangeSelectedListener {
        void onRangeSelected(int position);
    }
}
