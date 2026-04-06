package com.app.eveninglive.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ActivityStoreBinding;

public class StoreActivity extends BaseActivity {
    private ActivityStoreBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_store);
        initView();
        initListner();
    }

    private void initListner() {
        binding.backBtn.setOnClickListener(view -> finish());

        binding.cardCars.setOnClickListener(v -> openStoreDetails(0));
        binding.cardFrames.setOnClickListener(v -> openStoreDetails(1));
        
        // For other categories, we can open the store or show a toast.
        // Assuming they might be added later or map to other tabs if they existed.
        // For now, let's just show a toast or open default.
        binding.cardChatBubble.setOnClickListener(v -> showComingSoon());
        binding.cardLevel.setOnClickListener(v -> showComingSoon());
        binding.cardCover.setOnClickListener(v -> showComingSoon());
        binding.cardTheme.setOnClickListener(v -> showComingSoon());
    }

    private void openStoreDetails(int tabIndex) {
        Intent intent = new Intent(this, StoreDetailsActivity.class);
        intent.putExtra("selected_tab", tabIndex);
        startActivity(intent);
    }

    private void showComingSoon() {
        // Toast can be added here if needed, or just do nothing
    }

    private void initView() {
        // No special initialization needed for static cards
    }

}
