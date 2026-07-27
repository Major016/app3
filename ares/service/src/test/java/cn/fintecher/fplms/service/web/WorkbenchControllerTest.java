package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CaseSensitiveReq;
import cn.fintecher.fplms.service.model.response.PersonInfoResponse;
import cn.fintecher.fplms.service.service.auth.CaseSensitiveService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.http.HttpServletRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WorkbenchControllerTest {

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;
    @Mock
    private CaseInfoFeignClient caseInfoFeignClient;
    @Mock
    private CaseSensitiveService caseSensitiveService;
    @Mock
    private UserModel userModel;
    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private WorkbenchController workbenchController;

    @Test
    public void getTelPersonalSupplementImgAttribute() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("CASE001");
        PersonInfoResponse expected = new PersonInfoResponse();
        expected.setImg("base64img");
        when(caseSensitiveService.getCaseAttributeAuthPersonal(any(), any())).thenReturn(expected);

        // Act
        PersonInfoResponse result = workbenchController.getTelPersonalSupplementImgAttribute(req, userModel, servletRequest);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("base64img", result.getImg());
        verify(caseSensitiveService).getCaseAttributeAuthPersonal(any(), eq(userModel));
    }

    @Test
    public void getTelPersonalSupplementImgAttribute_blankCaseNumber() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("");

        // Act
        try {
            workbenchController.getTelPersonalSupplementImgAttribute(req, userModel, servletRequest);
            Assert.fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertNotNull(e);
        }
        verify(caseSensitiveService, never()).getCaseAttributeAuthPersonal(any(), any());
    }

    @Test
    public void getTelPersonalSupplementImgAttribute_nullCaseNumber() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();

        // Act
        try {
            workbenchController.getTelPersonalSupplementImgAttribute(req, userModel, servletRequest);
            Assert.fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertNotNull(e);
        }
        verify(caseSensitiveService, never()).getCaseAttributeAuthPersonal(any(), any());
    }
}
