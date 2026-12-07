package uz.urinboydev.elektronhisoblagich.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;

public class MeterWithLastReading {

    @NonNull
    public final MeterEntity meter;

    @Nullable
    public final ReadingEntity lastReading;

    public final boolean isTakenThisMonth;

    public MeterWithLastReading(@NonNull MeterEntity meter,
                                @Nullable ReadingEntity lastReading,
                                boolean isTakenThisMonth) {
        this.meter = meter;
        this.lastReading = lastReading;
        this.isTakenThisMonth = isTakenThisMonth;
    }
}
