package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;

public class ReadingsAdapter extends RecyclerView.Adapter<ReadingsAdapter.ReadingVH> {

    public interface OnReadingClickListener {
        void onReadingClick(@NonNull ReadingEntity reading);
    }

    private final List<ReadingEntity> items = new ArrayList<>();
    private MeterType meterType = MeterType.ELECTRICITY;
    private final OnReadingClickListener listener;

    public ReadingsAdapter(@NonNull OnReadingClickListener listener) {
        this.listener = listener;
    }

    public void submit(@NonNull List<ReadingEntity> readings, @NonNull MeterType type) {
        this.meterType = type;
        this.items.clear();
        this.items.addAll(readings);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReadingVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reading_row, parent, false);
        return new ReadingVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReadingVH holder, int position) {
        Context ctx = holder.itemView.getContext();
        ReadingEntity r = items.get(position);
        holder.dividerTop.setVisibility(position == 0 ? View.GONE : View.VISIBLE);

        holder.tvValue.setText(TariffCalculator.padReading(r.value));
        holder.tvDate.setText(r.photoPath != null ? r.dateText + " 📷" : r.dateText);

        if (r.paymentAmount != null) {
            holder.tvPayment.setText(TariffCalculator.formatMoney(
                    r.paymentAmount, ctx.getString(R.string.currency_som)));
        } else {
            holder.tvPayment.setText("");
        }

        if (r.usage != null) {
            holder.tvUsage.setText(String.format("%s %s",
                    TariffCalculator.formatSpacedNumber(r.usage),
                    ctx.getString(meterType.unitRes)));
        } else {
            holder.tvUsage.setText(R.string.reading_initial);
        }

        holder.itemView.setOnClickListener(v -> listener.onReadingClick(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ReadingVH extends RecyclerView.ViewHolder {
        final View dividerTop;
        final TextView tvValue;
        final TextView tvPayment;
        final TextView tvDate;
        final TextView tvUsage;

        ReadingVH(@NonNull View itemView) {
            super(itemView);
            dividerTop = itemView.findViewById(R.id.dividerTop);
            tvValue = itemView.findViewById(R.id.tvReadingValue);
            tvPayment = itemView.findViewById(R.id.tvReadingPayment);
            tvDate = itemView.findViewById(R.id.tvReadingDate);
            tvUsage = itemView.findViewById(R.id.tvReadingUsage);
        }
    }
}
