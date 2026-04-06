package com.app.eveninglive.posts;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.databinding.DataBindingUtil;
import androidx.viewpager2.widget.ViewPager2;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.activity.GotoLiveActivityNew;
import com.app.eveninglive.databinding.FragmentFeedMainBinding;
import com.app.eveninglive.utils.MyExoPlayer;

public class FeedFragmentMain extends BaseFragment {
    private static final String TAG = "feedFregmentMain";
    FragmentFeedMainBinding binding;
    private int currentPage = 0; // 0 = Feeds, 1 = Videos

    public FeedFragmentMain() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_feed_main, container, false);
        initTabLayout();
        initListener();


        Log.d(TAG, "oncreate: call fragment");
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Log.d(TAG, "oncreate: player nullll");

                if (MyExoPlayer.getInstance().getPlayer() != null) {
                    Log.d(TAG, "oncreate: player not null 1111");
                    MyExoPlayer.getInstance().getPlayer().setPlayWhenReady(false);
//                    MyExoPlayer.getInstance().getPlayer().stop();
                }

            }
        }, 1000);


        return binding.getRoot();
    }

    private void initListener() {

        // Top-right + button: open Post (if on Feeds) or Reels (if on Videos)
        binding.ivProfile.setOnClickListener(v -> {
            if (getActivity() == null) return;

            if (currentPage == 0) {
                // Feed selected → Open Post screen
                Intent intent = new Intent(getActivity(), UploadPostActivity.class);
                intent.putExtra("EXTRA_GOLIVE_SELECTED_TAB", 3);
                startActivity(intent);
            } else {
                // Video selected → Open Reels screen directly
                Intent intent = new Intent(getActivity(), GotoLiveActivityNew.class);
                intent.putExtra("EXTRA_GOLIVE_SELECTED_TAB", 2);
                startActivity(intent);
            }

            getActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        binding.layFeed.setOnClickListener(v -> {
            binding.viewPager.setCurrentItem(0);
            currentPage = 0;
            binding.ivFeed.setImageResource(R.drawable.feeds_select);
            binding.ivFeedLine.setVisibility(View.VISIBLE);
            binding.ivVideo.setImageResource(R.drawable.video_unselect);
            binding.ivVideoLine.setVisibility(View.GONE);
        });
    }

    private void initTabLayout() {

        binding.viewPager.setAdapter(new FeedViewPagerAdapter(getActivity()));
        binding.viewPager.setUserInputEnabled(false);
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPage = position;
                if (position == 0) {
                    binding.ivFeed.setImageResource(R.drawable.feeds_select);
                    binding.ivFeed.setElevation(0f);
                    binding.ivFeedLine.setVisibility(View.VISIBLE);
                    binding.ivVideo.setImageResource(R.drawable.video_unselect);
                    binding.ivVideo.setBackgroundTintList(ColorStateList.valueOf(requireActivity().getColor(R.color.white)));
                    binding.ivVideo.setElevation(1f);
                    binding.ivVideoLine.setVisibility(View.GONE);
                    binding.ivProfile.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
            }
        });

        binding.viewPager.setOffscreenPageLimit(ViewPager2.OFFSCREEN_PAGE_LIMIT_DEFAULT);
        binding.viewPager.setCurrentItem(0);
        binding.ivFeed.setImageResource(R.drawable.feeds_select);
        binding.ivFeedLine.setVisibility(View.VISIBLE);
        binding.ivVideo.setImageResource(R.drawable.video_unselect);
        binding.ivVideoLine.setVisibility(View.GONE);

    }

    @Override
    public void onResume() {
        super.onResume();

        if (MyExoPlayer.getInstance().getPlayer() != null) {
            MyExoPlayer.getInstance().getPlayer().setPlayWhenReady(true);
            MyExoPlayer.getInstance().getPlayer().play();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: ");
        if (MyExoPlayer.getInstance().getPlayer() != null) {
            MyExoPlayer.getInstance().getPlayer().setPlayWhenReady(false);
            MyExoPlayer.getInstance().getPlayer().stop();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: ");
    }
}
