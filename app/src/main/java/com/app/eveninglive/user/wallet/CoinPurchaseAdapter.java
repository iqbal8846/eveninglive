package com.app.eveninglive.user.wallet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ItemPurchaseCoinBinding;
import com.app.eveninglive.modelclass.DiamondPlanRoot;

import java.util.List;

public class CoinPurchaseAdapter extends RecyclerView.Adapter<CoinPurchaseAdapter.CoinViewHolder> {

    private Context context;
    OnCoinPlanClickListner onCoinPlanClickListner;
    private OnBuyCoinClickListnear onBuyCoinClickListnear;
    private List<DiamondPlanRoot.DiamondPlanItem> coinList;
    SessionManager sessionManager;
    String currency, price;

    public CoinPurchaseAdapter(List<DiamondPlanRoot.DiamondPlanItem> coinList, OnBuyCoinClickListnear onBuyCoinClickListnear) {

        this.coinList = coinList;
        this.onBuyCoinClickListnear = onBuyCoinClickListnear;
    }

    public OnCoinPlanClickListner getOnCoinPlanClickListner() {
        return onCoinPlanClickListner;
    }


    @Override
    public CoinViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new CoinViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_purchase_coin, parent, false));
    }

    @Override
    public void onBindViewHolder(CoinViewHolder holder, int position) {
        holder.setData(position);
    }

    @Override
    public int getItemCount() {
        return coinList.size();
    }

    public void addData(List<DiamondPlanRoot.DiamondPlanItem> coinList) {

        this.coinList.addAll(coinList);
        notifyItemRangeInserted(this.coinList.size(), coinList.size());
    }

    public interface OnCoinPlanClickListner {
        void onPlanClick(DiamondPlanRoot.DiamondPlanItem coinPlan);
    }

    public interface OnBuyCoinClickListnear {
        void onButClick(DiamondPlanRoot.DiamondPlanItem dataItem);
    }

    public class CoinViewHolder extends RecyclerView.ViewHolder {
        ItemPurchaseCoinBinding binding;

        public CoinViewHolder(View itemView) {
            super(itemView);
            binding = ItemPurchaseCoinBinding.bind(itemView);
        }

        @SuppressLint("SetTextI18n")
        public void setData(int position) {
            sessionManager = new SessionManager(context);
            DiamondPlanRoot.DiamondPlanItem coinPlan = coinList.get(position);

            double amount;
           /* if (sessionManager.getStringValue(Const.COUNTRY).equalsIgnoreCase("India")) {
                currency = "₹";
                amount = coinPlan.getRupee();
            } else {
                currency = "$";
                amount = coinPlan.getDollar();
            }*/

            //TODO Ask amount
            currency = sessionManager.getSetting().getCurrency().getSymbol() + " ";
            amount = coinPlan.getDollar();

            if (amount == 0) {
                price = "";
            } else if (amount % 1 == 0) {
                price = String.valueOf((int) amount);
            } else {
                price = String.valueOf(amount);
            }

            double diamonds = coinPlan.getDiamonds();
            String diamondsText;

            if (diamonds == 0) {
                diamondsText = "";
            } else if (diamonds % 1 == 0) {
                diamondsText = String.valueOf((int) diamonds);
            } else {
                diamondsText = String.valueOf(diamonds);
            }

            binding.tvCoin.setText(diamondsText);

            binding.layTag.setVisibility(coinPlan.getTag().isEmpty() ? View.GONE : View.VISIBLE);
            binding.tvTag.setText(coinPlan.getTag());

            if (price.isEmpty()) {
                binding.tvAmount.setVisibility(View.GONE);
            } else {
                binding.tvAmount.setVisibility(View.VISIBLE);
                binding.tvAmount.setText(currency + price);
            }

            binding.getRoot().setOnClickListener(v -> onBuyCoinClickListnear.onButClick(coinList.get(position)));
        }

    }
}
