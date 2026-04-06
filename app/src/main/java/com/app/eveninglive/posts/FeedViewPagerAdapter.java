package com.app.eveninglive.posts;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.app.eveninglive.reels.VideoListFragment;

public class FeedViewPagerAdapter extends FragmentStateAdapter {

    public FeedViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return new FeedListFragment("Popular");
    }

    @Override
    public int getItemCount() {
        return 1;
    }
}
