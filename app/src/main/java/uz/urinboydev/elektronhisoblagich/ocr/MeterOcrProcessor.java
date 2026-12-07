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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.exifinterface.media.ExifInterface;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uz.urinboydev.elektronhisoblagich.data.AppPreferences;

public class MeterOcrProcessor {

    public interface Callback {
        void onComplete(@NonNull OcrResult result);
    }

    public interface ExperimentCallback {
        void onComplete(@NonNull ExperimentOcrResult result);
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
        executor.execute(() -> {
            Bitmap oriented = decodeWithExifRotation(rawPhotoFile);
            if (oriented == null) {
                mainHandler.post(() -> callback.onComplete(
                        new OcrResult("", "", rawPhotoFile.getAbsolutePath(), 0L, method)));
                return;
            }

            Bitmap croppedForPreview = cropNormalized(oriented, normalizedCropRect);
            String savedCropPath = saveBitmapToAppStorage(croppedForPreview, "crop_" + System.currentTimeMillis() + ".jpg");
            if (savedCropPath != null && rawPhotoFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                rawPhotoFile.delete();
            }

            long startNs = System.nanoTime();
            Bitmap targetForMlKit;
            Bitmap preprocessed = null;
            if (AppPreferences.OCR_METHOD_A.equals(method)) {
                targetForMlKit = oriented;
            } else {
                Bitmap cropped = cropNormalized(oriented, normalizedCropRect);
                preprocessed = preprocessForOcr(cropped);
                if (cropped != preprocessed) {
                    cropped.recycle();
                }
                targetForMlKit = preprocessed;
            }

            final Bitmap toRecyclePre = preprocessed;
            InputImage inputImage = InputImage.fromBitmap(targetForMlKit, 0);
            recognizer.process(inputImage)
                    .addOnCompleteListener(executor, task -> {
                        String rawText = "";
                        String digits = "";
                        if (task.isSuccessful() && task.getResult() != null) {
                            Text visionText = task.getResult();
                            rawText = visionText.getText();
                            digits = AppPreferences.OCR_METHOD_A.equals(method)
                                    ? MeterDigitFilter.extractRawDigits(rawText)
                                    : MeterDigitFilter.extractBestReading(rawText);
                        }
                        long elapsedMs = Math.round((System.nanoTime() - startNs) / 1_000_000.0);

                        if (toRecyclePre != null && !toRecyclePre.isRecycled()) {
                            toRecyclePre.recycle();
                        }
                        if (!croppedForPreview.isRecycled()) {
                            croppedForPreview.recycle();
                        }
                        if (!oriented.isRecycled()) {
                            oriented.recycle();
                        }

                        String finalPath = savedCropPath != null ? savedCropPath : rawPhotoFile.getAbsolutePath();
                        OcrResult result = new OcrResult(digits, rawText, finalPath, elapsedMs, method);
                        mainHandler.post(() -> callback.onComplete(result));
                    });
        });
    }

    /**
     * Runs Method A and Method B sequentially on the same captured photo for Section 5 experiment.
     * Preserves the original uncropped photo in filesDir/experiment_photos/ and excludes file I/O
     * from both Method A and Method B timing measurements.
     */
    public void processExperimentFile(@NonNull File rawPhotoFile,
                                      @NonNull RectF normalizedCropRect,
                                      @NonNull ExperimentCallback callback) {
        executor.execute(() -> {
            String photoName = createExperimentPhotoName();
            File preservedFile = moveToExperimentStorage(rawPhotoFile, photoName);
            File sourceToDecode = preservedFile != null ? preservedFile : rawPhotoFile;

            Bitmap oriented = decodeWithExifRotation(sourceToDecode);
            if (oriented == null) {
                ExperimentOcrResult empty = new ExperimentOcrResult(
                        "", "", 0L, "", "", 0L,
                        sourceToDecode.getAbsolutePath(), photoName);
                mainHandler.post(() -> callback.onComplete(empty));
                return;
            }

            long startANs = System.nanoTime();
            InputImage inputA = InputImage.fromBitmap(oriented, 0);
            recognizer.process(inputA).addOnCompleteListener(executor, taskA -> {
                String rawTextA = "";
                String digitsA = "";
                if (taskA.isSuccessful() && taskA.getResult() != null) {
                    rawTextA = taskA.getResult().getText();
                    digitsA = MeterDigitFilter.extractRawDigits(rawTextA);
                }
                final long timeAMs = Math.round((System.nanoTime() - startANs) / 1_000_000.0);
                final String finalRawA = rawTextA;
                final String finalDigitsA = digitsA;

                long startBNs = System.nanoTime();
                Bitmap cropped = cropNormalized(oriented, normalizedCropRect);
                Bitmap preprocessed = preprocessForOcr(cropped);
                if (cropped != preprocessed && !cropped.isRecycled()) {
                    cropped.recycle();
                }

                InputImage inputB = InputImage.fromBitmap(preprocessed, 0);
                recognizer.process(inputB).addOnCompleteListener(executor, taskB -> {
                    String rawTextB = "";
                    String digitsB = "";
                    if (taskB.isSuccessful() && taskB.getResult() != null) {
                        rawTextB = taskB.getResult().getText();
                        digitsB = MeterDigitFilter.extractBestReading(rawTextB);
                    }
                    long timeBMs = Math.round((System.nanoTime() - startBNs) / 1_000_000.0);

                    if (!preprocessed.isRecycled()) {
                        preprocessed.recycle();
                    }
                    if (!oriented.isRecycled()) {
                        oriented.recycle();
                    }

                    ExperimentOcrResult result = new ExperimentOcrResult(
                            finalDigitsA,
                            finalRawA,
                            timeAMs,
                            digitsB,
                            rawTextB,
                            timeBMs,
                            sourceToDecode.getAbsolutePath(),
                            photoName
                    );
                    mainHandler.post(() -> callback.onComplete(result));
                });
            });
        });
    }

    @NonNull
    private String createExperimentPhotoName() {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
        return "exp_" + stamp + ".jpg";
    }

    @Nullable
    private File moveToExperimentStorage(@NonNull File rawPhotoFile, @NonNull String fileName) {
        File dir = new File(appContext.getFilesDir(), "experiment_photos");
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        File dest = new File(dir, fileName);
        if (rawPhotoFile.renameTo(dest)) {
            return dest;
        }
        try (FileInputStream in = new FileInputStream(rawPhotoFile);
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            //noinspection ResultOfMethodCallIgnored
            rawPhotoFile.delete();
            return dest;
        } catch (IOException e) {
            return null;
        }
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
        if (scaled != cropped && !scaled.isRecycled()) {
            scaled.recycle();
        }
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
