package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.CaseScheduleStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.CaseScheduleBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleSource;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.CaseScheduleMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.CaseSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CaseScheduleRepository 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class CaseScheduleRepositoryTest {

    @InjectMocks
    private CaseScheduleRepository caseScheduleRepository;

    @Mock
    private CaseScheduleMapper caseScheduleMapper;

    @Mock
    private CaseScheduleStructMapper caseScheduleStructMapper;

    private CaseScheduleBo testBo;
    private CaseSchedule testPojo;
    private Date testDate;

    @BeforeEach
    void setUp() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        testDate = sdf.parse("2026-05-19");

        testBo = new CaseScheduleBo();
        testBo.setId(1L);
        testBo.setCaseId("P20251228001382");
        testBo.setScheduleDate(testDate);
        testBo.setScheduleJson("{\"risk_profile\":{}}");
        testBo.setIsFallback(0);
        testBo.setSource(ScheduleSource.SCHEDULE_API.getCode());

        testPojo = new CaseSchedule();
        testPojo.setId(1L);
        testPojo.setCaseId("P20251228001382");
        testPojo.setScheduleDate(testDate);
        testPojo.setIsFallback(0);
        testPojo.setSource(ScheduleSource.SCHEDULE_API.getCode());
    }

    // ==================== insert ====================

    @Test
    void insert_shouldReturnNull_whenBoIsNull() {
        assertNull(caseScheduleRepository.insert(null));
    }

    @Test
    void insert_shouldReturnNull_whenCaseIdIsBlank() {
        testBo.setCaseId(null);
        assertNull(caseScheduleRepository.insert(testBo));

        testBo.setCaseId("");
        assertNull(caseScheduleRepository.insert(testBo));
    }

    @Test
    void insert_shouldReturnNull_whenScheduleDateIsNull() {
        testBo.setScheduleDate(null);
        assertNull(caseScheduleRepository.insert(testBo));
    }

    @Test
    void insert_shouldSaveAndReturnBo() {
        when(caseScheduleStructMapper.toPojo(any(CaseScheduleBo.class))).thenReturn(testPojo);
        when(caseScheduleMapper.save(any(CaseSchedule.class))).thenReturn(1);

        CaseScheduleBo result = caseScheduleRepository.insert(testBo);

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
        verify(caseScheduleMapper).save(testPojo);
    }

    @Test
    void insert_shouldSetIdAfterSave() {
        testBo.setId(null);
        testPojo.setId(200L);

        when(caseScheduleStructMapper.toPojo(any(CaseScheduleBo.class))).thenReturn(testPojo);
        when(caseScheduleMapper.save(any(CaseSchedule.class))).thenReturn(1);

        CaseScheduleBo result = caseScheduleRepository.insert(testBo);

        assertEquals(200L, result.getId());
    }

    // ==================== findByCaseIdAndDate ====================

    @Test
    void findByCaseIdAndDate_shouldReturnNull_whenCaseIdIsBlank() {
        assertNull(caseScheduleRepository.findByCaseIdAndDate(null, testDate));
        assertNull(caseScheduleRepository.findByCaseIdAndDate("", testDate));
    }

    @Test
    void findByCaseIdAndDate_shouldReturnNull_whenScheduleDateIsNull() {
        assertNull(caseScheduleRepository.findByCaseIdAndDate("case1", null));
    }

    @Test
    void findByCaseIdAndDate_shouldReturnBo_whenFound() {
        when(caseScheduleMapper.selectByCaseIdAndDate("P20251228001382", testDate)).thenReturn(testPojo);
        when(caseScheduleStructMapper.toBo(any(CaseSchedule.class))).thenReturn(testBo);

        CaseScheduleBo result = caseScheduleRepository.findByCaseIdAndDate("P20251228001382", testDate);

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
    }

    @Test
    void findByCaseIdAndDate_shouldReturnNull_whenNotFound() {
        when(caseScheduleMapper.selectByCaseIdAndDate("NOT_EXIST", testDate)).thenReturn(null);

        assertNull(caseScheduleRepository.findByCaseIdAndDate("NOT_EXIST", testDate));
    }

    // ==================== findPrevDayByCaseId ====================

    @Test
    void findPrevDayByCaseId_shouldReturnNull_whenCaseIdIsBlank() {
        assertNull(caseScheduleRepository.findPrevDayByCaseId(null, testDate));
        assertNull(caseScheduleRepository.findPrevDayByCaseId("", testDate));
    }

    @Test
    void findPrevDayByCaseId_shouldReturnNull_whenScheduleDateIsNull() {
        assertNull(caseScheduleRepository.findPrevDayByCaseId("case1", null));
    }

    @Test
    void findPrevDayByCaseId_shouldReturnPrevDayBo_whenFound() {
        when(caseScheduleMapper.selectPrevDayByCaseId("P20251228001382", testDate)).thenReturn(testPojo);
        when(caseScheduleStructMapper.toBo(any(CaseSchedule.class))).thenReturn(testBo);

        CaseScheduleBo result = caseScheduleRepository.findPrevDayByCaseId("P20251228001382", testDate);

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
    }

    @Test
    void findPrevDayByCaseId_shouldReturnNull_whenNoPrevDay() {
        when(caseScheduleMapper.selectPrevDayByCaseId("NEW_CASE", testDate)).thenReturn(null);

        assertNull(caseScheduleRepository.findPrevDayByCaseId("NEW_CASE", testDate));
    }

    // ==================== deleteByScheduleDateBefore ====================

    @Test
    void deleteByScheduleDateBefore_shouldReturnZero_whenDateIsNull() {
        assertEquals(0, caseScheduleRepository.deleteByScheduleDateBefore(null));
    }

    @Test
    void deleteByScheduleDateBefore_shouldCallMapper() {
        when(caseScheduleMapper.deleteByScheduleDateBefore(testDate)).thenReturn(30);

        int result = caseScheduleRepository.deleteByScheduleDateBefore(testDate);

        assertEquals(30, result);
        verify(caseScheduleMapper).deleteByScheduleDateBefore(testDate);
    }
}
