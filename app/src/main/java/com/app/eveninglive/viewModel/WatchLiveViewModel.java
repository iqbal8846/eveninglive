package com.app.eveninglive.viewModel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.eveninglive.adapter.LiveViewAdapter;
import com.app.eveninglive.liveStreamming.LiveStramCommentAdapter;
import com.app.eveninglive.audioLive.LiveViewUserAdapter;
import com.app.eveninglive.modelclass.UserRoot;

import org.json.JSONObject;

public class WatchLiveViewModel extends ViewModel {

    public boolean isMuted = false;

    public LiveViewAdapter liveViewAdapter = new LiveViewAdapter();


    public LiveViewUserAdapter liveViewUserAdapter = new LiveViewUserAdapter();
    public LiveStramCommentAdapter liveStramCommentAdapter = new LiveStramCommentAdapter();
    public MutableLiveData<UserRoot.User> clickedComment = new MutableLiveData<>();
    public MutableLiveData<JSONObject> clickedUser = new MutableLiveData<>();

    public void initLister() {
        liveStramCommentAdapter.setOnCommentClickListner((UserRoot.User userDummy) -> {
            clickedComment.setValue(userDummy);
        });
        liveViewUserAdapter.setOnLiveUserAdapterClickLisnter((JSONObject userDummy) -> clickedUser.setValue(userDummy));

        liveViewAdapter.setOnLiveUserAdapterClickLisnter(userDummy -> {
            clickedUser.setValue(userDummy);
        });


    }

}
