package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import android.content.Intent;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.ui.common.AppBottomSheet;
import uz.urinboydev.elektronhisoblagich.ui.experiment.ExperimentActivity;

public class TariffFragment extends Fragment {

    private MeterRepository repository;
    private TariffAdapter adapter;
    private TextView tvExperimentSubtitle;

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
        return inflater.inflate(R.layout.fragment_tariff, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new MeterRepository(requireContext());

        RecyclerView rv = view.findViewById(R.id.rvTariffs);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), computeSpanCount()));
        adapter = new TariffAdapter(tariff -> repository.updateTariff(tariff));
        rv.setAdapter(adapter);

        tvExperimentSubtitle = view.findViewById(R.id.tvExperimentSubtitle);
        tvExperimentSubtitle.setText(getString(R.string.experiment_card_subtitle, 0));

        view.findViewById(R.id.btnOpenExperiment).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ExperimentActivity.class)));

        view.findViewById(R.id.btnResetSample).setOnClickListener(v ->
                AppBottomSheet.showConfirm(
                        requireContext(),
                        getString(R.string.reset_confirm_title),
                        getString(R.string.reset_confirm_message),
                        getString(R.string.btn_confirm_reset),
                        getString(R.string.btn_cancel),
                        true,
                        () -> repository.resetToSampleData(unused -> {
                            if (!isAdded()) {
                                return;
                            }
                            Toast.makeText(requireContext(), R.string.toast_sample_restored, Toast.LENGTH_SHORT).show();
                            if (navigator != null) {
                                navigator.openHome();
                            }
                        })
                ));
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
            navigator.updateTopBar(getString(R.string.title_tariff), false);
        }
        repository.loadAllTariffs(list -> {
            if (!isAdded()) {
                return;
            }
            List<TariffEntity> sorted = new ArrayList<>(list);
            Collections.sort(sorted, Comparator.comparingInt(t -> MeterType.fromCode(t.meterType).ordinal()));
            adapter.submit(sorted);
        });
        repository.loadExperimentCount(count -> {
            if (!isAdded() || tvExperimentSubtitle == null) {
                return;
            }
            tvExperimentSubtitle.setText(getString(R.string.experiment_card_subtitle, count));
        });
    }
}
