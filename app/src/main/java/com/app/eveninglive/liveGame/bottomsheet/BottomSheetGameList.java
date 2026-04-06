package com.app.eveninglive.liveGame.bottomsheet;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.BottomSheetGameListBinding;
import com.app.eveninglive.liveGame.adapter.GameListAdapter;
import com.app.eveninglive.modelclass.SettingRoot;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.Objects;


public class BottomSheetGameList {

    private static final String TAG = "BottomSheetGameList";
    SessionManager sessionManager;

    public BottomSheetGameList(Context context, OnGameListLister gameListLister) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
        sessionManager = new SessionManager(context);
        Objects.requireNonNull(bottomSheetDialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            FrameLayout bottomSheet = (FrameLayout) d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            assert bottomSheet != null;
            BottomSheetBehavior.from(bottomSheet)
                    .setState(BottomSheetBehavior.STATE_EXPANDED);
        });

        BottomSheetGameListBinding sheetDilogBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottom_sheet_game_list, null, false);
        bottomSheetDialog.setContentView(sheetDilogBinding.getRoot());
        bottomSheetDialog.show();
        GameListAdapter gameListAdapter = new GameListAdapter();
        sheetDilogBinding.rvGameList.setAdapter(gameListAdapter);
        Log.d(TAG, "BottomSheetGameList: getGame ==" + sessionManager.getSetting().getGame().size());
        
        // --- Add local "Onet" Game Item start ---
        java.util.List<SettingRoot.Game> gameList = new java.util.ArrayList<>(sessionManager.getSetting().getGame());
        SettingRoot.Game onetGame = new SettingRoot.Game();
        onetGame.setName("Onet"); 
        onetGame.setLink("onet_game"); // Use a custom identifier for local games
        // onetGame.setImage("..."); // You can add local drawable URL or keep it empty for default
        gameList.add(onetGame);
        // --- Add local "Onet" Game Item end ---
        
        gameListAdapter.addData(gameList);
        gameListAdapter.setClickGameList((gameItem, position) -> {
            gameListLister.onClickGame(gameItem,position);
            bottomSheetDialog.dismiss();
        });


    }

    public interface OnGameListLister {
        void onClickGame(SettingRoot.Game gameItem,int position);
    }
}
