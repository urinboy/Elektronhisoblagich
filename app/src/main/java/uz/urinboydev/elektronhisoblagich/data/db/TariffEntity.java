package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tariffs")
public class TariffEntity {

    @PrimaryKey
    @NonNull
    public String meterType;

    public long price1;

    public long limit1;

    public long price2;

    public TariffEntity(@NonNull String meterType, long price1, long limit1, long price2) {
        this.meterType = meterType;
        this.price1 = price1;
        this.limit1 = limit1;
        this.price2 = price2;
    }
}
