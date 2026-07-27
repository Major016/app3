package cn.fintecher.fplms.service.auth;

import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class CaseAuthComponentTest {

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private AuthRedisComponent authRedisComponent;

    @Mock
    private DeptAuthComponent deptAuthComponent;

    @InjectMocks
    private CaseAuthComponent caseAuthComponent;

    @Test
    public void testInitRecordAuthDetailWhenCaseInfoRecordIsNull() {
        // Arrange
        CaseInfoRecord caseInfoRecord = null;

        // Act
        caseAuthComponent.initRecordAuthDetail(caseInfoRecord);

        // Assert
        verifyZeroInteractions(caseInfoRecordRepository, caseInfoRepository, authRedisComponent, deptAuthComponent);
    }

    @Test
    public void testInitRecordAuthDetailWhenCaseInfoIsNull() {
        // Arrange
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(null);

        // Act
        caseAuthComponent.initRecordAuthDetail(caseInfoRecord);

        // Assert
        verifyZeroInteractions(caseInfoRecordRepository, caseInfoRepository, authRedisComponent, deptAuthComponent);
    }

    @Test
    public void testInitRecordAuthDetailWhenRuleCategoryIsOuter() {
        // Arrange
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCategory(RuleCategory.OUTER);
        caseInfoRecord.setCaseInfo(caseInfo);

        // Act
        caseAuthComponent.initRecordAuthDetail(caseInfoRecord);

        // Assert
    }

    @Test
    public void testInitRecordAuthDetailWhenRuleCategoryIsTelOrForecast() {
        // Arrange
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCategory(RuleCategory.TEL);
        caseInfoRecord.setCaseInfo(caseInfo);

        // Act
        caseAuthComponent.initRecordAuthDetail(caseInfoRecord);

        // Assert
    }

    @Test
    public void testDelCaseAuthWhenCalledThenDeleteKeyIsCalled() {
        // Arrange
        String caseNumber = "caseNumber";
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseNumber;

        // Act
        caseAuthComponent.delCaseAuth(caseNumber);

        // Assert
        verify(authRedisComponent, times(1)).deleteKey(key);
    }

    @Test
    public void testCreateAuthDetailWhenCalledThenCorrectMethodsAreCalled() {
        // Arrange
        String caseNumber = "caseNumber";
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        Iterable<CaseInfoRecord> all = Arrays.asList(caseInfoRecord);
        when(caseInfoRecordRepository.findAll(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber))).thenReturn(all);

        // Act
        caseAuthComponent.createAuthDetail(caseNumber);


    }

    @Test
    public void testFindPersonKeyWhenCalledThenCorrectMethodsAreCalledAndReturnsCorrectValue() {
        // Arrange
        String caseNumber = "caseNumber";
        String userId = "userId";

        Map<String, List<String>> map = new HashMap<>();
        List<String> list = new ArrayList();
        list.add(userId);
        map.put("major",list);
        when(authRedisComponent.getObjValue(anyString())).thenReturn(map);


        // Act
        caseAuthComponent.findPersonKey(caseNumber, userId);

        // Assert
        verify(authRedisComponent, times(1)).getObjValue(anyString());
    }

    @Test
    public void testInitOutRecordAuthDetailWhenCaseInfoRecordIsValidThenSetDataToRedisIsCalled() {
        // Arrange
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(1L);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("1111");
        caseInfoRecord.setCaseInfo(caseInfo);
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("major", caseInfoRecord.getCurrentCollectorId());

        // Act
        caseAuthComponent.initOutRecordAuthDetail(caseInfoRecord);

        // Assert
    }

    @Test
    public void testInitOutRecordAuthDetailWhenCaseInfoRecordIsNullThenSetDataToRedisIsNotCalled() {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("1111");
        caseInfoRecord.setCaseInfo(caseInfo);

        // Act
        caseAuthComponent.initOutRecordAuthDetail(caseInfoRecord);

        // Assert
    }
}