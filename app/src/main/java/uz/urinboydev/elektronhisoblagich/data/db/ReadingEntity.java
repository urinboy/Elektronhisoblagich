package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "readings",
        foreignKeys = @ForeignKey(
                entity = MeterEntity.class,
                parentColumns = "id",
                childColumns = "meterId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("meterId")}
)
public class ReadingEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long meterId;

    public long value;

    @NonNull
    public String dateText;

    public long timestampMillis;

    @Nullable
    public String photoPath;

    @Nullable
    public String recognizedValue;

    @Nullable
    public Long usage;

    @Nullable
    public Long paymentAmount;

    public long processingTimeMs;

    @Nullable
    public String ocrMethod;

    public ReadingEntity(long meterId, long value, @NonNull String dateText, long timestampMillis,
                         @Nullable String photoPath, @Nullable String recognizedValue,
                         @Nullable Long usage, @Nullable Long paymentAmount,
                         long processingTimeMs, @Nullable String ocrMethod) {
        this.meterId = meterId;
        this.value = value;
        this.dateText = dateText;
        this.timestampMillis = timestampMillis;
        this.photoPath = photoPath;
        this.recognizedValue = recognizedValue;
        this.usage = usage;
        this.paymentAmount = paymentAmount;
        this.processingTimeMs = processingTimeMs;
        this.ocrMethod = ocrMethod;
    }
}
