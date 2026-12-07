package uz.urinboydev.elektronhisoblagich.ocr;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.exifinterface.media.ExifInterface;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uz.urinboydev.elektronhisoblagich.data.AppPreferences;

public class MeterOcrProcessor {

    public interface Callback {
        void onComplete(@NonNull OcrResult result);
    }

    private final Context appContext;
    private final TextRecognizer recognizer;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public MeterOcrProcessor(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }

    public void processCapturedFile(@NonNull File rawPhotoFile,
                                    @NonNull RectF normalizedCropRect,
                                    @NonNull String method,
                                    @NonNull Callback callback) {
        long startTime = SystemClock.elapsedRealtime();
        executor.execute(() -> {
            Bitmap oriented = decodeWithExifRotation(rawPhotoFile);
            if (oriented == null) {
                long elapsed = SystemClock.elapsedRealtime() - startTime;
                mainHandler.post(() -> callback.onComplete(
                        new OcrResult("", "", rawPhotoFile.getAbsolutePath(), elapsed, method)));
                return;
            }

            Bitmap cropped = cropNormalized(oriented, normalizedCropRect);
            String savedCropPath = saveBitmapToAppStorage(cropped, "crop_" + System.currentTimeMillis() + ".jpg");

            Bitmap targetForMlKit;
            if (AppPreferences.OCR_METHOD_A.equals(method)) {
                targetForMlKit = oriented;
            } else {
                targetForMlKit = preprocessForOcr(cropped);
            }

            InputImage inputImage = InputImage.fromBitmap(targetForMlKit, 0);
            recognizer.process(inputImage)
                    .addOnSuccessListener(visionText -> {
                        long elapsed = SystemClock.elapsedRealtime() - startTime;
                        String rawText = visionText.getText();
                        String digits = AppPreferences.OCR_METHOD_A.equals(method)
                                ? MeterDigitFilter.extractRawDigits(rawText)
                                : MeterDigitFilter.extractBestReading(rawText);

                        String finalPath = savedCropPath != null ? savedCropPath : rawPhotoFile.getAbsolutePath();
                        if (savedCropPath != null && rawPhotoFile.exists()) {
                            // Remove raw uncropped temporary capture to keep storage tidy
                            //noinspection ResultOfMethodCallIgnored
                            rawPhotoFile.delete();
                        }
                        callback.onComplete(new OcrResult(digits, rawText, finalPath, elapsed, method));
                    })
                    .addOnFailureListener(e -> {
                        long elapsed = SystemClock.elapsedRealtime() - startTime;
                        String finalPath = savedCropPath != null ? savedCropPath : rawPhotoFile.getAbsolutePath();
                        callback.onComplete(new OcrResult("", "", finalPath, elapsed, method));
                    });
        });
    }

    @Nullable
    private Bitmap decodeWithExifRotation(@NonNull File file) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        if (bmp == null) {
            return null;
        }
        int rotation = 0;
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                rotation = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                rotation = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                rotation = 270;
            }
        } catch (IOException ignored) {
        }
        if (rotation == 0) {
            return bmp;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(rotation);
        Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, true);
        if (rotated != bmp) {
            bmp.recycle();
        }
        return rotated;
    }

    @NonNull
    private Bitmap cropNormalized(@NonNull Bitmap source, @NonNull RectF rect) {
        int w = source.getWidth();
        int h = source.getHeight();
        int left = Math.max(0, Math.min(w - 1, Math.round(rect.left * w)));
        int top = Math.max(0, Math.min(h - 1, Math.round(rect.top * h)));
        int right = Math.max(left + 1, Math.min(w, Math.round(rect.right * w)));
        int bottom = Math.max(top + 1, Math.min(h, Math.round(rect.bottom * h)));
        return Bitmap.createBitmap(source, left, top, right - left, bottom - top);
    }

    @NonNull
    private Bitmap preprocessForOcr(@NonNull Bitmap cropped) {
        int targetW = Math.max(cropped.getWidth(), 640);
        int targetH = Math.round(cropped.getHeight() * (targetW / (float) Math.max(1, cropped.getWidth())));
        Bitmap scaled = Bitmap.createScaledBitmap(cropped, targetW, Math.max(1, targetH), true);

        Bitmap processed = Bitmap.createBitmap(scaled.getWidth(), scaled.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(processed);

        ColorMatrix grayscale = new ColorMatrix();
        grayscale.setSaturation(0f);

        float contrast = 1.65f;
        float translate = (-0.5f * contrast + 0.5f) * 255f;
        ColorMatrix contrastMatrix = new ColorMatrix(new float[]{
                contrast, 0, 0, 0, translate,
                0, contrast, 0, 0, translate,
                0, 0, contrast, 0, translate,
                0, 0, 0, 1, 0
        });
        grayscale.postConcat(contrastMatrix);

        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(grayscale));
        canvas.drawBitmap(scaled, 0f, 0f, paint);
        return processed;
    }

    @Nullable
    private String saveBitmapToAppStorage(@NonNull Bitmap bitmap, @NonNull String fileName) {
        File dir = new File(appContext.getFilesDir(), "meter_photos");
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        File outFile = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            return outFile.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    public void close() {
        recognizer.close();
        executor.shutdown();
    }
}
