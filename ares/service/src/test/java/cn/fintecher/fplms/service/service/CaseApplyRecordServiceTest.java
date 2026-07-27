package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordRequestBase;
import cn.fintecher.fplms.service.model.response.CaseApplyRecordResponse;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.service.approval.impl.ApprovalPlusStrategy;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseApplyRecordServiceTest {

    @InjectMocks
    private CaseApplyRecordService caseApplyRecordService;

    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Mock
    private UserModel userModel;

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private ApprovalPlusStrategy approvalPlusStrategy;

    @Test
    public void testGetAccountApplyDetailsWhenApplyIdExists() {
        // Arrange
        Long applyId = 1L;
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setId(applyId);
        when(caseApplyRecordRepository.findById(applyId)).thenReturn(Optional.of(caseApplyRecord));

        // Act
        CaseApplyRecordResponse response = caseApplyRecordService.getAccountApplyDetails(applyId, userModel);

        // Assert
        assertEquals(applyId, response.getId());
    }

    @Test
    public void testGetAccountApplyDetailsWhenApplyIdDoesNotExist() {
        // Arrange
        Long applyId = 1L;
        when(caseApplyRecordRepository.findById(applyId)).thenReturn(Optional.empty());

        // Act
        CaseApplyRecordResponse response = caseApplyRecordService.getAccountApplyDetails(applyId, userModel);

        // Assert
        assertEquals(null, response.getId());
    }

    @Test
    public void testQueryAllApplyRecord() {
        // Arrange
        CaseApplyRecordRequestBase req = new CaseApplyRecordRequestBase();
        req.setCaseNumber("test");
        req.setBatchNumber("test");
        req.setPersonalName("test");
        req.setApplyCategory(ApplyCategory.LAW_ENTRUST);
        req.setApplyStatus(ApplyStatus.NOTAPPLY);
        req.setApplyRealName("test");
        req.setCheckRealName("test");
        req.setApplyTimeStart(new Date());
        req.setApplyTimeEnd(new Date());
        req.setType("test");
        req.setApplyTime(new Date());
        req.setApplyNo("test");
        Pageable pageable = Pageable.unpaged();
        // when
        when(caseApplyRecordRepository.queryAllApplyRecord(req.getApplyNo(), req.getApplyCategory().name(),
                req.getCaseNumber(), req.getBatchNumber(), req.getApplyStatus().name(), req.getApplyRealName()
                , req.getApplyTimeStart(), req.getApplyTimeEnd(), pageable)).thenReturn(Page.empty());
        // Act
        Page<CaseApplyRecordResponse> resp = caseApplyRecordService.queryAllApplyRecord(req, pageable);
        // Assert
        assertNotEquals(null, resp);
    }

    @Test
    public void testQueryMyApplyRecord() {
        // Arrange
        ApprovalMyRecordReq req = new ApprovalMyRecordReq();
        // Act
        PageResponse<ApprovalMyRecordResp> approvalMyRecordRespPageResponse = caseApplyRecordService.queryMyApplyRecord(req, userModel);
        // Assert
        assertEquals(null, approvalMyRecordRespPageResponse);
    }
}