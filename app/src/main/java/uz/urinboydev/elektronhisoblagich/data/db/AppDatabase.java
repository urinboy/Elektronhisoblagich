package uz.urinboydev.elektronhisoblagich.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {
                MeterEntity.class,
                ReadingEntity.class,
                TariffEntity.class,
                ExperimentRecordEntity.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `experiment_records` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`photoName` TEXT NOT NULL, "
                    + "`photoPath` TEXT NOT NULL, "
                    + "`meterKind` TEXT NOT NULL, "
                    + "`lighting` TEXT NOT NULL, "
                    + "`actualValue` TEXT NOT NULL, "
                    + "`resultA` TEXT NOT NULL, "
                    + "`resultB` TEXT NOT NULL, "
                    + "`timeAMs` INTEGER NOT NULL, "
                    + "`timeBMs` INTEGER NOT NULL, "
                    + "`createdAtMillis` INTEGER NOT NULL)");
        }
    };

    public abstract MeterDao meterDao();

    public abstract ReadingDao readingDao();

    public abstract TariffDao tariffDao();

    public abstract ExperimentDao experimentDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "elektron_hisoblagich.db"
                            )
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
