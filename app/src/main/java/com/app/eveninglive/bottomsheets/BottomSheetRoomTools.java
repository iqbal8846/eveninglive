package com.app.eveninglive.bottomsheets;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.BottomSheetRoomToolsBinding;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class BottomSheetRoomTools {

    private final BottomSheetDialog bottomSheetDialog;

    public BottomSheetRoomTools(Context context, OnRoomToolsClickLister onRoomToolsClickLister) {
        bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
        bottomSheetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        BottomSheetRoomToolsBinding binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottom_sheet_room_tools, null, false);
        bottomSheetDialog.setContentView(binding.getRoot());

        binding.btnRoomNotice.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickNotice();
            bottomSheetDialog.dismiss();
        });

        binding.btnInbox.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickInbox();
            bottomSheetDialog.dismiss();
        });

        binding.btnChat.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickChat();
            bottomSheetDialog.dismiss();
        });

        binding.btnBeansBag.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickBeansBag();
            bottomSheetDialog.dismiss();
        });

        binding.btnGiftRecord.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickGiftRecord();
            bottomSheetDialog.dismiss();
        });

        binding.btnRoomSkin.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickRoomSkin();
            bottomSheetDialog.dismiss();
        });

        binding.btnShare.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickShare();
            bottomSheetDialog.dismiss();
        });

        binding.btnEffect.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickEffect();
            bottomSheetDialog.dismiss();
        });

        binding.btnGame.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickGame();
            bottomSheetDialog.dismiss();
        });

        binding.btnRoomDice.setOnClickListener(v -> {
            onRoomToolsClickLister.onClickDice();
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    public interface OnRoomToolsClickLister {
        void onClickNotice();
        void onClickInbox();
        void onClickChat();
        void onClickBeansBag();
        void onClickGiftRecord();
        void onClickRoomSkin();
        void onClickShare();
        void onClickEffect();
        void onClickGame();
        void onClickDice();
    }
}
