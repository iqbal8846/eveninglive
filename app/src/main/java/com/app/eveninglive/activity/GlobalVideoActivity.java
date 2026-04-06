package com.app.eveninglive.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ActivityGlobalVideoBinding;
import com.app.eveninglive.reels.VideoListFragment;

public class GlobalVideoActivity extends BaseActivity {
    ActivityGlobalVideoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_global_video);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frameLayout, new VideoListFragment())
                .commit();

        binding.ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, GotoLiveActivityNew.class);
            intent.putExtra("EXTRA_GOLIVE_SELECTED_TAB", 2);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        binding.ivBack.setOnClickListener(v -> onBackPressed());
    }
}
