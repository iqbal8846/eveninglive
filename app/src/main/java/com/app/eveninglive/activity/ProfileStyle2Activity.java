package com.app.eveninglive.activity;

import android.os.Bundle;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProviders;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.FragmentProfileBinding;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.viewModel.ProfileViewModel;
import com.app.eveninglive.viewModel.ViewModelFactory;
import android.view.View;

public class ProfileStyle2Activity extends BaseActivity {

    FragmentProfileBinding binding;
    SessionManager sessionManager;
    private UserRoot.User user;
    private ProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.fragment_profile);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new ProfileViewModel()).createFor()).get(ProfileViewModel.class);
        binding.setViewModel(viewModel);
        
        sessionManager = new SessionManager(this);
        user = sessionManager.getUser();
        
        initView();
    }

    private void initView() {
        binding.tvName.setText(user.getName());
        binding.tvCountry.setText(user.getCountry());
        binding.tvFollowrs.setText(String.valueOf(user.getFollowers()));
        binding.tvFollowing.setText(String.valueOf(user.getFollowing()));
        // Add more view initializations as needed to match fragment_profile.xml
    }
    
    public void onClickBack(View view) {
        onBackPressed();
    }
}
