package uz.urinboydev.elektronhisoblagich.ocr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ExperimentOcrResult {

    @NonNull
    public final String resultA;

    @NonNull
    public final String rawTextA;

    public final long timeAMs;

    @NonNull
    public final String resultB;

    @NonNull
    public final String rawTextB;

    public final long timeBMs;

    @Nullable
    public final String originalPhotoPath;

    @NonNull
    public final String photoName;

    public ExperimentOcrResult(@NonNull String resultA,
                               @NonNull String rawTextA,
                               long timeAMs,
                               @NonNull String resultB,
                               @NonNull String rawTextB,
                               long timeBMs,
                               @Nullable String originalPhotoPath,
                               @NonNull String photoName) {
        this.resultA = resultA;
        this.rawTextA = rawTextA;
        this.timeAMs = timeAMs;
        this.resultB = resultB;
        this.rawTextB = rawTextB;
        this.timeBMs = timeBMs;
        this.originalPhotoPath = originalPhotoPath;
        this.photoName = photoName;
    }
}
