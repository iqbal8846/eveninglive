package com.app.eveninglive.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemRoomuserlistBinding;
import com.app.eveninglive.modelclass.CharmRankingRoot;
import com.app.eveninglive.modelclass.RoomRankingRoot;
import com.app.eveninglive.modelclass.UserRoot;
import com.bumptech.glide.Glide;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;

public class OthersListAdapter extends RecyclerView.Adapter<OthersListAdapter.Myviewholder> {

    ArrayList<RoomRankingRoot.RoomRankingTop> room = new ArrayList<>();
    ArrayList<CharmRankingRoot.RoomRankingTop> users = new ArrayList<>();
    Context context;
    String roomType;

    public OthersListAdapter(Context context, String room_type) {
        this.context = context;
        this.roomType = room_type;

    }

    @NonNull
    @Override
    public Myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new Myviewholder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_roomuserlist, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Myviewholder holder, int position) {
        try {
            holder.setData(position);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
         if(!users.isEmpty())
             return users.size();
         else return room.size();
    }

    public void addDataRoom(ArrayList<RoomRankingRoot.RoomRankingTop> usersList) {

        room = usersList;
        notifyDataSetChanged();
    }

    public void addDataUser(ArrayList<CharmRankingRoot.RoomRankingTop> usersList) {

        users = usersList;
        notifyDataSetChanged();
    }


    public class Myviewholder extends RecyclerView.ViewHolder {
        ItemRoomuserlistBinding binding;

        public Myviewholder(@NonNull View itemView) {
            super(itemView);
            binding = ItemRoomuserlistBinding.bind(itemView);
        }

        public void setData(int position) throws JSONException {

            if (roomType.equals("room")) {
                if (position >= room.size()) return;
                RoomRankingRoot.RoomRankingTop roomItem = room.get(position);
                if (roomItem == null) return;
                if (roomItem.getRoom() != null) {
                    binding.tvUsername.setText(roomItem.getRoom().getName() != null ? roomItem.getRoom().getName() : "");
                    Glide.with(context).load(roomItem.getRoom().getImage()).into(binding.ivUserProfile);
                }
                binding.tvRank.setText("" + roomItem.getRank());
                binding.tvUnblock.setText("" + roomItem.getTotal());

            } else {
                if (position >= users.size()) return;
                CharmRankingRoot.RoomRankingTop userItem = users.get(position);
                if (userItem == null) return;
                if (userItem.getUser() != null) {
                    binding.tvUsername.setText(userItem.getUser().getName() != null ? userItem.getUser().getName() : "");
                    Glide.with(context).load(userItem.getUser().getImage()).into(binding.ivUserProfile);
                    if (userItem.getUser().getLevel() != null && userItem.getUser().getLevel().getImage() != null) {
                        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();
                        try {
                            parser.decodeFromURL(new URL("https://admin.cutelive.site/" + userItem.getUser().getLevel().getImage()), new SVGAParser.ParseCompletion() {
                                @Override
                                public void onComplete(@NonNull SVGAVideoEntity svgaVideoEntity) {
                                    SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                                    binding.ivLevel.setImageDrawable(drawable);
                                    binding.ivLevel.startAnimation();
                                }

                                @Override
                                public void onError() {
                                }
                            }, null);
                        } catch (MalformedURLException e) {
                            e.printStackTrace();
                        }
                    }
                }
                binding.tvUnblock.setText("" + userItem.getTotal());
                binding.tvRank.setText("" + userItem.getRank());
            }
        }


    }

}
