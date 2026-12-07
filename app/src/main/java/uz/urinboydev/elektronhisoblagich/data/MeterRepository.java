package uz.urinboydev.elektronhisoblagich.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uz.urinboydev.elektronhisoblagich.data.db.AppDatabase;
import uz.urinboydev.elektronhisoblagich.data.db.MeterDao;
import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingDao;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.data.db.TariffDao;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;

public class MeterRepository {

    public interface Callback<T> {
        void onResult(T result);
    }

    public static class HomeDashboardData {
        public final List<MeterWithLastReading> meters;
        public final long totalLastPayment;
        public final int pendingThisMonthCount;

        public HomeDashboardData(List<MeterWithLastReading> meters, long totalLastPayment, int pendingThisMonthCount) {
            this.meters = meters;
            this.totalLastPayment = totalLastPayment;
            this.pendingThisMonthCount = pendingThisMonthCount;
        }
    }

    public static class MeterHistoryData {
        @Nullable
        public final MeterEntity meter;
        public final List<ReadingEntity> readingsDesc;
        public final List<ReadingEntity> readingsAsc;
        @Nullable
        public final TariffEntity tariff;

        public MeterHistoryData(@Nullable MeterEntity meter,
                                List<ReadingEntity> readingsDesc,
                                List<ReadingEntity> readingsAsc,
                                @Nullable TariffEntity tariff) {
            this.meter = meter;
            this.readingsDesc = readingsDesc;
            this.readingsAsc = readingsAsc;
            this.tariff = tariff;
        }
    }

    private final AppDatabase db;
    private final MeterDao meterDao;
    private final ReadingDao readingDao;
    private final TariffDao tariffDao;
    private final AppPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public MeterRepository(@NonNull Context context) {
        this.db = AppDatabase.getInstance(context);
        this.meterDao = db.meterDao();
        this.readingDao = db.readingDao();
        this.tariffDao = db.tariffDao();
        this.prefs = new AppPreferences(context);
    }

    private void ensureSeededSync() {
        ensureDefaultTariffsSync();
        if (!prefs.isDbSeeded() && meterDao.countSync() == 0) {
            seedSampleMetersSync();
            prefs.setDbSeeded(true);
        }
    }

    private void ensureDefaultTariffsSync() {
        if (tariffDao.getByTypeSync(MeterType.ELECTRICITY.code) == null) {
            tariffDao.upsert(new TariffEntity(MeterType.ELECTRICITY.code, 500L, 200L, 900L));
        }
        if (tariffDao.getByTypeSync(MeterType.GAS.code) == null) {
            tariffDao.upsert(new TariffEntity(MeterType.GAS.code, 700L, 100L, 1200L));
        }
        if (tariffDao.getByTypeSync(MeterType.WATER.code) == null) {
            tariffDao.upsert(new TariffEntity(MeterType.WATER.code, 1500L, 20L, 2500L));
        }
    }

    private void seedSampleMetersSync() {
        long now = System.currentTimeMillis();
        long elId = meterDao.insert(new MeterEntity(
                MeterType.ELECTRICITY.code, "Uy elektri", "kWh", true, "sample_el"));
        readingDao.insert(new ReadingEntity(elId, 11890L, "07.07.2026", now - 120L * 86400000L, null, null, null, null, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12035L, "07.08.2026", now - 90L * 86400000L, null, null, 145L, 72500L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12253L, "07.09.2026", now - 60L * 86400000L, null, null, 218L, 116200L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12480L, "07.10.2026", now - 30L * 86400000L, null, null, 227L, 124300L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12655L, "07.11.2026", now - 15L * 86400000L, null, null, 175L, 87500L, 0L, null));

        long gasId = meterDao.insert(new MeterEntity(
                MeterType.GAS.code, "Uy gazi", "m3", true, "sample_gas"));
        readingDao.insert(new ReadingEntity(gasId, 3290L, "07.09.2026", now - 60L * 86400000L, null, null, null, null, 0L, null));
        readingDao.insert(new ReadingEntity(gasId, 3346L, "07.10.2026", now - 30L * 86400000L, null, null, 56L, 39200L, 0L, null));
        readingDao.insert(new ReadingEntity(gasId, 3410L, "07.11.2026", now - 15L * 86400000L, null, null, 64L, 44800L, 0L, null));

        long waterId = meterDao.insert(new MeterEntity(
                MeterType.WATER.code, "Sovuq suv", "m3", true, "sample_water"));
        readingDao.insert(new ReadingEntity(waterId, 842L, "07.10.2026", now - 30L * 86400000L, null, null, null, null, 0L, null));
        readingDao.insert(new ReadingEntity(waterId, 857L, "07.11.2026", now - 15L * 86400000L, null, null, 15L, 22500L, 0L, null));
    }

    @NonNull
    public static String currentDateText() {
        return new SimpleDateFormat("dd.MM.yyyy", Locale.US).format(new Date());
    }

