package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalCreateResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.when;

@Slf4j
@RunWith(MockitoJUnitRunner.class)
public class ApprovalPlusStrategyTest {
    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private UserModel userModel;

    @InjectMocks
    private ApprovalPlusStrategy approvalPlusStrategy;

    @Test
    public void createApproval() {
        // Arrange
        CaseApplyRecordCommonRequest req = new CaseApplyRecordCommonRequest();
        req.setApplyCategory(ApplyCategory.LAW_ENTRUST);
        ApprovalCreateResp resp = new ApprovalCreateResp();
        resp.setApplyNo("test");
        // when
        // Act
        ApplyResponse applyResponse = null;
        try {
            applyResponse = approvalPlusStrategy.createApproval(req, userModel);
        } catch (CjjClientException e) {
            log.warn("check error", e);
        }
        // Assert
        assertEquals(null, applyResponse);
    }

    @Test
    public void getApproval() {
        // Arrange
        String applyNo = "test";
        // when
        ApprovalDetailResp approvalDetailResp = new ApprovalDetailResp();
        approvalDetailResp.setApplyUserId(0L);
        approvalDetailResp.setApplyNo("");
        approvalDetailResp.setApplyCategory("");
        approvalDetailResp.setApplyCategoryDesc("");
        approvalDetailResp.setApplyRealName("");
        approvalDetailResp.setApplyTime(new Date());
        approvalDetailResp.setApplyFlows(new ArrayList<>());
        approvalDetailResp.setData("");
        when(aresPlusFeignClient.getApproval(applyNo)).thenReturn(approvalDetailResp);
        ApplyDetailResponse<String> response = new ApplyDetailResponse<>();
        when(modelMapper.map(approvalDetailResp, new TypeToken<ApplyDetailResponse<String>>() {
        }.getType())).thenReturn(response);
        // Act
        ApplyDetailResponse<String> resp = approvalPlusStrategy.getApproval(applyNo, userModel);
        // Assert
        assertNotEquals(null, resp);
    }

    @Test
    public void getApprovalSensitiveData() {
        // Arrange
        // when
        // Act
        ApprovalSensitiveDetailResp resp = approvalPlusStrategy.getApprovalSensitiveData(new ApprovalSensitiveDetailReq(), userModel);
        // Assert
        assertEquals(null, resp);
    }

    @Test
    public void getApprovalFile() {
        // Arrange
        // when
        // Act
        ApprovalFileResp resp = approvalPlusStrategy.getApprovalFile(new ApprovalFileReq(), userModel);
        // Assert
        assertEquals(null, resp);
    }

    @Test
    public void approve() {
        // Arrange
        ApprovalDTO approvalDTO = ApprovalDTO.builder().applyStatus(ApplyStatus.PASS).build();
        // Act
        approvalPlusStrategy.approve(approvalDTO, userModel);
        // Assert
    }

    @Test
    public void tryAutoApprove() {
        // Arrange
        String applyNo = "test";
        // Act
        approvalPlusStrategy.tryAutoApprove(applyNo, userModel);
        // Assert
    }

    @Test
    public void overdue() {
        // Arrange
        String applyNo = "test";
        // Act
        approvalPlusStrategy.overdue(applyNo);
        // Assert
    }
}