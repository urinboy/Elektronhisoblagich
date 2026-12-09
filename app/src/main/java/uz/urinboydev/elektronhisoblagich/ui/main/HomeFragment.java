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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;

public class HomeFragment extends Fragment implements MetersAdapter.Listener {

    private static final String FILTER_ALL = "__ALL__";
    private static final String FILTER_UNGROUPED = "__UNGROUPED__";

    private MeterRepository repository;
    private MetersAdapter adapter;
    private TextView tvHeroTotal;
    private TextView tvHeroMeterCount;
    private TextView tvHeroPendingCount;
    private View hsvGroupFilter;
    private LinearLayout llGroupChips;

    private List<MeterWithLastReading> allMeters = new ArrayList<>();
    private String selectedFilter = FILTER_ALL;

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

        tvHeroTotal = view.findViewById(R.id.tvHeroTotal);
        tvHeroMeterCount = view.findViewById(R.id.tvHeroMeterCount);
        tvHeroPendingCount = view.findViewById(R.id.tvHeroPendingCount);
        hsvGroupFilter = view.findViewById(R.id.hsvGroupFilter);
        llGroupChips = view.findViewById(R.id.llGroupChips);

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
        int pending = 0;
        for (MeterWithLastReading item : filtered) {
            if (!item.isTakenThisMonth) {
                pending++;
            }
            if (item.lastReading != null && item.lastReading.paymentAmount != null) {
                total += item.lastReading.paymentAmount;
            }
        }

        tvHeroTotal.setText(TariffCalculator.formatMoney(total, getString(R.string.currency_som)));
        tvHeroMeterCount.setText(getString(R.string.hero_meter_count, filtered.size()));
        if (pending > 0) {
            tvHeroPendingCount.setText(getString(R.string.hero_pending_count, pending));
        } else {
            tvHeroPendingCount.setText(R.string.hero_all_taken);
        }

        boolean showHeaders = FILTER_ALL.equals(selectedFilter) && hasAnyGroup;
        adapter.submitGroupedList(requireContext(), filtered, showHeaders);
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
