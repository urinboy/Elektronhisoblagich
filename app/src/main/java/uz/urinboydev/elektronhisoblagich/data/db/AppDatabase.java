package uz.urinboydev.elektronhisoblagich.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {MeterEntity.class, ReadingEntity.class, TariffEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract MeterDao meterDao();

    public abstract ReadingDao readingDao();

    public abstract TariffDao tariffDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "elektron_hisoblagich.db"
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
