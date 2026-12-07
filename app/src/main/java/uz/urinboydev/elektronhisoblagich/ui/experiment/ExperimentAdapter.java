package uz.urinboydev.elektronhisoblagich.ui.experiment;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;
import uz.urinboydev.elektronhisoblagich.ocr.ExperimentCsvHelper;

public class ExperimentAdapter extends RecyclerView.Adapter<ExperimentAdapter.VH> {

    public interface Listener {
        void onRecordClicked(@NonNull ExperimentRecordEntity record);
    }

    private final List<ExperimentRecordEntity> items = new ArrayList<>();
    private final Listener listener;

    public ExperimentAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<ExperimentRecordEntity> records) {
        items.clear();
        items.addAll(records);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_experiment_record, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Context ctx = holder.itemView.getContext();
        ExperimentRecordEntity r = items.get(position);

        holder.tvPhotoName.setText(r.photoName);

        boolean exactB = ExperimentCsvHelper.isExactMatch(r.actualValue, r.resultB);
        holder.tvMatchBadge.setText(exactB ? R.string.experiment_match_ok : R.string.experiment_match_fix);
        holder.tvMatchBadge.setTextColor(ContextCompat.getColor(
                ctx, exactB ? R.color.app_accent : R.color.warn_text));

        String kindLabel = ExperimentCsvHelper.KIND_ELECTRONIC.equals(r.meterKind)
                ? ctx.getString(R.string.kind_electronic)
                : ctx.getString(R.string.kind_mechanical);
        String lightLabel = ExperimentCsvHelper.LIGHT_DIM.equals(r.lighting)
                ? ctx.getString(R.string.light_dim)
                : ctx.getString(R.string.light_bright);

        holder.tvMeta.setText(ctx.getString(R.string.experiment_row_meta, kindLabel, lightLabel, r.actualValue));

        String dispA = r.resultA.isEmpty() ? "-" : r.resultA;
        String dispB = r.resultB.isEmpty() ? "-" : r.resultB;
        double accA = ExperimentCsvHelper.calculateDigitAccuracyPercent(r.actualValue, r.resultA);
        double accB = ExperimentCsvHelper.calculateDigitAccuracyPercent(r.actualValue, r.resultB);
        holder.tvResults.setText(ctx.getString(
                R.string.experiment_row_result,
                dispA, accA, r.timeAMs,
                dispB, accB, r.timeBMs
        ));

        holder.itemView.setOnClickListener(v -> listener.onRecordClicked(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final TextView tvPhotoName;
        final TextView tvMatchBadge;
        final TextView tvMeta;
        final TextView tvResults;

        VH(@NonNull View itemView) {
            super(itemView);
            tvPhotoName = itemView.findViewById(R.id.tvPhotoName);
            tvMatchBadge = itemView.findViewById(R.id.tvMatchBadge);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvResults = itemView.findViewById(R.id.tvResults);
        }
    }
}
