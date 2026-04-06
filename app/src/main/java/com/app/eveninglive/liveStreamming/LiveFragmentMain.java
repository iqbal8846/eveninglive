package com.app.eveninglive.liveStreamming;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.app.eveninglive.activity.GotoLiveActivityNew;
import com.app.eveninglive.activity.MainActivity;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.activity.CpRankingActivity;
import com.app.eveninglive.activity.NewRoomActivity;
import com.app.eveninglive.activity.ProfileActivity;
import com.app.eveninglive.activity.TopFamilyActivity;
import com.app.eveninglive.adapter.DotAdaptr;
import com.app.eveninglive.audioLive.HostLiveAudioActivity;
import com.app.eveninglive.databinding.FragmentLiveBinding;
import com.app.eveninglive.home.adapter.BannerAdapter;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.user.SearchActivity;
import com.app.eveninglive.videocall.RandomMatchActivity;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;

public class LiveFragmentMain extends BaseFragment {

    FragmentLiveBinding binding;
    BannerAdapter bannerAdapter = new BannerAdapter();
    private LiveFragmentViewModel viewModel;
    String[] liveUserType = new String[]{"All", "NormalLive", "AudioLive", "PkLive"};
//    String[] liveUserTypeHeading = new String[]{"Explore", "Live Streaming", "Party", "PK Battle"};

    String[] liveUserTypeHeading = new String[]{"Global", "Video", "Audio", "Pk"};