    public static boolean isTakenThisMonth(@Nullable ReadingEntity lastReading) {
        if (lastReading == null || lastReading.dateText.length() < 10) {
            return false;
        }
        String currentMonthYear = currentDateText().substring(3);
        return lastReading.dateText.substring(3).equals(currentMonthYear);
    }

    public void loadHomeDashboard(@NonNull Callback<HomeDashboardData> callback) {
        executor.execute(() -> {
            ensureSeededSync();
            List<MeterEntity> allMeters = meterDao.getAllSync();
            List<MeterWithLastReading> list = new ArrayList<>();
            long total = 0L;
            int pending = 0;

            for (MeterEntity meter : allMeters) {
                ReadingEntity last = readingDao.getLastForMeterSync(meter.id);
                boolean taken = isTakenThisMonth(last);
                if (!taken) {
                    pending++;
                }
                if (last != null && last.paymentAmount != null) {
                    total += last.paymentAmount;
                }
                list.add(new MeterWithLastReading(meter, last, taken));
            }
            HomeDashboardData data = new HomeDashboardData(list, total, pending);
            mainHandler.post(() -> callback.onResult(data));
        });
    }

    public void createMeter(@NonNull MeterType type, @NonNull String name, @NonNull Callback<Long> callback) {
        executor.execute(() -> {
            ensureDefaultTariffsSync();
            String unitCode = type == MeterType.ELECTRICITY ? "kWh" : "m3";
            long id = meterDao.insert(new MeterEntity(type.code, name.trim(), unitCode, false, ""));
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void deleteMeter(long meterId, @NonNull Callback<Void> callback) {
        executor.execute(() -> {
            meterDao.deleteById(meterId);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void loadMeterHistory(long meterId, @NonNull Callback<MeterHistoryData> callback) {
        executor.execute(() -> {
            ensureSeededSync();
            MeterEntity meter = meterDao.getByIdSync(meterId);
            List<ReadingEntity> desc = readingDao.getForMeterDescSync(meterId);
            List<ReadingEntity> asc = readingDao.getForMeterAscSync(meterId);
            TariffEntity tariff = meter != null ? tariffDao.getByTypeSync(meter.type) : null;
            MeterHistoryData data = new MeterHistoryData(meter, desc, asc, tariff);
            mainHandler.post(() -> callback.onResult(data));
        });
    }

    public void loadMeterAndTariff(long meterId, @NonNull Callback<MeterHistoryData> callback) {
        loadMeterHistory(meterId, callback);
    }

    public void saveReading(long meterId,
                            long value,
                            @Nullable String photoPath,
                            @Nullable String recognizedValue,
                            long processingTimeMs,
                            @Nullable String ocrMethod,
                            @NonNull Callback<Boolean> callback) {
        executor.execute(() -> {
            ensureDefaultTariffsSync();
            MeterEntity meter = meterDao.getByIdSync(meterId);
            if (meter == null) {
                mainHandler.post(() -> callback.onResult(false));
                return;
            }
            ReadingEntity last = readingDao.getLastForMeterSync(meterId);
            Long usage = null;
            Long payment = null;
            if (last != null) {
                if (value < last.value) {
                    mainHandler.post(() -> callback.onResult(false));
                    return;
                }
                long diff = value - last.value;
                usage = diff;
                TariffEntity tariff = tariffDao.getByTypeSync(meter.type);
                if (tariff != null) {
                    payment = TariffCalculator.calculatePayment(diff, tariff.price1, tariff.limit1, tariff.price2);
                } else {
                    payment = 0L;
                }
            }

            ReadingEntity entity = new ReadingEntity(
                    meterId,
                    value,
                    currentDateText(),
                    System.currentTimeMillis(),
                    photoPath,
                    recognizedValue,
                    usage,
                    payment,
                    processingTimeMs,
                    ocrMethod
            );
            readingDao.insert(entity);
            mainHandler.post(() -> callback.onResult(true));
        });
    }

    public void loadAllTariffs(@NonNull Callback<List<TariffEntity>> callback) {
        executor.execute(() -> {
            ensureDefaultTariffsSync();
            List<TariffEntity> tariffs = tariffDao.getAllSync();
            mainHandler.post(() -> callback.onResult(tariffs));
        });
    }

    public void updateTariff(@NonNull TariffEntity tariff) {
        executor.execute(() -> tariffDao.upsert(tariff));
    }

    public void resetToSampleData(@NonNull Callback<Void> callback) {
        executor.execute(() -> {
            db.runInTransaction(() -> {
                readingDao.deleteAll();
                meterDao.deleteAll();
                tariffDao.deleteAll();
                ensureDefaultTariffsSync();
                seedSampleMetersSync();
                prefs.setDbSeeded(true);
            });
            mainHandler.post(() -> callback.onResult(null));
        });
    }
}
