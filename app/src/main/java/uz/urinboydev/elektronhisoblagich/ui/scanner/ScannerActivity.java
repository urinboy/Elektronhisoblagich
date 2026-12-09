package uz.urinboydev.elektronhisoblagich.ui.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.Display;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.core.UseCaseGroup;
import androidx.camera.core.ViewPort;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.concurrent.ExecutionException;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.ocr.MeterOcrProcessor;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;
import uz.urinboydev.elektronhisoblagich.ui.common.ScannerOverlayView;
import uz.urinboydev.elektronhisoblagich.ui.experiment.ExperimentConfirmActivity;

public class ScannerActivity extends BaseActivity {

    public static final String EXTRA_METER_ID = "extra_meter_id";
    public static final String EXTRA_EXPERIMENT_MODE = "extra_experiment_mode";

    private long meterId;
    private boolean experimentMode;
    private PreviewView previewView;
    private ScannerOverlayView scannerOverlay;
    private View viewFlash;
    private View layoutPermissionFallback;
    private ProgressBar progressCapture;
    private MaterialButton btnTorch;
    private MaterialButton btnCapture;
    private TextView chipOcrMethod;
    private TextView tvMeterHeader;

    @Nullable
    private ImageCapture imageCapture;
    @Nullable
    private Camera camera;
    private boolean torchOn = false;
    private boolean capturing = false;

