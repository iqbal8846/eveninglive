package com.app.eveninglive.bottomsheets;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.app.eveninglive.R;
import com.app.eveninglive.RayziUtils;
import com.app.eveninglive.adapter.GuestRankingAdapter;
import com.app.eveninglive.databinding.BottomSheetRoomRankingBinding;
import com.app.eveninglive.modelclass.GuestProfileRoot;
import com.bumptech.glide.Glide;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

public class BottomSheetGuestRanking extends BottomSheetDialogFragment {

    private BottomSheetRoomRankingBinding binding;
    private GuestRankingAdapter adapter;
    private GuestProfileRoot.RankedUser rankedUserData;
    private final OnRankingUserClickListener clickListener;

    public BottomSheetGuestRanking(GuestProfileRoot.RankedUser rankedUserData, OnRankingUserClickListener clickListener) {
        this.rankedUserData = rankedUserData;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.bottom_sheet_room_ranking, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvFansRankings.setText("User Rankings");
        binding.tabDaily.setText("Today");
        binding.tabWeekly.setText("Weekly");
        binding.tabMonthly.setText("OverAll");

        adapter = new GuestRankingAdapter();
        binding.rvRanking.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRanking.setAdapter(adapter);

        adapter.setOnRankingClickListener(userId -> {
            if (clickListener != null) {
                clickListener.onUserClick(userId);
            }
            dismiss();
        });

        initTabs();
        
        // Show weekly by default as it was in the main profile
        selectTab(binding.tabWeekly);
        
        loadRankSVGAs();
    }

    private void loadRankSVGAs() {
        setSvga("hel_home_wealth_rank_1.svga", binding.svgaRank1);
        setSvga("hel_home_wealth_rank_2.svga", binding.svgaRank2);
        setSvga("hel_home_wealth_rank_3.svga", binding.svgaRank3);
    }

    private void setSvga(String assetName, SVGAImageView svgaImageView) {
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        parser.decodeFromAssets(assetName, new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                SVGADrawable drawable = new SVGADrawable(videoItem);
                svgaImageView.setImageDrawable(drawable);
                svgaImageView.startAnimation();
            }

            @Override
            public void onError() {
            }
        }, null);
    }

    private void initTabs() {
        binding.tabDaily.setOnClickListener(v -> selectTab(binding.tabDaily));
        binding.tabWeekly.setOnClickListener(v -> selectTab(binding.tabWeekly));
        binding.tabMonthly.setOnClickListener(v -> selectTab(binding.tabMonthly));
    }

    private void selectTab(TextView tab) {
        // Reset all tabs
        binding.tabDaily.setBackground(null);
        binding.tabWeekly.setBackground(null);
        binding.tabMonthly.setBackground(null);
        binding.tabDaily.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
        binding.tabWeekly.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
        binding.tabMonthly.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));

        // Highlight selected
        tab.setBackgroundResource(R.drawable.bg_tab_selected);
        tab.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));

        if (tab == binding.tabDaily) {
            updateList(rankedUserData.getToday());
        } else if (tab == binding.tabWeekly) {
            updateList(rankedUserData.getWeekly());
        } else if (tab == binding.tabMonthly) {
            updateList(rankedUserData.getOverAll());
        }
    }

    public void updateList(List<GuestProfileRoot.RankItem> rankedItems) {
        if (rankedItems == null) rankedItems = new ArrayList<>();
        
        long total = 0;
        for (GuestProfileRoot.RankItem item : rankedItems) {
            total += item.getTotalDiamonds();
        }
        binding.tvTotalCoins.setText("Total: " + RayziUtils.format(total));

        // Handle Top 3
        if (rankedItems.size() > 0) {
            binding.lytRank1.setVisibility(View.VISIBLE);
            GuestProfileRoot.RankItem item1 = rankedItems.get(0);
            binding.tvName1.setText(item1.getUser().getName());
            binding.tvScore1.setText(RayziUtils.format(item1.getTotalDiamonds()));
            binding.ivRank1.setUserImage(item1.getUser().getImage(), item1.getUser().getAvatarFrameImage(), 8);
        } else {
            binding.lytRank1.setVisibility(View.INVISIBLE);
        }

        if (rankedItems.size() > 1) {
            binding.lytRank2.setVisibility(View.VISIBLE);
            GuestProfileRoot.RankItem item2 = rankedItems.get(1);
            binding.tvName2.setText(item2.getUser().getName());
            binding.tvScore2.setText(RayziUtils.format(item2.getTotalDiamonds()));
            binding.ivRank2.setUserImage(item2.getUser().getImage(), item2.getUser().getAvatarFrameImage(), 6);
        } else {
            binding.lytRank2.setVisibility(View.INVISIBLE);
        }

        if (rankedItems.size() > 2) {
            binding.lytRank3.setVisibility(View.VISIBLE);
            GuestProfileRoot.RankItem item3 = rankedItems.get(2);
            binding.tvName3.setText(item3.getUser().getName());
            binding.tvScore3.setText(RayziUtils.format(item3.getTotalDiamonds()));
            binding.ivRank3.setUserImage(item3.getUser().getImage(), item3.getUser().getAvatarFrameImage(), 6);
        } else {
            binding.lytRank3.setVisibility(View.INVISIBLE);
        }

        // Show others in recycler view
        if (rankedItems.size() > 3) {
            adapter.setList(rankedItems.subList(3, rankedItems.size()));
        } else {
            adapter.setList(new ArrayList<>());
        }
    }

    public interface OnRankingUserClickListener {
        void onUserClick(String userId);
    }
}
