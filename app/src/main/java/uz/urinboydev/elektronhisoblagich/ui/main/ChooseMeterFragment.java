package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;
import uz.urinboydev.elektronhisoblagich.ui.experiment.ExperimentActivity;

public class ChooseMeterFragment extends Fragment {

    private MeterRepository repository;
    private ChooseAdapter adapter;
    private TextView tvEmpty;
    private TextView tvExperimentCardSub;

    @Nullable
    private MainNavigator navigator;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainNavigator) {
            navigator = (MainNavigator) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_choose_meter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new MeterRepository(requireContext());

        if (getResources().getBoolean(R.bool.is_tablet)) {
            View narrow = view.findViewById(R.id.narrowContainer);
            ViewGroup.LayoutParams lp = narrow.getLayoutParams();
            lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
            narrow.setLayoutParams(lp);
        }

        tvEmpty = view.findViewById(R.id.tvEmptyChoose);
        tvExperimentCardSub = view.findViewById(R.id.tvExperimentCardSub);
        view.findViewById(R.id.cardExperimentEntry).setOnClickListener(v ->
                startActivity(new android.content.Intent(requireContext(), ExperimentActivity.class)));

        RecyclerView rv = view.findViewById(R.id.rvChooseMeters);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChooseAdapter(requireContext(), meterId -> {
            if (navigator != null) {
                navigator.launchScanner(meterId);
            }
        });
        rv.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_choose_meter), true);
        }
        repository.loadHomeDashboard(data -> {
            if (!isAdded()) {
                return;
            }
            List<MeterWithLastReading> sorted = new ArrayList<>(data.meters);
            sorted.sort(Comparator
                    .comparing((MeterWithLastReading m) -> m.meter.groupName.trim().isEmpty())
                    .thenComparing(m -> LocaleHelper.getDisplayGroupName(requireContext(), m.meter.groupName)));
            adapter.submitList(sorted);
            tvEmpty.setVisibility(sorted.isEmpty() ? View.VISIBLE : View.GONE);
        });
        repository.loadExperimentCount(count -> {
            if (!isAdded()) {
                return;
            }
            tvExperimentCardSub.setText(getString(R.string.experiment_card_subtitle, count));
        });
    }

    private static final class ChooseAdapter extends RecyclerView.Adapter<ChooseAdapter.VH> {

        interface OnPick {
            void onPick(long meterId);
        }

        private final List<MeterWithLastReading> list = new ArrayList<>();
        private final AppPreferences prefs;
        private final OnPick onPick;

        ChooseAdapter(@NonNull Context context, @NonNull OnPick onPick) {
            this.prefs = new AppPreferences(context);
            this.onPick = onPick;
        }

        void submitList(List<MeterWithLastReading> items) {
            list.clear();
            list.addAll(items);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_choose_meter, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Context ctx = holder.itemView.getContext();
            MeterWithLastReading item = list.get(position);
            MeterType type = MeterType.fromCode(item.meter.type);

            holder.badgeContainer.setBackgroundTintList(
                    ColorStateList.valueOf(MetersAdapter.badgeBgColor(ctx, type)));
            holder.ivIcon.setImageResource(type.iconRes);
            holder.ivIcon.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, type.colorRes)));

            holder.tvName.setText(LocaleHelper.getDisplayMeterName(ctx, item.meter));

            StringBuilder meta = new StringBuilder();
            String groupDisplay = LocaleHelper.getDisplayGroupName(ctx, item.meter.groupName);
            if (!groupDisplay.isEmpty()) {
                meta.append(groupDisplay).append(" · ");
            }
            if (!item.meter.accountNumber.trim().isEmpty()) {
                boolean revealed = prefs.isAccountRevealed(item.meter.id);
                meta.append(MeterHelper.formatAccountDisplay(item.meter.accountNumber, revealed))
                        .append(" · ");
            }
            meta.append(ctx.getString(item.isTakenThisMonth
                    ? R.string.status_taken_month
                    : R.string.status_not_taken_month));

            holder.tvStatus.setText(meta.toString());
            holder.itemView.setOnClickListener(v -> onPick.onPick(item.meter.id));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static final class VH extends RecyclerView.ViewHolder {
            final View badgeContainer;
            final ImageView ivIcon;
            final TextView tvName;
            final TextView tvStatus;

            VH(@NonNull View itemView) {
                super(itemView);
                badgeContainer = itemView.findViewById(R.id.badgeContainer);
                ivIcon = itemView.findViewById(R.id.ivMeterIcon);
                tvName = itemView.findViewById(R.id.tvMeterName);
                tvStatus = itemView.findViewById(R.id.tvMonthStatus);
            }
        }
    }
}
