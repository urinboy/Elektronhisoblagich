package uz.urinboydev.elektronhisoblagich;

import org.junit.Test;

import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;

import static org.junit.Assert.assertEquals;

public class TariffCalculatorTest {

    @Test
    public void calculatePayment_withinFirstTier() {
        // Electricity: 175 kWh * 500 so'm = 87 500
        long payment = TariffCalculator.calculatePayment(175L, 500L, 200L, 900L);
        assertEquals(87500L, payment);
    }

    @Test
    public void calculatePayment_exactTierBoundary() {
        // Electricity: 200 kWh * 500 so'm = 100 000
        long payment = TariffCalculator.calculatePayment(200L, 500L, 200L, 900L);
        assertEquals(100000L, payment);
    }

    @Test
    public void calculatePayment_twoTierSplit() {
        // Electricity: 218 kWh -> 200*500 + 18*900 = 100 000 + 16 200 = 116 200
        assertEquals(116200L, TariffCalculator.calculatePayment(218L, 500L, 200L, 900L));
        // Electricity: 227 kWh -> 200*500 + 27*900 = 100 000 + 24 300 = 124 300
        assertEquals(124300L, TariffCalculator.calculatePayment(227L, 500L, 200L, 900L));
    }

    @Test
    public void calculatePayment_singleTierWhenLimitIsZero() {
        long payment = TariffCalculator.calculatePayment(150L, 600L, 0L, 900L);
        assertEquals(90000L, payment);
    }

    @Test
    public void calculatePayment_zeroOrNegativeUsageReturnsZero() {
        assertEquals(0L, TariffCalculator.calculatePayment(0L, 500L, 200L, 900L));
        assertEquals(0L, TariffCalculator.calculatePayment(-12L, 500L, 200L, 900L));
    }

    @Test
    public void calculateUsage_handlesDecreaseSafely() {
        assertEquals(145L, TariffCalculator.calculateUsage(11890L, 12035L));
        assertEquals(0L, TariffCalculator.calculateUsage(12035L, 12035L));
        assertEquals(-1L, TariffCalculator.calculateUsage(12035L, 12000L));
    }

    @Test
    public void formattingHelpers_matchPrototypeStyle() {
        assertEquals("00857", TariffCalculator.padReading(857L));
        assertEquals("12655", TariffCalculator.padReading(12655L));
        assertEquals("87 500 so'm", TariffCalculator.formatMoney(87500L, "so'm"));
        assertEquals("1 240 000 sum", TariffCalculator.formatMoney(1240000L, "sum"));
    }
}
