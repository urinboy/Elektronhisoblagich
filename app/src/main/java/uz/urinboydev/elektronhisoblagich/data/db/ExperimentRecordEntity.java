package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "experiment_records")
public class ExperimentRecordEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String photoName;

    @NonNull
    public String photoPath;

    @NonNull
    public String meterKind;

    @NonNull
    public String lighting;

    @NonNull
    public String actualValue;

    @NonNull
    public String resultA;

    @NonNull
    public String resultB;

    public long timeAMs;

    public long timeBMs;

    public long createdAtMillis;

    public ExperimentRecordEntity(@NonNull String photoName,
                                  @NonNull String photoPath,
                                  @NonNull String meterKind,
                                  @NonNull String lighting,
                                  @NonNull String actualValue,
                                  @NonNull String resultA,
                                  @NonNull String resultB,
                                  long timeAMs,
                                  long timeBMs,
                                  long createdAtMillis) {
        this.photoName = photoName;
        this.photoPath = photoPath;
        this.meterKind = meterKind;
        this.lighting = lighting;
        this.actualValue = actualValue;
        this.resultA = resultA;
        this.resultB = resultB;
        this.timeAMs = timeAMs;
        this.timeBMs = timeBMs;
        this.createdAtMillis = createdAtMillis;
    }
}
