package com.app.eveninglive.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.app.eveninglive.chat.MessageFragment;
import com.app.eveninglive.liveStreamming.LiveFragmentMain;
import com.app.eveninglive.posts.FeedFragmentMain;
import com.app.eveninglive.user.ProfileFragment;

public class ScreenSlidePagerAdapter extends FragmentStateAdapter {
    public ScreenSlidePagerAdapter(FragmentActivity fa) {
        super(fa);
    }

    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return new LiveFragmentMain();
        } else if (position == 1) {
            return new FeedFragmentMain();
        } else if (position == 2) {
            return new MessageFragment();
        } else if (position == 3) {
            return new ProfileFragment();
        } else {
            return new LiveFragmentMain();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
