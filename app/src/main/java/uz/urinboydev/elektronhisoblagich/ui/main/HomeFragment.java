package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;

public class HomeFragment extends Fragment implements MetersAdapter.Listener {

    private MeterRepository repository;
    private MetersAdapter adapter;
    private TextView tvHeroTotal;
    private TextView tvHeroMeterCount;
    private TextView tvHeroPendingCount;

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

        RecyclerView rv = view.findViewById(R.id.rvMeters);
        int spanCount = computeSpanCount();
        rv.setLayoutManager(new GridLayoutManager(requireContext(), spanCount));
        adapter = new MetersAdapter(this);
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
            tvHeroTotal.setText(TariffCalculator.formatMoney(
                    data.totalLastPayment, getString(R.string.currency_som)));
            tvHeroMeterCount.setText(getString(R.string.hero_meter_count, data.meters.size()));
            if (data.pendingThisMonthCount > 0) {
                tvHeroPendingCount.setText(getString(R.string.hero_pending_count, data.pendingThisMonthCount));
            } else {
                tvHeroPendingCount.setText(R.string.hero_all_taken);
            }
            adapter.submitList(data.meters);
        });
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
            navigator.openAddMeter();
        }
    }
}
