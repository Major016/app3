package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.service.model.response.CardResponse;
import cn.fintecher.fplms.service.repository.CaseInfoExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.*;

public class CardServiceTest {

    @Mock
    SystemLogService systemLogService;
    @Mock
    CollectionChannelFeignClient collectionChannelFeignClient;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseInfoExtRepository caseInfoExtRepository;
    @InjectMocks
    CardService cardService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testQueryDesensitizationCardList() throws Exception {
        CardVO cardVO = new CardVO();
        cardVO.setCardId("");
        cardVO.setCardNo("");
        cardVO.setBankName("");
        cardVO.setCardTypeDesc("");
        cardVO.setDefaultDesc("");
        cardVO.setBindStatusDesc("");
        cardVO.setFunctionDesc("");
        cardVO.setUpdatedAt(new Date());

        CardPageResp resp = new CardPageResp();
        resp.setTotal(0L);
        resp.setTotalPage(0);
        resp.setPageNum(0);
        resp.setPageSize(0);
        resp.setData(Arrays.asList(cardVO));
        resp.setResponseCode(0);
        resp.setResponseMsg("");

        when(collectionChannelFeignClient.getCardList(any(CardPageReq.class))).thenReturn(resp);
        when(caseInfoExtRepository.selectChannelCustNoByUid(anyString())).thenReturn("selectChannelCustNoByUidResponse");

        CardResponse result = cardService.queryDesensitizationCardList("uid", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new CardResponse(), result);
    }

    @Test
    public void testQueryNotDesensitizationCard() throws Exception {
        when(collectionChannelFeignClient.getCardList(any(CardPageReq.class))).thenReturn(new CardPageResp());
        when(caseInfoRepository.findCaseNumberByUidAndTenantCode(anyString(), anyString())).thenReturn("findCaseNumberByUidAndTenantCodeResponse");
        when(caseInfoExtRepository.selectChannelCustNoByUid(anyString())).thenReturn("selectChannelCustNoByUidResponse");

        String result = cardService.queryNotDesensitizationCard("uid", "cardId", "clientIp", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        verify(systemLogService).saveLoginLogWhenLogin(any(UserModel.class), anyString(), anyString(), anyString(), anyString());
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test
    public void testQueryNotDesensitizationCard2() throws Exception {
        CardVO cardVO = new CardVO();
        cardVO.setCardId("cardId");
        cardVO.setCardNo("");
        cardVO.setBankName("");
        cardVO.setCardTypeDesc("");
        cardVO.setDefaultDesc("");
        cardVO.setBindStatusDesc("");
        cardVO.setFunctionDesc("");
        cardVO.setUpdatedAt(new Date());

        CardPageResp resp = new CardPageResp();
        resp.setTotal(0L);
        resp.setTotalPage(0);
        resp.setPageNum(0);
        resp.setPageSize(0);
        resp.setData(Arrays.asList(cardVO));
        resp.setResponseCode(0);
        resp.setResponseMsg("");

        when(collectionChannelFeignClient.getCardList(any(CardPageReq.class))).thenReturn(resp);
        when(caseInfoExtRepository.selectChannelCustNoByUid(anyString())).thenReturn("selectChannelCustNoByUidResponse");

        String result = cardService.queryNotDesensitizationCard("uid", "caseNumber", "cardId", "clientIp", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        verify(systemLogService).saveLoginLogWhenLogin(any(UserModel.class), anyString(), anyString(), anyString(), anyString());
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme