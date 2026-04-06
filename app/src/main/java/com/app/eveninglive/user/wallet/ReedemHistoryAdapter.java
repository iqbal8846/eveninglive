package com.app.eveninglive.user.wallet;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.ItemReedemHistoryBinding;
import com.app.eveninglive.modelclass.ReedemListRoot;
import com.app.eveninglive.retrofit.Const;

import java.util.List;
import java.util.Locale;

public class ReedemHistoryAdapter extends RecyclerView.Adapter<ReedemHistoryAdapter.ReedemHistoryViewHolder> {

    private Context context;
    private int selectedPos = 0;
    private List<ReedemListRoot.RedeemItem> redeems;

    public ReedemHistoryAdapter(List<ReedemListRoot.RedeemItem> redeems) {

        this.redeems = redeems;
    }

    @Override
    public ReedemHistoryViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new ReedemHistoryViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reedem_history, parent, false));
    }

    @Override
    public void onBindViewHolder(ReedemHistoryViewHolder holder, int position) {
        holder.setData(position);
    }

    @Override
    public int getItemCount() {
        return redeems.size();
    }

    public class ReedemHistoryViewHolder extends RecyclerView.ViewHolder {
        ItemReedemHistoryBinding binding;

        public ReedemHistoryViewHolder(View itemView) {
            super(itemView);
            binding = ItemReedemHistoryBinding.bind(itemView);
        }

        public void setData(int position) {
            ReedemListRoot.RedeemItem reedem = redeems.get(position);

            double rCoin = reedem.getRCoin();
            String formattedRcoin = (rCoin == (long) rCoin)
                    ? String.format(Locale.US, "%,d", (long) rCoin)
                    : String.format(Locale.US, "%,.2f", rCoin);
            binding.tvcoin.setText(formattedRcoin + " " + Const.CoinName);

            binding.tvdate.setText(reedem.getCreatedAt());
            binding.tvPaymentGateway.setText(reedem.getPaymentGateway());
            binding.tvStatus.setText(reedem.getStatus());
        }

        private String getStatus(int status) {
            if (status == 0) {
                return "Pending";
            } else if (status == 1) {
                return "Accepted";
            } else {
                return "Decline";
            }

        }
    }
}
