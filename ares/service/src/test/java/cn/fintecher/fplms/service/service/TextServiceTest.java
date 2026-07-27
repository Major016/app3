package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ExpireType;
import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.entity.domain.UserTag;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TextServiceTest {

    @Mock
    private UploadFileService mockUploadFileService;

    @InjectMocks
    private TextService textServiceUnderTest;

    @Test
    public void testGenerateTxtFile() throws Exception {
        // Setup
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final UploadFile result = textServiceUnderTest.generateTxtFile(Arrays.asList("value"), "butchNumber");

    }

    @Test
    public void testGenerateTxtFile_UploadFileServiceThrowsException() throws Exception {
        // Setup
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        final UploadFile result = textServiceUnderTest.generateTxtFile(Arrays.asList("value"), "butchNumber");

    }

    @Test
    public void testCalcExpirationDate() {
        // Setup
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Run the test
        textServiceUnderTest.calcExpirationDate(userTag);

        // Verify the results
    }

    @Test
    public void testGenerateLog() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));

        final TagLog expectedResult = new TagLog();
        final CaseInfo caseInfo1 = new CaseInfo();
        expectedResult.setCaseInfo(caseInfo1);
        expectedResult.setCustomerName("customerName");
        expectedResult.setPhoneNo("phoneNo");
        expectedResult.setIdCard("idCard");
        expectedResult.setTagLevel(TagLevel.AT);
        expectedResult.setAgentId(0L);
        expectedResult.setAgentCode("agentCode");
        expectedResult.setAgentName("agentName");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Run the test
        final TagLog result = textServiceUnderTest.generateLog(TagLevel.AT, caseInfo, "customerName", "phoneNo",
                "idCard", 0L, "agentName", "agentCode");

    }
}
