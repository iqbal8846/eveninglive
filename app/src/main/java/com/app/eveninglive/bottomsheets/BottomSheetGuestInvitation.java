package com.app.eveninglive.bottomsheets;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.BottomSheetGuestInvitationBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class BottomSheetGuestInvitation extends BottomSheetDialogFragment {

    private BottomSheetGuestInvitationBinding binding;
    private OnGuestInvitationListener listener;
    private String hostName;
    private String callType;

    public interface OnGuestInvitationListener {
        void onAccept();
        void onReject();
    }

    public BottomSheetGuestInvitation(String hostName, String callType, OnGuestInvitationListener listener) {
        this.hostName = hostName;
        this.callType = callType;
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.bottom_sheet_guest_invitation, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        binding.tvMessage.setText(hostName + " invited you for a " + callType + " call.");
        
        binding.btnAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept();
            dismiss();
        });
        
        binding.btnReject.setOnClickListener(v -> {
            if (listener != null) listener.onReject();
            dismiss();
        });
    }

    @Override
    public int getTheme() {
        return R.style.CustomBottomSheetDialogTheme;
    }
}
