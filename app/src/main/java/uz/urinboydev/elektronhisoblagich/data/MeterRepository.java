package uz.urinboydev.elektronhisoblagich.data;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import uz.urinboydev.elektronhisoblagich.data.db.AppDatabase;
import uz.urinboydev.elektronhisoblagich.data.db.ExperimentDao;
import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;
import uz.urinboydev.elektronhisoblagich.data.db.MeterDao;
import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingDao;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.data.db.TariffDao;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.model.MeterWithLastReading;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ocr.ExperimentCsvHelper;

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

    public static class PhotoCacheStats {
        public final int fileCount;
        public final long totalBytes;

        public PhotoCacheStats(int fileCount, long totalBytes) {
            this.fileCount = fileCount;
            this.totalBytes = totalBytes;
        }
    }

    private final Context appContext;
    private final AppDatabase db;
    private final MeterDao meterDao;
    private final ReadingDao readingDao;
    private final TariffDao tariffDao;
    private final ExperimentDao experimentDao;
    private final AppPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public MeterRepository(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.appContext);
        this.meterDao = db.meterDao();
        this.readingDao = db.readingDao();
        this.tariffDao = db.tariffDao();
        this.experimentDao = db.experimentDao();
        this.prefs = new AppPreferences(this.appContext);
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
                MeterType.ELECTRICITY.code, "Uy elektri", "kWh", true, "sample_el",
                "0148291034", MeterHelper.SAMPLE_GROUP_HOME));
        readingDao.insert(new ReadingEntity(elId, 11890L, "07.07.2026", now - 120L * 86400000L, null, null, null, null, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12035L, "07.08.2026", now - 90L * 86400000L, null, null, 145L, 72500L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12253L, "07.09.2026", now - 60L * 86400000L, null, null, 218L, 116200L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12480L, "07.10.2026", now - 30L * 86400000L, null, null, 227L, 124300L, 0L, null));
        readingDao.insert(new ReadingEntity(elId, 12655L, "07.11.2026", now - 15L * 86400000L, null, null, 175L, 87500L, 0L, null));

        long gasId = meterDao.insert(new MeterEntity(
                MeterType.GAS.code, "Uy gazi", "m3", true, "sample_gas",
                "0273910482", MeterHelper.SAMPLE_GROUP_HOME));
        readingDao.insert(new ReadingEntity(gasId, 3290L, "07.09.2026", now - 60L * 86400000L, null, null, null, null, 0L, null));
        readingDao.insert(new ReadingEntity(gasId, 3346L, "07.10.2026", now - 30L * 86400000L, null, null, 56L, 39200L, 0L, null));
        readingDao.insert(new ReadingEntity(gasId, 3410L, "07.11.2026", now - 15L * 86400000L, null, null, 64L, 44800L, 0L, null));

        long waterId = meterDao.insert(new MeterEntity(
                MeterType.WATER.code, "Sovuq suv", "m3", true, "sample_water",
                "0351920471", MeterHelper.SAMPLE_GROUP_HOME));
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
        createMeter(type, name, "", "", callback);
    }

    public void createMeter(@NonNull MeterType type,
                            @NonNull String name,
                            @NonNull String accountNumber,
                            @NonNull String groupName,
                            @NonNull Callback<Long> callback) {
        executor.execute(() -> {
            ensureDefaultTariffsSync();
            String unitCode = type == MeterType.ELECTRICITY ? "kWh" : "m3";
            long id = meterDao.insert(new MeterEntity(
                    type.code,
                    name.trim(),
                    unitCode,
                    false,
                    "",
                    accountNumber.trim(),
                    groupName.trim()
            ));
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void updateMeterDetails(long meterId,
                                   @NonNull String name,
                                   @NonNull String accountNumber,
                                   @NonNull String groupName,
                                   @NonNull Callback<Void> callback) {
        executor.execute(() -> {
            MeterEntity meter = meterDao.getByIdSync(meterId);
            if (meter != null) {
                String trimmedName = name.trim();
                if (!trimmedName.isEmpty() && !trimmedName.equals(meter.name)) {
                    meter.name = trimmedName;
                    meter.isSample = false;
                }
                meter.accountNumber = accountNumber.trim();
                meter.groupName = groupName.trim();
                meterDao.update(meter);
            }
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void loadDistinctGroups(@NonNull Callback<List<String>> callback) {
        executor.execute(() -> {
            ensureSeededSync();
            List<String> groups = meterDao.getDistinctGroupsSync();
            mainHandler.post(() -> callback.onResult(groups));
        });
    }

    public void deleteMeter(long meterId, @NonNull Callback<Void> callback) {
        executor.execute(() -> {
            List<String> photoPaths = readingDao.getPhotoPathsForMeterSync(meterId);
            meterDao.deleteById(meterId);
            deletePhotoFiles(photoPaths);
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
            List<String> photoPaths = readingDao.getAllPhotoPathsSync();
            db.runInTransaction(() -> {
                readingDao.deleteAll();
                meterDao.deleteAll();
                tariffDao.deleteAll();
                ensureDefaultTariffsSync();
                seedSampleMetersSync();
                prefs.setDbSeeded(true);
            });
            deletePhotoFiles(photoPaths);
            clearMeterPhotosDirectory();
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    private void deletePhotoFiles(@Nullable List<String> paths) {
        if (paths == null) {
            return;
        }
        for (String path : paths) {
            if (path == null || path.isEmpty()) {
                continue;
            }
            File f = new File(path);
            if (f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private void clearMeterPhotosDirectory() {
        File dir = new File(appContext.getFilesDir(), "meter_photos");
        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    public void loadPhotoCacheStats(@NonNull Callback<PhotoCacheStats> callback) {
        executor.execute(() -> {
            File dir = new File(appContext.getFilesDir(), "meter_photos");
            int count = 0;
            long bytes = 0L;
            if (dir.exists() && dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile()) {
                            count++;
                            bytes += file.length();
                        }
                    }
                }
            }
            PhotoCacheStats stats = new PhotoCacheStats(count, bytes);
            mainHandler.post(() -> callback.onResult(stats));
        });
    }

    public void clearCachedReadingPhotos(@NonNull Callback<Integer> callback) {
        executor.execute(() -> {
            List<String> photoPaths = readingDao.getAllPhotoPathsSync();
            File dir = new File(appContext.getFilesDir(), "meter_photos");
            int deleted = 0;
            if (dir.exists() && dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile() && file.delete()) {
                            deleted++;
                        }
                    }
                }
            }
            if (photoPaths != null) {
                for (String path : photoPaths) {
                    if (path == null || path.isEmpty()) {
                        continue;
                    }
                    File f = new File(path);
                    if (f.exists() && f.delete()) {
                        deleted++;
                    }
                }
            }
            readingDao.clearAllPhotoPaths();
            int finalDeleted = deleted;
            mainHandler.post(() -> callback.onResult(finalDeleted));
        });
    }

    public void exportBackupJson(@NonNull Uri destinationUri, @NonNull Callback<Boolean> callback) {
        executor.execute(() -> {
            ensureSeededSync();
            boolean ok = false;
            try {
                List<TariffEntity> tariffs = tariffDao.getAllSync();
                List<MeterEntity> meters = meterDao.getAllSync();
                List<ReadingEntity> readings = readingDao.getAllAscSync();
                String json = MeterBackupHelper.buildBackupJson(tariffs, meters, readings);
                try (OutputStream out = appContext.getContentResolver().openOutputStream(destinationUri)) {
                    if (out != null) {
                        out.write(json.getBytes(StandardCharsets.UTF_8));
                        out.flush();
                        ok = true;
                    }
                }
            } catch (Exception ignored) {
            }
            boolean finalOk = ok;
            mainHandler.post(() -> callback.onResult(finalOk));
        });
    }

    public void importBackupJson(@NonNull Uri sourceUri, @NonNull Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean ok = false;
            try (InputStream in = appContext.getContentResolver().openInputStream(sourceUri)) {
                if (in != null) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                        char[] chunk = new char[4096];
                        int read;
                        while ((read = reader.read(chunk)) != -1) {
                            sb.append(chunk, 0, read);
                        }
                    }
                    String json = sb.toString();
                    MeterBackupHelper.BackupPayload payload = MeterBackupHelper.parseBackupJson(json);
                    List<String> oldPhotos = readingDao.getAllPhotoPathsSync();
                    db.runInTransaction(() -> {
                        readingDao.deleteAll();
                        meterDao.deleteAll();
                        tariffDao.deleteAll();
                        for (TariffEntity tariff : payload.tariffs) {
                            tariffDao.upsert(tariff);
                        }
                        ensureDefaultTariffsSync();
                        Map<Long, Long> idMap = new HashMap<>();
                        for (MeterEntity meter : payload.meters) {
                            long oldId = meter.id;
                            meter.id = 0L;
                            long newId = meterDao.insert(meter);
                            idMap.put(oldId, newId);
                        }
                        for (ReadingEntity reading : payload.readings) {
                            Long mappedMeterId = idMap.get(reading.meterId);
                            if (mappedMeterId == null) {
                                continue;
                            }
                            reading.id = 0L;
                            reading.meterId = mappedMeterId;
                            reading.photoPath = null;
                            readingDao.insert(reading);
                        }
                        prefs.setDbSeeded(true);
                    });
                    deletePhotoFiles(oldPhotos);
                    clearMeterPhotosDirectory();
                    ok = true;
                }
            } catch (Exception ignored) {
            }
            boolean finalOk = ok;
            mainHandler.post(() -> callback.onResult(finalOk));
        });
    }

    // --- Experiment Mode (Section 5, completely isolated from meters & readings) ---

    public void loadExperimentCount(@NonNull Callback<Integer> callback) {
        executor.execute(() -> {
            int count = experimentDao.countSync();
            mainHandler.post(() -> callback.onResult(count));
        });
    }

    public void loadExperimentRecords(@NonNull Callback<List<ExperimentRecordEntity>> callback) {
        executor.execute(() -> {
            List<ExperimentRecordEntity> list = experimentDao.getAllDescSync();
            mainHandler.post(() -> callback.onResult(list));
        });
    }

    public void saveExperimentRecord(@NonNull ExperimentRecordEntity record, @NonNull Callback<Long> callback) {
        executor.execute(() -> {
            long id = experimentDao.insert(record);
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void deleteExperimentRecord(long id, @NonNull Callback<Void> callback) {
        executor.execute(() -> {
            ExperimentRecordEntity record = experimentDao.getByIdSync(id);
            if (record != null) {
                File f = new File(record.photoPath);
                if (f.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
                experimentDao.deleteById(id);
            }
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void clearExperimentRecords(@NonNull Callback<Void> callback) {
        executor.execute(() -> {
            List<ExperimentRecordEntity> all = experimentDao.getAllAscSync();
            for (ExperimentRecordEntity r : all) {
                File f = new File(r.photoPath);
                if (f.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
            experimentDao.deleteAll();
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void exportExperimentCsv(@NonNull Uri destinationUri, @NonNull Callback<Boolean> callback) {
        executor.execute(() -> {
            List<ExperimentRecordEntity> records = experimentDao.getAllAscSync();
            String csv = ExperimentCsvHelper.buildCsv(records);
            boolean ok = false;
            try (OutputStream out = appContext.getContentResolver().openOutputStream(destinationUri)) {
                if (out != null) {
                    out.write(csv.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                    ok = true;
                }
            } catch (IOException ignored) {
            }
            boolean finalOk = ok;
            mainHandler.post(() -> callback.onResult(finalOk));
        });
    }

    public void exportExperimentZip(@NonNull Uri destinationUri, @NonNull Callback<Integer> callback) {
        executor.execute(() -> {
            List<ExperimentRecordEntity> records = experimentDao.getAllAscSync();
            int photoCount = 0;
            try (OutputStream out = appContext.getContentResolver().openOutputStream(destinationUri)) {
                if (out != null) {
                    photoCount = writeExperimentZipToStream(records, out);
                }
            } catch (IOException ignored) {
                photoCount = -1;
            }
            int finalCount = photoCount;
            mainHandler.post(() -> callback.onResult(finalCount));
        });
    }

    public void prepareShareCsvFile(@NonNull Callback<File> callback) {
        executor.execute(() -> {
            File dir = new File(appContext.getCacheDir(), "exports");
            if (!dir.exists() && !dir.mkdirs()) {
                mainHandler.post(() -> callback.onResult(null));
                return;
            }
            List<ExperimentRecordEntity> records = experimentDao.getAllAscSync();
            String csv = ExperimentCsvHelper.buildCsv(records);
            File outFile = new File(dir, "tajriba_natijalari.csv");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(csv.getBytes(StandardCharsets.UTF_8));
                fos.flush();
                mainHandler.post(() -> callback.onResult(outFile));
            } catch (IOException e) {
                mainHandler.post(() -> callback.onResult(null));
            }
        });
    }

    public void prepareShareZipFile(@NonNull Callback<File> callback) {
        executor.execute(() -> {
            File dir = new File(appContext.getCacheDir(), "exports");
            if (!dir.exists() && !dir.mkdirs()) {
                mainHandler.post(() -> callback.onResult(null));
                return;
            }
            List<ExperimentRecordEntity> records = experimentDao.getAllAscSync();
            File outFile = new File(dir, "tajriba_eksport.zip");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                writeExperimentZipToStream(records, fos);
                mainHandler.post(() -> callback.onResult(outFile));
            } catch (IOException e) {
                mainHandler.post(() -> callback.onResult(null));
            }
        });
    }

    private int writeExperimentZipToStream(@NonNull List<ExperimentRecordEntity> records,
                                           @NonNull OutputStream outputStream) throws IOException {
        int photoCount = 0;
        Set<String> usedNames = new HashSet<>();
        try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
            ZipEntry csvEntry = new ZipEntry("tajriba_natijalari.csv");
            zos.putNextEntry(csvEntry);
            zos.write(ExperimentCsvHelper.buildCsv(records).getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            byte[] buf = new byte[8192];
            for (ExperimentRecordEntity r : records) {
                File photo = new File(r.photoPath);
                if (!photo.exists() || !photo.isFile()) {
                    continue;
                }
                String entryName = r.photoName;
                if (!usedNames.add(entryName)) {
                    entryName = r.id + "_" + entryName;
                }
                zos.putNextEntry(new ZipEntry("photos/" + entryName));
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(photo))) {
                    int len;
                    while ((len = bis.read(buf)) > 0) {
                        zos.write(buf, 0, len);
                    }
                }
                zos.closeEntry();
                photoCount++;
            }
            zos.finish();
        }
        return photoCount;
    }
}
