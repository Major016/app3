package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.service.repository.CaseTaskLogRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseTaskLogServiceTest {
    @Mock
    CaseTaskLogRepository caseTaskLogRepository;
    @Mock
    ModelMapper modelMapper;
    @Mock
    JPAQueryFactory jPAQueryFactory;
    @InjectMocks
    CaseTaskLogService caseTaskLogService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInsertTaskLog() throws Exception {
        TaskLog result = caseTaskLogService.insertTaskLog(TaskType.CASE_IMPORT);
    }

    @Test
    public void testUpdateTaskLog() throws Exception {
        TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);
        taskLog.setCreatedAt(new Date());
        taskLog.setUpdatedAt(new Date());
        taskLog.setRuleCodes("");
        taskLog.setFailReason("");
        taskLog.setCreatedId(0L);
        taskLog.setCreatedRealName("");
        taskLog.setBatchNo("");

        when(caseTaskLogRepository.findById(any())).thenReturn(Optional.of(taskLog));

        caseTaskLogService.updateTaskLog(Long.valueOf(1), Integer.valueOf(0), Integer.valueOf(0));
        verify(caseTaskLogRepository).updateTask(anyInt(), anyInt(), anyLong());
    }

    @Test
    public void testFindCaseTaskLog() throws Exception {
        when(caseTaskLogRepository.findTaskLog()).thenReturn("findTaskLogResponse");

        String result = caseTaskLogService.findCaseTaskLog();
    }

    @Test
    public void testUpdateTaskLogStatus() throws Exception {
        caseTaskLogService.updateTaskLogStatus(Long.valueOf(1), TaskStatus.RUNNING, "failReason");
        verify(caseTaskLogRepository).updateTaskLogStatus(anyLong(), anyString(), anyString());
    }

    @Test
    public void testUpdateTaskLogStatusAndRuleCodes() throws Exception {
        caseTaskLogService.updateTaskLogStatusAndRuleCodes(Long.valueOf(1), TaskStatus.RUNNING, "failReason", "ruleCodes");
        verify(caseTaskLogRepository).updateTaskLogStatusAndRuleCodes(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    public void testInsertTaskLogForTry() throws Exception {

        TaskLog result = caseTaskLogService.insertTaskLogForTry(TaskType.CASE_IMPORT, Arrays.<String>asList("ruleCodes"), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testUpdated() throws Exception {
        caseTaskLogService.updated(Long.valueOf(1), Integer.valueOf(0), Integer.valueOf(0));
        verify(caseTaskLogRepository).updateTask(anyInt(), anyInt(), anyLong());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme