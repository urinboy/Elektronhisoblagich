package uz.urinboydev.elektronhisoblagich;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;
import uz.urinboydev.elektronhisoblagich.ocr.ExperimentCsvHelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ExperimentCsvHelperTest {

    @Test
    public void exactMatch_preservesLeadingZeros() {
        assertTrue(ExperimentCsvHelper.isExactMatch("03410", "03410"));
        assertFalse(ExperimentCsvHelper.isExactMatch("03410", "3410"));
        assertFalse(ExperimentCsvHelper.isExactMatch("03410", ""));
        assertFalse(ExperimentCsvHelper.isExactMatch("", ""));
    }

    @Test
    public void digitAccuracy_computesLevenshteinPercentage() {
        assertEquals(100.0, ExperimentCsvHelper.calculateDigitAccuracyPercent("12655", "12655"), 0.01);
        assertEquals(80.0, ExperimentCsvHelper.calculateDigitAccuracyPercent("12655", "12855"), 0.01);
        assertEquals(80.0, ExperimentCsvHelper.calculateDigitAccuracyPercent("12655", "2655"), 0.01);
        assertEquals(0.0, ExperimentCsvHelper.calculateDigitAccuracyPercent("12655", ""), 0.01);
        assertEquals(0.0, ExperimentCsvHelper.calculateDigitAccuracyPercent("12655", "99999"), 0.01);
    }

    @Test
    public void needsManualCorrection_isInverseOfExactMatch() {
        assertFalse(ExperimentCsvHelper.needsManualCorrection("03410", "03410"));
        assertTrue(ExperimentCsvHelper.needsManualCorrection("03410", "03418"));
        assertTrue(ExperimentCsvHelper.needsManualCorrection("03410", ""));
    }

    @Test
    public void buildCsv_formatsAllRequiredColumnsCorrectly() {
        ExperimentRecordEntity r = new ExperimentRecordEntity(
                "exp_01.jpg",
                "/tmp/exp_01.jpg",
                ExperimentCsvHelper.KIND_MECHANICAL,
                ExperimentCsvHelper.LIGHT_BRIGHT,
                "12655",
                "12855",
                "12655",
                180L,
                95L,
                1000L
        );

        String csv = ExperimentCsvHelper.buildCsv(Collections.singletonList(r));
        String[] lines = csv.trim().split("\\r?\\n");
        assertEquals(2, lines.length);
        assertEquals(ExperimentCsvHelper.CSV_HEADER, lines[0]);
        assertEquals(
                "exp_01.jpg,mexanik,yorug,12655,12855,12655,false,true,80.0,100.0,180,95,true,false",
                lines[1]
        );
    }

    @Test
    public void computeSummary_aggregatesRatesAndAverages() {
        ExperimentRecordEntity r1 = new ExperimentRecordEntity(
                "exp_01.jpg", "/tmp/1.jpg",
                ExperimentCsvHelper.KIND_MECHANICAL, ExperimentCsvHelper.LIGHT_BRIGHT,
                "12655", "12855", "12655", 200L, 100L, 1L
        );
        ExperimentRecordEntity r2 = new ExperimentRecordEntity(
                "exp_02.jpg", "/tmp/2.jpg",
                ExperimentCsvHelper.KIND_ELECTRONIC, ExperimentCsvHelper.LIGHT_DIM,
                "03410", "03410", "03410", 100L, 80L, 2L
        );

        ExperimentCsvHelper.Summary s = ExperimentCsvHelper.computeSummary(Arrays.asList(r1, r2));
        assertEquals(2, s.totalCount);
        assertEquals(1, s.exactCountA);
        assertEquals(2, s.exactCountB);
        assertEquals(50.0, s.exactRateA, 0.01);
        assertEquals(100.0, s.exactRateB, 0.01);
        assertEquals(90.0, s.avgDigitAccuracyA, 0.01);
        assertEquals(100.0, s.avgDigitAccuracyB, 0.01);
        assertEquals(150.0, s.avgTimeAMs, 0.01);
        assertEquals(90.0, s.avgTimeBMs, 0.01);
        assertEquals(50.0, s.manualFixRateA, 0.01);
        assertEquals(0.0, s.manualFixRateB, 0.01);
    }

    @Test
    public void escapeCsv_handlesCommasAndQuotes() {
        assertEquals("\"a,b\"", ExperimentCsvHelper.escapeCsv("a,b"));
        assertEquals("\"a\"\"b\"", ExperimentCsvHelper.escapeCsv("a\"b"));
        assertEquals("plain", ExperimentCsvHelper.escapeCsv("plain"));
    }
}
