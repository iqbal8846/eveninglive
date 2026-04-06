package com.app.eveninglive.viewModel;

import android.content.Context;
import android.util.Log;

import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.eveninglive.SessionManager;
import com.app.eveninglive.liveStreamming.LiveListAdapter;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.socket.MySocketManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LiveListViewModel extends ViewModel {
    private static final String TAG = "LiveListViewModel";
    public ObservableBoolean noDataFound = new ObservableBoolean(false);
    public ObservableBoolean isFirstTimeLoading = new ObservableBoolean(false);
    public MutableLiveData<Boolean> isLoadingComplete = new MutableLiveData<>();
    public LiveListAdapter liveListAdapter = new LiveListAdapter(LiveListAdapter.LIVELIST_MODE);
    List<PkAudioLiveUserRoot.UsersItem> liveUserList = new ArrayList<>();
    private int start = 0;
    private SessionManager sessionManager;
    private String type;
    private String currentFilter = "Popular";

    public void init(Context context, String type) {
        sessionManager = new SessionManager(context);
        this.type = type;
        startSocketListener();
    }

    private void startSocketListener() {
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().on("ishostexit", args -> {
                Log.d(TAG, "socket: ishostexit received");
                if (args != null && args.length > 0) {
                    try {
                        org.json.JSONObject jsonObject = (org.json.JSONObject) args[0];
                        Log.d(TAG, "socket: ishostexit payload: " + jsonObject.toString());
                        String userId = jsonObject.optString("userId");
                        // User says: true = online, false = offline
                        boolean isOnline = jsonObject.optBoolean("isHostExit", true); 
                        
                        Log.d(TAG, "socket: ishostexit userId=" + userId + ", isOnline=" + isOnline);
                        updateUserOnlineStatus(userId, isOnline);
                    } catch (Exception e) {
                        Log.e(TAG, "socket: ishostexit error", e);
                    }
                }
            });
        }
    }

    private void updateUserOnlineStatus(String userId, boolean isOnline) {
        if (userId == null || userId.isEmpty()) return;
        boolean updated = false;
        for (PkAudioLiveUserRoot.UsersItem user : liveUserList) {
            String targetId = user.isAudio() ? user.getLiveUserId() : user.getLiveUserId(); 
            // The property name might vary but usually it's liveUserId or id
            if (userId.equals(user.getLiveUserId()) || userId.equals(user.getId())) {
                user.setHostOnline(isOnline);
                updated = true;
            }
        }
        if (updated) {
            sortList();
        }
    }

    private synchronized void sortList() {
        java.util.Collections.sort(liveUserList, (o1, o2) -> {
            if (o1.isHostOnline() && !o2.isHostOnline()) return -1;
            if (!o1.isHostOnline() && o2.isHostOnline()) return 1;
            return 0;
        });
        // Update adapter on UI thread
        isLoadingComplete.postValue(true); 
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
    }

    public void getData(boolean isLoadMore) {
        if (isLoadMore) {
            start = start + Const.LIMIT;
        } else {
            isFirstTimeLoading.set(true);
            start = 0;
            liveUserList.clear();
            liveListAdapter.clear();
        }

        if (type == null) {
            Log.e(TAG, "getData: type is null, cannot proceed");
            return;
        }

        if (type.equals("AudioLive")) {
            liveListAdapter.updateViewMode(LiveListAdapter.PARTY_MODE);
        } else {
            liveListAdapter.updateViewMode(LiveListAdapter.LIVELIST_MODE);
        }

        // For "All" tab, we must send "All" as the server requires a valid type string.
        String apiType = type.equalsIgnoreCase("All") ? "All" : type;
        
        // Always provide the real user's ID as the backend seems to require it for all requests.
        String fetchUserId = sessionManager.getUser().getId(); 

        // Map filter to keyword
        String keyword = "";
        if (currentFilter.equalsIgnoreCase("Follow")) {
            keyword = "following";
        } else if (currentFilter.equalsIgnoreCase("Popular")) {
            keyword = ""; // For popular, we often send empty string as the default
        } else {
            keyword = currentFilter; // e.g., "Bangladesh"
        }
        
        Log.d(TAG, "getData: type=" + type + ", apiType=[" + apiType + "], userId=[" + fetchUserId + "], keyword=[" + keyword + "]");
        
        Call<PkAudioLiveUserRoot> call = RetrofitBuilder.create().getLiveUsersList(fetchUserId, apiType, keyword, start, Const.LIMIT);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<PkAudioLiveUserRoot> call, Response<PkAudioLiveUserRoot> response) {
                List<PkAudioLiveUserRoot.UsersItem> newItems = new ArrayList<>();
                
                if (response.code() == 200 && response.body() != null) {
                    if (response.body().isStatus()) {
                        List<PkAudioLiveUserRoot.UsersItem> users = response.body().getUsers();
                        int size = (users != null ? users.size() : 0);
                        Log.d(TAG, "onResponse: fetched " + size + " real users for type " + type);
                        
                        if (users != null && !users.isEmpty()) {
                            // Ensure real users don't show 0 viewers to keep the UI active
                            java.util.Random random = new java.util.Random();
                            for (PkAudioLiveUserRoot.UsersItem user : users) {
                                if (user.getView() <= 0) {
                                    user.setView(random.nextInt(3) + 2); // Show 2-4 viewers
                                }
                            }
                            newItems.addAll(users);
                        }
                    } else {
                        String msg = response.body().getMessage();
                        Log.d(TAG, "onResponse: status FALSE for type " + type + ". Message: " + msg);
                    }
                } else {
                    Log.d(TAG, "onResponse: failed or empty status for type " + type + ". Code: " + response.code());
                }
                
                // Always try to add fake users on first page, especially if real users are empty or API failed
                if (start == 0) {
                    List<PkAudioLiveUserRoot.UsersItem> fakeUsers = sessionManager.getShuffledFakeLiveList();
                    if (fakeUsers != null && !fakeUsers.isEmpty()) {
                        Log.d(TAG, "onResponse: adding fake users for type " + type + ". Total fake available: " + fakeUsers.size());
                        
                        // Randomize view count for fake users to avoid "0" display
                        java.util.Random random = new java.util.Random();
                        for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                            if (user.isIsFake()) {
                                user.setView(random.nextInt(451) + 50); // Random between 50 and 500
                            }
                        }

                        switch (type) {
                            case "All" -> {
                                newItems.addAll(fakeUsers);
                                Log.d(TAG, "onResponse: added all " + fakeUsers.size() + " fake users to All");
                            }
                            case "NormalLive" -> {
                                int added = 0;
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (!user.isAudio() && !user.isIsPkMode()) {
                                        newItems.add(user);
                                        added++;
                                    }
                                }
                                Log.d(TAG, "onResponse: added " + added + " legacy video fake users");
                            }
                            case "AudioLive" -> {
                                int added = 0;
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (user.isAudio()) {
                                        newItems.add(user);
                                        added++;
                                    }
                                }
                                Log.d(TAG, "onResponse: added " + added + " audio fake users");
                            }
                            case "PkLive" -> {
                                int added = 0;
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (user.isIsPkMode()) {
                                        newItems.add(user);
                                        added++;
                                    }
                                }
                                Log.d(TAG, "onResponse: added " + added + " PK fake users");
                            }
                        }
                    } else {
                        Log.d(TAG, "onResponse: fakeUsers list in session is empty or null");
                    }
                }

                if (!newItems.isEmpty()) {
                    Log.d(TAG, "onResponse: total items to show for " + type + ": " + newItems.size());
                    liveUserList.addAll(newItems);
                    sortList();
                    noDataFound.set(false);
                } else if (start == 0) {
                    Log.d(TAG, "onResponse: no items found for " + type + ", setting noDataFound to true");
                    noDataFound.set(true);
                }
                
                isFirstTimeLoading.set(false);
                isLoadingComplete.postValue(true);
            }

            @Override
            public void onFailure(Call<PkAudioLiveUserRoot> call, Throwable t) {
                isLoadingComplete.postValue(true);
                isFirstTimeLoading.set(false);
                Log.e(TAG, "onFailure: API call failed for type " + type, t);
                
                // Fallback to fake users on first page even on network failure
                if (start == 0) {
                    List<PkAudioLiveUserRoot.UsersItem> newItems = new ArrayList<>();
                    List<PkAudioLiveUserRoot.UsersItem> fakeUsers = sessionManager.getShuffledFakeLiveList();
                    if (fakeUsers != null && !fakeUsers.isEmpty()) {
                        Log.d(TAG, "onFailure: falling back to fake users for " + type);
                        
                        // Randomize view count for fake users
                        java.util.Random random = new java.util.Random();
                        for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                            if (user.isIsFake()) {
                                user.setView(random.nextInt(451) + 50); // Random between 50 and 500
                            }
                        }

                        switch (type) {
                            case "All" -> newItems.addAll(fakeUsers);
                            case "NormalLive" -> {
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (!user.isAudio() && !user.isIsPkMode()) newItems.add(user);
                                }
                            }
                            case "AudioLive" -> {
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (user.isAudio()) newItems.add(user);
                                }
                            }
                            case "PkLive" -> {
                                for (PkAudioLiveUserRoot.UsersItem user : fakeUsers) {
                                    if (user.isIsPkMode()) newItems.add(user);
                                }
                            }
                        }
                    }

                    if (!newItems.isEmpty()) {
                        liveUserList.addAll(newItems);
                        sortList();
                        noDataFound.set(false);
                    } else {
                        noDataFound.set(true);
                    }
                }
            }
        });
    }

    public synchronized void updateAdapter() {
        liveListAdapter.clear();
        liveListAdapter.addData(liveUserList);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (MySocketManager.getInstance().getSocket() != null) {
            MySocketManager.getInstance().getSocket().off("ishostexit");
        }
        liveListAdapter.clear();
    }
}
