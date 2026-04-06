package com.app.eveninglive.bottomsheets;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BottomSheetAudioPlayer extends BottomSheetDialogFragment {

    public interface OnSongSelectedListener {
        void onSongSelected(String path, String name);
        void onPlayPauseToggle(boolean playing);
        void onStop();
        void onVolumeChanged(int progress);
    }

    public static class SongItem {
        public String name;
        public String artist;
        public String sizeStr;
        public String path;

        public SongItem(String name, String artist, String sizeStr, String path) {
            this.name = name;
            this.artist = artist;
            this.sizeStr = sizeStr;
            this.path = path;
        }
    }

    private OnSongSelectedListener listener;
    private boolean isCurrentlyPlaying = false;
    private String currentPlayingPath = "";
    private String currentPlayingName = "";
    private static List<SongItem> songs = new ArrayList<>();
    private SongListAdapter adapter;
    private int currentVolume = 50;

    public void setOnSongSelectedListener(OnSongSelectedListener listener) {
        this.listener = listener;
    }

    public void setPlayingState(boolean playing, String path, String name, int volume) {
        this.isCurrentlyPlaying = playing;
        this.currentPlayingPath = path != null ? path : "";
        this.currentPlayingName = name != null ? name : "";
        this.currentVolume = volume;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_audio_player, container, false);
    }



    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Load persisted songs
        if (songs.isEmpty()) {
            loadSongs(requireContext());
        }

        RecyclerView rvSongs = view.findViewById(R.id.rvSongs);
        View lytNowPlaying = view.findViewById(R.id.lytNowPlaying);
        ImageView btnPlayPause = view.findViewById(R.id.btnPlayPause);
        ImageView btnStop = view.findViewById(R.id.btnStop);
        TextView tvNowPlayingName = view.findViewById(R.id.tvNowPlayingName);
        ImageView btnAddFromDevice = view.findViewById(R.id.btnAddFromDevice);
        ImageView btnAddSong = view.findViewById(R.id.btnAddSong);
        ImageView tabEqualizer = view.findViewById(R.id.tabEqualizer);
        View lytVolumeControl = view.findViewById(R.id.lytVolumeControl);
        SeekBar seekBarVolume = view.findViewById(R.id.seekBarVolume);
        View lytEmptyState = view.findViewById(R.id.lytEmptyState);
        TextView btnEmptyAddMusic = view.findViewById(R.id.btnEmptyAddMusic);

        // Hide "Now Playing" bar to avoid duplication - user wants control in the list
        lytNowPlaying.setVisibility(View.GONE);

        // Setup RecyclerView
        adapter = new SongListAdapter(requireContext(), songs, currentPlayingPath, isCurrentlyPlaying, new SongListAdapter.OnSongClickListener() {
            @Override
            public void onSongClick(SongItem song) {
                if (song.path.equals(currentPlayingPath)) {
                    // Toggle play/pause
                    isCurrentlyPlaying = !isCurrentlyPlaying;
                    if (listener != null) {
                        listener.onPlayPauseToggle(isCurrentlyPlaying);
                    }
                    adapter.updateState(currentPlayingPath, isCurrentlyPlaying);
                } else {
                    // Play new song
                    currentPlayingPath = song.path;
                    currentPlayingName = song.name;
                    isCurrentlyPlaying = true;
                    if (listener != null) {
                        listener.onSongSelected(song.path, song.name);
                    }
                    adapter.updateState(currentPlayingPath, isCurrentlyPlaying);
                }
            }

            @Override
            public void onRemoveClick(int position) {
                 if (position >= 0 && position < songs.size()) {
                    songs.remove(position);
                    saveSongs(requireContext());
                    adapter.notifyItemRemoved(position);
                    updateEmptyState(lytEmptyState, rvSongs);
                }
            }
        });

        rvSongs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSongs.setAdapter(adapter);

        updateEmptyState(lytEmptyState, rvSongs);

        // Volume control
        seekBarVolume.setProgress(currentVolume);
        tabEqualizer.setOnClickListener(v -> {
            boolean isVisible = lytVolumeControl.getVisibility() == View.VISIBLE;
            lytVolumeControl.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            tabEqualizer.setColorFilter(ContextCompat.getColor(requireContext(), isVisible ? R.color.white : R.color.pink));
        });

        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentVolume = progress;
                if (listener != null) listener.onVolumeChanged(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        View.OnClickListener addMusicClick = v -> {
            if (listener != null) {
                dismiss();
                listener.onSongSelected(null, null); // Signal parent to open picker
            }
        };

        btnAddFromDevice.setOnClickListener(addMusicClick);
        btnAddSong.setOnClickListener(addMusicClick);
        btnEmptyAddMusic.setOnClickListener(addMusicClick);
    }

    private static void saveSongs(Context context) {
        try {
            android.content.SharedPreferences prefs = context.getSharedPreferences("audio_player_prefs", Context.MODE_PRIVATE);
            com.google.gson.Gson gson = new com.google.gson.Gson();
            String json = gson.toJson(songs);
            prefs.edit().putString("saved_songs", json).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadSongs(Context context) {
        try {
            android.content.SharedPreferences prefs = context.getSharedPreferences("audio_player_prefs", Context.MODE_PRIVATE);
            String json = prefs.getString("saved_songs", null);
            if (json != null) {
                com.google.gson.Gson gson = new com.google.gson.Gson();
                java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<List<SongItem>>() {}.getType();
                List<SongItem> loaded = gson.fromJson(json, type);
                if (loaded != null) {
                    songs.clear();
                    songs.addAll(loaded);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateEmptyState(View emptyView, View listView) {
        if (songs.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

    public static void addSelectedSong(Context context, SongItem song) {
        // Avoid duplicates
        for (SongItem item : songs) {
            if (item.path.equals(song.path)) return;
        }
        songs.add(0, song);
        saveSongs(context);
    }

    // ─── Inner Adapter ────────────────────────────────────────────────────────

    public interface AdapterCallback {
        void onSongClick(SongItem song);
        void onRemoveClick(int position);
    }

    private static class SongListAdapter extends RecyclerView.Adapter<SongListAdapter.VH> {
        private final Context context;
        private final List<SongItem> list;
        private String currentPath;
        private boolean isPlaying;
        private final OnSongClickListener clickListener;

        public interface OnSongClickListener {
            void onSongClick(SongItem song);
            void onRemoveClick(int position);
        }

        SongListAdapter(Context context, List<SongItem> list, String currentPath, boolean isPlaying, OnSongClickListener clickListener) {
            this.context = context;
            this.list = list;
            this.currentPath = currentPath;
            this.isPlaying = isPlaying;
            this.clickListener = clickListener;
        }

        public void updateState(String path, boolean playing) {
            this.currentPath = path;
            this.isPlaying = playing;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_audio_picker_song, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            SongItem song = list.get(position);
            holder.tvName.setText(song.name != null ? song.name : "");
            holder.tvArtist.setText(song.artist != null ? song.artist : "<unknown>");
            holder.tvSize.setText(song.sizeStr != null ? song.sizeStr : "");

            // Play/Pause icon logic
            boolean isThisSong = song.path != null && song.path.equals(currentPath);
            if (isThisSong) {
                holder.btnPlay.setImageResource(isPlaying ? R.drawable.ic_baseline_pause_24 : R.drawable.ic_baseline_play_arrow_24);
            } else {
                holder.btnPlay.setImageResource(R.drawable.ic_baseline_play_arrow_24);
            }

            // Play button click
            holder.btnPlay.setOnClickListener(v -> clickListener.onSongClick(song));
            
            // Item click (same as play)
            holder.itemView.setOnClickListener(v -> clickListener.onSongClick(song));

            // Remove from list
            holder.btnRemove.setOnClickListener(v -> clickListener.onRemoveClick(holder.getAdapterPosition()));

            // Add to queue (removed or same as play)
            holder.btnAddToQueue.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvArtist, tvSize;
            ImageView btnPlay, btnRemove, btnAddToQueue;

            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvSongName);
                tvArtist = v.findViewById(R.id.tvArtist);
                tvSize = v.findViewById(R.id.tvSize);
                btnPlay = v.findViewById(R.id.btnPlayItem);
                btnRemove = v.findViewById(R.id.btnRemove);
                btnAddToQueue = v.findViewById(R.id.btnAddToQueue);
            }
        }
    }
}
