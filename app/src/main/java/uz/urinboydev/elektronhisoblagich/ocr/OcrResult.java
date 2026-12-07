package uz.urinboydev.elektronhisoblagich.ocr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class OcrResult {

    @NonNull
    public final String recognizedDigits;

    @NonNull
    public final String rawText;

    @Nullable
    public final String photoPath;

    public final long processingTimeMs;

    @NonNull
    public final String method;

    public OcrResult(@NonNull String recognizedDigits,
                     @NonNull String rawText,
                     @Nullable String photoPath,
                     long processingTimeMs,
                     @NonNull String method) {
        this.recognizedDigits = recognizedDigits;
        this.rawText = rawText;
        this.photoPath = photoPath;
        this.processingTimeMs = processingTimeMs;
        this.method = method;
    }
}
