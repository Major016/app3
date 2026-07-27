package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.RuleEliminateStrategy;
import cn.fintecher.fplms.entity.domain.RuleEliminateStrategyLog;
import cn.fintecher.fplms.service.model.request.RuleEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.response.EntityStrategyFieldModel;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class RuleEliminateStrategyServiceTest {
    @Mock
    RuleEliminateStrategyRepository ruleEliminateStrategyRepository;
    @Mock
    CaseApplyRecordService caseApplyRecordService;
    @Mock
    RuleEliminateStrategyLogRepository ruleEliminateStrategyLogRepository;
    @Mock
    RecordDetailSearchRepository recordDetailSearchRepository;
    @Mock
    UserTagService userTagService;
    @Mock
    CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Mock
    StrategyRecordSearchRepository strategyRecordSearchRepository;
    @InjectMocks
    RuleEliminateStrategyService ruleEliminateStrategyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testQueryRuleEliminateStrategyPage() throws Exception {
        when(ruleEliminateStrategyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(ruleEliminateStrategyLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(recordDetailSearchRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseApplyRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(strategyRecordSearchRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<RuleEliminateStrategy> result = ruleEliminateStrategyService.queryRuleEliminateStrategyPage(null, new RuleEliminateStrategyRequest());
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryRuleEliminateStrategyById() throws Exception {
        RuleEliminateStrategy result = ruleEliminateStrategyService.queryRuleEliminateStrategyById(Long.valueOf(1));
        Assert.assertEquals(new RuleEliminateStrategy(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryRuleEliminateStrategyLogList() throws Exception {
        when(ruleEliminateStrategyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(ruleEliminateStrategyLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(recordDetailSearchRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseApplyRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(strategyRecordSearchRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<RuleEliminateStrategyLog> result = ruleEliminateStrategyService.queryRuleEliminateStrategyLogList(Long.valueOf(1), null);
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryRuleEliminateStrategyLog() throws Exception {
        RuleEliminateStrategyLog result = ruleEliminateStrategyService.queryRuleEliminateStrategyLog(Long.valueOf(1));
        Assert.assertEquals(new RuleEliminateStrategyLog(), result);
    }

    @Test(expected = Exception.class)
    public void testSaveRuleEliminateStrategy() throws Exception {
        RuleEliminateStrategy result = ruleEliminateStrategyService.saveRuleEliminateStrategy(new RuleEliminateStrategy(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new RuleEliminateStrategy(), result);
    }

    @Test(expected = Exception.class)
    public void testStopOrStartRuleEliminateStrategy() throws Exception {;
        ruleEliminateStrategyService.stopOrStartRuleEliminateStrategy(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testAnalysisFormula() throws Exception {
        ruleEliminateStrategyService.analysisFormula("jsonObject", new StringBuilder(0));
    }

    @Test
    public void testGetEntityFields() throws Exception {
        when(userTagService.getEffectTags(any(TagLevel.class), any(UserModel.class))).thenReturn(Arrays.<TagResponse>asList(new TagResponse()));

        List<EntityStrategyFieldModel> result = ruleEliminateStrategyService.getEntityFields(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testModelListAdd() throws Exception {
        when(userTagService.getEffectTags(any(TagLevel.class), any(UserModel.class))).thenReturn(Arrays.<TagResponse>asList(new TagResponse()));

        ruleEliminateStrategyService.modelListAdd(null, Arrays.<EntityStrategyFieldModel>asList(new EntityStrategyFieldModel()), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme