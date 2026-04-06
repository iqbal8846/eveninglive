package com.app.eveninglive.posts;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.databinding.ActivityLocationChooseBinding;
import com.app.eveninglive.modelclass.SearchLocationRoot;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocationChooseActivity extends BaseActivity {
    ActivityLocationChooseBinding binding;
    LocationAdapter locationAdapter = new LocationAdapter();
    private String keyword = "Surat";
    private Call<SearchLocationRoot> call;
    public static final int REQ_CODE_LOCATION = 123;
    private int start = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_location_choose);
        Intent intent = getIntent();
        String location = intent.getStringExtra(Const.DATA);
        if (location != null && !location.isEmpty()) {
            binding.etLocation.setText(location);
            searchLocation();
        } else {
            if (!sessionManager.getStringValue(Const.CURRENT_CITY).isEmpty()) {
                binding.etLocation.setText(sessionManager.getStringValue(Const.CURRENT_CITY));
            } else {
                binding.etLocation.setText(sessionManager.getStringValue(Const.COUNTRY));
            }
            searchLocation();
        }

        binding.btnDone.setOnClickListener(v -> {
            Intent i = getIntent();
            i.putExtra(Const.DATA, binding.etLocation.getText().toString().trim());
            setResult(RESULT_OK, i);
            finish();
        });
        binding.rvLocation.setAdapter(locationAdapter);


        locationAdapter.setOnLocationClickLisnter(selectedLocation -> {
            Intent i = getIntent();

            i.putExtra(Const.DATA, new Gson().toJson(selectedLocation));
            setResult(RESULT_OK, i);
            finish();
        });

        binding.etLocation.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                keyword = s.toString();
//                searchLocation();


                if (searchRunnable != null) {
                    handler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> {
                    keyword = s.toString().trim();
                    if (!keyword.isEmpty()) {
                        searchLocation();
                    }
                };
                handler.postDelayed(searchRunnable, 900);

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        binding.backimg.setScaleX(isRTL(this) ? -1 : 1);
    }

    private void searchLocation() {
        if (call != null) {
            call.cancel();
        }
        customDialogClass.show();
        binding.noData.setVisibility(View.GONE);
        call = RetrofitBuilder.getLocation().searchLocation(sessionManager.getSetting().getLocationApiKey(),keyword);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<SearchLocationRoot> call, Response<SearchLocationRoot> response) {
                if (response.code() == 200) {
                    if (!response.body().getData().isEmpty()) {
                        locationAdapter.clear();
                        locationAdapter.addData(response.body().getData());
                    } else if (start == 0) {
                        binding.noData.setVisibility(View.VISIBLE);
                    }
                }
                customDialogClass.dismiss();
            }

            @Override
            public void onFailure(Call<SearchLocationRoot> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }
}
