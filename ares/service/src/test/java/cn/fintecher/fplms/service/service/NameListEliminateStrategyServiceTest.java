package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.NameListEliminateStrategyLog;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.service.listener.NameListListener;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategySearchRequest;
import cn.fintecher.fplms.service.model.response.BatchAdjustResponse;
import cn.fintecher.fplms.service.model.response.NameListCaseResponse;
import cn.fintecher.fplms.service.model.response.NameListEliminateStrategyLogResponse;
import cn.fintecher.fplms.service.model.response.NameListEliminateStrategyResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.NameListEliminateStrategyLogRepository;
import cn.fintecher.fplms.service.repository.NameListEliminateStrategyRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class NameListEliminateStrategyServiceTest {
    @Mock
    NameListEliminateStrategyRepository nameListEliminateStrategyRepository;
    @Mock
    NameListEliminateStrategyLogRepository nameListEliminateStrategyLogRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    ModelMapper modelMapper;
    @Mock
    UploadFileService uploadFileService;
    @Mock
    NameListListener nameListListener;
    @Mock
    Pageable pageable;
    @Mock
    Page<NameListEliminateStrategyLog> page;
    @InjectMocks
    NameListEliminateStrategyService nameListEliminateStrategyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = NullPointerException.class)
    public void testGetNameListEliminateStrategyList() throws Exception {
        when(nameListEliminateStrategyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(Page.empty());
        when(nameListEliminateStrategyLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(Page.empty());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(Page.empty());
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());

        Page<NameListEliminateStrategyResponse> result = nameListEliminateStrategyService.getNameListEliminateStrategyList(new NameListEliminateStrategySearchRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), null);
    }

    @Test
    public void testSaveNameListEliminateStrategy() throws Exception {
        nameListEliminateStrategyService.saveNameListEliminateStrategy(new NameListEliminateStrategyRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = CjjClientException.class)
    public void testFindNameListEliminateStrategyById() throws Exception {
//        when(nameListEliminateStrategyRepository.findById(any(ID.class))).thenReturn(null);
//        when(nameListEliminateStrategyLogRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseInfoRepository.findById(any(ID.class))).thenReturn(null);

        NameListEliminateStrategyResponse result = nameListEliminateStrategyService.findNameListEliminateStrategyById(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testGetNameListEliminateStrategyLogList() throws Exception {
        when(nameListEliminateStrategyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(nameListEliminateStrategyLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(page);
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());

        Page<NameListEliminateStrategyLogResponse> result = nameListEliminateStrategyService.getNameListEliminateStrategyLogList(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), pageable);
    }

    @Test
    public void testFindCaseInfoByCaseNumber() throws Exception {
        when(nameListEliminateStrategyRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(nameListEliminateStrategyLogRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new CaseInfo()));

        NameListCaseResponse result = nameListEliminateStrategyService.findCaseInfoByCaseNumber("caseNumber");
        Assert.assertEquals(new NameListCaseResponse(), result);
    }

    @Test
    public void testFindCaseInfoByCustomerNo() throws Exception {
        List<NameListCaseResponse> result = nameListEliminateStrategyService.findCaseInfoByCustomerNo("customerNo");
    }

    @Test(expected = CjjClientException.class)
    public void testImportNameListEliminate() throws Exception {
//        when(uploadFileService.findOneFileById(anyLong())).thenReturn(new File(getClass().getResource("/cn/fintecher/fplms/service/service/PleaseReplaceMeWithTestFile.txt").getFile()));

        BatchAdjustResponse result = nameListEliminateStrategyService.importNameListEliminate(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new BatchAdjustResponse(), result);
    }

    @Test
    public void testCheckNameListFile() throws Exception {
//        when(uploadFileService.findOneFileById(anyLong())).thenReturn(new File(getClass().getResource("/cn/fintecher/fplms/service/service/PleaseReplaceMeWithTestFile.txt").getFile()));

        BatchAdjustResponse result = nameListEliminateStrategyService.checkNameListFile(Long.valueOf(1));
    }

    @Test(expected = NullPointerException.class)
    public void testReturnFile() throws Exception {
//        when(uploadFileService.findOneFileById(anyLong())).thenReturn(new File(getClass().getResource("/cn/fintecher/fplms/service/service/PleaseReplaceMeWithTestFile.txt").getFile()));

        byte[] result = nameListEliminateStrategyService.returnFile(Long.valueOf(1));
        Assert.assertArrayEquals(new byte[]{(byte) 0}, result);
    }

    @Test
    public void testDownLoadNameListEliminateTemplate() throws Exception {
        when(uploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(new UploadFile());

        String result = nameListEliminateStrategyService.downLoadNameListEliminateTemplate();
    }

    @Test
    public void testGenerateTxtFile() throws Exception {
        when(uploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(new UploadFile());

        UploadFile result = nameListEliminateStrategyService.generateTxtFile(Arrays.<String>asList("list"), "butchNumber");
        Assert.assertEquals(new UploadFile(), result);
    }

    @Test
    public void testCalcExpirationDate() throws Exception {
        UserTag userTag = new UserTag();
        userTag.setExpireType(ExpireType.MONTH);
        userTag.setId(0L);
        userTag.setCode("");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("");
        userTag.setPriority(0);
        userTag.setDescription("");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new Date());
        userTag.setExpirationMonth(0);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("");
        userTag.setAgentName("");
        userTag.setMaintainDate(new Date());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("");
        userTag.setReviewerName("");
        userTag.setReviewerDate(new Date());
        userTag.setCreatedAt(new Date());
        userTag.setUpdatedAt(new Date());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("");
        nameListEliminateStrategyService.calcExpirationDate(userTag);
    }

    @Test
    public void testGenerateLog() throws Exception {
        TagLog result = nameListEliminateStrategyService.generateLog(TagLevel.AT, new CaseInfo(), "customerName", "phoneNo", "idCard", Long.valueOf(1), "agentName", "agentCode");
    }
}