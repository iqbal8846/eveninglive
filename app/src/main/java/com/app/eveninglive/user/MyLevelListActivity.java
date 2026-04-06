package com.app.eveninglive.user;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.databinding.ActivityLevelNewBinding;
import com.app.eveninglive.modelclass.LevelRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyLevelListActivity extends BaseActivity {

    ActivityLevelNewBinding binding;
    private final int CHUNK_SIZE = 10;
    private List<List<LevelRoot.LevelItem>> chunkedLevels = new ArrayList<>();

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_level_new);

        initView();
        getLevelData();
    }

    private void initView() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnClose.setOnClickListener(v -> finish());
        binding.levelHeader.getRoot().setVisibility(View.GONE);
        binding.rvRange.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvLevels.setLayoutManager(new GridLayoutManager(this, 2));
        
        // Setup User's current level info at the Header (Yellow Card)
        if (sessionManager.getUser().getLevel() != null) {
             com.app.eveninglive.modelclass.UserRoot.Level currentLevel = sessionManager.getUser().getLevel();
             
             Glide.with(this)
                 .load("https://admin.cutelive.site/" + currentLevel.getImage())
                 .apply(com.app.eveninglive.MainApplication.requestOptions)
                 .into(binding.levelHeader.imgHeaderLevel);

             binding.levelHeader.tvHeaderObtained.setText("Obtained by reaching " + currentLevel.getName());

             // Build privilege string
             StringBuilder privileges = new StringBuilder();
             if (currentLevel.getAccessibleFunction() != null) {
                 if (currentLevel.getAccessibleFunction().isLiveStreaming()) privileges.append("• Live Streaming\n");
                 if (currentLevel.getAccessibleFunction().isFreeCall()) privileges.append("• Free Call\n");
                 if (currentLevel.getAccessibleFunction().isCashOut()) privileges.append("• Cash Out\n");
                 if (currentLevel.getAccessibleFunction().isUploadVideo()) privileges.append("• Upload Video\n");
                 if (currentLevel.getAccessibleFunction().isUploadPost()) privileges.append("• Upload Post");
             }
             
             if (privileges.length() == 0) {
                  binding.levelHeader.tvHeaderPrivileges.setText("No specific privileges");
             } else {
                  binding.levelHeader.tvHeaderPrivileges.setText(privileges.toString().trim());
             }
        }
    }

    private void getLevelData() {
        // Fetch many levels at once to handle sorting and chunking locally
        Call<LevelRoot> call = RetrofitBuilder.create().getLevels(1, 500);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<LevelRoot> call, @NonNull Response<LevelRoot> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<LevelRoot.LevelItem> levels = response.body().getLevel();
                    if (levels != null && !levels.isEmpty()) {
                        processLevelData(levels);
                    } else {
                        android.util.Log.w("Levels", "Empty or null level list. message=" + response.body().getMessage());
                        android.widget.Toast.makeText(MyLevelListActivity.this, "No levels received", android.widget.Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.e("Levels", "Response failed: code=" + response.code());
                    android.widget.Toast.makeText(MyLevelListActivity.this, "Failed to load levels: " + response.code(), android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LevelRoot> call, Throwable t) {
                t.printStackTrace();
                android.widget.Toast.makeText(MyLevelListActivity.this, "Network error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processLevelData(List<LevelRoot.LevelItem> allLevels) {
        chunkedLevels.clear();
        List<String> ranges = new ArrayList<>();

        // Explicitly sort by Coin (Ascending) - Level 1 should be on Page 1
        java.util.Collections.sort(allLevels, (o1, o2) -> Long.compare(o1.getCoin(), o2.getCoin()));

        List<LevelRoot.LevelItem> displayLevels = new ArrayList<>(allLevels);

        for (int i = 0; i < displayLevels.size(); i += CHUNK_SIZE) {
            int end = Math.min(i + CHUNK_SIZE, displayLevels.size());
            chunkedLevels.add(new ArrayList<>(displayLevels.subList(i, end)));
            
            // Range labels like "1-10", "11-20" based on position
            int startLevelLabel = i + 1;
            int endLevelLabel = end;
            
            ranges.add(startLevelLabel + "-" + endLevelLabel); 
        }

        setupAdapters(ranges);
    }

    private void setupAdapters(List<String> ranges) {
        LevelRangeAdapter rangeAdapter = new LevelRangeAdapter(ranges, position -> {
            if (position < chunkedLevels.size()) {
                updateGrid(chunkedLevels.get(position));
            }
        });
        binding.rvRange.setAdapter(rangeAdapter);

        // Initial load
        if (!chunkedLevels.isEmpty()) {
            updateGrid(chunkedLevels.get(0));
        }
    }

    private void updateGrid(List<LevelRoot.LevelItem> items) {
        NewLevelGridAdapter gridAdapter = new NewLevelGridAdapter(items);
        binding.rvLevels.setAdapter(gridAdapter);
    }
}