    public LiveFragmentMain() {
        // Required empty public constructor
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_live, container, false);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new LiveFragmentViewModel()).createFor()).get(LiveFragmentViewModel.class);
        binding.setViewModel(viewModel);

        initView();

        return binding.getRoot();
    }

    private void initView() {

//        applyGradientToTextView(binding.tvPartyRoom);

        binding.tvMine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.party.setVisibility(View.GONE);
                binding.vParty.setVisibility(View.GONE);
                binding.vEvent.setVisibility(View.GONE);
                binding.lnEvent.setVisibility(View.GONE);
                binding.lnMine.setVisibility(View.VISIBLE);
                binding.vMine.setVisibility(View.VISIBLE);
            }
        });
        binding.tvParty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.party.setVisibility(View.VISIBLE);
                binding.vParty.setVisibility(View.VISIBLE);
                binding.vEvent.setVisibility(View.GONE);
                binding.lnEvent.setVisibility(View.GONE);
                binding.lnMine.setVisibility(View.GONE);
                binding.vMine.setVisibility(View.GONE);
            }
        });
        binding.tvEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.lnEvent.setVisibility(View.VISIBLE);
                binding.vEvent.setVisibility(View.VISIBLE);
                binding.party.setVisibility(View.GONE);
                binding.vParty.setVisibility(View.GONE);
                binding.lnMine.setVisibility(View.GONE);
                binding.vMine.setVisibility(View.GONE);
            }
        });



        // Initialize filters
        updateFilterColors(binding.tvPopular);

        binding.tvFollow.setOnClickListener(v -> updateFilterColors(binding.tvFollow));
        binding.tvPopular.setOnClickListener(v -> updateFilterColors(binding.tvPopular));
        binding.tvBangladesh.setOnClickListener(v -> updateFilterColors(binding.tvBangladesh));

        binding.ivTrafficIcon.setOnClickListener(view -> {
            android.util.Log.d("LiveFragmentMain", "ivTrafficIcon (Traffic/Rank) Clicked");
            startActivity(new Intent(getActivity(), NewRoomActivity.class));
        });


        binding.viewPager.setAdapter(new HomeViewPagerAdapter(getChildFragmentManager(), liveUserType));

        binding.tablayout2.setupWithViewPager(binding.viewPager);


        binding.rvBanner.setAdapter(bannerAdapter);
        new PagerSnapHelper().attachToRecyclerView(binding.rvBanner);
        if (bannerAdapter.getItemCount() >= 2) {
            setupLogicAutoSlider();
        }


        binding.ivCall.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "ivCall Clicked");
            startActivity(new Intent(getActivity(), com.app.eveninglive.videocall.OneToOneActivity.class));
        });

        binding.ivSearch.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "ivSearch Clicked");
            startActivity(new Intent(getActivity(), SearchActivity.class));
            doTransition(Const.BOTTOM_TO_UP);
        });

        binding.layGoLive.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "layGoLive Clicked");
            startActivity(new Intent(getActivity(), GotoLiveActivityNew.class));
            doTransition(Const.BOTTOM_TO_UP);
        });

        setTab(liveUserTypeHeading);

        binding.tablayout2.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(requireActivity(), R.color.white));
                    tv.setBackgroundResource(R.drawable.bg_tab_selected);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(requireActivity(), R.color.purple_tab_dark));
                    tv.setBackgroundResource(R.drawable.bg_tab_unselected);
                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        if (sessionManager.getIsAudioRoomBackground()) {
            binding.layBackgroundAudio.setVisibility(View.VISIBLE);
            binding.layReturn.setVisibility(View.VISIBLE);
            View.OnClickListener returnToRoomListener = view -> {
                if (sessionManager.getIsUserBackgroundLive()) {
                    new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                        @Override
                        public void onClickCountinue() {

                        }
                    });
                } else {
                    Intent intent = new Intent(requireActivity(), HostLiveAudioActivity.class);
                    intent.putExtra(Const.DATA, new Gson().toJson(sessionManager.getLiveUserForBackground()));
                    intent.putExtra(Const.PRIVACY, "Public");
                    intent.putExtra("backgroundroom", true);
                    startActivity(intent);
                }
            };
            binding.layBackgroundAudio.setOnClickListener(view -> {
                android.util.Log.d("LiveFragmentMain", "layBackgroundAudio Clicked");
                returnToRoomListener.onClick(view);
            });
            binding.layReturn.setOnClickListener(view -> {
                android.util.Log.d("LiveFragmentMain", "layReturn (Circled Button) Clicked");
                returnToRoomListener.onClick(view);
            });
        } else {
            binding.layBackgroundAudio.setVisibility(View.GONE);
        }

        binding.layRoomRanking.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "layRoomRanking (Item 1) Clicked - moving to NewRoomActivity");
            startActivity(new Intent(getActivity(), NewRoomActivity.class));
        });

        binding.layWealthCard.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "layWealthCard (Item 2) Clicked - moving to CP Ranking");
            startActivity(new Intent(getActivity(), CpRankingActivity.class));
        });

        binding.layGravityCard.setOnClickListener(v -> {
            android.util.Log.d("LiveFragmentMain", "layGravityCard (Item 3) Clicked - moving to Top Family");
            startActivity(new Intent(getActivity(), TopFamilyActivity.class));
        });

        getBanner();
    }

    private void getBanner() {
        // Use "hello" matching SplashActivity
        // Also added logic to hide the empty container if no banners are found
        com.app.eveninglive.retrofit.RetrofitBuilder.create().getBanner("hello").enqueue(new retrofit2.Callback<com.app.eveninglive.modelclass.BannerRoot>() {
            @Override
            public void onResponse(retrofit2.Call<com.app.eveninglive.modelclass.BannerRoot> call, retrofit2.Response<com.app.eveninglive.modelclass.BannerRoot> response) {
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus() && response.body().getBanner() != null && !response.body().getBanner().isEmpty()) {
                        binding.rvBanner.setVisibility(View.VISIBLE);
                        bannerAdapter.addData(response.body().getBanner());
                        sessionManager.saveBannerList(response.body().getBanner());
                        setupLogicAutoSlider();
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.app.eveninglive.modelclass.BannerRoot> call, Throwable t) {

            }
        });

    }

    private void setupLogicAutoSlider() {
        DotAdaptr dotAdapter = new DotAdaptr(bannerAdapter.getItemCount(), R.color.white);
        binding.rvDots.setAdapter(dotAdapter);
        binding.rvBanner.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager myLayoutManager = (LinearLayoutManager) binding.rvBanner.getLayoutManager();
                int scrollPosition = myLayoutManager.findFirstVisibleItemPosition();
                dotAdapter.changeDot(scrollPosition);
            }
        });
        final Handler handler = new Handler();
        final Runnable runnable = new Runnable() {
            int pos = 0;
            boolean flag = true;

            @Override
            public void run() {
                int count = bannerAdapter.getItemCount();
                if (count == 0) {
                    // No items to scroll, just try again later or stop
                    handler.postDelayed(this, 2000);
                    return;
                }

                if (pos >= count) {
                    pos = count - 1;
                    flag = false;
                }

                if (pos == count - 1) {
                    flag = false;
                } else if (pos <= 0) { // Check <= 0 to catch negative pos
                    flag = true;
                    pos = 0; // Reset to 0 if negative
                }

                if (flag) {
                    pos++;
                } else {
                    pos--;
                }

                try {
                    if (pos >= 0 && pos < count) {
                        binding.rvBanner.smoothScrollToPosition(pos);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                handler.postDelayed(this, 2000);
            }
        };
        handler.postDelayed(runnable, 2000);
    }

    private void setTab(String[] tab) {
        binding.tablayout2.setTabGravity(TabLayout.GRAVITY_FILL);
        binding.tablayout2.removeAllTabs();
        for (int i = 0; i < tab.length; i++) {
            binding.tablayout2.addTab(binding.tablayout2.newTab().setCustomView(createCustomView(i, tab[i])));
        }
        TabLayout tablayout2 = binding.tablayout2;
        final ViewGroup test = (ViewGroup) (tablayout2.getChildAt(0));//tabs is your Tablayout
        int tabLen = test.getChildCount();

        for (int i = 0; i < tabLen; i++) {
            View v = test.getChildAt(i);
            v.setPadding(10, 0, 10, 0);
        }

    }

    private View createCustomView(int i, String s) {
        View v = LayoutInflater.from(requireActivity()).inflate(R.layout.custom_tabhorizontol, null);
        TextView tv = v.findViewById(R.id.tvTab);
        LinearLayout layIndicator = v.findViewById(R.id.layIndicator);
        tv.setText(s);
        if (i == 0) {
            tv.setTextColor(ContextCompat.getColor(requireActivity(), R.color.white));
            tv.setBackgroundResource(R.drawable.bg_tab_selected);
        } else {
            tv.setTextColor(ContextCompat.getColor(requireActivity(), R.color.purple_tab_dark));
            tv.setBackgroundResource(R.drawable.bg_tab_unselected);
        }
        return v;
    }

    public class LiveFragmentViewModel extends ViewModel {
        public ObservableBoolean isLoading = new ObservableBoolean(true);
        public MutableLiveData<String> selectedFilter = new MutableLiveData<>("Popular");
    }

    private void updateFilterColors(TextView selected) {
        binding.tvFollow.setTextColor(ContextCompat.getColor(requireActivity(), R.color.white));
        binding.tvPopular.setTextColor(ContextCompat.getColor(requireActivity(), R.color.white));
        binding.tvBangladesh.setTextColor(ContextCompat.getColor(requireActivity(), R.color.white));

        selected.setTextColor(ContextCompat.getColor(requireActivity(), R.color.purple_color));

        String filterName = "Popular";
        if (selected == binding.tvFollow) filterName = "Follow";
        if (selected == binding.tvBangladesh) filterName = "Bangladesh";

        viewModel.selectedFilter.setValue(filterName);
    }

    @Override
    public void onResume() {
        super.onResume();

        if (sessionManager.getIsAudioRoomBackground()) {
            binding.layBackgroundAudio.setVisibility(View.VISIBLE);
            binding.layReturn.setVisibility(View.VISIBLE);
            View.OnClickListener returnToRoomListener = view -> {
                if (sessionManager.getIsUserBackgroundLive()) {
                    new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                        @Override
                        public void onClickCountinue() {

                        }
                    });
                } else {
                    Intent intent = new Intent(requireActivity(), HostLiveAudioActivity.class);
                    intent.putExtra(Const.DATA, new Gson().toJson(sessionManager.getLiveUserForBackground()));
                    intent.putExtra(Const.PRIVACY, "Public");
                    intent.putExtra("backgroundroom", true);
                    startActivity(intent);
                }
            };
            binding.layBackgroundAudio.setOnClickListener(view -> {
                android.util.Log.d("LiveFragmentMain", "layBackgroundAudio (onResume) Clicked");
                returnToRoomListener.onClick(view);
            });
            binding.layReturn.setOnClickListener(view -> {
                android.util.Log.d("LiveFragmentMain", "layReturn (onResume) Clicked");
                returnToRoomListener.onClick(view);
            });
        } else {
            binding.layBackgroundAudio.setVisibility(View.GONE);
        }

        binding.layRoomRanking.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), NewRoomActivity.class));
        });
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
    }
}
