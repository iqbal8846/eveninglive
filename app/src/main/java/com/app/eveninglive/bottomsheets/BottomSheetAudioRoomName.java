package com.app.eveninglive.bottomsheets;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.BottomsheetAudioroomNameBinding;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.socket.MySocketManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONException;
import org.json.JSONObject;

public class BottomSheetAudioRoomName {

    private final BottomSheetDialog bottomSheetDialog;

    public BottomSheetAudioRoomName(Context context, PkAudioLiveUserRoot.UsersItem liveUser, OnRoomNameSubmittedListener listener) {
        bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
        bottomSheetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        BottomsheetAudioroomNameBinding audioroomNameBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottomsheet_audioroom_name, null, false);
        bottomSheetDialog.setContentView(audioroomNameBinding.getRoot());
        
        // Load saved room name
        SessionManager sessionManager = new SessionManager(context);
        String savedRoomName = sessionManager.getAudioRoomName();
        if (!savedRoomName.isEmpty()) {
            audioroomNameBinding.etName.setText(savedRoomName);
        }
        
        bottomSheetDialog.show();

        audioroomNameBinding.tvSubmit.setOnClickListener(v -> {
            String roomname = audioroomNameBinding.etName.getText().toString();
            listener.onRoomNameSubmitted(roomname);

            if (roomname.isEmpty()) {
                Toast.makeText(context, R.string.please_enter_room_name, Toast.LENGTH_SHORT).show();
            } else {
                // Save room name to SessionManager
                sessionManager.saveAudioRoomName(roomname);
                
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("liveStreamingId", liveUser.getLiveStreamingId());
                    jsonObject.put("roomName", roomname);
                    MySocketManager.getInstance().getSocket().emit(Const.EVENT_ROOMNAME, jsonObject);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            bottomSheetDialog.dismiss();
        });
    }

    public interface OnRoomNameSubmittedListener {
        void onRoomNameSubmitted(String roomName);
    }

}
