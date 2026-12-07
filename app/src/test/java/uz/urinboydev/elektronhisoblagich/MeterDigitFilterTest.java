package uz.urinboydev.elektronhisoblagich;

import org.junit.Test;

import uz.urinboydev.elektronhisoblagich.ocr.MeterDigitFilter;

import static org.junit.Assert.assertEquals;

public class MeterDigitFilterTest {

    @Test
    public void extractBestReading_prefersMeterDigitsOverSpecs() {
        String noisyOcr = "DDS238-1\n220V 50Hz 10(40)A\n012655 kWh\nNo. 48291042";
        assertEquals("012655", MeterDigitFilter.extractBestReading(noisyOcr));
    }

    @Test
    public void extractBestReading_normalizesLookalikeCharacters() {
        String ocr = "kWh\n12O5S\n";
        assertEquals("12055", MeterDigitFilter.extractBestReading(ocr));
    }

    @Test
    public void extractBestReading_collapsesSpacesInsideDrumDigits() {
        String ocr = "0 3 4 1 0\nm3";
        assertEquals("03410", MeterDigitFilter.extractBestReading(ocr));
    }

    @Test
    public void extractRawDigits_handlesEmptyOrNull() {
        assertEquals("", MeterDigitFilter.extractRawDigits(null));
        assertEquals("", MeterDigitFilter.extractRawDigits("   "));
        assertEquals("", MeterDigitFilter.extractBestReading(""));
    }
}
