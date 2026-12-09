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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;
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

    private static final int TYPE_GROUP_HEADER = 0;
    private static final int TYPE_METER = 1;
    private static final int TYPE_ADD = 2;
    private static final Object PAYLOAD_ACCOUNT = new Object();

    private static final class Row {
        final int type;
        final String groupTitle;
        final int groupCount;
        final long groupTotal;
        final MeterWithLastReading meterItem;

        Row(String groupTitle, int groupCount, long groupTotal) {
            this.type = TYPE_GROUP_HEADER;
            this.groupTitle = groupTitle;
            this.groupCount = groupCount;
            this.groupTotal = groupTotal;
            this.meterItem = null;
        }

        Row(MeterWithLastReading meterItem) {
            this.type = TYPE_METER;
            this.groupTitle = null;
            this.groupCount = 0;
            this.groupTotal = 0L;
            this.meterItem = meterItem;
        }

        Row() {
            this.type = TYPE_ADD;
            this.groupTitle = null;
            this.groupCount = 0;
            this.groupTotal = 0L;
            this.meterItem = null;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final Listener listener;
    private final AppPreferences prefs;

    public MetersAdapter(@NonNull Context context, @NonNull Listener listener) {
        this.prefs = new AppPreferences(context);
        this.listener = listener;
    }

    public void submitGroupedList(@NonNull Context context,
                                  @NonNull List<MeterWithLastReading> items,
                                  boolean showGroupHeaders) {
        rows.clear();
        if (showGroupHeaders && !items.isEmpty()) {
            Map<String, List<MeterWithLastReading>> grouped = new LinkedHashMap<>();
            List<MeterWithLastReading> ungrouped = new ArrayList<>();
            for (MeterWithLastReading item : items) {
                String key = item.meter.groupName.trim();
                if (key.isEmpty()) {
                    ungrouped.add(item);
                } else {
                    List<MeterWithLastReading> bucket = grouped.get(key);
                    if (bucket == null) {
                        bucket = new ArrayList<>();
                        grouped.put(key, bucket);
                    }
                    bucket.add(item);
                }
            }
            for (Map.Entry<String, List<MeterWithLastReading>> entry : grouped.entrySet()) {
                addGroupRows(LocaleHelper.getDisplayGroupName(context, entry.getKey()), entry.getValue());
            }
            if (!ungrouped.isEmpty()) {
                addGroupRows(context.getString(R.string.group_ungrouped), ungrouped);
            }
        } else {
            for (MeterWithLastReading item : items) {
                rows.add(new Row(item));
            }
        }
        rows.add(new Row());
        notifyDataSetChanged();
    }

    private void addGroupRows(@NonNull String title, @NonNull List<MeterWithLastReading> items) {
        long total = 0L;
        for (MeterWithLastReading item : items) {
            if (item.lastReading != null && item.lastReading.paymentAmount != null) {
                total += item.lastReading.paymentAmount;
            }
        }
        rows.add(new Row(title, items.size(), total));
        for (MeterWithLastReading item : items) {
            rows.add(new Row(item));
        }
    }

    public boolean isFullSpan(int position) {
        return position >= 0 && position < rows.size() && rows.get(position).type == TYPE_GROUP_HEADER;
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_GROUP_HEADER) {
            return new GroupHeaderVH(inflater.inflate(R.layout.item_meter_group_header, parent, false));
        }
        if (viewType == TYPE_ADD) {
            return new AddVH(inflater.inflate(R.layout.item_add_meter_card, parent, false));
        }
        return new MeterVH(inflater.inflate(R.layout.item_meter_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder,
                                 int position,
                                 @NonNull List<Object> payloads) {
        if (payloads.contains(PAYLOAD_ACCOUNT) && holder instanceof MeterVH) {
            Row row = rows.get(position);
            if (row.meterItem != null) {
                bindAccountRow((MeterVH) holder, row.meterItem);
            }
            return;
        }
        onBindViewHolder(holder, position);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AddVH) {
            holder.itemView.setOnClickListener(v -> listener.onAddMeterClicked());
            return;
        }
        if (holder instanceof GroupHeaderVH) {
            Row row = rows.get(position);
            GroupHeaderVH gh = (GroupHeaderVH) holder;
            Context ctx = gh.itemView.getContext();
            gh.tvGroupTitle.setText(row.groupTitle);
            String money = TariffCalculator.formatMoney(row.groupTotal, ctx.getString(R.string.currency_som));
            gh.tvGroupSummary.setText(ctx.getString(R.string.group_header_summary, row.groupCount, money));
            return;
        }

        MeterVH vh = (MeterVH) holder;
        Context ctx = vh.itemView.getContext();
        MeterWithLastReading item = rows.get(position).meterItem;
        if (item == null) {
            return;
        }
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

        bindAccountRow(vh, item);

        vh.drumView.setUnitText(ctx.getString(type.unitRes));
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
                .setStartDelay(Math.min(position, 6) * 45L)
                .setDuration(280L)
                .start();
    }

    private void bindAccountRow(@NonNull MeterVH vh, @NonNull MeterWithLastReading item) {
        String acc = item.meter.accountNumber.trim();
        if (acc.isEmpty()) {
            vh.layoutAccountRow.setVisibility(View.GONE);
            vh.layoutAccountRow.setOnClickListener(null);
            return;
        }
        vh.layoutAccountRow.setVisibility(View.VISIBLE);
        boolean revealed = prefs.isAccountRevealed(item.meter.id);
        vh.tvAccountNumber.setText(MeterHelper.formatAccountDisplay(acc, revealed));
        vh.ivToggleAccount.setImageResource(revealed ? R.drawable.ic_eye_off : R.drawable.ic_eye);
        vh.layoutAccountRow.setOnClickListener(v -> {
            prefs.toggleAccountRevealed(item.meter.id);
            int pos = vh.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                notifyItemChanged(pos, PAYLOAD_ACCOUNT);
            }
        });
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

    static final class GroupHeaderVH extends RecyclerView.ViewHolder {
        final TextView tvGroupTitle;
        final TextView tvGroupSummary;

        GroupHeaderVH(@NonNull View itemView) {
            super(itemView);
            tvGroupTitle = itemView.findViewById(R.id.tvGroupTitle);
            tvGroupSummary = itemView.findViewById(R.id.tvGroupSummary);
        }
    }

    static final class MeterVH extends RecyclerView.ViewHolder {
        final View badgeContainer;
        final ImageView ivMeterIcon;
        final TextView tvMeterName;
        final TextView tvMeterMeta;
        final TextView tvStatusChip;
        final View layoutAccountRow;
        final TextView tvAccountNumber;
        final ImageView ivToggleAccount;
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
            layoutAccountRow = itemView.findViewById(R.id.layoutAccountRow);
            tvAccountNumber = itemView.findViewById(R.id.tvAccountNumber);
            ivToggleAccount = itemView.findViewById(R.id.ivToggleAccount);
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
