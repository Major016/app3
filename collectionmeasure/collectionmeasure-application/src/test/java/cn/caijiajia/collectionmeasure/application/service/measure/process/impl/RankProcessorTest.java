package cn.caijiajia.collectionmeasure.application.service.measure.process.impl;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;

import static org.assertj.core.api.Assertions.assertThat;

class RankProcessorTest {

    private RankProcessor rankProcessorUnderTest;

    @BeforeEach
    void setUp() {
        rankProcessorUnderTest = new RankProcessor();
    }

    @Test
    void testIsSupport() {
        // Setup
        final MeasureProcessorInput processorInput = new MeasureProcessorInput();
        final MeasureTask measureTask = new MeasureTask();
        measureTask.setTaskId("taskId");
        measureTask.setMeasureDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        processorInput.setMeasureTask(measureTask);
        processorInput.setCurrentMeasureIndex(MeasureIndexTreeVo.builder()
                .indexCode("indexCode")
                .processType("processType")
                .rankType("rankType")
                .build());
        final MeasureReaderOutput measureReaderOutput = new MeasureReaderOutput();
        final MeasureIndexValue measureIndexValue = new MeasureIndexValue();
        measureIndexValue.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        measureIndexValue.setEmployeeNumber("employeeNumber");
        measureIndexValue.setSuccess(false);
        measureIndexValue.setFieldKey("indexCode");
        measureIndexValue.setFieldValue("errorMsg");
        measureReaderOutput.setMeasureIndexSucSourceValueList(Collections.singletonList(measureIndexValue));
        processorInput.setReaderOutputList(Collections.singletonList(measureReaderOutput));

        // Run the test
        final boolean result = rankProcessorUnderTest.isSupport(processorInput);

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testDoProcess() {
        // Setup
        final MeasureProcessorInput processorInput = new MeasureProcessorInput();
        final MeasureTask measureTask = new MeasureTask();
        measureTask.setTaskId("taskId");
        measureTask.setMeasureDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        processorInput.setMeasureTask(measureTask);
        processorInput.setCurrentMeasureIndex(MeasureIndexTreeVo.builder()
                .indexCode("indexCode")
                .processType("CUSTOM_PM")
                .rankType("ASC")
                .build());
        final MeasureReaderOutput measureReaderOutput = new MeasureReaderOutput();
        final MeasureIndexValue measureIndexValue1 = new MeasureIndexValue();
        measureIndexValue1.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        measureIndexValue1.setEmployeeNumber("employeeNumber1");
        measureIndexValue1.setSuccess(false);
        measureIndexValue1.setFieldKey("indexCode");
        measureIndexValue1.setFieldValue("0.2");
        final MeasureIndexValue measureIndexValue2 = new MeasureIndexValue();
        measureIndexValue2.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        measureIndexValue2.setEmployeeNumber("employeeNumber2");
        measureIndexValue2.setSuccess(false);
        measureIndexValue2.setFieldKey("indexCode");
        measureIndexValue2.setFieldValue("0.2");
        final MeasureIndexValue measureIndexValue3 = new MeasureIndexValue();
        measureIndexValue3.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        measureIndexValue3.setEmployeeNumber("employeeNumber3");
        measureIndexValue3.setSuccess(false);
        measureIndexValue3.setFieldKey("indexCode");
        measureIndexValue3.setFieldValue("0.3");
        final MeasureIndexValue measureIndexValue4 = new MeasureIndexValue();
        measureIndexValue4.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        measureIndexValue4.setEmployeeNumber("employeeNumber4");
        measureIndexValue4.setSuccess(false);
        measureIndexValue4.setFieldKey("indexCode");
        measureIndexValue4.setFieldValue("0.4");
        measureReaderOutput.setMeasureIndexSucSourceValueList(Arrays.asList(measureIndexValue1, measureIndexValue2, measureIndexValue3, measureIndexValue4));
        processorInput.setReaderOutputList(Arrays.asList(measureReaderOutput));

        // expectedResult
        final MeasureProcessorOutput expectedResult = new MeasureProcessorOutput();
        expectedResult.setIndexCode("indexCode");
        final MeasureIndexValue expectedValue1 = new MeasureIndexValue();
        expectedValue1.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedValue1.setEmployeeNumber("employeeNumber1");
        expectedValue1.setSuccess(true);
        expectedValue1.setFieldKey("indexCode");
        expectedValue1.setFieldValue("1");
        final MeasureIndexValue expectedValue2 = new MeasureIndexValue();
        expectedValue2.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedValue2.setEmployeeNumber("employeeNumber2");
        expectedValue2.setSuccess(true);
        expectedValue2.setFieldKey("indexCode");
        expectedValue2.setFieldValue("1");
        final MeasureIndexValue expectedValue3 = new MeasureIndexValue();
        expectedValue3.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedValue3.setEmployeeNumber("employeeNumber3");
        expectedValue3.setSuccess(true);
        expectedValue3.setFieldKey("indexCode");
        expectedValue3.setFieldValue("3");
        final MeasureIndexValue expectedValue4 = new MeasureIndexValue();
        expectedValue4.setAttendanceDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedValue4.setEmployeeNumber("employeeNumber4");
        expectedValue4.setSuccess(true);
        expectedValue4.setFieldKey("indexCode");
        expectedValue4.setFieldValue("4");
        expectedResult.setMeasureIndexTargetValueList(Arrays.asList(expectedValue1, expectedValue2, expectedValue3, expectedValue4));

        // Run the test
        final MeasureProcessorOutput result = rankProcessorUnderTest.doProcess(processorInput);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }
}
