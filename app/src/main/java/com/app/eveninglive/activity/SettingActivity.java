package com.app.eveninglive.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.BuildConfig;
import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ActivitySettingBinding;
import com.app.eveninglive.modelclass.RestResponse;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.socket.MySocketManager;
import com.app.eveninglive.user.complain.ComplainListActivity;
import com.app.eveninglive.user.complain.CreateComplainActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingActivity extends BaseActivity {
    ActivitySettingBinding binding;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_setting);
        getWindow().setStatusBarColor(Color.parseColor("#39273A"));

        binding.tvVerson.setText("Version : "+ BuildConfig.VERSION_CODE);

        initView();
        initLister();

    }

    private void initView() {

        binding.switchNotification.setChecked(sessionManager.isNotificationOn());

        binding.lytSupport.setOnClickListener(v -> startActivity(new Intent(SettingActivity.this, CreateComplainActivity.class)));
        binding.lytComplains.setOnClickListener(v -> startActivity(new Intent(SettingActivity.this, ComplainListActivity.class)));

        if (isRTL(this)) {
            binding.notification.setGravity(Gravity.END);
            binding.termsofservice.setGravity(Gravity.END);
            binding.privacypolicy.setGravity(Gravity.END);
            binding.aboutus.setGravity(Gravity.END);
            binding.logout.setGravity(Gravity.END);

            binding.backbtn.setScaleX(isRTL(this) ? -1 : 1);
        }
    }

    private void initLister() {

        binding.lytRoom.setOnClickListener(v -> {
            startActivity(new Intent(SettingActivity.this,BlockedUserListActivity.class));
        });

        binding.switchNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                sessionManager.notificationOnOff(b);
            }
        });

        binding.btnLogout.setOnClickListener(v -> {
            new PopupBuilder(this).showReliteDiscardPopup(getString(R.string.are_you_sure_you_want_logout), "", getString(R.string.continue_text), getString(R.string.cancel), () -> {
//                GoogleSignInOptions gso = new GoogleSignInOptions.
//                        Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).
//                        build();
//
//                GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, gso);
//                googleSignInClient.signOut();
                sessionManager.saveBooleanValue(Const.ISLOGIN, false);
                sessionManager.ClearAllData();
                MySocketManager.getInstance().getSocket().disconnect();
                Intent intent = new Intent(this, SplashActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                finishAffinity();
                startActivity(intent);
            });


        });

        binding.lyDelete.setOnClickListener(v -> {
            new PopupBuilder(this).showReliteDiscardPopup(getString(R.string.are_you_sure_you_want_del), "", getString(R.string.continue_text), getString(R.string.cancel), () -> {

                Call<RestResponse> call = RetrofitBuilder.create().deleteAccount(sessionManager.getUser().getId());
                call.enqueue(new Callback<RestResponse>() {
                    @Override
                    public void onResponse(Call<RestResponse> call, Response<RestResponse> response) {
                        if (response.code() == 200) {
                            sessionManager.saveBooleanValue(Const.ISLOGIN, false);
                            sessionManager.ClearAllData();
                            MySocketManager.getInstance().getSocket().disconnect();
                            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                            finishAffinity();
                            startActivity(intent);
                            Toast.makeText(getApplicationContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RestResponse> call, Throwable t) {
                        Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });


            });


        });
    }

    public void onClickPrivacy(View view) {
        WebActivity.open(this, getString(R.string.privacy_policytext), sessionManager.getSetting().getPrivacyPolicyLink(), true);
    }

    public void onClickAbout(View view) {
        WebActivity.open(this, getString(R.string.about_us), sessionManager.getSetting().getPrivacyPolicyLink(), true);
    }

    public void onClickTerms(View view) {
        WebActivity.open(this, getString(R.string.terms_of_service), sessionManager.getSetting().getPrivacyPolicyLink(), true);
    }
}
