package uz.urinboydev.elektronhisoblagich.ui.experiment;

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
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.io.File;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;
import uz.urinboydev.elektronhisoblagich.ocr.ExperimentCsvHelper;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;

public class ExperimentConfirmActivity extends BaseActivity {

    public static final String EXTRA_PHOTO_PATH = "extra_photo_path";
    public static final String EXTRA_PHOTO_NAME = "extra_photo_name";
    public static final String EXTRA_RESULT_A = "extra_result_a";
    public static final String EXTRA_RESULT_B = "extra_result_b";
    public static final String EXTRA_TIME_A_MS = "extra_time_a_ms";
    public static final String EXTRA_TIME_B_MS = "extra_time_b_ms";

    @Nullable
    private String photoPath;
    private String photoName = "";
    private String resultA = "";
    private String resultB = "";
    private long timeAMs;
    private long timeBMs;

    private EditText etActualValue;
    private MaterialButtonToggleGroup toggleMeterKind;
    private MaterialButtonToggleGroup toggleLighting;
    private MaterialButton btnSave;
    private boolean saved = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_experiment_confirm);
        applySystemBarInsets(findViewById(R.id.experimentConfirmRoot));

        photoPath = getIntent().getStringExtra(EXTRA_PHOTO_PATH);
        String nameExtra = getIntent().getStringExtra(EXTRA_PHOTO_NAME);
        if (nameExtra != null) {
            photoName = nameExtra;
        }
        String resA = getIntent().getStringExtra(EXTRA_RESULT_A);
        if (resA != null) {
            resultA = resA;
        }
        String resB = getIntent().getStringExtra(EXTRA_RESULT_B);
        if (resB != null) {
            resultB = resB;
        }
        timeAMs = getIntent().getLongExtra(EXTRA_TIME_A_MS, 0L);
        timeBMs = getIntent().getLongExtra(EXTRA_TIME_B_MS, 0L);

        if (photoPath == null) {
            finish();
            return;
        }

        configureNarrowWidth();
        bindViews();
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

        TextView tvPhotoNameBadge = findViewById(R.id.tvPhotoNameBadge);
        tvPhotoNameBadge.setText(photoName);

        ImageView ivOriginal = findViewById(R.id.ivOriginalPhoto);
        if (photoPath != null) {
            File f = new File(photoPath);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                if (bmp != null) {
                    ivOriginal.setImageBitmap(bmp);
                }
            }
        }

        TextView tvResultA = findViewById(R.id.tvResultA);
        TextView tvMetaA = findViewById(R.id.tvMetaA);
        TextView tvResultB = findViewById(R.id.tvResultB);
        TextView tvMetaB = findViewById(R.id.tvMetaB);

        tvResultA.setText(resultA.isEmpty() ? getString(R.string.experiment_none_recognized) : resultA);
        tvMetaA.setText(getString(R.string.ocr_meta_format, "A", timeAMs));
        tvResultB.setText(resultB.isEmpty() ? getString(R.string.experiment_none_recognized) : resultB);
        tvMetaB.setText(getString(R.string.ocr_meta_format, "B", timeBMs));

        etActualValue = findViewById(R.id.etActualValue);
        toggleMeterKind = findViewById(R.id.toggleMeterKind);
        toggleLighting = findViewById(R.id.toggleLighting);
        btnSave = findViewById(R.id.btnSaveExperiment);

        etActualValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String val = s.toString().trim();
                btnSave.setEnabled(!val.isEmpty() && val.matches("^\\d+$"));
            }
        });

        btnSave.setOnClickListener(v -> saveExperiment());
    }

    private void saveExperiment() {
        if (photoPath == null) {
            return;
        }
        String actual = etActualValue.getText().toString().trim();
        if (actual.isEmpty() || !actual.matches("^\\d+$")) {
            return;
        }

        String kind = toggleMeterKind.getCheckedButtonId() == R.id.btnKindElectronic
                ? ExperimentCsvHelper.KIND_ELECTRONIC
                : ExperimentCsvHelper.KIND_MECHANICAL;
        String light = toggleLighting.getCheckedButtonId() == R.id.btnLightDim
                ? ExperimentCsvHelper.LIGHT_DIM
                : ExperimentCsvHelper.LIGHT_BRIGHT;

        btnSave.setEnabled(false);
        ExperimentRecordEntity record = new ExperimentRecordEntity(
                photoName,
                photoPath,
                kind,
                light,
                actual,
                resultA,
                resultB,
                timeAMs,
                timeBMs,
                System.currentTimeMillis()
        );

        new MeterRepository(this).saveExperimentRecord(record, id -> {
            saved = true;
            Toast.makeText(this, R.string.toast_experiment_saved, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        if (isFinishing() && !saved && photoPath != null) {
            File f = new File(photoPath);
            if (f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        super.onDestroy();
    }
}
