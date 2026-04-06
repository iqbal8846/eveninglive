package com.app.eveninglive.user.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.activity.BaseFragment;
import com.app.eveninglive.databinding.FragmentRcoinBinding;
import com.app.eveninglive.modelclass.UserRoot;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RcoinFragment extends BaseFragment {


    FragmentRcoinBinding binding;
    private PopupBuilder popupBuilder;

    public RcoinFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_rcoin, container, false);
        popupBuilder = new PopupBuilder(getActivity());
        initMain();
        return binding.getRoot();
    }

    private void initMain() {
        binding.tvSettingRcoin.setText(String.valueOf(sessionManager.getSetting().getRCoinForDiamond()) + Const.CoinName);

        double rCoin = sessionManager.getUser().getRCoin();
        String rCoinText = (rCoin == 0) ? "" : (rCoin % 1 == 0 ? String.valueOf((int) rCoin) : String.valueOf(rCoin));
        binding.tvRcoin.setText(rCoinText);

        binding.tvWithdrawingRcoin.setText(String.valueOf(sessionManager.getUser().getWithdrawalRcoin()));
        binding.btnConvert.setOnClickListener(v -> {
            if (sessionManager.getUser().getRCoin() <= 0) {
                Toast.makeText(requireContext(), getString(R.string.you_not_have_enough_rcoins), Toast.LENGTH_SHORT).show();
                return;
            }
            popupBuilder.showRcoinConvertPopup(false, sessionManager.getUser().getRCoin(), rcoin -> converRcoinToDiamond(rcoin));
        });

        binding.btnCashout.setOnClickListener(v -> {
            if (!sessionManager.getUser().getLevel().getAccessibleFunction().isCashOut()) {
                new PopupBuilder(getActivity()).showSimplePopup(getString(R.string.you_are_not_able_to_cashout_at_your_level), getString(R.string.dismiss), () -> {
                });
                return;
            }
            startActivity(new Intent(getActivity(), CashOutActivity.class));
           /* PopupBuilder popupBuilder = new PopupBuilder(getActivity());
            popupBuilder.showRcoinConvertPopup(true, myRcoin, rcoin -> {
                double cash = rcoin / 100;

            });
*/
        });

    }

    private void converRcoinToDiamond(double rcoin) {
        customDialogClass.show();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", sessionManager.getUser().getId());
        jsonObject.addProperty("rCoin", rcoin);
        Call<UserRoot> call = RetrofitBuilder.create().convertRcoinToDiamond(jsonObject);
        call.enqueue(new Callback<UserRoot>() {
            @Override
            public void onResponse(Call<UserRoot> call, Response<UserRoot> response) {
                if (response.code() == 200) {
                    if (response.body() != null && response.body().isStatus()) {
                        sessionManager.saveUser(response.body().getUser());
                        double dimonds = rcoin / sessionManager.getSetting().getRCoinForDiamond();
                        String s = getString(R.string.your) + rcoin + Const.CoinName + getString(R.string.successfully_converted_into) + dimonds + getString(R.string.diamonds);
                        popupBuilder.showSimplePopup(s, getString(R.string.continue_text), () -> initMain());
                    } else {
                        Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();

                    }
                } else {
                    Toast.makeText(requireContext(), response.message(), Toast.LENGTH_SHORT).show();
                }
                customDialogClass.dismiss();
            }

            @Override
            public void onFailure(Call<UserRoot> call, Throwable t) {
                customDialogClass.dismiss();
                Log.d("TAG", "onFailure:===================== " + t.getMessage());
                Toast.makeText(requireContext(), getString(R.string.something_went_wrong_text), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        initMain();
    }
}
