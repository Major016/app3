package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.BizCaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.BizCaseMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BizCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
 * BizCaseRepository 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class BizCaseRepositoryTest {

    @InjectMocks
    private BizCaseRepository bizCaseRepository;

    @Mock
    private BizCaseMapper bizCaseMapper;

    @Mock
    private BizCaseStructMapper bizCaseStructMapper;

    private BizCaseBo testBo;
    private BizCase testPojo;
    private Date testDate;

    @BeforeEach
    void setUp() {
        testDate = new Date();

        testBo = new BizCaseBo();
        testBo.setId(1L);
        testBo.setCaseId("P20251228001382");
        testBo.setUid("fee8db98-5cc1-4582-b7ba-358e49f0028d");
        testBo.setBatchNo("20260519001");
        testBo.setBizType("DH");
        testBo.setInitStatus(InitStatus.PENDING_INIT.getCode());
        testBo.setBizContextJson("{\"customer_name\":\"张三\"}");

        testPojo = new BizCase();
        testPojo.setId(1L);
        testPojo.setCaseId("P20251228001382");
        testPojo.setUid("fee8db98-5cc1-4582-b7ba-358e49f0028d");
        testPojo.setBatchNo("20260519001");
        testPojo.setBizType("DH");
        testPojo.setInitStatus(InitStatus.PENDING_INIT.getCode());
    }

    // ==================== insert ====================

    @Test
    void insert_shouldReturnNull_whenBoIsNull() {
        assertNull(bizCaseRepository.insert(null));
    }

    @Test
    void insert_shouldReturnNull_whenCaseIdIsBlank() {
        testBo.setCaseId(null);
        assertNull(bizCaseRepository.insert(testBo));

        testBo.setCaseId("");
        assertNull(bizCaseRepository.insert(testBo));
    }

    @Test
    void insert_shouldSaveAndReturnBo() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.save(any(BizCase.class))).thenReturn(1);

        BizCaseBo result = bizCaseRepository.insert(testBo);

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
        verify(bizCaseMapper).save(testPojo);
    }

    @Test
    void insert_shouldSetIdAfterSave() {
        testBo.setId(null);
        testPojo.setId(100L);

        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.save(any(BizCase.class))).thenReturn(1);

        BizCaseBo result = bizCaseRepository.insert(testBo);

        assertEquals(100L, result.getId());
    }

    // ==================== findByCaseId ====================

    @Test
    void findByCaseId_shouldReturnNull_whenCaseIdIsBlank() {
        assertNull(bizCaseRepository.findByCaseId(null));
        assertNull(bizCaseRepository.findByCaseId(""));
    }

    @Test
    void findByCaseId_shouldReturnBo_whenFound() {
        when(bizCaseMapper.selectByCaseId("P20251228001382")).thenReturn(testPojo);
        when(bizCaseStructMapper.toBo(any(BizCase.class))).thenReturn(testBo);

        BizCaseBo result = bizCaseRepository.findByCaseId("P20251228001382");

        assertNotNull(result);
        assertEquals("P20251228001382", result.getCaseId());
    }

    @Test
    void findByCaseId_shouldReturnNull_whenNotFound() {
        when(bizCaseMapper.selectByCaseId("NOT_EXIST")).thenReturn(null);

        assertNull(bizCaseRepository.findByCaseId("NOT_EXIST"));
    }

    // ==================== updateInitStatus ====================

    @Test
    void updateInitStatus_shouldReturnZero_whenCaseIdIsBlank() {
        assertEquals(0, bizCaseRepository.updateInitStatus(null, InitStatus.INITIALIZED.getCode()));
        assertEquals(0, bizCaseRepository.updateInitStatus("", InitStatus.INITIALIZED.getCode()));
    }

    @Test
    void updateInitStatus_shouldReturnZero_whenInitStatusIsBlank() {
        assertEquals(0, bizCaseRepository.updateInitStatus("case1", null));
        assertEquals(0, bizCaseRepository.updateInitStatus("case1", ""));
    }

    @Test
    void updateInitStatus_shouldCallMapper() {
        when(bizCaseMapper.updateInitStatusByCaseId("P20251228001382", "INITIALIZED")).thenReturn(1);

        int result = bizCaseRepository.updateInitStatus("P20251228001382", "INITIALIZED");

        assertEquals(1, result);
        verify(bizCaseMapper).updateInitStatusByCaseId("P20251228001382", "INITIALIZED");
    }

    // ==================== batchResetInitStatus ====================

    @Test
    void batchResetInitStatus_shouldReturnZero_whenParamsAreBlank() {
        assertEquals(0, bizCaseRepository.batchResetInitStatus(null, "INITIALIZED", testDate));
        assertEquals(0, bizCaseRepository.batchResetInitStatus("PENDING_INIT", null, testDate));
        assertEquals(0, bizCaseRepository.batchResetInitStatus("PENDING_INIT", "INITIALIZED", null));
    }

    @Test
    void batchResetInitStatus_shouldCallMapper() {
        when(bizCaseMapper.batchResetInitStatus("INITIALIZED", "PENDING_INIT", testDate)).thenReturn(50);

        int result = bizCaseRepository.batchResetInitStatus("INITIALIZED", "PENDING_INIT", testDate);

        assertEquals(50, result);
        verify(bizCaseMapper).batchResetInitStatus("INITIALIZED", "PENDING_INIT", testDate);
    }

    // ==================== findPendingByShard ====================

    @Test
    void findPendingByShard_shouldReturnBoList() {
        List<BizCase> pojoList = Arrays.asList(testPojo);
        List<BizCaseBo> boList = Arrays.asList(testBo);

        when(bizCaseMapper.selectPendingByShard("PENDING_INIT", testDate, 0, 10, 200))
                .thenReturn(pojoList);
        when(bizCaseStructMapper.toBoList(pojoList)).thenReturn(boList);

        List<BizCaseBo> result = bizCaseRepository.findPendingByShard("PENDING_INIT", testDate, 0, 10, 200);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("P20251228001382", result.get(0).getCaseId());
    }

    @Test
    void findPendingByShard_shouldReturnEmptyList_whenNoData() {
        when(bizCaseMapper.selectPendingByShard("PENDING_INIT", testDate, 0, 10, 200))
                .thenReturn(new ArrayList<>());
        when(bizCaseStructMapper.toBoList(anyList())).thenReturn(new ArrayList<>());

        List<BizCaseBo> result = bizCaseRepository.findPendingByShard("PENDING_INIT", testDate, 0, 10, 200);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== countByInitStatus ====================

    @Test
    void countByInitStatus_shouldReturnZero_whenParamsAreBlank() {
        assertEquals(0L, bizCaseRepository.countByInitStatus(null, testDate));
        assertEquals(0L, bizCaseRepository.countByInitStatus("", testDate));
        assertEquals(0L, bizCaseRepository.countByInitStatus("PENDING_INIT", null));
    }

    @Test
    void countByInitStatus_shouldReturnCount() {
        when(bizCaseMapper.countByInitStatus("PENDING_INIT", testDate)).thenReturn(100L);

        Long result = bizCaseRepository.countByInitStatus("PENDING_INIT", testDate);

        assertEquals(100L, result);
    }

    // ==================== insertOrUpdate ====================

    @Test
    void insertOrUpdate_shouldReturnZero_whenBoIsNull() {
        assertEquals(0, bizCaseRepository.insertOrUpdate(null));
    }

    @Test
    void insertOrUpdate_shouldReturnZero_whenCaseIdIsBlank() {
        testBo.setCaseId(null);
        assertEquals(0, bizCaseRepository.insertOrUpdate(testBo));

        testBo.setCaseId("");
        assertEquals(0, bizCaseRepository.insertOrUpdate(testBo));
    }

    @Test
    void insertOrUpdate_shouldCallMapperAndReturnRows() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.insertOrUpdate(any(BizCase.class))).thenReturn(1);

        int result = bizCaseRepository.insertOrUpdate(testBo);

        assertEquals(1, result);
        verify(bizCaseMapper).insertOrUpdate(testPojo);
    }

    @Test
    void insertOrUpdate_shouldReturnTwo_whenUpdateExisting() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.insertOrUpdate(any(BizCase.class))).thenReturn(2);

        int result = bizCaseRepository.insertOrUpdate(testBo);

        assertEquals(2, result);
    }

    // ==================== batchInsertOrUpdate ====================

    @Test
    void batchInsertOrUpdate_shouldReturnZero_whenListIsNull() {
        assertEquals(0, bizCaseRepository.batchInsertOrUpdate(null));
    }

    @Test
    void batchInsertOrUpdate_shouldReturnZero_whenListIsEmpty() {
        assertEquals(0, bizCaseRepository.batchInsertOrUpdate(new ArrayList<>()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void batchInsertOrUpdate_shouldWriteAll() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.batchInsertOrUpdate(anyList())).thenReturn(1);

        List<BizCaseBo> boList = Arrays.asList(testBo);
        int result = bizCaseRepository.batchInsertOrUpdate(boList);

        assertEquals(1, result);
        verify(bizCaseMapper).batchInsertOrUpdate(anyList());
    }

    @Test
    void batchInsertOrUpdate_shouldSkipNullAndBlankCaseId() {
        BizCaseBo nullBo = null;
        BizCaseBo blankBo = new BizCaseBo();
        blankBo.setCaseId("");

        List<BizCaseBo> boList = new ArrayList<>();
        boList.add(nullBo);
        boList.add(blankBo);

        int result = bizCaseRepository.batchInsertOrUpdate(boList);

        assertEquals(0, result);
        verifyNoInteractions(bizCaseMapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void batchInsertOrUpdate_shouldReturnAffectedRows() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.batchInsertOrUpdate(anyList())).thenReturn(2);

        BizCaseBo bo2 = new BizCaseBo();
        bo2.setCaseId("P20251228001383");
        bo2.setUid("uid2");
        bo2.setBatchNo("20260519001");
        bo2.setBizType("DH");
        bo2.setInitStatus(InitStatus.PENDING_INIT.getCode());

        List<BizCaseBo> boList = Arrays.asList(testBo, bo2);
        int result = bizCaseRepository.batchInsertOrUpdate(boList);

        assertEquals(2, result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void batchInsertOrUpdate_shouldBatchInChunksOf200() {
        when(bizCaseStructMapper.toPojo(any(BizCaseBo.class))).thenReturn(testPojo);
        when(bizCaseMapper.batchInsertOrUpdate(anyList())).thenReturn(200).thenReturn(50);

        List<BizCaseBo> boList = new ArrayList<>();
        for (int i = 0; i < 250; i++) {
            BizCaseBo bo = new BizCaseBo();
            bo.setCaseId("case_" + i);
            bo.setBatchNo("20260519001");
            boList.add(bo);
        }

        int result = bizCaseRepository.batchInsertOrUpdate(boList);

        assertEquals(250, result);
        verify(bizCaseMapper, times(2)).batchInsertOrUpdate(anyList());
    }

    @Test
    void batchInsertOrUpdate_shouldReturnZero_whenAllBoAreInvalid() {
        BizCaseBo nullBo = null;
        BizCaseBo blankBo = new BizCaseBo();
        blankBo.setCaseId(null);

        List<BizCaseBo> boList = new ArrayList<>();
        boList.add(nullBo);
        boList.add(blankBo);

        int result = bizCaseRepository.batchInsertOrUpdate(boList);

        assertEquals(0, result);
        verifyNoInteractions(bizCaseMapper);
    }
}
