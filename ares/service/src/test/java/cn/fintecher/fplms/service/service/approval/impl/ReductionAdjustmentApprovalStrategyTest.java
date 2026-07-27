package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.aresplus.dto.req.reduction.ReductionReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.reduction.ApplyDetailResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.ReductionFeignClient;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import junit.framework.TestCase;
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

import static org.mockito.Mockito.when;

/**
 * @author
 */
@Slf4j
@RunWith(MockitoJUnitRunner.class)
public class ReductionAdjustmentApprovalStrategyTest extends TestCase {
    @Mock
    private AresPlusFeignClient aresPlusFeignClient;
    @Mock
    private ReductionFeignClient reductionFeignClient;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private UserModel userModel;
    @InjectMocks
    private ReductionAdjustmentApprovalStrategy reductionAdjustmentApprovalStrategy;

    @Test
    public void testGetApproval() {
        // arrange
        String applyNo = "123";

        ApprovalDetailResp resp = new ApprovalDetailResp();
        resp.setApplyUserId(0L);
        resp.setApplyNo("123123");
        resp.setApplyCategory("");
        resp.setApplyCategoryDesc("123123");
        resp.setApplyRealName("");
        resp.setApplyTime(new Date());
        resp.setApplyUserDynamicDeptName("123123");
        resp.setApplyFlows(new ArrayList<>());
        resp.setData("1231");
        ApplyDetailResponse<String> response = new ApplyDetailResponse<>();

        ApplyDetailResp applyDetailResp = new ApplyDetailResp();
        ReductionReq req = new ReductionReq();
        req.setApplyNo(applyNo);
        // when
        when(reductionFeignClient.getApplyDetail(req, userModel.getToken())).thenReturn(applyDetailResp);
        when(aresPlusFeignClient.getApproval(applyNo)).thenReturn(resp);
        when(modelMapper.map(resp, new TypeToken<ApplyDetailResponse<String>>() {
        }.getType())).thenReturn(response);
        // act
        reductionAdjustmentApprovalStrategy.getApproval(applyNo, userModel);
    }
}