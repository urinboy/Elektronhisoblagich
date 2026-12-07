package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;

public class TariffAdapter extends RecyclerView.Adapter<TariffAdapter.TariffVH> {

    public interface OnTariffChangedListener {
        void onTariffChanged(@NonNull TariffEntity tariff);
    }

    private final List<TariffEntity> tariffs = new ArrayList<>();
    private final OnTariffChangedListener listener;

    public TariffAdapter(@NonNull OnTariffChangedListener listener) {
        this.listener = listener;
    }

    public void submit(@NonNull List<TariffEntity> newTariffs) {
        tariffs.clear();
        tariffs.addAll(newTariffs);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TariffVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tariff_card, parent, false);
        return new TariffVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TariffVH holder, int position) {
        Context ctx = holder.itemView.getContext();
        TariffEntity item = tariffs.get(position);
        MeterType type = MeterType.fromCode(item.meterType);

        holder.badgeContainer.setBackgroundTintList(
                ColorStateList.valueOf(MetersAdapter.badgeBgColor(ctx, type)));
        holder.ivIcon.setImageResource(type.iconRes);
        holder.ivIcon.setImageTintList(
                ColorStateList.valueOf(ContextCompat.getColor(ctx, type.colorRes)));
        holder.tvTitle.setText(type.labelRes);

        String som = ctx.getString(R.string.currency_som);
        String unit = ctx.getString(type.unitRes);
        holder.tvLabelPrice1.setText(ctx.getString(R.string.tariff_tier1_price, som, unit));
        holder.tvLabelLimit1.setText(ctx.getString(R.string.tariff_tier1_limit, unit));
        holder.tvLabelPrice2.setText(ctx.getString(R.string.tariff_tier2_price, som, unit));

        holder.detachWatchers();
        holder.etPrice1.setText(String.valueOf(item.price1));
        holder.etLimit1.setText(String.valueOf(item.limit1));
        holder.etPrice2.setText(String.valueOf(item.price2));
        holder.attachWatchers(item, listener);
    }

    @Override
    public int getItemCount() {
        return tariffs.size();
    }

    static final class TariffVH extends RecyclerView.ViewHolder {
        final View badgeContainer;
        final ImageView ivIcon;
        final TextView tvTitle;
        final TextView tvLabelPrice1;
        final TextView tvLabelLimit1;
        final TextView tvLabelPrice2;
        final EditText etPrice1;
        final EditText etLimit1;
        final EditText etPrice2;

        private TextWatcher w1;
        private TextWatcher w2;
        private TextWatcher w3;

        TariffVH(@NonNull View itemView) {
            super(itemView);
            badgeContainer = itemView.findViewById(R.id.badgeContainer);
            ivIcon = itemView.findViewById(R.id.ivTariffIcon);
            tvTitle = itemView.findViewById(R.id.tvTariffTitle);
            tvLabelPrice1 = itemView.findViewById(R.id.tvLabelPrice1);
            tvLabelLimit1 = itemView.findViewById(R.id.tvLabelLimit1);
            tvLabelPrice2 = itemView.findViewById(R.id.tvLabelPrice2);
            etPrice1 = itemView.findViewById(R.id.etPrice1);
            etLimit1 = itemView.findViewById(R.id.etLimit1);
            etPrice2 = itemView.findViewById(R.id.etPrice2);
        }

        void detachWatchers() {
            if (w1 != null) etPrice1.removeTextChangedListener(w1);
            if (w2 != null) etLimit1.removeTextChangedListener(w2);
            if (w3 != null) etPrice2.removeTextChangedListener(w3);
        }

        void attachWatchers(@NonNull TariffEntity item, @NonNull OnTariffChangedListener listener) {
            w1 = new SimpleNumberWatcher(val -> {
                item.price1 = val;
                listener.onTariffChanged(item);
            });
            w2 = new SimpleNumberWatcher(val -> {
                item.limit1 = val;
                listener.onTariffChanged(item);
            });
            w3 = new SimpleNumberWatcher(val -> {
                item.price2 = val;
                listener.onTariffChanged(item);
            });
            etPrice1.addTextChangedListener(w1);
            etLimit1.addTextChangedListener(w2);
            etPrice2.addTextChangedListener(w3);
        }
    }

    private static final class SimpleNumberWatcher implements TextWatcher {
        interface OnLongValue {
            void onChanged(long val);
        }

        private final OnLongValue callback;

        SimpleNumberWatcher(OnLongValue callback) {
            this.callback = callback;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            String raw = s.toString().trim();
            long val = 0L;
            if (!raw.isEmpty()) {
                try {
                    val = Math.max(0L, Long.parseLong(raw));
                } catch (NumberFormatException ignored) {
                }
            }
            callback.onChanged(val);
        }
    }
}
