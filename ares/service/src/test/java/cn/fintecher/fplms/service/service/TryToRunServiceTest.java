package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.HandleStockCaseInfoRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.helper.CaseAllotHelper;
import cn.fintecher.fplms.service.service.casedistribute.impl.InteriorTryToRunService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import com.querydsl.core.BooleanBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author Vinson
 * @version 1.0
 * @description: 试跑的结果处理服务 测试类
 * @date 2024/7/21 12:36
 */
@RunWith(MockitoJUnitRunner.class)
public class TryToRunServiceTest {
    @Mock
    private HandleStockCaseInfoRepository handleStockCaseInfoRepository;
    @Mock
    private AllotCaseService allotCaseService;
    @Mock
    private UserService userService;
    @Mock
    private CaseTaskLogService caseTaskLogService;
    @Mock
    private RuleCodeRepository ruleCodeRepository;
    @Mock
    private CaseInfoRecordService caseInfoRecordService;
    @Mock
    private TryToRunFileUploadService tryToRunFileUploadService;
    @Mock
    private BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;
    @Mock
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;
    @Mock
    private AllocatedCaseService allocatedCaseService;
    @Mock
    private InteriorTryToRunService interiorTryToRunService;
    @Mock
    private RuleCodeService ruleCodeService;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    AlgorithmHandlerFactory algorithmHandlerFactory;
    @Mock
    private CaseAllotHelper caseAllotHelper;
    @Mock
    private Configs configs;
    @InjectMocks
    private TryToRunService tryToRunService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testTryToRunAllotCase() {
        // Setup
        String ruleCodes = "S001,S002,S003";
        UserModel userModel = new UserModel(); // Mock or create a valid instance

        // Mocking necessary behaviors and returns
        // For example, let's assume ruleCodeRepository.findAll() should return a non-empty list
        List<String> codes = Arrays.asList(ruleCodes.split(","));
        BooleanBuilder queueBuilder = new BooleanBuilder();
        QRuleCode code = QRuleCode.ruleCode1;
        queueBuilder.and(code.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST)).and(code.status.eq(CommonState.ENABLED).and(code.ruleCode.in(codes)));

        when(ruleCodeRepository.findAll(queueBuilder)).thenReturn(new ArrayList<>());

        // Invoke the method under test
        tryToRunService.tryToRunAllotCase(ruleCodes, userModel);

        // Verify the interactions and outcomes
        verify(ruleCodeRepository, times(1)).findAll(queueBuilder);
        // Add more verifications as needed
    }

    @Test
    public void testAllotNumberAverageForTryToRun() {
        // Setup
        List<CaseInfo> caseInfoList = new ArrayList<>(); // Mock or create a valid list
        List<User> users = new ArrayList<>(); // Mock or create a valid list
        RuleCode ruleCode = new RuleCode(); // Mock or create a valid instance
        TaskLog taskLog = new TaskLog(); // Mock or create a valid instance

        // Perform necessary mocks and stubs

        // Invoke the method under test
        List<TryToRunAllotDetail> result = tryToRunService.allotNumberAverageForTryToRun(caseInfoList, users, ruleCode, taskLog);

        // Assert the expected results

        // Add more assertions as needed
    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithmForMajor() throws Exception {
        List result = tryToRunService.allotNumberAverageSlicingAlgorithmForMajor(Arrays.asList(new CaseInfo()), Arrays.asList(new User()), new RuleCode(), new TaskLog());
        // Assert the expected results
    }


    @Test
    public void testDealWithAllotResult() throws Exception {
        List result = tryToRunService.dealWithAllotResult(Arrays.asList(new AllotRunningModel()), new RuleCode());
        // Assert the expected results
    }

}
