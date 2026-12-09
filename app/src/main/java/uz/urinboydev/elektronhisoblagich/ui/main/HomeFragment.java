package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.TransitionManager;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;

public class HomeFragment extends Fragment implements MetersAdapter.Listener {

    private static final String FILTER_ALL = "__ALL__";
    private static final String FILTER_UNGROUPED = "__UNGROUPED__";

    private MeterRepository repository;
    private MetersAdapter adapter;
    private ViewGroup heroCardContainer;
    private TextView tvHeroScope;
    private View viewHeroProgressDot;
    private TextView tvHeroMonthProgress;
    private TextView tvHeroTotal;
    private View layoutHeroBreakdown;
    private View barSegmentEl;
    private View barSegmentGas;
    private View barSegmentWater;
    private View legendEl;
    private View legendGas;
    private View legendWater;
    private TextView tvHeroElAmount;
    private TextView tvHeroGasAmount;
    private TextView tvHeroWaterAmount;
    private TextView tvHeroMeterCount;
    private View viewHeroStatusDot;
    private TextView tvHeroPendingCount;
    private View hsvGroupFilter;
    private LinearLayout llGroupChips;

    private List<MeterWithLastReading> allMeters = new ArrayList<>();
    private String selectedFilter = FILTER_ALL;
    private boolean heroHasRendered = false;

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
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new MeterRepository(requireContext());

        heroCardContainer = view.findViewById(R.id.heroCardContainer);
        tvHeroScope = view.findViewById(R.id.tvHeroScope);
        viewHeroProgressDot = view.findViewById(R.id.viewHeroProgressDot);
        tvHeroMonthProgress = view.findViewById(R.id.tvHeroMonthProgress);
        tvHeroTotal = view.findViewById(R.id.tvHeroTotal);
        layoutHeroBreakdown = view.findViewById(R.id.layoutHeroBreakdown);
        View barHeroBreakdown = view.findViewById(R.id.barHeroBreakdown);
        barSegmentEl = view.findViewById(R.id.barSegmentEl);
        barSegmentGas = view.findViewById(R.id.barSegmentGas);
        barSegmentWater = view.findViewById(R.id.barSegmentWater);
        legendEl = view.findViewById(R.id.legendEl);
        legendGas = view.findViewById(R.id.legendGas);
        legendWater = view.findViewById(R.id.legendWater);
        tvHeroElAmount = view.findViewById(R.id.tvHeroElAmount);
        tvHeroGasAmount = view.findViewById(R.id.tvHeroGasAmount);
        tvHeroWaterAmount = view.findViewById(R.id.tvHeroWaterAmount);
        tvHeroMeterCount = view.findViewById(R.id.tvHeroMeterCount);
        viewHeroStatusDot = view.findViewById(R.id.viewHeroStatusDot);
        tvHeroPendingCount = view.findViewById(R.id.tvHeroPendingCount);
        hsvGroupFilter = view.findViewById(R.id.hsvGroupFilter);
        llGroupChips = view.findViewById(R.id.llGroupChips);

        heroCardContainer.setClipToOutline(true);
        barHeroBreakdown.setClipToOutline(true);
        heroHasRendered = false;

