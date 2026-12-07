package uz.urinboydev.elektronhisoblagich.ui.scanner;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;

import java.io.File;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;

public class ConfirmReadingActivity extends BaseActivity {

    public static final String EXTRA_METER_ID = "extra_meter_id";
    public static final String EXTRA_PHOTO_PATH = "extra_photo_path";
    public static final String EXTRA_RECOGNIZED_DIGITS = "extra_recognized_digits";
    public static final String EXTRA_IS_MANUAL = "extra_is_manual";
    public static final String EXTRA_PROCESSING_MS = "extra_processing_ms";
    public static final String EXTRA_OCR_METHOD = "extra_ocr_method";

    private long meterId;
    @Nullable
    private String photoPath;
    private String recognizedDigits;
    private boolean isManual;
    private long processingTimeMs;
    private String ocrMethod;

    private MeterRepository repository;
    @Nullable
    private MeterEntity meter;
    @Nullable
    private ReadingEntity lastReading;
    @Nullable
    private TariffEntity tariff;

    private EditText etValue;
    private TextView tvWarning;
    private View cardCalcPreview;
    private TextView tvPreviewUsage;
    private TextView tvPreviewPayment;
    private TextView tvFirstReadingNote;
    private MaterialButton btnSave;
    private boolean saved = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_reading);
        applySystemBarInsets(findViewById(R.id.confirmRoot));

        meterId = getIntent().getLongExtra(EXTRA_METER_ID, -1L);
        photoPath = getIntent().getStringExtra(EXTRA_PHOTO_PATH);
        recognizedDigits = getIntent().getStringExtra(EXTRA_RECOGNIZED_DIGITS);
        if (recognizedDigits == null) {
            recognizedDigits = "";
        }
        isManual = getIntent().getBooleanExtra(EXTRA_IS_MANUAL, false);
        processingTimeMs = getIntent().getLongExtra(EXTRA_PROCESSING_MS, 0L);
        ocrMethod = getIntent().getStringExtra(EXTRA_OCR_METHOD);

        if (meterId <= 0L) {
            deletePhotoQuietly(photoPath);
            finish();
            return;
        }

        repository = new MeterRepository(this);
        configureNarrowWidth();
        bindViews();
        loadMeterContext();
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

        View cardPhoto = findViewById(R.id.cardPhotoPreview);
        ImageView ivPhoto = findViewById(R.id.ivCroppedPhoto);
        TextView tvMeta = findViewById(R.id.tvOcrMeta);
        TextView tvInputLabel = findViewById(R.id.tvInputLabel);

        etValue = findViewById(R.id.etReadingValue);
        tvWarning = findViewById(R.id.tvWarning);
        cardCalcPreview = findViewById(R.id.cardCalcPreview);
        tvPreviewUsage = findViewById(R.id.tvPreviewUsage);
        tvPreviewPayment = findViewById(R.id.tvPreviewPayment);
        tvFirstReadingNote = findViewById(R.id.tvFirstReadingNote);
        btnSave = findViewById(R.id.btnConfirmSave);

        if (isManual || photoPath == null) {
            cardPhoto.setVisibility(View.GONE);
            tvInputLabel.setText(R.string.confirm_label_manual);
        } else {
            cardPhoto.setVisibility(View.VISIBLE);
            tvInputLabel.setText(R.string.confirm_label_ocr);
            String methodLabel = ocrMethod != null && !ocrMethod.isEmpty() ? ocrMethod : "B";
            tvMeta.setText(getString(R.string.ocr_meta_format, methodLabel, processingTimeMs));
            File file = new File(photoPath);
            if (file.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bmp != null) {
                    ivPhoto.setImageBitmap(bmp);
                }
            }
        }

        etValue.setText(recognizedDigits);
        etValue.setSelection(recognizedDigits.length());
        etValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        });

        btnSave.setOnClickListener(v -> saveReading());
    }

    private void loadMeterContext() {
        repository.loadMeterAndTariff(meterId, data -> {
            meter = data.meter;
            tariff = data.tariff;
            if (!data.readingsDesc.isEmpty()) {
                lastReading = data.readingsDesc.get(0);
            }
            updatePreview();
        });
    }

    private void updatePreview() {
        String raw = etValue.getText().toString().trim();
        if (raw.isEmpty() || !raw.matches("^\\d+$")) {
            btnSave.setEnabled(false);
            tvWarning.setVisibility(View.VISIBLE);
            tvWarning.setText(R.string.error_digits_only);
            cardCalcPreview.setVisibility(View.GONE);
            tvFirstReadingNote.setVisibility(View.GONE);
            return;
        }

        long currentVal;
        try {
            currentVal = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            btnSave.setEnabled(false);
            tvWarning.setVisibility(View.VISIBLE);
            tvWarning.setText(R.string.error_digits_only);
            cardCalcPreview.setVisibility(View.GONE);
            tvFirstReadingNote.setVisibility(View.GONE);
            return;
        }

        if (lastReading != null && currentVal < lastReading.value) {
            btnSave.setEnabled(false);
            tvWarning.setVisibility(View.VISIBLE);
            tvWarning.setText(getString(
                    R.string.error_smaller_than_prev,
                    TariffCalculator.padReading(lastReading.value)
            ));
            cardCalcPreview.setVisibility(View.GONE);
            tvFirstReadingNote.setVisibility(View.GONE);
            return;
        }

        btnSave.setEnabled(true);
        tvWarning.setVisibility(View.GONE);

        if (lastReading == null) {
            cardCalcPreview.setVisibility(View.GONE);
            tvFirstReadingNote.setVisibility(View.VISIBLE);
        } else {
            tvFirstReadingNote.setVisibility(View.GONE);
            cardCalcPreview.setVisibility(View.VISIBLE);
            long usage = currentVal - lastReading.value;
            MeterType type = meter != null ? MeterType.fromCode(meter.type) : MeterType.ELECTRICITY;
            String unitStr = getString(type.unitRes);
            tvPreviewUsage.setText(String.format("%s %s", TariffCalculator.formatSpacedNumber(usage), unitStr));

            long pay = tariff != null
                    ? TariffCalculator.calculatePayment(usage, tariff.price1, tariff.limit1, tariff.price2)
                    : 0L;
            tvPreviewPayment.setText(TariffCalculator.formatMoney(pay, getString(R.string.currency_som)));
        }
    }

    private void saveReading() {
        String raw = etValue.getText().toString().trim();
        if (!raw.matches("^\\d+$")) {
            return;
        }
        long val = Long.parseLong(raw);
        btnSave.setEnabled(false);

        repository.saveReading(
                meterId,
                val,
                photoPath,
                isManual ? null : recognizedDigits,
                processingTimeMs,
                isManual ? null : ocrMethod,
                success -> {
                    if (success) {
                        saved = true;
                        Toast.makeText(this, R.string.toast_reading_saved, Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        btnSave.setEnabled(true);
                        updatePreview();
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {
        if (isFinishing() && !saved) {
            deletePhotoQuietly(photoPath);
        }
        super.onDestroy();
    }

    private void deletePhotoQuietly(@Nullable String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
