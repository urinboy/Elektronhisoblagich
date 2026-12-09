package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.ui.common.AppBottomSheet;
import uz.urinboydev.elektronhisoblagich.ui.common.DrumCounterView;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;
import uz.urinboydev.elektronhisoblagich.ui.common.MonthlyBarChartView;

public class HistoryFragment extends Fragment {

    private static final String ARG_METER_ID = "arg_meter_id";

    public static HistoryFragment newInstance(long meterId) {
        HistoryFragment fragment = new HistoryFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_METER_ID, meterId);
        fragment.setArguments(args);
        return fragment;
    }

    private long meterId;
    private MeterRepository repository;
    private AppPreferences prefs;
    private ReadingsAdapter readingsAdapter;

    private View badgeContainer;
    private ImageView ivMeterIcon;
    private TextView tvMeterName;
    private TextView tvMeterMeta;
    private View chipHistoryGroup;
    private TextView tvHistoryGroup;
    private View layoutHistoryAccount;
    private TextView tvHistoryAccountLabel;
    private TextView tvHistoryAccountValue;
    private ImageView ivHistoryToggleAccount;
    private DrumCounterView drumHistory;
    private TextView tvChartTitle;
    private MonthlyBarChartView barChart;
    private TextView tvChartEmpty;
    private TextView tvReadingsEmpty;

    @Nullable
    private MeterEntity currentMeter;
    private String currentDisplayName = "";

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
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        meterId = getArguments() != null ? getArguments().getLong(ARG_METER_ID, -1L) : -1L;
        repository = new MeterRepository(requireContext());
        prefs = new AppPreferences(requireContext());

        badgeContainer = view.findViewById(R.id.badgeContainer);
        ivMeterIcon = view.findViewById(R.id.ivMeterIcon);
        tvMeterName = view.findViewById(R.id.tvMeterName);
        tvMeterMeta = view.findViewById(R.id.tvMeterMeta);
        chipHistoryGroup = view.findViewById(R.id.chipHistoryGroup);
        tvHistoryGroup = view.findViewById(R.id.tvHistoryGroup);
        layoutHistoryAccount = view.findViewById(R.id.layoutHistoryAccount);
        tvHistoryAccountLabel = view.findViewById(R.id.tvHistoryAccountLabel);
        tvHistoryAccountValue = view.findViewById(R.id.tvHistoryAccountValue);
        ivHistoryToggleAccount = view.findViewById(R.id.ivHistoryToggleAccount);
        drumHistory = view.findViewById(R.id.drumHistory);
        tvChartTitle = view.findViewById(R.id.tvChartTitle);
        barChart = view.findViewById(R.id.barChart);
        tvChartEmpty = view.findViewById(R.id.tvChartEmpty);
        tvReadingsEmpty = view.findViewById(R.id.tvReadingsEmpty);

        RecyclerView rv = view.findViewById(R.id.rvReadings);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        readingsAdapter = new ReadingsAdapter(this::showPhotoIfAvailable);
        rv.setAdapter(readingsAdapter);

        view.findViewById(R.id.btnEditMeter).setOnClickListener(v -> openEditSheet());

        view.findViewById(R.id.btnTakeNewReading).setOnClickListener(v -> {
            if (navigator != null) {
                navigator.launchScanner(meterId);
            }
        });

        view.findViewById(R.id.btnAskDelete).setOnClickListener(v ->
                AppBottomSheet.showConfirm(
                        requireContext(),
                        getString(R.string.btn_delete_meter),
                        getString(R.string.delete_confirm_message, currentDisplayName),
                        getString(R.string.btn_confirm_delete),
                        getString(R.string.btn_cancel),
                        true,
                        () -> repository.deleteMeter(meterId, unused -> {
                            if (!isAdded()) {
                                return;
                            }
                            Toast.makeText(requireContext(), R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                            if (navigator != null) {
                                navigator.openHome();
                            }
                        })
                ));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    public void loadHistory() {
        if (!isAdded() || repository == null || meterId <= 0L) {
            return;
        }
        repository.loadMeterHistory(meterId, data -> {
            if (!isAdded()) {
                return;
            }
            MeterEntity meter = data.meter;
            if (meter == null) {
                if (navigator != null) {
                    navigator.openHome();
                }
                return;
            }
            currentMeter = meter;

            Context ctx = requireContext();
            MeterType type = MeterType.fromCode(meter.type);
            String displayName = LocaleHelper.getDisplayMeterName(ctx, meter);

            if (navigator != null) {
                navigator.updateTopBar(displayName, true);
            }

            int tintColor = ContextCompat.getColor(ctx, type.colorRes);
            badgeContainer.setBackgroundTintList(
                    ColorStateList.valueOf(MetersAdapter.badgeBgColor(ctx, type)));
            ivMeterIcon.setImageResource(type.iconRes);
            ivMeterIcon.setImageTintList(ColorStateList.valueOf(tintColor));

            tvMeterName.setText(displayName);
            ReadingEntity last = data.readingsDesc.isEmpty() ? null : data.readingsDesc.get(0);
            String typeLabel = ctx.getString(type.labelRes);
            tvMeterMeta.setText(last != null ? typeLabel + " · " + last.dateText : typeLabel);

            bindGroupAndAccount(meter);

            String unitStr = ctx.getString(type.unitRes);
            drumHistory.setUnitText(unitStr);
            drumHistory.setValue(last != null ? last.value : 0L, true);
            tvChartTitle.setText(ctx.getString(R.string.monthly_usage_title, unitStr));
            barChart.setBarColor(tintColor);

            List<MonthlyBarChartView.BarEntry> chartEntries = new ArrayList<>();
            for (ReadingEntity r : data.readingsAsc) {
                if (r.usage != null) {
                    String shortDate = r.dateText.length() >= 5 ? r.dateText.substring(0, 5) : r.dateText;
                    chartEntries.add(new MonthlyBarChartView.BarEntry(r.usage, shortDate));
                }
            }
            if (chartEntries.size() > 6) {
                chartEntries = chartEntries.subList(chartEntries.size() - 6, chartEntries.size());
            }
            if (chartEntries.isEmpty()) {
                barChart.setVisibility(View.GONE);
                tvChartEmpty.setVisibility(View.VISIBLE);
            } else {
                barChart.setVisibility(View.VISIBLE);
                tvChartEmpty.setVisibility(View.GONE);
                barChart.setEntries(chartEntries);
            }

            readingsAdapter.submit(data.readingsDesc, type);
            tvReadingsEmpty.setVisibility(data.readingsDesc.isEmpty() ? View.VISIBLE : View.GONE);
            currentDisplayName = displayName;
        });
    }

    private void bindGroupAndAccount(@NonNull MeterEntity meter) {
        Context ctx = requireContext();
        String groupDisplay = LocaleHelper.getDisplayGroupName(ctx, meter.groupName);
        if (groupDisplay.isEmpty()) {
            chipHistoryGroup.setVisibility(View.GONE);
        } else {
            chipHistoryGroup.setVisibility(View.VISIBLE);
            tvHistoryGroup.setText(groupDisplay);
        }

        String acc = meter.accountNumber.trim();
        if (acc.isEmpty()) {
            tvHistoryAccountLabel.setVisibility(View.GONE);
            tvHistoryAccountValue.setText(R.string.account_number_none);
            tvHistoryAccountValue.setTextColor(ContextCompat.getColor(ctx, R.color.app_muted));
            ivHistoryToggleAccount.setVisibility(View.GONE);
            layoutHistoryAccount.setOnClickListener(v -> openEditSheet());
        } else {
            boolean revealed = prefs.isAccountRevealed(meter.id);
            tvHistoryAccountLabel.setVisibility(View.VISIBLE);
            tvHistoryAccountValue.setText(MeterHelper.formatAccountDisplay(acc, revealed));
            tvHistoryAccountValue.setTextColor(ContextCompat.getColor(ctx, R.color.app_ink));
            ivHistoryToggleAccount.setVisibility(View.VISIBLE);
            ivHistoryToggleAccount.setImageResource(revealed ? R.drawable.ic_eye_off : R.drawable.ic_eye);
            layoutHistoryAccount.setOnClickListener(v -> {
                prefs.toggleAccountRevealed(meter.id);
                bindGroupAndAccount(meter);
            });
        }
    }

    private void openEditSheet() {
        if (currentMeter == null) {
            return;
        }
        MeterEntity meter = currentMeter;
        String displayName = LocaleHelper.getDisplayMeterName(requireContext(), meter);
        repository.loadDistinctGroups(groups -> {
            if (!isAdded()) {
                return;
            }
            AppBottomSheet.showEditMeter(
                    requireContext(),
                    displayName,
                    meter.accountNumber,
                    meter.groupName,
                    groups,
                    (newName, newAccount, newGroupKey) ->
                            repository.updateMeterDetails(meter.id, newName, newAccount, newGroupKey, unused -> {
                                if (!isAdded()) {
                                    return;
                                }
                                Toast.makeText(requireContext(), R.string.toast_meter_updated, Toast.LENGTH_SHORT).show();
                                loadHistory();
                            })
            );
        });
    }

    private void showPhotoIfAvailable(@NonNull ReadingEntity reading) {
        if (reading.photoPath == null) {
            return;
        }
        File file = new File(reading.photoPath);
        if (!file.exists()) {
            return;
        }
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
        if (bmp == null) {
            return;
        }
        AppBottomSheet.showPhotoPreview(
                requireContext(),
                getString(R.string.photo_dialog_title),
                bmp,
                null,
                null
        );
    }
}
