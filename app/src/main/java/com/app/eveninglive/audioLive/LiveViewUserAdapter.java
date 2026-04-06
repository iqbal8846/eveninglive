package com.app.eveninglive.audioLive;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemViewBinding;
import com.app.eveninglive.databinding.ItemViewUsersBinding;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.UserApiCall;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

public class LiveViewUserAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final String TAG = "LiveViewUserAdapter";
    Context context;
    OnLiveUserAdapterClickLisnter onLiveUserAdapterClickLisnter;
    private JSONArray users = new JSONArray();
    private boolean isVertical = false;

    public void setVertical(boolean vertical) {
        isVertical = vertical;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        if (isVertical) {
            return new ChatUserViewHolderVertical(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_view_users, parent, false));
        }
        return new ChatUserViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_view, parent, false));
    }

    public OnLiveUserAdapterClickLisnter getOnLiveUserAdapterClickLisnter() {
        return onLiveUserAdapterClickLisnter;
    }

    public void setOnLiveUserAdapterClickLisnter(OnLiveUserAdapterClickLisnter onLiveUserAdapterClickLisnter) {
        this.onLiveUserAdapterClickLisnter = onLiveUserAdapterClickLisnter;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ChatUserViewHolder) {
            ((ChatUserViewHolder) holder).setData(position);
        } else if (holder instanceof ChatUserViewHolderVertical) {
            ((ChatUserViewHolderVertical) holder).setData(position);
        }
    }

    @Override
    public int getItemCount() {
        return users.length();
    }

    @Override
    public void onViewRecycled(@androidx.annotation.NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        try {
            if (holder instanceof ChatUserViewHolder) {
                ChatUserViewHolder vh = (ChatUserViewHolder) holder;
                if (vh.binding != null && vh.binding.imgview != null) {
                    if (vh.binding.imgview.findViewById(R.id.imgvip) != null) {
                        com.opensource.svgaplayer.SVGAImageView svga = vh.binding.imgview.findViewById(R.id.imgvip);
                        svga.stopAnimation();
                        svga.clear();
                        svga.setImageDrawable(null);
                        svga.setTag(null);
                    }
                    if (vh.binding.imgview.findViewById(R.id.imguser) != null) {
                        com.bumptech.glide.Glide.with(context).clear((android.widget.ImageView) vh.binding.imgview.findViewById(R.id.imguser));
                    }
                }
            } else if (holder instanceof ChatUserViewHolderVertical) {
                ChatUserViewHolderVertical vh = (ChatUserViewHolderVertical) holder;
                if (vh.binding != null && vh.binding.userImg != null) {
                    if (vh.binding.userImg.findViewById(R.id.imgvip) != null) {
                        com.opensource.svgaplayer.SVGAImageView svga = vh.binding.userImg.findViewById(R.id.imgvip);
                        svga.stopAnimation();
                        svga.clear();
                        svga.setImageDrawable(null);
                        svga.setTag(null);
                    }
                    if (vh.binding.userImg.findViewById(R.id.imguser) != null) {
                        com.bumptech.glide.Glide.with(context).clear((android.widget.ImageView) vh.binding.userImg.findViewById(R.id.imguser));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "onViewRecycled: " + e.getMessage());
        }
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
                Log.d(TAG, "setData: userDummy.toString() == " + userDummy.toString());
                
                String image = userDummy.optString("image", "");
                String avatarFrame = userDummy.optString("avatarFrameImage", "");
                if (avatarFrame.isEmpty() && userDummy.has("avatarFrame")) {
                    avatarFrame = userDummy.optString("avatarFrame", "");
                }

                binding.imgview.setUserImage(image, avatarFrame, 12);

                binding.getRoot().setOnClickListener(v -> {
                    if (onLiveUserAdapterClickLisnter != null)
                        onLiveUserAdapterClickLisnter.onUserClick(userDummy);
                });

            } catch (Exception o) {
                Log.e("TAG", "setData:viewadapter " + o.getMessage());
            }
        }
    }

    public class ChatUserViewHolderVertical extends RecyclerView.ViewHolder {
        ItemViewUsersBinding binding;

        public ChatUserViewHolderVertical(View itemView) {
            super(itemView);
            binding = ItemViewUsersBinding.bind(itemView);
        }

        public void setData(int position) {
            try {
                JSONObject userDummy = users.getJSONObject(position);
                String name = userDummy.optString("name", "");
                if (name.isEmpty() || name.equals("null")) {
                    name = userDummy.optString("username", "");
                    if (name.isEmpty() || name.equals("null")) {
                        name = "User";
                    }
                }
                String image = userDummy.optString("image", "");
                String avatarFrame = userDummy.optString("avatarFrameImage", "");

                binding.userName.setText(name);

                // Show level if available
                JSONObject levelObj = userDummy.optJSONObject("level");
                if (levelObj != null) {
                    String levelImage = levelObj.optString("image", "");
                    if (!levelImage.isEmpty()) {
                        String fullLevelUrl = levelImage.startsWith("http") ? levelImage : "https://admin.cutelive.site/" + levelImage;
                        com.bumptech.glide.Glide.with(context).load(fullLevelUrl).into(binding.ivLevel);
                        binding.ivLevel.setVisibility(View.VISIBLE);
                    } else {
                        binding.ivLevel.setVisibility(View.GONE);
                    }
                } else {
                   binding.ivLevel.setVisibility(View.GONE);
                }

                String country = userDummy.optString("country", "");
                if (country.isEmpty() || country.equals("null")) country = "Global";
                binding.location.setText(country);

                String gender = userDummy.optString("gender", "male");
                binding.gender.setText(gender);

                binding.userImg.setUserImage(image, avatarFrame, 15);

                binding.getRoot().setOnClickListener(v -> {
                    if (onLiveUserAdapterClickLisnter != null)
                        onLiveUserAdapterClickLisnter.onUserClick(userDummy);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
