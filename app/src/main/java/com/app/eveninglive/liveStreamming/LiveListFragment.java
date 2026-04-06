package com.app.eveninglive.liveStreamming;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.activity.FakeWatchLiveActivity;
import com.app.eveninglive.activity.ProfileActivity;
import com.app.eveninglive.audioLive.WatchAudioLiveActivity;
import com.app.eveninglive.databinding.FragmentLiveListBinding;
import com.app.eveninglive.databinding.ItemPkInviteHostBinding;
import com.app.eveninglive.databinding.ItemVideoGridBinding;
import com.app.eveninglive.fake.audio.FakeAudioWatchActivity;
import com.app.eveninglive.fake.pk.FakeWatchPKLiveActivity;
import com.app.eveninglive.pk.HostPKLiveActivity;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.user.SearchActivity;
import com.app.eveninglive.utils.FloatingButtonService;
import com.app.eveninglive.viewModel.LiveListViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;


public class LiveListFragment extends BaseFragment {
    private static final String TAG = "LiveListFragment";
    FragmentLiveListBinding binding;
    private LiveListViewModel viewModel;
    GridLayoutManager gridLayoutManager;
    private String type = "All";
    private boolean isGone = false;
    private boolean onPause = false, onResume = false;

    public LiveListFragment() {
    }

    public LiveListFragment(String type) {
        // Required empty public constructor
        this.type = type;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: type=" + type);
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_live_list, container, false);
        viewModel = new ViewModelProvider(this, new ViewModelFactory(new LiveListViewModel()).createFor()).get(LiveListViewModel.class);

        if (type.equals("AudioLive")) {
            gridLayoutManager = new GridLayoutManager(requireActivity(), 1);
        } else {
            gridLayoutManager = new GridLayoutManager(requireActivity(), 2);
        }
        binding.rvVideos.setLayoutManager(gridLayoutManager);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        viewModel.init(requireContext(), type);

        // Observe filter changes from parent
        if (getParentFragment() instanceof LiveFragmentMain) {
            LiveFragmentMain parent = (LiveFragmentMain) getParentFragment();
            // Get parent ViewModel's filter LiveData
            parent.binding.getViewModel().selectedFilter.observe(getViewLifecycleOwner(), filter -> {
                if (filter != null) {
                    Log.d(TAG, "Filter changed to: " + filter + " for type: " + type);
                    viewModel.setFilter(filter);
                    viewModel.getData(false);
                }
            });
        }

