package com.app.eveninglive.videocall;

import android.os.Bundle;
import androidx.databinding.DataBindingUtil;
import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.databinding.ActivityOneToOneBinding;

public class OneToOneActivity extends BaseActivity {
    ActivityOneToOneBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_one_to_one);
        
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.container, new OneToOneFragment())
            .commit();
    }
}
