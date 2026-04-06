package com.app.eveninglive.user.vip;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.ItemVipPlanBinding;
import com.app.eveninglive.modelclass.VipPlanRoot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VipPlanAdapter extends RecyclerView.Adapter<VipPlanAdapter.VipPlanViewHolder> {

    Context context;
    OnPlanClickLisnter onPlanClickLisnter;
    List<VipPlanRoot.VipPlanItem> vipPlan = new ArrayList<>();
    int pos = 0;
    SessionManager sessionManager;
    String currency, price;

    public void setOnPlanClickListener(OnPlanClickLisnter onPlanClickLisnter) {
        this.onPlanClickLisnter = onPlanClickLisnter;
    }

    @Override
    public VipPlanViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new VipPlanViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vip_plan, parent, false));
    }

    @Override
    public void onBindViewHolder(VipPlanViewHolder holder, int position) {
        if (pos == position) {
            holder.binding.mainRelativeLayout.setBackgroundResource(R.drawable.vipplanpinkbgbordergray);
            holder.binding.tvAmount.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E61755")));
        } else {
            holder.binding.mainRelativeLayout.setBackgroundResource(R.drawable.vipplanwhitebgbordergray);
            holder.binding.tvAmount.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#342F3A")));
        }
        holder.setData(position);
    }

    @Override
    public int getItemCount() {
        return vipPlan.size();
    }

    public void addData(List<VipPlanRoot.VipPlanItem> vipPlan) {
        this.vipPlan = vipPlan;
        notifyDataSetChanged();
    }

    public interface OnPlanClickLisnter {
        void onPlanClick(VipPlanRoot.VipPlanItem vipPlanItem);
    }

    public class VipPlanViewHolder extends RecyclerView.ViewHolder {
        ItemVipPlanBinding binding;

        public VipPlanViewHolder(View itemView) {
            super(itemView);
            binding = ItemVipPlanBinding.bind(itemView);
        }

        @SuppressLint("SetTextI18n")
        public void setData(int position) {
            sessionManager = new SessionManager(context);

            VipPlanRoot.VipPlanItem plan = vipPlan.get(position);

            double amount;
          /*  if (sessionManager.getStringValue(Const.COUNTRY).equalsIgnoreCase("India")) {
                currency = "₹";
                amount = plan.getRupee();
            } else {
                currency = "$";
                amount = plan.getDollar();
            }*/

            //TODO Ask amount
            currency = sessionManager.getSetting().getCurrency().getSymbol() + " ";
            amount = plan.getDollar();

            if (amount == 0) {
                price = "";
            } else {
                price = (amount % 1 == 0) ? String.valueOf((int) amount) : String.valueOf(amount);
                binding.tvAmount.setVisibility(View.VISIBLE);
            }

            binding.tvDays.setText(String.valueOf(plan.getValidity()));
            binding.planTime.setText(plan.getValidityType());
            binding.tvAmount.setText(currency + price);

            double perMonth = amount / plan.getValidity();
            String perMonthText = (perMonth % 1 == 0)
                    ? String.format(Locale.getDefault(), "%.0f/M", perMonth)
                    : String.format(Locale.getDefault(), "%.2f/M", perMonth);
            binding.tvAmountPerMonth.setText(perMonthText);

            if (plan.isTop()) {
                binding.tvOfferTag1.setVisibility(View.VISIBLE);
                binding.tvOfferTag1.setText(R.string.hot);
            } else {
                binding.tvOfferTag1.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                pos = position;
                notifyDataSetChanged();
                onPlanClickLisnter.onPlanClick(vipPlan.get(position));
            });
        }
    }
}
