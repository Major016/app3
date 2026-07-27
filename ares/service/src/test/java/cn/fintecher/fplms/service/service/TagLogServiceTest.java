package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.service.model.request.FindTagLogRequest;
import cn.fintecher.fplms.service.model.response.TagLogResponse;
import cn.fintecher.fplms.service.repository.TagLogRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class TagLogServiceTest {
    @Mock
    TagLogRepository tagLogRepository;
    @InjectMocks
    TagLogService tagLogService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testFindAllTagLogs() throws Exception {
        TagLog tagLog = new TagLog();
        tagLog.setCaseInfo(new CaseInfo());

        Page<TagLog> page = new PageImpl<>(Collections.singletonList(tagLog));
        when(tagLogRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(page);

        Pageable pageable = Pageable.unpaged();
        Page<TagLogResponse> result = tagLogService.findAllTagLogs(new FindTagLogRequest(), pageable, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}