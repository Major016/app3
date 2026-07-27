package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.negotiate.*;
import cn.caijiajia.aresplus.feignclient.NegotiateRepaymentFeignClient;
import cn.fintecher.fplms.common.model.UserModel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RunWith(MockitoJUnitRunner.class)
public class NegotiateRepaymentControllerTest {
    @Mock
    private NegotiateRepaymentFeignClient negotiateRepaymentFeignClient;
    @Mock
    private UserModel userModel;
    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private NegotiateRepaymentController negotiateRepaymentController;

    @Test
    public void viewNegotiateRepaymentApply() {
        // Arrange
        // Act
        negotiateRepaymentController.viewNegotiateRepaymentApply(new NegotiateRepaymentApplyViewReq(), userModel);
    }

    @Test
    public void trialNegotiateRepaymentOrder() {
        // Arrange
        // Act
        negotiateRepaymentController.trialNegotiateRepaymentOrder(new NegotiateRepaymentTrailOrderReq(), userModel);
    }

    @Test
    public void trialNegotiateRepaymentPlan() {
        // Arrange
        // Act
        negotiateRepaymentController.trialNegotiateRepaymentPlan(new NegotiateRepaymentTrailOrderPlanReq(), userModel);
    }

    @Test
    public void uploadNegotiateRepayment() {
        // Arrange
        // Act
        try {
            negotiateRepaymentController.uploadNegotiateRepayment(multipartFile, userModel);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void submitNegotiateRepayment() {
        // Arrange
        // Act
        negotiateRepaymentController.submitNegotiateRepayment(new NegotiateRepaymentSubmitReq(), userModel);
    }

    @Test
    public void sendNegotiateRepaymentSms() {
        // Arrange
        // Act
        negotiateRepaymentController.sendNegotiateRepaymentSms(new NegotiateRepaymentSmsSendReq(), userModel);
    }

    @Test
    public void retryNegotiateRepaymentNotary() {
        // Arrange
        // Act
        negotiateRepaymentController.retryNegotiateRepaymentNotary(new NegotiateRepaymentNotaryRetryReq(), userModel);
    }

    @Test
    public void getNegotiateRepaymentList() {
        // Arrange
        // Act
        negotiateRepaymentController.getNegotiateRepaymentList(new NegotiateRepaymentListReq(), userModel);
    }

    @Test
    public void getNegotiateRepaymentDetail() {
        // Arrange
        // Act
        negotiateRepaymentController.getNegotiateRepaymentDetail(new NegotiateRepaymentDetailReq(), userModel);
    }
}