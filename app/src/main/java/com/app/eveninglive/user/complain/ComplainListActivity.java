package com.app.eveninglive.user.complain;

import android.os.Bundle;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.MyLoader;
import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseActivity;
import com.app.eveninglive.databinding.ActivityComplainListBinding;
import com.app.eveninglive.modelclass.ComplainRoot;
import com.app.eveninglive.retrofit.RetrofitBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComplainListActivity extends BaseActivity {
    ActivityComplainListBinding binding;
    MyLoader myLoader = new MyLoader();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_complain_list);
        binding.setLoader(myLoader);


        getData();
        initListner();
    }

    private void initListner() {
        binding.swipe.setOnRefreshListener(refreshLayout -> getData());
    }

    private void getData() {

        binding.noData.setVisibility(View.GONE);
        myLoader.isFristTimeLoading.set(true);
        Call<ComplainRoot> call = RetrofitBuilder.create().getComplains(sessionManager.getUser().getId());
        call.enqueue(new Callback<ComplainRoot>() {
            @Override
            public void onResponse(Call<ComplainRoot> call, Response<ComplainRoot> response) {
                if (response.code() == 200 && response.body().isStatus() && !response.body().getComplain().isEmpty()) {
                    binding.rvTikit.setAdapter(new TikitAdaptor_a(response.body().getComplain()));

                } else {
                    binding.noData.setVisibility(View.VISIBLE);
                }

                myLoader.isFristTimeLoading.set(false);
                binding.swipe.finishRefresh();
            }

            @Override
            public void onFailure(Call<ComplainRoot> call, Throwable t) {

            }
        });
    }
}
