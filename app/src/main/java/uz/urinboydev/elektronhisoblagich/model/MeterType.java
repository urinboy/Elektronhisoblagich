package uz.urinboydev.elektronhisoblagich.model;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import uz.urinboydev.elektronhisoblagich.R;

public enum MeterType {
    ELECTRICITY("el", R.string.type_electricity, R.string.unit_kwh, R.color.meter_el, R.drawable.ic_meter_el),
    GAS("gas", R.string.type_gas, R.string.unit_m3, R.color.meter_gas, R.drawable.ic_meter_gas),
    WATER("water", R.string.type_water, R.string.unit_m3, R.color.meter_water, R.drawable.ic_meter_water);

    public final String code;
    @StringRes
    public final int labelRes;
    @StringRes
    public final int unitRes;
    @ColorRes
    public final int colorRes;
    @DrawableRes
    public final int iconRes;

    MeterType(String code, int labelRes, int unitRes, int colorRes, int iconRes) {
        this.code = code;
        this.labelRes = labelRes;
        this.unitRes = unitRes;
        this.colorRes = colorRes;
        this.iconRes = iconRes;
    }

    @NonNull
    public static MeterType fromCode(String code) {
        for (MeterType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return ELECTRICITY;
    }
}
