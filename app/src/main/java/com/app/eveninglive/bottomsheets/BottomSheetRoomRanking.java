package com.app.eveninglive.bottomsheets;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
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
import com.app.eveninglive.modelclass.RankedUserRoot;
import com.app.eveninglive.modelclass.RoomUserRankingRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BottomSheetRoomRanking extends BottomSheetDialogFragment {

    private static final String TAG = "BottomSheetRoomRanking";

    private BottomSheetRoomRankingBinding binding;
    private GuestRankingAdapter adapter;
    private final String liveStreamingId;
    private final OnRankingUserClickListener clickListener;
    private RoomUserRankingRoot.Data rankedUserData;

    public BottomSheetRoomRanking(String liveStreamingId, OnRankingUserClickListener clickListener) {
        this.liveStreamingId = liveStreamingId;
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

    public void setInitialCachedData(List<RankedUserRoot.RankedUser> cachedData) {
        if (cachedData != null && !cachedData.isEmpty()) {
            this.initialSocketData = cachedData;
        }
    }

    private List<RankedUserRoot.RankedUser> initialSocketData = null;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvFansRankings.setText("Room Rankings");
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
        loadRankSVGAs();

        // If we have cached socket data, show it immediately and avoid hitting the buggy API!
        if (initialSocketData != null && !initialSocketData.isEmpty()) {
            selectTab(binding.tabDaily); // Highlight the tab visually
            updateListFromSocket(initialSocketData);
        } else {
            fetchRankingData();
        }
    }

    private void loadRankSVGAs() {
        setSvga("hel_home_wealth_rank_1.svga", binding.svgaRank1);
        setSvga("hel_home_wealth_rank_2.svga", binding.svgaRank2);
        setSvga("hel_home_wealth_rank_3.svga", binding.svgaRank3);
    }

    private void setSvga(String assetName, SVGAImageView svgaImageView) {
        if (getContext() == null) return;
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
        parser.decodeFromAssets(assetName, new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    SVGADrawable drawable = new SVGADrawable(videoItem);
                    svgaImageView.setImageDrawable(drawable);
                    svgaImageView.startAnimation();
                });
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
        if (getContext() == null) return;
        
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

        if (initialSocketData != null && !initialSocketData.isEmpty() && tab == binding.tabDaily) {
            // Use socket data for daily if available
            updateListFromSocket(initialSocketData);
        } else if (rankedUserData != null) {
            if (tab == binding.tabDaily) {
                updateList(rankedUserData.getDaily());
            } else if (tab == binding.tabWeekly) {
                updateList(rankedUserData.getWeekly());
            } else if (tab == binding.tabMonthly) {
                updateList(rankedUserData.getMonthly());
            }
        } else {
            // Neither is ready yet
            updateList(new ArrayList<>());
        }
    }

    private void fetchRankingData() {
        Log.d(TAG, "fetchRankingData: calling API for roomId: " + liveStreamingId);
        //android.widget.Toast.makeText(getContext(), "Fetching Ranking Data...", android.widget.Toast.LENGTH_SHORT).show();
        RetrofitBuilder.create().getRoomUserRanking(liveStreamingId, Const.KEY).enqueue(new Callback<RoomUserRankingRoot>() {
            @Override
            public void onResponse(Call<RoomUserRankingRoot> call, Response<RoomUserRankingRoot> response) {
                if (getActivity() == null) return;
                
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "onResponse: success, status: " + response.body().isStatus());
                    if (response.body().isStatus()) {
                        rankedUserData = response.body().getData();
                        if (rankedUserData != null) {
                            Log.d(TAG, "onResponse: data found, selecting best tab");
                            
                            // Auto-select tab logic: Daily -> Weekly -> Monthly
                            if (rankedUserData.getDaily() != null && !rankedUserData.getDaily().isEmpty()) {
                                selectTab(binding.tabDaily);
                            } else if (rankedUserData.getWeekly() != null && !rankedUserData.getWeekly().isEmpty()) {
                                selectTab(binding.tabWeekly);
                            } else if (rankedUserData.getMonthly() != null && !rankedUserData.getMonthly().isEmpty()) {
                                selectTab(binding.tabMonthly);
                            } else {
                                // Default to Daily if everything is empty
                                selectTab(binding.tabDaily);
                            }
                        } else {
                            Log.d(TAG, "onResponse: data is null");
                            //android.widget.Toast.makeText(getContext(), "Ranking data is empty", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.d(TAG, "onResponse: status false, message: " + response.body().getMessage());
                        //android.widget.Toast.makeText(getContext(), "Error: " + response.body().getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d(TAG, "onResponse: failed or body null, code: " + response.code());
                    //android.widget.Toast.makeText(getContext(), "Server Error: " + response.code(), android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RoomUserRankingRoot> call, Throwable t) {
                if (getActivity() == null) return;
                Log.e(TAG, "onFailure: API call failed", t);
                //android.widget.Toast.makeText(getContext(), "Network Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void updateListFromSocket(List<RankedUserRoot.RankedUser> socketUsers) {
        if (socketUsers == null) return;
        List<GuestProfileRoot.RankItem> items = new ArrayList<>();
        for (RankedUserRoot.RankedUser sUser : socketUsers) {
            GuestProfileRoot.RankItem item = new GuestProfileRoot.RankItem();
            item.setRank(sUser.getRank());
            item.setTotalDiamonds(sUser.getTotalDiamonds());
            
            GuestProfileRoot.User user = new GuestProfileRoot.User();
            if (sUser.getUser() != null) {
                user.setId(sUser.getUser().getId());
                user.setUserId(sUser.getUser().getId());
                user.setName(sUser.getUser().getName());
                user.setImage(sUser.getUser().getImage());
                user.setAvatarFrameImage(sUser.getUser().getAvatarFrameImage());
                
                if (sUser.getUser().getLevel() != null) {
                    GuestProfileRoot.Level level = new GuestProfileRoot.Level();
                    level.setName(sUser.getUser().getLevel().getName());
                    // Copy other fields if needed
                    user.setLevel(level);
                }
            }
            item.setUser(user);
            items.add(item);
        }
        updateList(items);
    }

    public void updateList(List<GuestProfileRoot.RankItem> rankedItems) {
        if (rankedItems == null) rankedItems = new ArrayList<>();
        Log.d(TAG, "updateList: received items size: " + rankedItems.size());
        
        if (binding == null) return;

        if (rankedItems.isEmpty()) {
             //android.widget.Toast.makeText(getContext(), "List is empty for this tab", android.widget.Toast.LENGTH_SHORT).show();
        }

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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public interface OnRankingUserClickListener {
        void onUserClick(String userId);
    }
}
