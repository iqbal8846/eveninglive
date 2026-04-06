package com.app.eveninglive.emoji;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.databinding.FragmentEmojiBinding;
import com.app.eveninglive.modelclass.GiftCategoryRoot;
import com.app.eveninglive.modelclass.GiftRoot;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EmojiFragment extends BaseFragment {
    private static final String TAG = "EmojiFragment";
    FragmentEmojiBinding binding;
    EmojiGridAdapter emojiGridAdapter = new EmojiGridAdapter();
    private OnEmojiSelectLister onEmojiSelectLister;
    private GiftCategoryRoot.CategoryItem categoryRoot;


    public EmojiFragment(GiftCategoryRoot.CategoryItem categoryRoot) {
        // Required empty public constructor

        this.categoryRoot = categoryRoot;
    }

    public OnEmojiSelectLister getOnEmojiSelectLister() {
        return onEmojiSelectLister;
    }

    public void setOnEmojiSelectLister(OnEmojiSelectLister onEmojiSelectLister) {
        this.onEmojiSelectLister = onEmojiSelectLister;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_emoji, container, false);
        return binding.getRoot();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initMain();
        getData();
    }

    private void getData() {
        binding.noData.setVisibility(View.GONE);
        String categoryId = categoryRoot.getId();
        String categoryName = categoryRoot.getName();
        List<GiftRoot.GiftItem> gifts = sessionManager.getGiftsList(categoryId);

        Log.d(TAG, "getData: Fetching gifts for Category: " + categoryName + " (ID: " + categoryId + ")");

        if (gifts != null && !gifts.isEmpty()) {
            Log.d(TAG, "getData: Gifts found in cache count: " + gifts.size());
            emojiGridAdapter.giftRootDummies.clear();
            emojiGridAdapter.addData(gifts);
            binding.shimmerTab.setVisibility(View.GONE);
        } else {
            Log.w(TAG, "getData: Cache empty, attempting direct fetch for: " + categoryName);
            binding.shimmerTab.setVisibility(View.VISIBLE);

            String userId = (sessionManager.getUser() != null) ? sessionManager.getUser().getId() : "";
            RetrofitBuilder.create().getGiftsByCategory(categoryId, userId).enqueue(new Callback<GiftRoot>() {
                @Override
                public void onResponse(Call<GiftRoot> call, Response<GiftRoot> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "RAW_DIRECT_FETCH_RESPONSE for " + categoryName + ": " + new Gson().toJson(response.body()));

                        if (response.body().isStatus() && response.body().getGift() != null && !response.body().getGift().isEmpty()) {
                            List<GiftRoot.GiftItem> fetchedGifts = response.body().getGift();
                            Log.d(TAG, "getData: Direct fetch SUCCESS for " + categoryName + ", found: " + fetchedGifts.size());
                            sessionManager.saveGiftsList(categoryId, fetchedGifts);
                            emojiGridAdapter.giftRootDummies.clear();
                            emojiGridAdapter.addData(fetchedGifts);
                            binding.shimmerTab.setVisibility(View.GONE);
                        } else {
                            String msg = (response.body() != null && response.body().getMessage() != null) ? response.body().getMessage() : "No message";
                            Log.e(TAG, "getData: Direct fetch FAILED for " + categoryName + ". Status: " + (response.body() != null ? response.body().isStatus() : "null") + ", Msg: " + msg);
                            binding.shimmerTab.setVisibility(View.GONE);
                            binding.noData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Log.e(TAG, "getData: Response unsuccessful for " + categoryName);
                        binding.shimmerTab.setVisibility(View.GONE);
                        binding.noData.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onFailure(Call<GiftRoot> call, Throwable t) {
                    Log.e(TAG, "getData: Direct fetch FAILED for " + categoryName + ": " + t.getMessage());
                    binding.shimmerTab.setVisibility(View.GONE);
                    binding.noData.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void initMain() {
        binding.rvEmoji.setAdapter(emojiGridAdapter);
        emojiGridAdapter.setOnEmojiSelectLister((binding1, giftRoot) -> onEmojiSelectLister.onEmojiSelect(binding1, giftRoot));
    }
}
