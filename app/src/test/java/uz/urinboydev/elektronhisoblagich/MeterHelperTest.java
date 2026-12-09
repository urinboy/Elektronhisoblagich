package uz.urinboydev.elektronhisoblagich;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import uz.urinboydev.elektronhisoblagich.model.MeterHelper;

public class MeterHelperTest {

    @Test
    public void maskAccountNumber_masksAllExceptLastFour() {
        assertEquals("", MeterHelper.maskAccountNumber(null));
        assertEquals("", MeterHelper.maskAccountNumber("   "));
        assertEquals("••••", MeterHelper.maskAccountNumber("123"));
        assertEquals("••••", MeterHelper.maskAccountNumber("1234"));
        assertEquals("•••• 1034", MeterHelper.maskAccountNumber("0148291034"));
    }

    @Test
    public void formatAccountDisplay_respectsRevealedFlag() {
        assertEquals("•••• 1034", MeterHelper.formatAccountDisplay("0148291034", false));
        assertEquals("0148291034", MeterHelper.formatAccountDisplay("0148291034", true));
    }

    @Test
    public void normalizeGroupKey_mapsLocalizedSampleHome() {
        assertEquals("", MeterHelper.normalizeGroupKey("   ", "Asosiy uy"));
        assertEquals(MeterHelper.SAMPLE_GROUP_HOME,
                MeterHelper.normalizeGroupKey("Asosiy uy", "Asosiy uy"));
        assertEquals(MeterHelper.SAMPLE_GROUP_HOME,
                MeterHelper.normalizeGroupKey("asosiy uy", "Asosiy uy"));
        assertEquals("Ijaradagi xonadon",
                MeterHelper.normalizeGroupKey("  Ijaradagi xonadon ", "Asosiy uy"));
    }
}
