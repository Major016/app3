package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.CaseInfoService;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.metadata.holder.ReadRowHolder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class ManualAllotCaseListenerTest {

    @Mock
    private CaseInfoService mockCaseInfoService;
    @Mock
    private Configs mockConfigs;
    @Mock
    private AnalysisContext analysisContext;
    @Mock
    private ReadRowHolder readRowHolder;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ManualAllotCaseListener manualAllotCaseListenerUnderTest;

    @Test
    public void testInvoke() {
        // Setup
        ManualCaseNumberModel manualCaseNumberModel = new ManualCaseNumberModel();
        manualCaseNumberModel.setRowIndex(0);
        manualCaseNumberModel.setCaseNumber("");
        manualCaseNumberModel.setUserName("");

        when(analysisContext.readRowHolder()).thenReturn(readRowHolder);
        // Run the test
        manualAllotCaseListenerUnderTest.invoke(manualCaseNumberModel, analysisContext);

        // Verify the results
    }


    @Test
    public void testDoAfterAllAnalysed() {
        // Setup
        ManualCaseNumberModel manualCaseNumberModel = new ManualCaseNumberModel();
        manualCaseNumberModel.setRowIndex(0);
        manualCaseNumberModel.setCaseNumber("");
        manualCaseNumberModel.setUserName("");

        when(mockConfigs.getAresSqlBatchSize()).thenReturn(3);

        List<Object[]> caseInfoList = new ArrayList<>();
        Object[] caseInfo = new Object[]{"1", "出催", "YES", "rule_code", "1", "shuhe"};
        caseInfoList.add(caseInfo);
        when(caseInfoRepository.findSimpleByCaseNumber(anyList())).thenReturn(caseInfoList);

        List<Object[]> userInfoList = new ArrayList<>();
        Object[] userInfo = new Object[]{"1", "entityId", "DIMISSION"};
        userInfoList.add(userInfo);
        when(userRepository.findSimpleByUserName(anyList())).thenReturn(userInfoList);

        // Run the test
        manualAllotCaseListenerUnderTest.doAfterAllAnalysed(null);

        // Verify the results
    }
}
