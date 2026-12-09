package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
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

    @NonNull
    public String accountNumber;

    @NonNull
    public String groupName;

    @Ignore
    public MeterEntity(@NonNull String type, @NonNull String name, @NonNull String unitCode,
                       boolean isSample, @NonNull String sampleKey) {
        this(type, name, unitCode, isSample, sampleKey, "", "");
    }

    public MeterEntity(@NonNull String type, @NonNull String name, @NonNull String unitCode,
                       boolean isSample, @NonNull String sampleKey,
                       @NonNull String accountNumber, @NonNull String groupName) {
        this.type = type;
        this.name = name;
        this.unitCode = unitCode;
        this.isSample = isSample;
        this.sampleKey = sampleKey;
        this.accountNumber = accountNumber;
        this.groupName = groupName;
    }
}
