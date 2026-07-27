package cn.fintecher.fplms.service.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
@RunWith(MockitoJUnitRunner.class)
public class RecordingConversionUtilTest {

    @Test
    public void testSourceUrlToFileNameWhenUrlIsValidThenReturnFileName() {
        // Arrange
        String sourceUrl = "http://example.com/path/to/file.wav";

        // Act
        String result = RecordingConversionUtil.sourceUrlToFileName(sourceUrl);

        RecordingConversionUtil.fileNameToOSSPath("test_abcd_efg");

        RecordingConversionUtil.ossDirectoryToOSSPath("/example.com/path/to/test_abcd_efg222file.wav");

        RecordingConversionUtil.conversionToOSSPath("/example.com/path/to/008H2O2DGS8CN2U2EECJ42LAES00394C_2021-07-19_01-45-15_20014_10014_600213880576166_0001031c4eca243e-00CF020F-100028FD-00000001.wav");

    }
}