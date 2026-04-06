package com.app.eveninglive.liveStreamming;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemViewBinding;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.MalformedURLException;
import java.net.URL;

public class LiveViewUserAdapter extends RecyclerView.Adapter<LiveViewUserAdapter.ChatUserViewHolder> {

    private static final String TAG = "LiveViewUserAdapter";
    private JSONArray users = new JSONArray();
    private java.util.Map<String, String> userNames = new java.util.HashMap<>();
    Context context;
    
    public void addUserName(String userId, String userName) {
        if (userId != null && !userId.isEmpty() && userName != null && !userName.isEmpty() 
            && !userName.equalsIgnoreCase("User") && !userName.equalsIgnoreCase("null")) {
            userNames.put(userId, userName);
        }
    }
    
    public String getCachedUserName(String userId) {
        return userNames.get(userId);
    }

    @Override
    public ChatUserViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new ChatUserViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_view, parent, false));
    }

    OnLiveUserAdapterClickLisnter onLiveUserAdapterClickLisnter;

    public OnLiveUserAdapterClickLisnter getOnLiveUserAdapterClickLisnter() {
        return onLiveUserAdapterClickLisnter;
    }

    public void setOnLiveUserAdapterClickLisnter(OnLiveUserAdapterClickLisnter onLiveUserAdapterClickLisnter) {
        this.onLiveUserAdapterClickLisnter = onLiveUserAdapterClickLisnter;
    }

    @Override
    public void onBindViewHolder(ChatUserViewHolder holder, int position) {
        holder.setData(position);

    }

    @Override
    public int getItemCount() {
        return users.length();
    }

    public void addData(JSONArray jsonArray) {

        users = jsonArray;
        notifyDataSetChanged();
    }

    public JSONArray getList() {
        return users;
    }

    public interface OnLiveUserAdapterClickLisnter {
        void onUserClick(JSONObject userDummy);
    }

    public class ChatUserViewHolder extends RecyclerView.ViewHolder {
        ItemViewBinding binding;

        public ChatUserViewHolder(View itemView) {
            super(itemView);
            binding = ItemViewBinding.bind(itemView);
        }

        public void setData(int position) {
            try {
                JSONObject userDummy = users.getJSONObject(position);
                Log.d(TAG, "setData: userDummy ==== " + userDummy.toString());
                Log.d("TAG", "setData: >>>>>>>>>>>>>>>>>>>>>>>>>> " + userDummy.optString("name", ""));

                boolean isAdd = userDummy.optBoolean("isAdd", true);

                // Always set user image (use defaults when keys missing)
                String image = userDummy.optString("image", "");
                String avatarFrameImage = userDummy.optString("avatarFrameImage", "");
                binding.imgview.setUserImage(image, avatarFrameImage, 10);

                // Load avatar frame SVGA only if a frame URL exists
                if (isAdd && avatarFrameImage != null && !avatarFrameImage.isEmpty()) {
                    SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                    try {
                        parser.decodeFromURL(new URL("https://admin.cutelive.site/" + avatarFrameImage), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                binding.avatarFrame.setImageDrawable(drawable);
                                binding.avatarFrame.startAnimation();
                            }

                            @Override
                            public void onError() {
                                // ignore frame errors
                            }
                        }, null);
                    } catch (MalformedURLException e) {
                        // ignore malformed frame URL
                    }
                } else {
                    // clear/hide avatarFrame if none
                    binding.avatarFrame.setImageDrawable(null);
                }

                binding.getRoot().setOnClickListener(v -> {
                    Log.e("TAG", "setData: " + userDummy);
                    if (onLiveUserAdapterClickLisnter != null)
                        onLiveUserAdapterClickLisnter.onUserClick(userDummy);
                });

            } catch (Exception o) {
                Log.e("TAG", "setData:viewadapter " + o.getMessage());
            }
        }
    }
}
