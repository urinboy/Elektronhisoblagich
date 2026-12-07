package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meters")
public class MeterEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String type;

    @NonNull
    public String name;

    @NonNull
    public String unitCode;

    public boolean isSample;

    @NonNull
    public String sampleKey;

    public MeterEntity(@NonNull String type, @NonNull String name, @NonNull String unitCode,
                       boolean isSample, @NonNull String sampleKey) {
        this.type = type;
        this.name = name;
        this.unitCode = unitCode;
        this.isSample = isSample;
        this.sampleKey = sampleKey;
    }
}