        return binding.getRoot();
    }

    private void initLister() {

        if (type.equals("AudioLive")) {
            binding.shimmerForParty.setVisibility(View.VISIBLE);
            binding.shimmerForVideo.setVisibility(View.GONE);
        } else {
            binding.shimmerForParty.setVisibility(View.GONE);
            binding.shimmerForVideo.setVisibility(View.VISIBLE);
        }

        binding.swipeRefresh.setOnRefreshListener((refreshLayout) -> {
            updateLoadingState(true);
            viewModel.getData(false);
        });
        binding.swipeRefresh.setOnLoadMoreListener(refreshLayout -> {
            updateLoadingState(true);
            viewModel.getData(true);
        });

        viewModel.isLoadingComplete.observe(getViewLifecycleOwner(), isLoadingComplete -> {
            binding.swipeRefresh.finishLoadMore();
            binding.swipeRefresh.finishRefresh();
            updateLoadingState(!isLoadingComplete);
            if (isLoadingComplete) {
                viewModel.updateAdapter();
            }
        });

        binding.ivProfile.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ProfileActivity.class));
            requireActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        binding.ivSearch.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), SearchActivity.class));
            doTransition(Const.BOTTOM_TO_UP);
        });
        viewModel.liveListAdapter.setOnHostClickLister(new LiveListAdapter.OnHostClickLister() {
            @Override
            public void onHostItemClick(PkAudioLiveUserRoot.UsersItem userDummy, ItemVideoGridBinding itemVideoGridBinding, ItemPkInviteHostBinding itemPkInviteHostBinding) {
                Log.d("TAG", "onHostItemClick: userDummy.isAudio()  " + userDummy.isAudio());

                Log.d(TAG, "onHostItemClick: ===" + userDummy.getBlockedUsers());

                if (userDummy.getBlockedUsers() != null) {

                    for (int i = 0; i < userDummy.getBlockedUsers().size(); i++) {
                        if (userDummy.getBlockedUsers().get(i).getBlockedUserId().equals(sessionManager.getUser().getId())) {
                            Toast.makeText(requireActivity(), "You are blocked by Host.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }


                if (sessionManager.getIsUserBackgroundLive()) {
                    if (userDummy.getLiveUserId() != null) {

                        String currentUserId = userDummy.getLiveUserId();
                        String backgroundLiveChannel = (sessionManager.getUserAudioBgModel() != null) ? sessionManager.getUserAudioBgModel().getLiveUserId() : "";

                        if (!currentUserId.isEmpty() && !backgroundLiveChannel.isEmpty() && !currentUserId.equals(backgroundLiveChannel)) {

                            if (sessionManager.getUser().getImage() != null) {
                                getContext().startService(new Intent(getContext(), FloatingButtonService.class).putExtra("image", sessionManager.getUser().getImage()));
                            }


                            new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                                @Override
                                public void onClickCountinue() {

                                }
                            });
                        } else {
                            if (sessionManager.getIsAudioRoomExit()) {

                                if (userDummy.isAudio() && !userDummy.isIsFake() && !userDummy.isIsPkMode()) {
                                    startActivity(new Intent(requireActivity(), WatchAudioLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                                } else if (userDummy.isIsFake() && !userDummy.isAudio() && !userDummy.isIsPkMode()) {
                                    startActivity(new Intent(requireActivity(), FakeWatchLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                                } else if (userDummy.isIsFake() && userDummy.isIsPkMode() && !userDummy.isAudio()) {
                                    Log.d(TAG, "onHostItemClick: fake pk");
                                    startActivity(new Intent(requireActivity(), FakeWatchPKLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                                } else if (userDummy.isIsFake() && !userDummy.isIsPkMode() && userDummy.isAudio()) {
                                    Log.d(TAG, "onHostItemClick: fake audio");
                                    startActivity(new Intent(requireActivity(), FakeAudioWatchActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                                } else {
                                    singleLiveUserEventFire(userDummy);
                                }
                            } else {
                                new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                                    @Override
                                    public void onClickCountinue() {

                                    }
                                });
                            }
                        }
                    } else {


                        if (sessionManager.getUser().getImage() != null) {
                            getContext().startService(new Intent(getContext(), FloatingButtonService.class).putExtra("image", sessionManager.getUser().getImage()));
                        }

                        new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                            @Override
                            public void onClickCountinue() {

                            }
                        });
                    }

                } else {

                    if (sessionManager.getIsAudioRoomExit()) {
                        if (sessionManager.getIsUserBackgroundLive()) {
                            JsonObject jsonObject = new JsonObject();
                            jsonObject.addProperty("userId", sessionManager.getUser().getId());
                            jsonObject.addProperty("liveUserMongoId", sessionManager.getUserAudioBgModel().getId());
                            jsonObject.addProperty("liveStreamingId", sessionManager.getUserAudioBgModel().getLiveStreamingId());

                            if (MySocketManager.getInstance().getSocket() != null) {
                                MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESS_PARTICIPATED, jsonObject);
                            }

                            ((MainApplication) requireActivity().getApplication()).rtcEngine().leaveChannel();
                            JSONObject jsonObject1 = new JSONObject();
                            try {
                                jsonObject1.put("liveStreamingId", sessionManager.getUserAudioBgModel().getLiveStreamingId());
                                jsonObject1.put("liveUserMongoId", sessionManager.getUserAudioBgModel().getId());
                                jsonObject1.put("userId", sessionManager.getUser().getId());
                                jsonObject1.put("isVIP", sessionManager.getUser().isIsVIP());
                                jsonObject1.put("image", sessionManager.getUser().getImage());
                                jsonObject1.put("name", sessionManager.getUser().getName());
                                jsonObject1.put("gender", sessionManager.getUser().getGender());
                                jsonObject1.put("country", sessionManager.getUser().getCountry());
                                jsonObject1.put("userName", sessionManager.getUser().getName());
                                jsonObject1.put("avatarFrame", sessionManager.getUser().getAvatarFrameImage());
                                jsonObject1.put("entrySvga", sessionManager.getUser().getSvgaImage());
                                if (MySocketManager.getInstance().getSocket() != null) {
                                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_LESSVIEW, jsonObject1);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        if (userDummy.isAudio() && !userDummy.isIsFake() && !userDummy.isIsPkMode()) {
                            startActivity(new Intent(requireActivity(), WatchAudioLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                        } else if (userDummy.isIsFake() && !userDummy.isAudio() && !userDummy.isIsPkMode()) {
                            startActivity(new Intent(requireActivity(), FakeWatchLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                        } else if (userDummy.isIsFake() && userDummy.isIsPkMode() && !userDummy.isAudio()) {
                            Log.d(TAG, "onHostItemClick: fake pk");
                            startActivity(new Intent(requireActivity(), FakeWatchPKLiveActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                        } else if (userDummy.isIsFake() && !userDummy.isIsPkMode() && userDummy.isAudio()) {
                            Log.d(TAG, "onHostItemClick: fake audio");
                            startActivity(new Intent(requireActivity(), FakeAudioWatchActivity.class).putExtra(Const.DATA, new Gson().toJson(userDummy)));
                        } else {
                            singleLiveUserEventFire(userDummy);
                        }
                    } else {
                        new PopupBuilder(requireActivity()).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_watch_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                            @Override
                            public void onClickCountinue() {

                            }
                        });
                    }

                }
            }
        });
    }

    private void singleLiveUserEventFire(PkAudioLiveUserRoot.UsersItem liveUser) {
        customDialogClass.show();
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userId", liveUser.getLiveUserId());
            jsonObject.put("joinUserId", sessionManager.getUser().getId());
            jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
            jsonObject.put("type", (liveUser.isAudio()) ? "audio" : "other");
            Log.d(TAG, "singleLiveUserEventFire: =======" + liveUser.getLiveStreamingId());
            if (MySocketManager.getInstance().getSocket() != null) {
                MySocketManager.getInstance().getSocket().emit("singleLiveUser", jsonObject);
            }
            Log.d(TAG, "singleLiveUserEventFire: singleLiveUser emitted");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().once(Const.DUMMY, args -> {
                if (getActivity() == null || !isAdded()) return;
                getActivity().runOnUiThread(() -> {
                    if (args[0] != null) {
                        // Log.d(TAG, "run: SIngle Live user getted  :" + args[0].toString());
                        Log.d(TAG, "singleLiveUserEventFire: " + args[0].toString());

                        PkAudioLiveUserRoot.UsersItem socketLiveUser = new Gson().fromJson(args[0].toString(), PkAudioLiveUserRoot.UsersItem.class);
                        if (!isGone) {
                            isGone = true;
                            Log.d(TAG, "singleLiveUserEventFire: ====" + socketLiveUser.getLiveStreamingId());
                            startActivity(new Intent(getActivity(), HostPKLiveActivity.class).putExtra(Const.ISHOST, false).putExtra(Const.DATA, new Gson().toJson(socketLiveUser)));
                            customDialogClass.dismiss();
                        }
                        Log.d("TAG", "onHostItemClick: userDummy.isPkView() =============== " + socketLiveUser.isIsPkMode());
                    }
                    customDialogClass.dismiss();
                });
            });
        }
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().once(Const.IS_LIVE_USER, args -> {
                if (getActivity() == null || !isAdded()) return;
                getActivity().runOnUiThread(() -> {
                    if (args[0] != null) {
                        Log.d(TAG, "singleLiveUserEventFire: else ma jay che ==== ");
                        if (!getActivity().isFinishing()) {
                            Toast.makeText(getActivity(), liveUser.getName() + getString(R.string.s_live_has_ended), Toast.LENGTH_SHORT).show();
                            viewModel.getData(false);
                        }
                    }
                });
                customDialogClass.dismiss();
            });
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        initView();
        initLister();
    }

    private void updateLoadingState(boolean isLoading) {
        if (type.equals("AudioLive")) {
            binding.shimmerForParty.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.shimmerForVideo.setVisibility(View.GONE);
        } else {
            binding.shimmerForParty.setVisibility(View.GONE);
            binding.shimmerForVideo.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }

        if (isLoading) {
            binding.noData.setVisibility(View.GONE);
        }
    }


    @Override
    public void onPause() {
        super.onPause();
        onPause = true;
    }

    private void initView() {
        isGone = false;
        binding.setViewModel(viewModel);
        if (!requireActivity().isFinishing()) {
            binding.ivProfile.setUserImage(sessionManager.getUser().getImage(), sessionManager.getUser().getAvatarFrameImage(), 15);
        }
        int resId = R.anim.layout_anim_scale_in;
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(getContext(), resId);
        binding.rvVideos.setLayoutAnimation(animation);
        viewModel.liveListAdapter.notifyDataSetChanged();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
