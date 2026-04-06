package com.app.eveninglive.demoreels;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.databinding.ActivityDemoReelsBinding;
import com.app.eveninglive.modelclass.ReliteRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DemoReelsActivity extends BaseActivity {
    private ActivityDemoReelsBinding binding;
    DemoReelsAdapter demoReelsAdapter = new DemoReelsAdapter();
    private int start = 0;
    private VideoAutoPlayHelper videoAutoPlayHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_demo_reels);
        getData(false);
        binding.rvReels.setAdapter(demoReelsAdapter);
        new PagerSnapHelper().attachToRecyclerView(binding.rvReels);
        videoAutoPlayHelper = new VideoAutoPlayHelper(binding.rvReels);
        binding.rvReels.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                videoAutoPlayHelper.onScrolled(true);
            }
        });
        videoAutoPlayHelper.startObserving();
    }

    private void getData(boolean isLoadMore) {
        if (isLoadMore) {
            start += Const.LIMIT;
        } else {
            demoReelsAdapter.clear();
        }
        Call<ReliteRoot> call = RetrofitBuilder.create().getRelites(sessionManager.getUser().getId(), "ALL", start, Const.LIMIT);
        call.enqueue(new Callback<ReliteRoot>() {
            @Override
            public void onResponse(Call<ReliteRoot> call, Response<ReliteRoot> response) {
                if (response.code() == 200) {
                    if (response.body().isStatus() && !response.body().getVideo().isEmpty()) {
                        demoReelsAdapter.addData(response.body().getVideo());
                    }
                }
            }

            @Override
            public void onFailure(Call<ReliteRoot> call, Throwable t) {

            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        videoAutoPlayHelper.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        videoAutoPlayHelper.play();
    }
}
