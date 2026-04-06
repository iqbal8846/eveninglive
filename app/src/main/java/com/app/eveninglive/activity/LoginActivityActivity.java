package com.app.eveninglive.activity;



import android.app.Activity;

import android.content.Intent;

import android.os.Bundle;

import android.provider.Settings;

import android.util.Log;

import android.view.View;

import android.widget.Toast;



import androidx.databinding.DataBindingUtil;



import com.app.eveninglive.GoogleLoginManager;

import com.app.eveninglive.R;

import com.app.eveninglive.audioLive.LiveStreamRoot;

import com.app.eveninglive.databinding.ActivityLoginActivityBinding;

import com.app.eveninglive.dilog.CustomDialogClass;

import com.app.eveninglive.modelclass.UserRoot;

import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;

import com.app.eveninglive.retrofit.Const;

import com.app.eveninglive.retrofit.RetrofitBuilder;

import com.app.eveninglive.user.EditProfileActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;

import com.google.android.gms.auth.api.signin.GoogleSignInAccount;

import com.google.android.gms.tasks.Task;

import com.google.firebase.messaging.FirebaseMessaging;

import com.google.gson.Gson;

import com.google.gson.JsonObject;


import java.io.File;
import java.util.Calendar;
import java.util.List;


import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.SVGAParser;


public class LoginActivityActivity extends BaseActivity {



    private static final int RC_SIGN_IN = 100;

    private static final String TAG = "loginact";

    GoogleLoginManager googleLoginManager;

    ActivityLoginActivityBinding binding;

    private String androidId;

    private CustomDialogClass customDialogClass;

    private String token;


    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


        binding = DataBindingUtil.setContentView(this, R.layout.activity_login_activity);
        SVGAImageView svgaBg = binding.svgaBg; // ya findViewById(R.id.svgaBg);
        SVGAParser parser = com.app.eveninglive.MainApplication.getSharedParser();

        parser.decodeFromAssets("loginback.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(SVGAVideoEntity svgaVideoEntity) {
                SVGADrawable drawable = new SVGADrawable(svgaVideoEntity);
                svgaBg.setImageDrawable(drawable);
                svgaBg.startAnimation();
            }

