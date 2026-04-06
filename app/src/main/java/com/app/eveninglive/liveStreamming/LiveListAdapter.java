package com.app.eveninglive.liveStreamming;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Picture;
import android.graphics.drawable.PictureDrawable;
import android.os.AsyncTask;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;
import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemPartyBinding;
import com.app.eveninglive.databinding.ItemPkInviteHostBinding;
import com.app.eveninglive.databinding.ItemVideoGridBinding;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import jp.wasabeef.glide.transformations.BlurTransformation;

public class LiveListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final String TAG = "LiveListAdapter";
    public static final int PKLIST_MODE = 1;
    public static final int LIVELIST_MODE = 2;
    public static final int PARTY_MODE = 3;

    private Context context;
    private int live_layout = 1;
    private int viewMode;
    private int[] colors = {
            R.color.lavender,
            R.color.light_yellow,
            R.color.light_pink,
            R.color.light_sky
    };
    OnHostClickLister onHostClickLister;
    private List<PkAudioLiveUserRoot.UsersItem> userDummies = new ArrayList<>();

    public LiveListAdapter(int viewMode) {
        this.viewMode = viewMode;
    }

    public void setOnHostClickLister(OnHostClickLister onHostClickLister) {
        this.onHostClickLister = onHostClickLister;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        if (viewMode == LIVELIST_MODE) {
            return new VideoListViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_grid, parent, false));
        } else if (viewMode == PARTY_MODE) {
            return new PartyListViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_party, parent, false));
        } else {
            return new PkInviteListViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pk_invite_host, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof VideoListViewHolder) {
            ((VideoListViewHolder) holder).setData(position);
        } else if (holder instanceof PkInviteListViewHolder) {
            ((PkInviteListViewHolder) holder).setData(position);
        } else if (holder instanceof PartyListViewHolder) {
            ((PartyListViewHolder) holder).setData(position);
        }
    }

    @Override
    public int getItemCount() {
        return userDummies.size();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
      /*  if (i % 3 == 0) {
            return this.adbanner_layout;
        }*/
        return this.live_layout;
    }

    public void addData(List<PkAudioLiveUserRoot.UsersItem> userDummies) {
        int sizeBefore = this.userDummies.size();
        this.userDummies.addAll(userDummies);
        notifyItemRangeInserted(sizeBefore, userDummies.size());
    }


    public void updateViewMode(int viewMode) {
        this.viewMode = viewMode;
    }

    public void clear() {
        userDummies.clear();
        notifyDataSetChanged();
    }

    public interface OnHostClickLister {
        void onHostItemClick(PkAudioLiveUserRoot.UsersItem userDummy, ItemVideoGridBinding itemVideoGridBinding, ItemPkInviteHostBinding itemPkInviteHostBinding);
    }

    public class VideoListViewHolder extends RecyclerView.ViewHolder {
        ItemVideoGridBinding binding;

        public VideoListViewHolder(View itemView) {
            super(itemView);
            binding = ItemVideoGridBinding.bind(itemView);
        }

        private void loadGridImage(String url, android.widget.ImageView imageView) {
            if (url == null || url.isEmpty() || imageView == null) return;
            String fullUrl = url;
            if (!url.startsWith("http")) {
                fullUrl = "https://admin.cutelive.site/" + url;
            }

            String encodedUrl = fullUrl;
            try {
                if (fullUrl.contains(" ") || !fullUrl.matches("^[\\x00-\\x7F]*$")) {
                    String baseUrlPart = fullUrl.substring(0, fullUrl.lastIndexOf("/") + 1);
                    String fileName = fullUrl.substring(fullUrl.lastIndexOf("/") + 1);
                    encodedUrl = baseUrlPart + java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            Glide.with(context).asBitmap().load(encodedUrl)
                    .apply(MainApplication.requestOptionsLive)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop().into(imageView);
        }

        public void setData(int position) {
            try {
                PkAudioLiveUserRoot.UsersItem userDummy = userDummies.get(position);
                if (userDummy == null) return;

                Log.d(TAG, "setData: position=" + position + ", name=" + userDummy.getName() + ", isAudio=" + userDummy.isAudio() + ", isPk=" + userDummy.isIsPkMode());

                if (userDummy.isAudio()) {
                    binding.singleLay.setVisibility(View.VISIBLE);
                    binding.doubleLay.setVisibility(View.GONE);
                    binding.ivAudioRoom.setVisibility(View.VISIBLE);
                    binding.ivAudioHot.setVisibility(View.GONE);
                    binding.ivVideoRoom.setVisibility(View.GONE);
                    binding.ivVideoHot.setVisibility(View.GONE);
                    binding.ivPk.setVisibility(View.GONE);

                    Glide.with(context).load(R.drawable.audio_11).into(binding.ivAudioRoom);
                    Glide.with(context).load(R.drawable.dynamic_square_hot).into(binding.ivAudioHot);

                    String roomImg = (userDummy.getRoomImage() != null && !userDummy.getRoomImage().isEmpty())
                            ? userDummy.getRoomImage() : userDummy.getImage();
                    loadGridImage(roomImg, binding.image);

                    if (binding.imag1 != null) {
                        binding.imag1.setVisibility(View.VISIBLE);
                        binding.imag1.setUserImage(userDummy.getImage(), userDummy.getAvatarFrameImage(), 15);
                    }
                } else if (userDummy.isIsPkMode()) {
                    binding.singleLay.setVisibility(View.GONE);
                    binding.doubleLay.setVisibility(View.VISIBLE);
                    binding.ivAudioRoom.setVisibility(View.GONE);
                    binding.ivAudioHot.setVisibility(View.GONE);
                    binding.ivVideoRoom.setVisibility(View.GONE);
                    binding.ivVideoHot.setVisibility(View.GONE);
                    binding.ivPk.setVisibility(View.VISIBLE);

                    if (userDummy.getPkConfig() != null && userDummy.getPkConfig().getHost1Details() != null && userDummy.getPkConfig().getHost2Details() != null) {
                        loadGridImage(userDummy.getPkConfig().getHost1Details().getImage(), binding.host1);
                        loadGridImage(userDummy.getPkConfig().getHost2Details().getImage(), binding.host2);
                    }

                    if (binding.imag1 != null) {
                        binding.imag1.setVisibility(View.VISIBLE);
                        binding.imag1.setUserImage(userDummy.getImage(), userDummy.getAvatarFrameImage(), 15);
                    }
                } else {
                    binding.singleLay.setVisibility(View.VISIBLE);
                    binding.doubleLay.setVisibility(View.GONE);
                    binding.ivAudioRoom.setVisibility(View.GONE);
                    binding.ivAudioHot.setVisibility(View.GONE);
                    binding.ivVideoRoom.setVisibility(View.VISIBLE);
                    binding.ivVideoHot.setVisibility(View.GONE);
                    binding.ivPk.setVisibility(View.GONE);

                    Glide.with(context).load(R.drawable.video_11).into(binding.ivVideoRoom);
                    Glide.with(context).load(R.drawable.dynamic_square_hot).into(binding.ivVideoHot);

                    loadGridImage(userDummy.getImage(), binding.image);

                    if (binding.imag1 != null) {
                        binding.imag1.setVisibility(View.VISIBLE);
                        binding.imag1.setUserImage(userDummy.getImage(), userDummy.getAvatarFrameImage(), 15);
                    }
                }

                binding.tvViewCount.setText(String.valueOf(userDummy.getView()));
                binding.tvUniqueId.setText("ID: " + userDummy.getUniqueId());
                if (userDummy.isAudio()) {
                    binding.tvName.setText(userDummy.getRoomName());
                } else {
                    binding.tvName.setText(userDummy.getName());
                }
                binding.getRoot().setOnClickListener(v -> onHostClickLister.onHostItemClick(userDummy, binding, null));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private class PkInviteListViewHolder extends RecyclerView.ViewHolder {
        ItemPkInviteHostBinding binding;

        public PkInviteListViewHolder(View inflate) {
            super(inflate);
            binding = ItemPkInviteHostBinding.bind(itemView);

        }

        public void setData(int position) {
            PkAudioLiveUserRoot.UsersItem userDummy = userDummies.get(position);
            binding.tvName.setText(userDummy.getName());
            binding.tvCountry.setText(userDummy.getCountry());
            binding.imageUser.setUserImage(userDummy.getImage(), userDummy.getAvatarFrameImage(), 15);
//              binding.tvViewCount.setText(String.valueOf(userDummy.getView()));
            binding.getRoot().setOnClickListener(v -> onHostClickLister.onHostItemClick(userDummy, null, binding));
        }
    }

    public class PartyListViewHolder extends RecyclerView.ViewHolder {
        ItemPartyBinding binding;

        public PartyListViewHolder(View itemView) {
            super(itemView);
            binding = ItemPartyBinding.bind(itemView);
        }

        public void setData(int position) {
            PkAudioLiveUserRoot.UsersItem userDummy = userDummies.get(position);
            binding.tvPartyTitle.setText((userDummy.getRoomName() == null) ? userDummy.getName() : userDummy.getRoomName());

            int colorIndex = position % colors.length;
//            binding.layMain.setCardBackgroundColor(ContextCompat.getColor(context, colors[colorIndex]));

            if (userDummy.getPrivateCode() == 0) {
                binding.ivLock.setImageResource(R.drawable.ic_public);
                binding.tvPublic.setText(R.string.public_text);
            } else {
                binding.ivLock.setImageResource(R.drawable.ic_private);
                binding.tvPublic.setText(R.string.private_text);
            }

            String url = (userDummy.getRoomImage() == null) ? userDummy.getImage() : userDummy.getRoomImage();
            String fullUrl = url;
            if (url != null && !url.isEmpty()) {
                if (!url.startsWith("http")) {
                    fullUrl = "https://admin.cutelive.site/" + url;
                }
            }

            String encodedUrl = fullUrl;
            if (fullUrl != null) {
                try {
                    if (fullUrl.contains(" ") || !fullUrl.matches("^[\\x00-\\x7F]*$")) {
                        String baseUrlPart = fullUrl.substring(0, fullUrl.lastIndexOf("/") + 1);
                        String fileName = fullUrl.substring(fullUrl.lastIndexOf("/") + 1);
                        encodedUrl = baseUrlPart + java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            Glide.with(context).asBitmap().load(encodedUrl)
                    .apply(MainApplication.requestOptionsLive)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop().into(binding.ivPartyImage);

            binding.tvViewCount.setText(String.valueOf(userDummy.getView()));
            binding.tvPartyDescription.setText((userDummy.getRoomWelcome() == null) ? context.getString(R.string.welcome_to_the_party) : userDummy.getRoomWelcome());
            binding.getRoot().setOnClickListener(v -> onHostClickLister.onHostItemClick(userDummy, null, null));
        }
    }

}
