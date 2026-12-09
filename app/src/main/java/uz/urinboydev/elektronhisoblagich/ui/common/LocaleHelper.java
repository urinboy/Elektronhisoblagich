package uz.urinboydev.elektronhisoblagich.ui.common;

import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.db.MeterEntity;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;

public final class LocaleHelper {

    private LocaleHelper() {
    }

    @DrawableRes
    public static int getFlagDrawableRes(@Nullable String lang) {
        if (AppPreferences.LANG_KAA.equals(lang)) {
            return R.drawable.flag_kaa;
        }
        if (AppPreferences.LANG_RU.equals(lang)) {
            return R.drawable.flag_ru;
        }
        return R.drawable.flag_uz;
    }

    @NonNull
    public static Context wrap(@NonNull Context context) {
        String lang = new AppPreferences(context).getLanguage();
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }

    @NonNull
    public static String getDisplayMeterName(@NonNull Context context, @NonNull MeterEntity meter) {
        if (meter.isSample) {
            if ("sample_el".equals(meter.sampleKey)) {
                return context.getString(R.string.sample_el);
            } else if ("sample_gas".equals(meter.sampleKey)) {
                return context.getString(R.string.sample_gas);
            } else if ("sample_water".equals(meter.sampleKey)) {
                return context.getString(R.string.sample_water);
            }
        }
        return meter.name;
    }

    @NonNull
    public static String getDisplayGroupName(@NonNull Context context, @Nullable String groupKey) {
        if (groupKey == null || groupKey.trim().isEmpty()) {
            return "";
        }
        if (MeterHelper.SAMPLE_GROUP_HOME.equals(groupKey)) {
            return context.getString(R.string.sample_group_home);
        }
        return groupKey.trim();
    }
}