            @Override
            public void onError() {
                Log.e("SVGA", "Failed to load SVGA");
            }
        }, new SVGAParser.PlayCallback() {
            @Override
            public void onPlay(List<? extends File> files) {
                // Ye mandatory method hai, lekin agar tumhe file list ka use nahi, toh leave empty
                Log.d("SVGA", "Animation started, files count: " + files.size());
            }
        });
        customDialogClass = new CustomDialogClass(this, R.style.customStyle);

        customDialogClass.setCancelable(false);

        androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);



        initMain();

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {

            if (!task.isSuccessful()) {

                Log.w(TAG, "Fetching FCM registration token failed", task.getException());

                return;

            }

            token = task.getResult();







        });



        binding.btnGoogleLogin.setOnClickListener(view -> {

            Log.d(TAG, "Google Login button clicked");

            Toast.makeText(this, "Starting Google Login...", Toast.LENGTH_SHORT).show();

            if (googleLoginManager != null) {

                googleLoginManager.onLogin();

            } else {

                Log.e(TAG, "GoogleLoginManager is null!");

                Toast.makeText(this, "Google Login not initialized", Toast.LENGTH_SHORT).show();

            }

        });



        binding.btnQuickLogin.setOnClickListener(view -> {

            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("name", "");

            jsonObject.addProperty("gender", "");

            jsonObject.addProperty("image", "");

            jsonObject.addProperty("email", androidId);

            jsonObject.addProperty("loginType", 2);

//            jsonObject.addProperty("username", androidId);

            sendData(jsonObject);

        });







    }





    private void initMain() {

        googleLoginManager = new GoogleLoginManager(this, new GoogleLoginManager.OnGoogleLoginListner() {

            @Override

            public void onLoginSuccess(GoogleLoginManager.GoogleUser googleUser) {

                JsonObject jsonObject = new JsonObject();

                jsonObject.addProperty("name", googleUser.getName());

                // jsonObject.addProperty("gender", "");

                if (googleUser.getImage() != null && !googleUser.getImage().isEmpty()) {

                    jsonObject.addProperty("image", googleUser.getImage());

                }

                jsonObject.addProperty("email", googleUser.getEmail());

                jsonObject.addProperty("loginType", 0);

                //  jsonObject.addProperty("username", "");

                sendData(jsonObject);





            }



            @Override

            public void onFailure(String err) {

                Log.d(TAG, "onFailure: " + err.toString());



            }

        });

    }



    private void sendData(JsonObject jsonObject) {

        customDialogClass.show();

        jsonObject.addProperty("age", 18);

        jsonObject.addProperty("country", sessionManager.getStringValue(Const.COUNTRY));

        jsonObject.addProperty("ip", sessionManager.getStringValue(Const.IPADDRESS));

        jsonObject.addProperty("identity", androidId);

        jsonObject.addProperty("fcmToken", token);



        Call<UserRoot> call = RetrofitBuilder.create().createUser(jsonObject);

        call.enqueue(new Callback<UserRoot>() {

            @Override

            public void onResponse(Call<UserRoot> call, Response<UserRoot> response) {

                customDialogClass.dismiss();



                if (response.code() == 200 && response.body() != null) {

                    if (response.body().isStatus() && response.body().getUser() != null) {

                        sessionManager.saveUser(response.body().getUser());

                        checkData();

                    } else {

                        Toast.makeText(LoginActivityActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                    }

                } else {

                    Toast.makeText(LoginActivityActivity.this, "Unexpected server error", Toast.LENGTH_SHORT).show();

                }

            }



            @Override

            public void onFailure(Call<UserRoot> call, Throwable t) {

                customDialogClass.dismiss();

                Log.d(TAG, "onFailure: " + t.getMessage());

                Toast.makeText(LoginActivityActivity.this, getString(R.string.something_went_wrong_text), Toast.LENGTH_SHORT).show();

            }



        });

    }



    private void checkData() {

        UserRoot.User user = sessionManager.getUser();

        if (user.getUsername().isEmpty() || user.getGender().isEmpty()) {

            customDialogClass.dismiss();

            startActivity(new Intent(this, EditProfileActivity.class));



        } else {

            customDialogClass.dismiss();

            sessionManager.saveBooleanValue(Const.ISLOGIN, true);

            checkHostLiveOrNot();

            startActivity(new Intent(this, MainActivity.class));

        }

    }



    private void checkHostLiveOrNot() {

        if (sessionManager.getUser() != null) {

            Call<LiveStreamRoot> call = RetrofitBuilder.create().checkUserLiveOrNot(sessionManager.getUser().getId());

            call.enqueue(new Callback<>() {

                @Override

                public void onResponse(Call<LiveStreamRoot> call, Response<LiveStreamRoot> response) {

                    if (response.code() == 200) {

                        if (response.body().isStatus()) {

                            sessionManager.setIsAudioRoomBackground(true);

                            String data = new Gson().toJson(response.body().getLiveUser());

                            sessionManager.saveLiveUserForBackground(new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class));

                        } else {

                            sessionManager.setIsAudioRoomBackground(false);

                        }

                    }

                }



                @Override

                public void onFailure(Call<LiveStreamRoot> call, Throwable t) {

                    t.printStackTrace();

                }



            });

        }

    }





    private int getAgeFromBYear(int birthYear) {

        Log.d(TAG, "onCreate: byear " + birthYear);

        Log.d(TAG, "onCreate: " + Calendar.getInstance().get(Calendar.YEAR));



        return Calendar.getInstance().get(Calendar.YEAR) - birthYear;

    }



    @Override

    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        Log.d(TAG, "onActivityResult: ");

        if (requestCode == RC_SIGN_IN) {

            if (resultCode == Activity.RESULT_OK) {

                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

                googleLoginManager.handleSignInResult(task);

            } else {

                Log.w(TAG, "failed, user denied OR no network OR jks SHA1 not configure yet at play console android project");

            }

        }

    }





    private String getProfileUrl(String imageUrl, String gender) {

        if (imageUrl != null && !imageUrl.isEmpty()) {

            return imageUrl;

        }

        if (gender.equalsIgnoreCase(Const.FEMALE)) {

            imageUrl = "https://admin.cutelive.site/" + "storage/female.png";

        } else if (gender.equalsIgnoreCase("MALE")) {

            imageUrl = "https://admin.cutelive.site/" + "storage/male.png";



        } else return "";

        return imageUrl;

    }





    public void onClickPrivacy(View view) {

        WebActivity.open(this, getString(R.string.privacy_policytext), sessionManager.getSetting().getPrivacyPolicyLink(),true);

    }



    public enum LoginType {

        google, facebook, quick, mobile;

    }

}

