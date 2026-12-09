package uz.urinboydev.elektronhisoblagich.data;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.data.db.ReadingEntity;
import uz.urinboydev.elektronhisoblagich.data.db.TariffEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterType;

public final class MeterBackupHelper {

    public static final int FORMAT_VERSION = 1;

    public static final class BackupPayload {
        public final List<TariffEntity> tariffs;
        public final List<MeterEntity> meters;
        public final List<ReadingEntity> readings;

        public BackupPayload(@NonNull List<TariffEntity> tariffs,
                             @NonNull List<MeterEntity> meters,
                             @NonNull List<ReadingEntity> readings) {
            this.tariffs = tariffs;
            this.meters = meters;
            this.readings = readings;
        }
    }

    private MeterBackupHelper() {
    }

    @NonNull
    public static String buildBackupJson(@NonNull List<TariffEntity> tariffs,
                                         @NonNull List<MeterEntity> meters,
                                         @NonNull List<ReadingEntity> readings) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("formatVersion", FORMAT_VERSION);
        root.put("exportedAtMillis", System.currentTimeMillis());

        JSONArray tariffsArray = new JSONArray();
        for (TariffEntity t : tariffs) {
            JSONObject obj = new JSONObject();
            obj.put("meterType", t.meterType);
            obj.put("price1", t.price1);
            obj.put("limit1", t.limit1);
            obj.put("price2", t.price2);
            tariffsArray.put(obj);
        }
        root.put("tariffs", tariffsArray);

        JSONArray metersArray = new JSONArray();
        for (MeterEntity m : meters) {
            JSONObject obj = new JSONObject();
            obj.put("id", m.id);
            obj.put("type", m.type);
            obj.put("name", m.name);
            obj.put("unitCode", m.unitCode);
            obj.put("isSample", m.isSample);
            obj.put("sampleKey", m.sampleKey);
            obj.put("accountNumber", m.accountNumber);
            obj.put("groupName", m.groupName);
            metersArray.put(obj);
        }
        root.put("meters", metersArray);

        JSONArray readingsArray = new JSONArray();
        for (ReadingEntity r : readings) {
            JSONObject obj = new JSONObject();
            obj.put("meterId", r.meterId);
            obj.put("value", r.value);
            obj.put("dateText", r.dateText);
            obj.put("timestampMillis", r.timestampMillis);
            obj.put("recognizedValue", r.recognizedValue != null ? r.recognizedValue : JSONObject.NULL);
            obj.put("usage", r.usage != null ? r.usage : JSONObject.NULL);
            obj.put("paymentAmount", r.paymentAmount != null ? r.paymentAmount : JSONObject.NULL);
            obj.put("processingTimeMs", r.processingTimeMs);
            obj.put("ocrMethod", r.ocrMethod != null ? r.ocrMethod : JSONObject.NULL);
            readingsArray.put(obj);
        }
        root.put("readings", readingsArray);

        return root.toString(2);
    }

    @NonNull
    public static BackupPayload parseBackupJson(@NonNull String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        int formatVersion = root.optInt("formatVersion", 0);
        if (formatVersion <= 0 || formatVersion > FORMAT_VERSION) {
            throw new IllegalArgumentException("Unsupported backup format version");
        }
        if (!root.has("tariffs") || !root.has("meters") || !root.has("readings")) {
            throw new IllegalArgumentException("Missing required backup sections");
        }

        JSONArray tariffsArray = root.getJSONArray("tariffs");
        List<TariffEntity> tariffs = new ArrayList<>();
        for (int i = 0; i < tariffsArray.length(); i++) {
            JSONObject obj = tariffsArray.getJSONObject(i);
            String meterType = MeterType.fromCode(obj.getString("meterType")).code;
            long price1 = Math.max(0L, obj.getLong("price1"));
            long limit1 = Math.max(0L, obj.getLong("limit1"));
            long price2 = Math.max(0L, obj.getLong("price2"));
            tariffs.add(new TariffEntity(meterType, price1, limit1, price2));
        }

        JSONArray metersArray = root.getJSONArray("meters");
        List<MeterEntity> meters = new ArrayList<>();
        for (int i = 0; i < metersArray.length(); i++) {
            JSONObject obj = metersArray.getJSONObject(i);
            long oldId = obj.getLong("id");
            MeterType type = MeterType.fromCode(obj.getString("type"));
            String name = obj.getString("name").trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Empty meter name in backup");
            }
            String unitCode = obj.optString("unitCode", type == MeterType.ELECTRICITY ? "kWh" : "m3");
            boolean isSample = obj.optBoolean("isSample", false);
            String sampleKey = obj.optString("sampleKey", "");
            String accountNumber = obj.optString("accountNumber", "");
            String groupName = obj.optString("groupName", "");
            MeterEntity meter = new MeterEntity(type.code, name, unitCode, isSample, sampleKey, accountNumber, groupName);
            meter.id = oldId;
            meters.add(meter);
        }

        JSONArray readingsArray = root.getJSONArray("readings");
        List<ReadingEntity> readings = new ArrayList<>();
        for (int i = 0; i < readingsArray.length(); i++) {
            JSONObject obj = readingsArray.getJSONObject(i);
            long meterId = obj.getLong("meterId");
            long value = Math.max(0L, obj.getLong("value"));
            String dateText = obj.getString("dateText");
            long timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis());
            String recognizedValue = obj.isNull("recognizedValue") ? null : obj.optString("recognizedValue");
            Long usage = obj.isNull("usage") ? null : obj.getLong("usage");
            Long paymentAmount = obj.isNull("paymentAmount") ? null : obj.getLong("paymentAmount");
            long processingTimeMs = obj.optLong("processingTimeMs", 0L);
            String ocrMethod = obj.isNull("ocrMethod") ? null : obj.optString("ocrMethod");

            readings.add(new ReadingEntity(
                    meterId,
                    value,
                    dateText,
                    timestampMillis,
                    null,
                    recognizedValue,
                    usage,
                    paymentAmount,
                    processingTimeMs,
                    ocrMethod
            ));
        }

        return new BackupPayload(tariffs, meters, readings);
    }
}
