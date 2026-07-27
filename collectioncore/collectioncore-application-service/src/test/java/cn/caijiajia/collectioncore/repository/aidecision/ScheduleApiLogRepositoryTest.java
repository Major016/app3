package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.ScheduleApiLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ScheduleApiLogBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleApiType;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.ScheduleApiLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ScheduleApiLog;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ScheduleApiLogRepository 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class ScheduleApiLogRepositoryTest {

    @InjectMocks
    private ScheduleApiLogRepository scheduleApiLogRepository;

    @Mock
    private ScheduleApiLogMapper scheduleApiLogMapper;

    @Mock
    private ScheduleApiLogStructMapper scheduleApiLogStructMapper;

    private ScheduleApiLogBo testBo;
    private ScheduleApiLog testPojo;
    private Date testDate;

    @BeforeEach
    void setUp() {
        testDate = new Date();

        testBo = new ScheduleApiLogBo();
        testBo.setId(1L);
        testBo.setCaseId("P20251228001382");
        testBo.setApiType(ScheduleApiType.SCHEDULE.getCode());
        testBo.setRequestUrl("/brain/schedule/P20251228001382/fee8db98");
        testBo.setHttpStatus(200);
        testBo.setLatencyMs(1200);
        testBo.setIsFallback(0);

        testPojo = new ScheduleApiLog();
        testPojo.setId(1L);
        testPojo.setCaseId("P20251228001382");
        testPojo.setApiType(ScheduleApiType.SCHEDULE.getCode());
        testPojo.setRequestUrl("/brain/schedule/P20251228001382/fee8db98");
        testPojo.setHttpStatus(200);
        testPojo.setLatencyMs(1200);
        testPojo.setIsFallback(0);
    }

    // ==================== insert ====================

    @Test
    void insert_shouldReturnNull_whenBoIsNull() {
        assertNull(scheduleApiLogRepository.insert(null));
    }

    @Test
    void insert_shouldReturnNull_whenApiTypeIsBlank() {
        testBo.setApiType(null);
        assertNull(scheduleApiLogRepository.insert(testBo));

        testBo.setApiType("");
        assertNull(scheduleApiLogRepository.insert(testBo));
    }

    @Test
    void insert_shouldSaveAndReturnBo() {
        when(scheduleApiLogStructMapper.toPojo(any(ScheduleApiLogBo.class))).thenReturn(testPojo);
        when(scheduleApiLogMapper.save(any(ScheduleApiLog.class))).thenReturn(1);

        ScheduleApiLogBo result = scheduleApiLogRepository.insert(testBo);

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
        assertEquals("SCHEDULE", result.getApiType());
        verify(scheduleApiLogMapper).save(testPojo);
    }

    @Test
    void insert_shouldSetIdAfterSave() {
        testBo.setId(null);
        testPojo.setId(300L);

        when(scheduleApiLogStructMapper.toPojo(any(ScheduleApiLogBo.class))).thenReturn(testPojo);
        when(scheduleApiLogMapper.save(any(ScheduleApiLog.class))).thenReturn(1);

        ScheduleApiLogBo result = scheduleApiLogRepository.insert(testBo);

        assertEquals(300L, result.getId());
    }

    @Test
    void insert_shouldAllowNullCaseId_forReadyCheck() {
        testBo.setCaseId(null);
        testBo.setApiType(ScheduleApiType.READY.getCode());

        when(scheduleApiLogStructMapper.toPojo(any(ScheduleApiLogBo.class))).thenReturn(testPojo);
        when(scheduleApiLogMapper.save(any(ScheduleApiLog.class))).thenReturn(1);

        ScheduleApiLogBo result = scheduleApiLogRepository.insert(testBo);

        assertNotNull(result);
    }

    // ==================== findByCaseIdAndTimeRange ====================

    @Test
    void findByCaseIdAndTimeRange_shouldReturnNull_whenCaseIdIsBlank() {
        assertNull(scheduleApiLogRepository.findByCaseIdAndTimeRange(null, testDate, testDate));
        assertNull(scheduleApiLogRepository.findByCaseIdAndTimeRange("", testDate, testDate));
    }

    @Test
    void findByCaseIdAndTimeRange_shouldReturnBoList() {
        List<ScheduleApiLog> pojoList = Arrays.asList(testPojo);
        List<ScheduleApiLogBo> boList = Arrays.asList(testBo);

        when(scheduleApiLogMapper.selectByCaseIdAndTimeRange("P20251228001382", testDate, testDate))
                .thenReturn(pojoList);
        when(scheduleApiLogStructMapper.toBoList(pojoList)).thenReturn(boList);

        List<ScheduleApiLogBo> result = scheduleApiLogRepository.findByCaseIdAndTimeRange(
                "P20251228001382", testDate, testDate);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== queryByPage ====================

    @Test
    void queryByPage_shouldReturnPagedResult() {
        List<ScheduleApiLog> pojoList = Arrays.asList(testPojo);
        List<ScheduleApiLogBo> boList = Arrays.asList(testBo);

        when(scheduleApiLogMapper.selectByCondition(any(), any(), any(), any()))
                .thenReturn(pojoList);
        when(scheduleApiLogStructMapper.toBoList(pojoList)).thenReturn(boList);

        PageInfo<ScheduleApiLogBo> result = scheduleApiLogRepository.queryByPage(
                "P20251228001382", "SCHEDULE", testDate, testDate, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
    }

    // ==================== countFallbackByTimeRange ====================

    @Test
    void countFallbackByTimeRange_shouldReturnZero_whenDatesAreNull() {
        assertEquals(0L, scheduleApiLogRepository.countFallbackByTimeRange(null, testDate));
        assertEquals(0L, scheduleApiLogRepository.countFallbackByTimeRange(testDate, null));
    }

    @Test
    void countFallbackByTimeRange_shouldReturnCount() {
        when(scheduleApiLogMapper.countFallbackByTimeRange(testDate, testDate)).thenReturn(5L);

        Long result = scheduleApiLogRepository.countFallbackByTimeRange(testDate, testDate);

        assertEquals(5L, result);
    }

    // ==================== countByTimeRange ====================

    @Test
    void countByTimeRange_shouldReturnZero_whenDatesAreNull() {
        assertEquals(0L, scheduleApiLogRepository.countByTimeRange(null, testDate));
        assertEquals(0L, scheduleApiLogRepository.countByTimeRange(testDate, null));
    }

    @Test
    void countByTimeRange_shouldReturnCount() {
        when(scheduleApiLogMapper.countByTimeRange(testDate, testDate)).thenReturn(100L);

        Long result = scheduleApiLogRepository.countByTimeRange(testDate, testDate);

        assertEquals(100L, result);
    }

    // ==================== avgLatencyMs ====================

    @Test
    void avgLatencyMs_shouldReturnNull_whenDatesAreNull() {
        assertNull(scheduleApiLogRepository.avgLatencyMs(null, testDate));
        assertNull(scheduleApiLogRepository.avgLatencyMs(testDate, null));
    }

    @Test
    void avgLatencyMs_shouldReturnValue() {
        when(scheduleApiLogMapper.avgLatencyMs(testDate, testDate)).thenReturn(2500L);

        Long result = scheduleApiLogRepository.avgLatencyMs(testDate, testDate);

        assertEquals(2500L, result);
    }

    @Test
    void avgLatencyMs_shouldReturnNull_whenNoData() {
        when(scheduleApiLogMapper.avgLatencyMs(testDate, testDate)).thenReturn(null);

        assertNull(scheduleApiLogRepository.avgLatencyMs(testDate, testDate));
    }
}
