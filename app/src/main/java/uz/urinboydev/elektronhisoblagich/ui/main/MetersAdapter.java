package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ui.common.DrumCounterView;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;

public class MetersAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onScanClicked(long meterId);

        void onHistoryClicked(long meterId);

        void onAddMeterClicked();
    }

    private static final int TYPE_METER = 0;
    private static final int TYPE_ADD = 1;

    private final List<MeterWithLastReading> items = new ArrayList<>();
    private final Listener listener;

    public MetersAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<MeterWithLastReading> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return position < items.size() ? TYPE_METER : TYPE_ADD;
    }

    @Override
    public int getItemCount() {
        return items.size() + 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_ADD) {
            return new AddVH(inflater.inflate(R.layout.item_add_meter_card, parent, false));
        }
        return new MeterVH(inflater.inflate(R.layout.item_meter_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AddVH) {
            holder.itemView.setOnClickListener(v -> listener.onAddMeterClicked());
            return;
        }
        MeterVH vh = (MeterVH) holder;
        Context ctx = vh.itemView.getContext();
        MeterWithLastReading item = items.get(position);
        MeterType type = MeterType.fromCode(item.meter.type);

        int tintColor = ContextCompat.getColor(ctx, type.colorRes);
        int badgeBg = badgeBgColor(ctx, type);
        vh.badgeContainer.setBackgroundTintList(ColorStateList.valueOf(badgeBg));
        vh.ivMeterIcon.setImageResource(type.iconRes);
        vh.ivMeterIcon.setImageTintList(ColorStateList.valueOf(tintColor));

        vh.tvMeterName.setText(LocaleHelper.getDisplayMeterName(ctx, item.meter));

        ReadingEntity last = item.lastReading;
        String typeLabel = ctx.getString(type.labelRes);
        vh.tvMeterMeta.setText(last != null ? typeLabel + " · " + last.dateText : typeLabel);
        vh.tvStatusChip.setText(item.isTakenThisMonth ? R.string.status_taken : R.string.status_pending);

        vh.drumView.setValue(last != null ? last.value : 0L, true);

        if (last != null && last.usage != null) {
            vh.tvUsage.setText(String.format("%s %s %s",
                    ctx.getString(R.string.label_usage),
                    TariffCalculator.formatSpacedNumber(last.usage),
                    ctx.getString(type.unitRes)));
        } else {
            vh.tvUsage.setText(R.string.usage_none_yet);
        }

        if (last != null && last.paymentAmount != null) {
            vh.tvPayment.setText(TariffCalculator.formatMoney(
                    last.paymentAmount, ctx.getString(R.string.currency_som)));
        } else {
            vh.tvPayment.setText("");
        }

        vh.btnScan.setOnClickListener(v -> listener.onScanClicked(item.meter.id));
        vh.btnHistory.setOnClickListener(v -> listener.onHistoryClicked(item.meter.id));

        vh.itemView.setAlpha(0f);
        vh.itemView.setTranslationY(24f);
        vh.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.min(position, 5) * 55L)
                .setDuration(300L)
                .start();
    }

    public static int badgeBgColor(@NonNull Context ctx, @NonNull MeterType type) {
        switch (type) {
            case GAS:
                return ContextCompat.getColor(ctx, R.color.meter_gas_bg);
            case WATER:
                return ContextCompat.getColor(ctx, R.color.meter_water_bg);
            case ELECTRICITY:
            default:
                return ContextCompat.getColor(ctx, R.color.meter_el_bg);
        }
    }

    static final class MeterVH extends RecyclerView.ViewHolder {
        final View badgeContainer;
        final ImageView ivMeterIcon;
        final TextView tvMeterName;
        final TextView tvMeterMeta;
        final TextView tvStatusChip;
        final DrumCounterView drumView;
        final TextView tvUsage;
        final TextView tvPayment;
        final MaterialButton btnScan;
        final MaterialButton btnHistory;

        MeterVH(@NonNull View itemView) {
            super(itemView);
            badgeContainer = itemView.findViewById(R.id.badgeContainer);
            ivMeterIcon = itemView.findViewById(R.id.ivMeterIcon);
            tvMeterName = itemView.findViewById(R.id.tvMeterName);
            tvMeterMeta = itemView.findViewById(R.id.tvMeterMeta);
            tvStatusChip = itemView.findViewById(R.id.tvStatusChip);
            drumView = itemView.findViewById(R.id.drumView);
            tvUsage = itemView.findViewById(R.id.tvUsage);
            tvPayment = itemView.findViewById(R.id.tvPayment);
            btnScan = itemView.findViewById(R.id.btnScan);
            btnHistory = itemView.findViewById(R.id.btnHistory);
        }
    }

    static final class AddVH extends RecyclerView.ViewHolder {
        AddVH(@NonNull View itemView) {
            super(itemView);
        }
    }
}
