package cn.fintecher.fplms.service.service.auth;

import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CaseSensitiveReq;
import cn.fintecher.fplms.service.model.response.PersonInfoResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.service.CardService;
import cn.fintecher.fplms.service.service.CaseOperatorPageService;
import cn.fintecher.fplms.service.service.UserSupplementService;
import cn.fintecher.fplms.service.service.enums.PersonalInfoAttributeEnum;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CaseSensitiveServiceTest {

    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private PersonalContactRepository personalContactRepository;
    @Mock
    private CardService cardService;
    @Mock
    private CaseAuthService caseAuthService;
    @Mock
    private UserSupplementService userSupplementService;
    @Mock
    private CaseOperatorPageService caseOperatorPageService;
    @Mock
    private UserModel userModel;

    @InjectMocks
    private CaseSensitiveService caseSensitiveService;

    @Test
    public void testGetCaseAttributeAuthPersonalSupplementImg() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("CASE001");
        req.setImgId("IMG001");
        req.setImageType("jpg");
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setRuleCategory(RuleCategory.TEL);
        when(userSupplementService.getImgBase64ByImgId("IMG001", "jpg")).thenReturn("base64img");

        // Act
        PersonInfoResponse result = caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("base64img", result.getImg());
        verify(caseAuthService).authPersonal(RuleCategory.TEL, "CASE001", userModel);
        verify(userSupplementService).getImgBase64ByImgId("IMG001", "jpg");
    }

    @Test
    public void testGetCaseAttributeAuthPersonalSupplementImg_authThrows() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("CASE001");
        req.setImgId("IMG001");
        req.setImageType("jpg");
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setRuleCategory(RuleCategory.TEL);
        doThrow(new CjjClientException(403, "no permission")).when(caseAuthService).authPersonal(any(), anyString(), any());

        // Act
        try {
            caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
            Assert.fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertNotNull(e);
        }
        verify(caseAuthService).authPersonal(RuleCategory.TEL, "CASE001", userModel);
        verify(userSupplementService, never()).getImgBase64ByImgId(anyString(), anyString());
    }

    @Test
    public void testGetCaseAttributeAuthPersonal_unsupportedAttribute() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setAttribute("unknownAttribute");
        req.setRuleCategory(RuleCategory.TEL);

        // Act
        try {
            caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
            Assert.fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertNotNull(e);
        }
        verify(caseAuthService, never()).authPersonal(any(), anyString(), any());
    }

    @Test
    public void testGetCaseAttributeAuthTeamSupplementImg() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("CASE001");
        req.setImgId("IMG001");
        req.setImageType("jpg");
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setRuleCategory(RuleCategory.TEL);
        when(userSupplementService.getImgBase64ByImgId("IMG001", "jpg")).thenReturn("base64img");

        // Act
        PersonInfoResponse result = caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("base64img", result.getImg());
        verify(caseAuthService).authTeam(RuleCategory.TEL, "CASE001", userModel);
        verify(userSupplementService).getImgBase64ByImgId("IMG001", "jpg");
    }

    @Test
    public void testGetCaseAttributeAuthTeamSupplementImg_authThrows() {
        // Arrange
        CaseSensitiveReq req = new CaseSensitiveReq();
        req.setCaseNumber("CASE001");
        req.setImgId("IMG001");
        req.setImageType("jpg");
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setRuleCategory(RuleCategory.TEL);
        doThrow(new CjjClientException(403, "no permission")).when(caseAuthService).authTeam(any(), anyString(), any());

        // Act
        try {
            caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
            Assert.fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertNotNull(e);
        }
        verify(caseAuthService).authTeam(RuleCategory.TEL, "CASE001", userModel);
        verify(userSupplementService, never()).getImgBase64ByImgId(anyString(), anyString());
    }
}
