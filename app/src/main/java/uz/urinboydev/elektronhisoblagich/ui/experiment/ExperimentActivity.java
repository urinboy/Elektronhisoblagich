package uz.urinboydev.elektronhisoblagich.ui.experiment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;
import uz.urinboydev.elektronhisoblagich.ocr.ExperimentCsvHelper;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;
import uz.urinboydev.elektronhisoblagich.ui.scanner.ScannerActivity;

public class ExperimentActivity extends BaseActivity {

    private MeterRepository repository;
    private ExperimentAdapter adapter;
    private final List<ExperimentRecordEntity> currentRecords = new ArrayList<>();

    private TextView tvProgress;
    private TextView tvMetricExact;
    private TextView tvMetricDigits;
    private TextView tvMetricTime;
    private TextView tvMetricManual;
    private TextView tvEmpty;

    private final ActivityResultLauncher<Intent> scannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> loadRecords());

    private final ActivityResultLauncher<String> createCsvLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/csv"), uri -> {
                if (uri != null) {
                    repository.exportExperimentCsv(uri, ok -> Toast.makeText(
                            this,
                            ok ? R.string.toast_export_success : R.string.toast_export_failed,
                            Toast.LENGTH_SHORT
                    ).show());
                }
            });

    private final ActivityResultLauncher<String> createZipLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/zip"), uri -> {
                if (uri != null) {
                    repository.exportExperimentZip(uri, count -> Toast.makeText(
                            this,
                            count >= 0 ? R.string.toast_export_success : R.string.toast_export_failed,
                            Toast.LENGTH_SHORT
                    ).show());
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_experiment);
        applySystemBarInsets(findViewById(R.id.experimentRoot));

        repository = new MeterRepository(this);
        configureNarrowWidth();
        bindViews();
        loadRecords();
    }

    private void configureNarrowWidth() {
        if (!getResources().getBoolean(R.bool.is_tablet)) {
            return;
        }
        View container = findViewById(R.id.narrowContainer);
        ViewGroup.LayoutParams lp = container.getLayoutParams();
        lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
        container.setLayoutParams(lp);
    }

    private void bindViews() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvProgress = findViewById(R.id.tvExperimentProgress);
        tvMetricExact = findViewById(R.id.tvMetricExact);
        tvMetricDigits = findViewById(R.id.tvMetricDigits);
        tvMetricTime = findViewById(R.id.tvMetricTime);
        tvMetricManual = findViewById(R.id.tvMetricManual);
        tvEmpty = findViewById(R.id.tvExperimentEmpty);

        RecyclerView rv = findViewById(R.id.rvExperimentRecords);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExperimentAdapter(this::showRecordDialog);
        rv.setAdapter(adapter);

        findViewById(R.id.btnCaptureExperiment).setOnClickListener(v -> {
            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra(ScannerActivity.EXTRA_EXPERIMENT_MODE, true);
            scannerLauncher.launch(intent);
        });

        findViewById(R.id.btnExportCsv).setOnClickListener(v -> {
            if (currentRecords.isEmpty()) {
                Toast.makeText(this, R.string.toast_no_experiment_data, Toast.LENGTH_SHORT).show();
                return;
            }
            createCsvLauncher.launch("tajriba_natijalari.csv");
        });

        findViewById(R.id.btnExportZip).setOnClickListener(v -> {
            if (currentRecords.isEmpty()) {
                Toast.makeText(this, R.string.toast_no_experiment_data, Toast.LENGTH_SHORT).show();
                return;
            }
            createZipLauncher.launch("tajriba_suratlari.zip");
        });

        findViewById(R.id.btnShareExperiment).setOnClickListener(v -> {
            if (currentRecords.isEmpty()) {
                Toast.makeText(this, R.string.toast_no_experiment_data, Toast.LENGTH_SHORT).show();
                return;
            }
            showShareDialog();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    private void loadRecords() {
        repository.loadExperimentRecords(records -> {
            currentRecords.clear();
            currentRecords.addAll(records);
            adapter.submitList(records);
            tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);

            ExperimentCsvHelper.Summary s = ExperimentCsvHelper.computeSummary(records);
            tvProgress.setText(getString(R.string.experiment_progress, s.totalCount));
            tvMetricExact.setText(getString(R.string.experiment_metric_exact, s.exactRateA, s.exactRateB));
            tvMetricDigits.setText(getString(R.string.experiment_metric_digits, s.avgDigitAccuracyA, s.avgDigitAccuracyB));
            tvMetricTime.setText(getString(R.string.experiment_metric_time, s.avgTimeAMs, s.avgTimeBMs));
            tvMetricManual.setText(getString(R.string.experiment_metric_manual, s.manualFixRateA, s.manualFixRateB));
        });
    }

    private void showShareDialog() {
        String[] options = {
                getString(R.string.share_csv_only),
                getString(R.string.share_zip_all)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.share_choose_format)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        repository.prepareShareCsvFile(file -> shareFile(file, "text/csv"));
                    } else {
                        repository.prepareShareZipFile(file -> shareFile(file, "application/zip"));
                    }
                })
                .show();
    }

    private void shareFile(@Nullable File file, @NonNull String mimeType) {
        if (file == null || !file.exists()) {
            Toast.makeText(this, R.string.toast_export_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                file
        );
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, getString(R.string.btn_share_experiment)));
    }

    private void showRecordDialog(@NonNull ExperimentRecordEntity record) {
        ImageView imageView = new ImageView(this);
        imageView.setAdjustViewBounds(true);
        imageView.setPadding(32, 24, 32, 16);
        File file = new File(record.photoPath);
        if (file.exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bmp != null) {
                imageView.setImageBitmap(bmp);
            }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(record.photoName)
                .setView(imageView)
                .setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(R.string.btn_confirm_delete, (d, w) -> confirmDeleteRecord(record))
                .show();
    }

    private void confirmDeleteRecord(@NonNull ExperimentRecordEntity record) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.experiment_delete_title)
                .setMessage(getString(R.string.experiment_delete_message, record.photoName))
                .setPositiveButton(R.string.btn_confirm_delete, (d, w) ->
                        repository.deleteExperimentRecord(record.id, unused -> {
                            Toast.makeText(this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                            loadRecords();
                        }))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
