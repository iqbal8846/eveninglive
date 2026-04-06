package com.app.eveninglive.pk.BottomSheets;

import android.content.Context;
import android.view.LayoutInflater;
import android.util.Log;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;

import androidx.recyclerview.widget.LinearLayoutManager;
import com.app.eveninglive.R;
import com.app.eveninglive.databinding.BottomSheetInviteAudienceBinding;
import com.app.eveninglive.databinding.ItemInviteUserBinding;
import com.app.eveninglive.liveStreamming.LiveViewUserAdapter;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.retrofit.Const;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class BottomSheetInviteAudience {
    
    public interface OnInviteClickListener {
        void onInviteClick(JSONObject user);
    }
    
    private BottomSheetInviteAudienceBinding binding;
    private Context context;
    private SessionManager sessionManager;
    private OnInviteClickListener listener;
    private InviteUserAdapter adapter;
    private LiveViewUserAdapter liveViewUserAdapter;
    
    public BottomSheetInviteAudience(Context context, LiveViewUserAdapter liveViewUserAdapter, OnInviteClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.liveViewUserAdapter = liveViewUserAdapter;
        this.sessionManager = new SessionManager(context);
        
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.bottom_sheet_invite_audience, null, false);
        
        setupRecyclerView();
        if (liveViewUserAdapter != null) {
            loadUsers(liveViewUserAdapter.getList());
        }
    }
    
    private void setupRecyclerView() {
        adapter = new InviteUserAdapter();
        binding.rvInviteUsers.setLayoutManager(new LinearLayoutManager(context));
        binding.rvInviteUsers.setAdapter(adapter);
    }
    
    private void loadUsers(JSONArray userList) {
        Log.d("InviteDebug", "loadUsers called with: " + (userList != null ? userList.length() : 0) + " users");
        if (userList != null) {
            Log.d("InviteDebug", "User list: " + userList.toString());
        }
        
        if (userList == null || userList.length() == 0) {
            binding.tvNoViewers.setVisibility(View.VISIBLE);
            binding.rvInviteUsers.setVisibility(View.GONE);
            return;
        }
        
        binding.tvNoViewers.setVisibility(View.GONE);
        binding.rvInviteUsers.setVisibility(View.VISIBLE);
        
        List<JSONObject> validUsers = new ArrayList<>();
        
        for (int i = 0; i < userList.length(); i++) {
            try {
                JSONObject user = userList.getJSONObject(i);
                if (isValidUser(user)) {
                    validUsers.add(user);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        
        Log.d("InviteDebug", "Valid users count: " + validUsers.size());
        
        if (validUsers.isEmpty()) {
            binding.tvNoViewers.setVisibility(View.VISIBLE);
            binding.rvInviteUsers.setVisibility(View.GONE);
        } else {
            adapter.setUsers(validUsers);
        }
    }
    
    private boolean isValidUser(JSONObject user) {
        try {
            JSONObject dataObject = user;
            // Unwrap viewUserData if present
            if (user.has("viewUserData")) {
                dataObject = user.getJSONObject("viewUserData");
            }
            
            // Handle nested "user" object
            JSONObject finalUser = dataObject;
            if (dataObject.has("user") && dataObject.optJSONObject("user") != null) {
                finalUser = dataObject.getJSONObject("user");
            }
            
            String userId = finalUser.optString("userId", 
                            finalUser.optString("_id", 
                            dataObject.optString("userId", "")));
            
            String currentUserId = sessionManager.getUser().getId();
            
            Log.d("InviteDebug", "Checking user: " + finalUser.toString());
            
            // Don't show current user in invite list
            if (userId.equals(currentUserId)) {
                return false;
            }
            
            // Check if user has minimum required data
            boolean isValid = !userId.isEmpty() && !userId.equalsIgnoreCase("null");
            return isValid;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public View getView() {
        return binding.getRoot();
    }
    
    private class InviteUserAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<InviteUserAdapter.ViewHolder> {
        
        private List<JSONObject> users = new ArrayList<>();
        
        public void setUsers(List<JSONObject> users) {
            this.users = users;
            notifyDataSetChanged();
        }
        
        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            ItemInviteUserBinding itemBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()),
                R.layout.item_invite_user,
                parent,
                false
            );
            return new ViewHolder(itemBinding);
        }
        
        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            JSONObject user = users.get(position);
            holder.bind(user);
        }
        
        @Override
        public int getItemCount() {
            return users.size();
        }
        
        class ViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private ItemInviteUserBinding binding;
            
            public ViewHolder(ItemInviteUserBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
            
            public void bind(JSONObject user) {
                // Safe merge everything into finalUser (Root + viewUserData + user)
                JSONObject finalUser = new JSONObject();
                try {
                    // 1. Copy root fields
                    JSONArray rootNames = user.names();
                    if (rootNames != null) {
                        for (int i = 0; i < rootNames.length(); i++) {
                            String key = rootNames.getString(i);
                            Object val = user.get(key);
                            if (val != null && !val.toString().equalsIgnoreCase("null")) {
                                finalUser.put(key, val);
                            }
                        }
                    }
                    
                    // 2. Merge viewUserData if present
                    if (user.has("viewUserData") && user.optJSONObject("viewUserData") != null) {
                        JSONObject vud = user.getJSONObject("viewUserData");
                        JSONArray vudNames = vud.names();
                        if (vudNames != null) {
                            for (int i = 0; i < vudNames.length(); i++) {
                                String key = vudNames.getString(i);
                                Object val = vud.get(key);
                                if (val != null && !val.toString().equalsIgnoreCase("null") && !key.equals("user")) {
                                    finalUser.put(key, val);
                                }
                            }
                        }
                    }
                    
                    // 3. Merge nested user if present (either at root or inside viewUserData)
                    JSONObject nestedUser = null;
                    if (user.has("user")) nestedUser = user.optJSONObject("user");
                    if (nestedUser == null && user.has("viewUserData")) {
                        JSONObject vud = user.optJSONObject("viewUserData");
                        if (vud != null && vud.has("user")) nestedUser = vud.optJSONObject("user");
                    }
                    
                    if (nestedUser != null) {
                        JSONArray innerNames = nestedUser.names();
                        if (innerNames != null) {
                            for (int i = 0; i < innerNames.length(); i++) {
                                String key = innerNames.getString(i);
                                Object val = nestedUser.get(key);
                                if (val != null && !val.toString().equalsIgnoreCase("null") && !val.toString().isEmpty()) {
                                    finalUser.put(key, val);
                                }
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                
                String name = getUserName(finalUser, user);
                binding.userName.setText(name);
                
                // Show debug log if it's still showing "User"
                if (name.equalsIgnoreCase("User")) {
                    Log.d("InviteDebug", "User info missing in merged object: " + finalUser.toString());
                    Log.d("InviteDebug", "Original raw object: " + user.toString());
                }
                
                // Load user image
                String imageUrl = getUserImage(finalUser);
                if (!imageUrl.isEmpty()) {
                    binding.userImg.setUserImage(imageUrl, "", 0);
                } else {
                    binding.userImg.setUserImage("", "", 0);
                }
                
                // Set location with fallback
                String location = finalUser.optString("country", "Unknown");
                if (location.isEmpty() || location.equalsIgnoreCase("null")) {
                    location = finalUser.optString("location", "Unknown");
                }
                if (location.isEmpty() || location.equalsIgnoreCase("null")) {
                    location = "Unknown";
                }
                binding.location.setText(location);
                
                // Set gender with proper fallback
                String gender = getGenderDisplay(finalUser);
                binding.gender.setText(gender);
                
                // Hide location and gender containers as requested
                binding.lytExtraInfo.setVisibility(View.GONE);
                
                // Set level if available
                setLevelBadge(finalUser);
                
                // Set invite click listener
                final JSONObject lambdaPayload = finalUser; 
                binding.ivInvite.setOnClickListener(v -> {
                    if (lambdaPayload != null && listener != null) {
                        listener.onInviteClick(lambdaPayload);
                    }
                });
            }
            
            private String getUserName(JSONObject user, JSONObject backup) {
                Log.d("InviteDebug", "getUserName called with merged: " + user.toString());
                
                // Priority list for names
                String[] nameKeys = {"userName", "name", "username", "user_name", "nickName", "nick"};
                
                for (String key : nameKeys) {
                    String val = user.optString(key, "");
                    if (val != null && !val.isEmpty() && !val.equalsIgnoreCase("null")) {
                        Log.d("InviteDebug", "Found name via key '" + key + "': " + val);
                        return val;
                    }
                }
                
                // Check backup if still empty
                for (String key : nameKeys) {
                    String val = backup.optString(key, "");
                    if (val != null && !val.isEmpty() && !val.equalsIgnoreCase("null")) {
                        Log.d("InviteDebug", "Found name via backup key '" + key + "': " + val);
                        return val;
                    }
                }
                
                // Check within nested objects if they still exist in backup
                try {
                    JSONObject inner = null;
                    if (backup.has("user")) inner = backup.optJSONObject("user");
                    if (inner == null && backup.has("viewUserData")) {
                        JSONObject vud = backup.optJSONObject("viewUserData");
                        if (vud != null && vud.has("user")) inner = vud.optJSONObject("user");
                    }
                    
                    if (inner != null) {
                        for (String key : nameKeys) {
                            String val = inner.optString(key, "");
                            if (val != null && !val.isEmpty() && !val.equalsIgnoreCase("null")) {
                                return val;
                            }
                        }
                    }
                } catch (Exception e) {}

                // 5. If still not found, check cached names in adapter
                if (liveViewUserAdapter != null) {
                    String userId = user.optString("userId", "");
                    if (userId.isEmpty()) userId = backup.optString("userId", "");
                    
                    String cachedName = liveViewUserAdapter.getCachedUserName(userId);
                    if (cachedName != null && !cachedName.isEmpty()) {
                        Log.d("InviteDebug", "Found name in adapter cache for '" + userId + "': " + cachedName);
                        return cachedName;
                    }
                }
                
                Log.d("InviteDebug", "No name found, returning 'User'");
                return "User";
            }

            
            private String getUserImage(JSONObject user) {
                String image = user.optString("image", "");
                if (image.isEmpty() || image.equalsIgnoreCase("null")) {
                    image = user.optString("profile", "");
                }
                return image.isEmpty() || image.equalsIgnoreCase("null") ? "" : image;
            }
            
            private String getGenderDisplay(JSONObject user) {
                String gender = user.optString("gender", "");
                if (gender.isEmpty() || gender.equalsIgnoreCase("null")) {
                    // Try to get from other fields
                    gender = user.optString("userGender", "");
                }
                
                if (gender.isEmpty() || gender.equalsIgnoreCase("null")) {
                    return "Not Set";
                }
                
                // Capitalize first letter
                return gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase();
            }
            
            private void setLevelBadge(JSONObject user) {
                try {
                    if (user.has("level") && user.get("level") instanceof JSONObject) {
                        JSONObject level = user.getJSONObject("level");
                        String levelImage = level.optString("image", "");
                        if (!levelImage.isEmpty() && !levelImage.equalsIgnoreCase("null")) {
                            Glide.with(context).load(levelImage).into(binding.ivLevel);
                            binding.ivLevel.setVisibility(View.VISIBLE);
                        } else {
                            binding.ivLevel.setVisibility(View.GONE);
                        }
                    } else {
                        binding.ivLevel.setVisibility(View.GONE);
                    }
                } catch (Exception e) {
                    binding.ivLevel.setVisibility(View.GONE);
                }
            }
        }
    }
}
