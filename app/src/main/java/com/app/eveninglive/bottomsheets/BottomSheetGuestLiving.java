package com.app.eveninglive.bottomsheets;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.BottomSheetGuestLivingBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class BottomSheetGuestLiving extends BottomSheetDialogFragment {

    private BottomSheetGuestLivingBinding binding;
    private OnGuestLivingListener listener;
    private int applyCount = 0;

    public interface OnGuestLivingListener {
        void onVideoLiving();
        void onVoiceLiving();
    }

    public BottomSheetGuestLiving(OnGuestLivingListener listener) {
        this.listener = listener;
    }

    public void setApplyCount(int count) {
        this.applyCount = count;
        if (binding != null) {
            binding.tvApplyCount.setText("Apply: " + count);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.bottom_sheet_guest_living, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        binding.tvApplyCount.setText("Apply: " + applyCount);
        
        binding.btnVideoLiving.setOnClickListener(v -> {
            if (listener != null) listener.onVideoLiving();
            dismiss();
        });
        
        binding.btnVoiceLiving.setOnClickListener(v -> {
            if (listener != null) listener.onVoiceLiving();
            dismiss();
        });
    }

    @Override
    public int getTheme() {
        return R.style.CustomBottomSheetDialogTheme;
    }
}
