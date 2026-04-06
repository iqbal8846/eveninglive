package com.app.eveninglive.activity;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.adapter.LiveViewPagerAdapter;
import com.app.eveninglive.databinding.ActivityStoreDetailsBinding;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class StoreDetailsActivity extends BaseActivity {
    private ActivityStoreDetailsBinding binding;
    private List<String> categories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_store_details);
        initView();
        initListner();

        int selectedTab = getIntent().getIntExtra("selected_tab", 0);
        if (selectedTab == 1) { // Avatar Frame
             binding.viewPager.setCurrentItem(1,true);
             binding.ivCar.setImageResource(R.drawable.car_unselect);
             binding.ivAvatar.setImageResource(R.drawable.profile_avatar_select);
        } else { // Car
             binding.viewPager.setCurrentItem(0,true);
             binding.ivCar.setImageResource(R.drawable.car_select);
             binding.ivAvatar.setImageResource(R.drawable.profile_avatar_unselect);
        }
    }

    private void initListner() {
        binding.backBtn.setOnClickListener(view -> finish());
    }

    private void initView() {
        binding.viewPager.setAdapter(new LiveViewPagerAdapter(getSupportFragmentManager()));
        binding.tabLayout.setupWithViewPager(binding.viewPager);
        categories.add(getString(R.string.admission_car));
        categories.add(getString(R.string.avatar_frame));
        settab(categories);
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvPaymentName);
                    tv.setTextColor(ContextCompat.getColor(StoreDetailsActivity.this, R.color.tabSelected));
                    Typeface typeface = ResourcesCompat.getFont(StoreDetailsActivity.this, R.font.abold);
                    tv.setTypeface(typeface);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = (TextView) v.findViewById(R.id.tvPaymentName);
                    tv.setTextColor(ContextCompat.getColor(StoreDetailsActivity.this, R.color.tabDeselected));
                    Typeface typeface = ResourcesCompat.getFont(StoreDetailsActivity.this, R.font.aregular);
                    tv.setTypeface(typeface);
                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        binding.ivCar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewPager.setCurrentItem(0,true);
                updateTabUI(0);
            }
        });
        binding.ivAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewPager.setCurrentItem(1,true);
                updateTabUI(1);
            }
        });

        binding.viewPager.addOnPageChangeListener(new androidx.viewpager.widget.ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {
                updateTabUI(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {}
        });

    }

    private void updateTabUI(int position) {
        if (position == 0) {
            binding.ivCar.setImageResource(R.drawable.car_select);
            binding.ivAvatar.setImageResource(R.drawable.profile_avatar_unselect);
        } else {
            binding.ivCar.setImageResource(R.drawable.car_unselect);
            binding.ivAvatar.setImageResource(R.drawable.profile_avatar_select);
        }
    }

    private void settab(List<String> contry) {
        binding.tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        binding.tabLayout.removeAllTabs();
        for (int i = 0; i < contry.size(); i++) {
            binding.tabLayout.addTab(binding.tabLayout.newTab().setCustomView(createCustomView(i, contry.get(i), contry)));
        }
        TabLayout tabLayout = binding.tabLayout;
        int betweenSpace = 0;
        binding.tabLayout.setScrollPosition(0, 0, true);
        final ViewGroup test = (ViewGroup) (tabLayout.getChildAt(0));//tabs is your Tablayout
        int tabLen = test.getChildCount();

        TabLayout.Tab tab = tabLayout.getTabAt(0); // Count Starts From 0
        tab.select();
        for (int i = 0; i < tabLen; i++) {
            View v = test.getChildAt(i);
            v.setPadding(0, 0, 0, 0);
        }


    }

    private View createCustomView(int i, String s, List<String> contry) {

        View v = LayoutInflater.from(this).inflate(R.layout.item_categories_live_tab, null);

        TextView tv = (TextView) v.findViewById(R.id.tvPaymentName);
        LinearLayout linearLayout = (LinearLayout) v.findViewById(R.id.mainLL);

        tv.setText(s);
        if (i == 0) {
            tv.setTextColor(ContextCompat.getColor(this, R.color.tabSelected));
        } else {
            tv.setTextColor(ContextCompat.getColor(this, R.color.tabDeselected));
        }
        return v;

    }

}