    private MeterOcrProcessor ocrProcessor;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    layoutPermissionFallback.setVisibility(View.GONE);
                    startCamera();
                } else {
                    layoutPermissionFallback.setVisibility(View.VISIBLE);
                    btnTorch.setEnabled(false);
                    btnCapture.setEnabled(false);
                }
            });

    private final ActivityResultLauncher<Intent> confirmLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = new Intent();
                    data.putExtra(EXTRA_METER_ID, meterId);
                    setResult(RESULT_OK, data);
                    finish();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        applySystemBarInsets(findViewById(R.id.scannerRoot));

        meterId = getIntent().getLongExtra(EXTRA_METER_ID, -1L);
        experimentMode = getIntent().getBooleanExtra(EXTRA_EXPERIMENT_MODE, false);
        if (!experimentMode && meterId <= 0L) {
            finish();
            return;
        }

        ocrProcessor = new MeterOcrProcessor(this);
        configureNarrowWidth();
        bindViews();
        if (!experimentMode) {
            loadMeterHeader();
        } else {
            tvMeterHeader.setText(R.string.title_experiment);
        }
        checkPermissionAndStartCamera();
    }

    private void configureNarrowWidth() {
        if (!getResources().getBoolean(R.bool.is_tablet)
                || getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
            return;
        }
        View container = findViewById(R.id.narrowContainer);
        ViewGroup.LayoutParams lp = container.getLayoutParams();
        lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
        container.setLayoutParams(lp);
    }

    private void bindViews() {
        previewView = findViewById(R.id.previewView);
        scannerOverlay = findViewById(R.id.scannerOverlay);
        viewFlash = findViewById(R.id.viewFlash);
        layoutPermissionFallback = findViewById(R.id.layoutPermissionFallback);
        progressCapture = findViewById(R.id.progressCapture);
        btnTorch = findViewById(R.id.btnTorch);
        btnCapture = findViewById(R.id.btnCapture);
        chipOcrMethod = findViewById(R.id.chipOcrMethod);
        tvMeterHeader = findViewById(R.id.tvMeterHeader);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnGrantCamera).setOnClickListener(
                v -> cameraPermissionLauncher.launch(Manifest.permission.CAMERA));

        updateOcrMethodChip();
        if (experimentMode) {
            chipOcrMethod.setText(R.string.experiment_badge_ab);
            chipOcrMethod.setClickable(false);
        } else {
            chipOcrMethod.setOnClickListener(v -> {
                String next = AppPreferences.OCR_METHOD_B.equals(appPreferences.getOcrMethod())
                        ? AppPreferences.OCR_METHOD_A
                        : AppPreferences.OCR_METHOD_B;
                appPreferences.setOcrMethod(next);
                updateOcrMethodChip();
            });
        }

        btnTorch.setOnClickListener(v -> toggleTorch());
        btnCapture.setOnClickListener(v -> captureAndRecognize());
        View btnManual = findViewById(R.id.btnManualInput);
        if (experimentMode) {
            btnManual.setVisibility(View.GONE);
        } else {
            btnManual.setOnClickListener(v -> openConfirm(null, "", true, 0L, ""));
        }
    }

    private void loadMeterHeader() {
        new MeterRepository(this).loadMeterAndTariff(meterId, data -> {
            if (data.meter != null) {
                tvMeterHeader.setText(LocaleHelper.getDisplayMeterName(this, data.meter));
            }
        });
    }

    private void updateOcrMethodChip() {
        String method = appPreferences.getOcrMethod();
        chipOcrMethod.setText(AppPreferences.OCR_METHOD_A.equals(method)
                ? R.string.ocr_method_a
                : R.string.ocr_method_b);
    }

    private void checkPermissionAndStartCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            layoutPermissionFallback.setVisibility(View.GONE);
            startCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        ListenableFuture<ProcessCameraProvider> providerFuture = ProcessCameraProvider.getInstance(this);
        providerFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = providerFuture.get();
                if (previewView.getWidth() > 0 && previewView.getHeight() > 0) {
                    bindCameraUseCases(cameraProvider);
                } else {
                    previewView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                        @Override
                        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
                            if (right - left > 0 && bottom - top > 0) {
                                previewView.removeOnLayoutChangeListener(this);
                                bindCameraUseCases(cameraProvider);
                            }
                        }
                    });
                }
            } catch (ExecutionException | InterruptedException | IllegalArgumentException e) {
                layoutPermissionFallback.setVisibility(View.VISIBLE);
                btnCapture.setEnabled(false);
                btnTorch.setEnabled(false);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraUseCases(@NonNull ProcessCameraProvider cameraProvider) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            Display display = previewView.getDisplay();
            int rotation = display != null ? display.getRotation() : Surface.ROTATION_0;

            Preview preview = new Preview.Builder()
                    .setTargetRotation(rotation)
                    .build();
            preview.setSurfaceProvider(previewView.getSurfaceProvider());

            imageCapture = new ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setTargetRotation(rotation)
                    .build();

            ViewPort viewPort = previewView.getViewPort(rotation);
            UseCaseGroup.Builder groupBuilder = new UseCaseGroup.Builder()
                    .addUseCase(preview)
                    .addUseCase(imageCapture);
            if (viewPort != null) {
                groupBuilder.setViewPort(viewPort);
            }

            cameraProvider.unbindAll();
            camera = cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    groupBuilder.build()
            );

            boolean hasFlash = camera.getCameraInfo().hasFlashUnit();
            btnTorch.setEnabled(hasFlash);
            btnCapture.setEnabled(true);
        } catch (IllegalArgumentException e) {
            layoutPermissionFallback.setVisibility(View.VISIBLE);
            btnCapture.setEnabled(false);
            btnTorch.setEnabled(false);
        }
    }

    private void toggleTorch() {
        if (camera == null || !camera.getCameraInfo().hasFlashUnit()) {
            return;
        }
        torchOn = !torchOn;
        camera.getCameraControl().enableTorch(torchOn);
        btnTorch.setText(torchOn ? R.string.btn_torch_off : R.string.btn_torch_on);
        btnTorch.setIconResource(torchOn ? R.drawable.ic_flash_off : R.drawable.ic_flash);
    }

    private void captureAndRecognize() {
        if (imageCapture == null || capturing) {
            return;
        }
        capturing = true;
        btnCapture.setEnabled(false);
        progressCapture.setVisibility(View.VISIBLE);
        triggerFlashEffect();

        File tempFile = new File(getCacheDir(), "capture_" + System.currentTimeMillis() + ".jpg");
        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(tempFile).build();

        RectF cropRect = scannerOverlay.getNormalizedCropRect();
        String method = appPreferences.getOcrMethod();

        imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                        if (experimentMode) {
                            ocrProcessor.processExperimentFile(tempFile, cropRect, result -> {
                                capturing = false;
                                btnCapture.setEnabled(true);
                                progressCapture.setVisibility(View.GONE);
                                Intent intent = new Intent(ScannerActivity.this, ExperimentConfirmActivity.class);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_PHOTO_PATH, result.originalPhotoPath);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_PHOTO_NAME, result.photoName);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_RESULT_A, result.resultA);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_RESULT_B, result.resultB);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_TIME_A_MS, result.timeAMs);
                                intent.putExtra(ExperimentConfirmActivity.EXTRA_TIME_B_MS, result.timeBMs);
                                confirmLauncher.launch(intent);
                            });
                        } else {
                            ocrProcessor.processCapturedFile(tempFile, cropRect, method, result -> {
                                capturing = false;
                                btnCapture.setEnabled(true);
                                progressCapture.setVisibility(View.GONE);
                                openConfirm(
                                        result.photoPath,
                                        result.recognizedDigits,
                                        false,
                                        result.processingTimeMs,
                                        result.method
                                );
                            });
                        }
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        if (tempFile.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            tempFile.delete();
                        }
                        capturing = false;
                        btnCapture.setEnabled(true);
                        progressCapture.setVisibility(View.GONE);
                        Toast.makeText(ScannerActivity.this, exception.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void triggerFlashEffect() {
        viewFlash.setAlpha(0.75f);
        viewFlash.animate().alpha(0f).setDuration(300L).start();
    }

    private void openConfirm(@Nullable String photoPath,
                             @NonNull String recognizedDigits,
                             boolean manual,
                             long processingTimeMs,
                             @NonNull String ocrMethod) {
        Intent intent = new Intent(this, ConfirmReadingActivity.class);
        intent.putExtra(ConfirmReadingActivity.EXTRA_METER_ID, meterId);
        intent.putExtra(ConfirmReadingActivity.EXTRA_PHOTO_PATH, photoPath);
        intent.putExtra(ConfirmReadingActivity.EXTRA_RECOGNIZED_DIGITS, recognizedDigits);
        intent.putExtra(ConfirmReadingActivity.EXTRA_IS_MANUAL, manual);
        intent.putExtra(ConfirmReadingActivity.EXTRA_PROCESSING_MS, processingTimeMs);
        intent.putExtra(ConfirmReadingActivity.EXTRA_OCR_METHOD, ocrMethod);
        confirmLauncher.launch(intent);
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            File[] cached = getCacheDir().listFiles();
            if (cached != null) {
                for (File f : cached) {
                    if (f.isFile() && f.getName().startsWith("capture_") && f.getName().endsWith(".jpg")) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        }
        if (ocrProcessor != null) {
            ocrProcessor.close();
        }
        super.onDestroy();
    }
}
