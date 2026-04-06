package com.app.eveninglive.reels;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.databinding.FragmentVideoMainBinding;
import com.app.eveninglive.home.HomeFragment;
import com.app.eveninglive.liveStreamming.LiveFragmentMain;
import com.app.eveninglive.videocall.Ont_to_oneFragmentMain;
import com.google.android.material.tabs.TabLayout;


public class VideoFragmentMain extends BaseFragment {


    FragmentVideoMainBinding binding;

    public VideoFragmentMain() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_video_main, container, false);
        initMain();

        return binding.getRoot();
    }

    private void initMain() {
        callFragment(new VideoListFragment());
        binding.tvLive.setOnClickListener(v -> callFragment(new LiveFragmentMain()));
        binding.tvVideo.setOnClickListener(v -> callFragment(new VideoListFragment()));
        binding.tvOnetoOne.setOnClickListener(v -> callFragment(new Ont_to_oneFragmentMain()));


        binding.viewPager.setAdapter(new VideoFragmentViewPagerAdapter(getChildFragmentManager()));
        binding.tablayout1.setupWithViewPager(binding.viewPager);
        binding.tablayout1.setBackgroundColor(getResources().getColor(R.color.black_back));
        binding.tablayout1.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                //ll

                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.white));

                }

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                //ll
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.graylight));

                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
//ll
            }
        });
        settab(new String[]{getString(R.string.global), getString(R.string.domestic)});


    }

    private void settab(String[] contry) {
        binding.tablayout1.setTabGravity(TabLayout.GRAVITY_FILL);
        binding.tablayout1.removeAllTabs();
        for (int i = 0; i < contry.length; i++) {
            binding.tablayout1.addTab(binding.tablayout1.newTab().setCustomView(createCustomView(i, contry[i])));
        }

    }

    private View createCustomView(int i, String s) {
        View v = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tabhorizontol, null);
        TextView tv = (TextView) v.findViewById(R.id.tvTab);
        tv.setText(s);
        tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.graylight));
        if (i == 0) {
            tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.white));
        }
        return v;

    }

    private void callFragment(Fragment fragment) {
        if (getParentFragment() != null) {
            ((HomeFragment) getParentFragment()).openFragmet(fragment);
        }
    }
}