        RecyclerView rv = view.findViewById(R.id.rvMeters);
        int spanCount = computeSpanCount();
        GridLayoutManager glm = new GridLayoutManager(requireContext(), spanCount);
        adapter = new MetersAdapter(requireContext(), this);
        glm.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.isFullSpan(position) ? spanCount : 1;
            }
        });
        rv.setLayoutManager(glm);
        rv.setAdapter(adapter);
    }

    private int computeSpanCount() {
        int swDp = getResources().getConfiguration().screenWidthDp;
        if (swDp >= 1024) {
            return 3;
        }
        if (swDp >= 600) {
            return 2;
        }
        return 1;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_meters), false);
        }
        loadData();
    }

    public void loadData() {
        if (!isAdded() || repository == null) {
            return;
        }
        repository.loadHomeDashboard(data -> {
            if (!isAdded()) {
                return;
            }
            allMeters = data.meters;
            renderGroupChips();
            applyFilter();
        });
    }

    private void renderGroupChips() {
        Context ctx = requireContext();
        LinkedHashSet<String> groupKeys = new LinkedHashSet<>();
        boolean hasUngrouped = false;
        for (MeterWithLastReading item : allMeters) {
            String key = item.meter.groupName.trim();
            if (key.isEmpty()) {
                hasUngrouped = true;
            } else {
                groupKeys.add(key);
            }
        }

        if (groupKeys.isEmpty()) {
            selectedFilter = FILTER_ALL;
            hsvGroupFilter.setVisibility(View.GONE);
            llGroupChips.removeAllViews();
            return;
        }

        if (!FILTER_ALL.equals(selectedFilter)
                && !(FILTER_UNGROUPED.equals(selectedFilter) && hasUngrouped)
                && !groupKeys.contains(selectedFilter)) {
            selectedFilter = FILTER_ALL;
        }

        hsvGroupFilter.setVisibility(View.VISIBLE);
        llGroupChips.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);

        addFilterChip(inflater, FILTER_ALL, getString(R.string.group_filter_all));
        for (String key : groupKeys) {
            addFilterChip(inflater, key, LocaleHelper.getDisplayGroupName(ctx, key));
        }
        if (hasUngrouped) {
            addFilterChip(inflater, FILTER_UNGROUPED, getString(R.string.group_ungrouped));
        }
    }

    private void addFilterChip(@NonNull LayoutInflater inflater,
                               @NonNull String filterKey,
                               @NonNull String label) {
        Context ctx = requireContext();
        TextView chip = (TextView) inflater.inflate(R.layout.item_group_chip, llGroupChips, false);
        chip.setText(label);
        boolean active = filterKey.equals(selectedFilter);
        int bgColor = ContextCompat.getColor(ctx, active ? R.color.app_accent : R.color.app_card);
        int textColor = ContextCompat.getColor(ctx, active ? R.color.app_on_accent : R.color.app_muted);
        chip.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        chip.setTextColor(textColor);
        chip.setOnClickListener(v -> {
            if (!filterKey.equals(selectedFilter)) {
                selectedFilter = filterKey;
                renderGroupChips();
                applyFilter();
            }
        });
        llGroupChips.addView(chip);
    }

    private void applyFilter() {
        Context ctx = requireContext();
        if (heroHasRendered) {
            TransitionManager.beginDelayedTransition(heroCardContainer);
        }
        heroHasRendered = true;

        List<MeterWithLastReading> filtered = new ArrayList<>();
        boolean hasAnyGroup = false;
        for (MeterWithLastReading item : allMeters) {
            String key = item.meter.groupName.trim();
            if (!key.isEmpty()) {
                hasAnyGroup = true;
            }
            if (FILTER_ALL.equals(selectedFilter)
                    || (FILTER_UNGROUPED.equals(selectedFilter) && key.isEmpty())
                    || selectedFilter.equals(key)) {
                filtered.add(item);
            }
        }

        long total = 0L;
        long elTotal = 0L;
        long gasTotal = 0L;
        long waterTotal = 0L;
        int pending = 0;
        for (MeterWithLastReading item : filtered) {
            if (!item.isTakenThisMonth) {
                pending++;
            }
            if (item.lastReading != null && item.lastReading.paymentAmount != null) {
                long payment = Math.max(0L, item.lastReading.paymentAmount);
                total += payment;
                MeterType type = MeterType.fromCode(item.meter.type);
                if (type == MeterType.ELECTRICITY) {
                    elTotal += payment;
                } else if (type == MeterType.GAS) {
                    gasTotal += payment;
                } else if (type == MeterType.WATER) {
                    waterTotal += payment;
                }
            }
        }

        int count = filtered.size();
        int taken = count - pending;
        String scopeLabel;
        if (FILTER_ALL.equals(selectedFilter)) {
            scopeLabel = getString(R.string.group_filter_all);
        } else if (FILTER_UNGROUPED.equals(selectedFilter)) {
            scopeLabel = getString(R.string.group_ungrouped);
        } else {
            scopeLabel = LocaleHelper.getDisplayGroupName(ctx, selectedFilter);
        }
        tvHeroScope.setText(scopeLabel);
        tvHeroMonthProgress.setText(getString(R.string.hero_month_progress, taken, count));

        int statusColor = ContextCompat.getColor(ctx,
                (count > 0 && pending == 0) ? R.color.hero_status_ok : R.color.hero_status_warn);
        viewHeroProgressDot.setBackgroundTintList(ColorStateList.valueOf(statusColor));
        viewHeroStatusDot.setBackgroundTintList(ColorStateList.valueOf(statusColor));

        tvHeroTotal.setText(TariffCalculator.formatMoney(total, getString(R.string.currency_som)));
        tvHeroMeterCount.setText(getString(R.string.hero_stat_meters_value, count));
        if (count == 0) {
            viewHeroStatusDot.setVisibility(View.GONE);
            tvHeroPendingCount.setText("—");
        } else if (pending > 0) {
            viewHeroStatusDot.setVisibility(View.VISIBLE);
            tvHeroPendingCount.setText(getString(R.string.hero_stat_pending_short, pending));
        } else {
            viewHeroStatusDot.setVisibility(View.VISIBLE);
            tvHeroPendingCount.setText(R.string.hero_stat_all_done_short);
        }

        bindUtilityBreakdown(elTotal, gasTotal, waterTotal);

        boolean showHeaders = FILTER_ALL.equals(selectedFilter) && hasAnyGroup;
        adapter.submitGroupedList(ctx, filtered, showHeaders);
    }

    private void bindUtilityBreakdown(long elTotal, long gasTotal, long waterTotal) {
        long sum = elTotal + gasTotal + waterTotal;
        if (sum <= 0L) {
            layoutHeroBreakdown.setVisibility(View.GONE);
            return;
        }
        layoutHeroBreakdown.setVisibility(View.VISIBLE);
        String suffix = getString(R.string.currency_som);
        updateBreakdownSegment(barSegmentEl, legendEl, tvHeroElAmount, elTotal, suffix);
        updateBreakdownSegment(barSegmentGas, legendGas, tvHeroGasAmount, gasTotal, suffix);
        updateBreakdownSegment(barSegmentWater, legendWater, tvHeroWaterAmount, waterTotal, suffix);
    }

    private void updateBreakdownSegment(@NonNull View segment,
                                        @NonNull View legendItem,
                                        @NonNull TextView tvAmount,
                                        long amount,
                                        @NonNull String suffix) {
        if (amount <= 0L) {
            segment.setVisibility(View.GONE);
            legendItem.setVisibility(View.GONE);
            return;
        }
        segment.setVisibility(View.VISIBLE);
        legendItem.setVisibility(View.VISIBLE);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) segment.getLayoutParams();
        lp.weight = Math.max(1f, amount);
        segment.setLayoutParams(lp);
        tvAmount.setText(TariffCalculator.formatMoney(amount, suffix));
    }

    @Override
    public void onScanClicked(long meterId) {
        if (navigator != null) {
            navigator.launchScanner(meterId);
        }
    }

    @Override
    public void onHistoryClicked(long meterId) {
        if (navigator != null) {
            navigator.openHistory(meterId);
        }
    }

    @Override
    public void onAddMeterClicked() {
        if (navigator != null) {
            String preselected = (!FILTER_ALL.equals(selectedFilter) && !FILTER_UNGROUPED.equals(selectedFilter))
                    ? selectedFilter
                    : null;
            navigator.openAddMeter(preselected);
        }
    }
}
