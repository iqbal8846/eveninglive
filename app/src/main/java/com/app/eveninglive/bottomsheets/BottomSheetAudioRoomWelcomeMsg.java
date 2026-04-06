package com.app.eveninglive.bottomsheets;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.BottomsheetAudiorromWelcomemsgBinding;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.socket.MySocketManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONException;
import org.json.JSONObject;

public class BottomSheetAudioRoomWelcomeMsg {

    private final BottomSheetDialog bottomSheetDialog;
    private final OnWelcomeMessageSubmittedListener listener;
    SessionManager sessionManager;

    public BottomSheetAudioRoomWelcomeMsg(Context context, PkAudioLiveUserRoot.UsersItem liveUser, OnWelcomeMessageSubmittedListener listener) {
        this.listener = listener;
        bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
        bottomSheetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            FrameLayout bottomsheet = d.findViewById(R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomsheet).setState(BottomSheetBehavior.STATE_EXPANDED);
        });

        BottomsheetAudiorromWelcomemsgBinding audioroomWelcomemsgBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottomsheet_audiorrom_welcomemsg, null, false);
        bottomSheetDialog.setContentView(audioroomWelcomemsgBinding.getRoot());
        sessionManager = new SessionManager(context);
        
        // Load saved welcome message
        String savedWelcomeMsg = sessionManager.getAudioRoomWelcomeMsg();
        if (!savedWelcomeMsg.isEmpty()) {
            audioroomWelcomemsgBinding.etName.setText(savedWelcomeMsg);
        }
        
        bottomSheetDialog.show();

        audioroomWelcomemsgBinding.tvSubmit.setOnClickListener(v -> {
            String wlcmessage = audioroomWelcomemsgBinding.etName.getText().toString();
            listener.OnWelcomeMessageSubmitted(wlcmessage);

            if (wlcmessage.isEmpty()) {
                Toast.makeText(context, R.string.please_enter_room_welcome_message, Toast.LENGTH_SHORT).show();
            } else {
                // Save welcome message to SessionManager
                sessionManager.saveAudioRoomWelcomeMsg(wlcmessage);
                
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject.put("roomWelcome", wlcmessage);
                    if (MySocketManager.getInstance().getSocket() != null) {
                        MySocketManager.getInstance().getSocket().emit(Const.EVENT_ROOMWELCOME, jsonObject);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            bottomSheetDialog.dismiss();

        });

    }

    public interface OnWelcomeMessageSubmittedListener {
        void OnWelcomeMessageSubmitted(String WlcMessage);
    }

}
