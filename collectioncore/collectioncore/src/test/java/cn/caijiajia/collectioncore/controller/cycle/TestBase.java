package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.common.req.CaseImportManualRequest;
import cn.caijiajia.collectioncore.common.req.cycle.StaffInfoMainRequest;
import cn.caijiajia.collectioncore.common.req.cycle.StaffInfoRequest;
import cn.caijiajia.collectioncore.common.resp.CaseImportManualResponse;
import cn.caijiajia.collectioncore.common.resp.cycle.CycleSyncStaffInfoResp;
import cn.caijiajia.collectioncore.common.resp.cycle.DeptStaffResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.cycle.ExternalCallCompensationLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.AppealBo;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChannelAccountMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.CollectionPredictCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.SmsChatRecordDetailMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcAccountMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcFriendMessageMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcPhoneMsgMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcWechatFriendMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordDetail;
import cn.caijiajia.collectioncore.job.cycle.MergeSmsInfoJob;
import cn.caijiajia.collectioncore.job.cycle.MergeWeChatInfoJob;
import cn.caijiajia.collectioncore.job.cycle.QualityComponentMqJob;
import cn.caijiajia.collectioncore.job.cycle.SyncOrganizationalAndStaffJob;
import cn.caijiajia.collectioncore.job.cycle.TextComponentMqJob;
import cn.caijiajia.collectioncore.job.cycle.XunHuanFailCompensationJob;
import cn.caijiajia.collectioncore.repository.cycle.ExternalCallCompensationLogBORepository;
import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordMainBORepository;
import cn.caijiajia.collectioncore.service.cycle.AppealService;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.CycleUtil;
import cn.caijiajia.collectioncore.util.HttpClientUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author sukailiang
 * @version 1.0
 * @description * Unit test for simple .
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringRunner.class)
@Slf4j
@Ignore
public class TestBase {
    @Autowired
    private PushQualityOrderController pushQualityOrderController;

    @Autowired
    private XunHuanFailCompensationJob xunHuanFailCompensationJob;

    @Autowired
    private SyncOrganizationalAndStaffJob syncOrganizationalAndStaffJob;

    @Autowired
    private MergeSmsInfoJob mergeSmsInfoJob;

    @Autowired
    private MergeWeChatInfoJob mergeWeChatInfoJob;

    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;

    @Autowired
    private PcPhoneMsgMapper pcPhoneMsgMapper;

    @Autowired
    private PcFriendMessageMapper pcFriendMessageMapper;

    @Autowired
    private AiCallChannelAccountMapper aiCallChannelAccountMapper;

    @Autowired
    private CollectionPredictCallRecordMapper collectionPredictCallRecordMapper;

    @Autowired
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private PcWechatFriendMapper pcWechatFriendMapper;

    @Autowired
    private PcAccountMapper pcAccountMapper;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private CycleUtil cycleUtil;

    @Autowired
    private ExternalCallCompensationLogBORepository externalCallCompensationLogBORepository;

    @Autowired
    private ExternalCallCompensationLogStructMapper externalCallCompensationLogStructMapper;

    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Autowired
    private SmsChatRecordDetailMapper smsChatRecordDetailMapper;

    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;

    @Autowired
    private QualityComponentMqJob qualityComponentMqJob;

    @Autowired
    private TextComponentMqJob textComponentMqJob;

    @Autowired
    private Configs configs;

    @Autowired
    private AppealService appealService;


    @Test
    public void test() {
        SmsChatRecordDetail byPrimaryKey = smsChatRecordDetailMapper.findByPrimaryKey(18);
        SmsChatRecordDetail insertData = SmsChatRecordDetail.builder()
                .smsSessionId(1L)
                .role("c")
                .sendTime(new Date())
//                .content(CycleUtil.encoder("\uD83D\uDC4C大萨达"))
                .content("\uD83D\uDC4C大萨达112")
                .build();
        SmsChatRecordDetail insertData2 = SmsChatRecordDetail.builder()
                .smsSessionId(1L)
                .role("c")
                .sendTime(new Date())
//                .content(CycleUtil.encoder("\uD83D\uDC4C大萨达"))
                .content("\uD83D\uDC4C大萨达113")
                .build();
        List<SmsChatRecordDetail> smsChatRecordDetailList = new ArrayList<>();
        smsChatRecordDetailList.add(insertData);
        smsChatRecordDetailList.add(insertData2);
        smsChatRecordDetailMapper.setCharsetToUtf8mb4();
        Integer addAll = smsChatRecordDetailBORepository.addAll(smsChatRecordDetailList);
        Assert.assertNotNull(addAll);
        System.out.println(1);
//        PushQualityOrderRequest pushQualityOrderRequest = PushQualityOrderRequest.builder()
//                .source("录音")
//                .taskId(123)
//                .sessionType("业务会话")
//                .callId("test123")
//                .priority(4)
//                .bizSerial("test123")
//                .actionSerial("test125")
//                .channel("xunhuan")
//                .build();
//        System.out.println(JSONObject.toJSONString(pushQualityOrderRequest));
//        Map<String, String> map = new HashMap<>();
//        map.put("1","1");
//        System.out.println(JSONObject.toJSONString(map));
//        pushQualityOrderController.pushRecordingCheck(pushQualityOrderRequest);

//        PushTextCheckRequest request = PushTextCheckRequest.builder()
//                .actionSerial("test1232")
//                .bizSerial("test123")
//                .bizChannel("xunhuan")
//                .sessionType("test")
//                .taskId(123)
//                .textId(1)
//                .textType("MSG")
//                .build();
//        pushQualityOrderController.pushTextCheck(request);
//        request.setTextType("WECHAT");
//        Map<String, String> userDefinedValues = new HashMap<>();
//        userDefinedValues.put("test1", "");
//        userDefinedValues.put("test", "123");
//        request.setUserDefinedValues(userDefinedValues);
//        pushQualityOrderController.pushTextCheck(request);
    }

    @Test
    public void test1() throws IOException {
        List<String> urls = new ArrayList<>();
        urls.add("https://www.rcrai.com/product/compliance-group/compliance");
        urls.add("ftp://192.168.0.1/download/123.mp3");
        AppealBo appealBo = AppealBo.builder()
                .checklist_id("64365dc93570fc0001c9e258")
                .staff_source_id("testliu2222")
                .type_api_key("default")
                .appeal_topic("申诉单的概要或者标题描述")
                .appeal_details("申诉单的详细内容。可以是一段长达500字的申诉原因。用于澄清那些质检结果与业务实际发生的不一致")
                .attachment_url(urls)
                .build();
        String appealUrl = configs.getXunhuanUrlMap().get("appeal");
        Map<String, String> headersMap = appealService.buildHeaders("kf");
        Map<String, Object> param = appealService.buildAppealParams(appealBo);
        JSONObject appealResult = HttpClientUtil.httpPost(appealUrl, JSON.toJSONString(param), headersMap, JSONObject.class, RequestConfig.custom().setSocketTimeout(2000).setConnectTimeout(2000).build());
        log.info("11");
    }

    @Test
    public void test11() {
        CaseImportManualRequest caseImportManualRequest = CaseImportManualRequest.builder()
                .uid("00060c4c-816a-4f84-a304-97cad7e451be")
                .scene("AIPLANT")
                .bizNo("a123456")
                .build();
        CaseImportManualResponse caseImportManualResponse = aresFeignClient.toManual(caseImportManualRequest);
        Assert.assertNotNull(caseImportManualResponse);
        log.info("11");
    }

    @Test
    public void test2() {
        Map<String,List<String>> map = new HashMap<>();
        map.put("WECHAT", Lists.newArrayList("1","2"));
        map.put("SMS", Lists.newArrayList("3","4"));
        map.put("genesys", Lists.newArrayList("12","23"));
        map.put("workPhone", Lists.newArrayList("123","223"));
        System.out.println(JSON.toJSONString(map));
        Assert.assertNotNull(map);
        qualityComponentMqJob.execute(JSON.toJSONString(map));
    }

    @Test
    public void test3() {
//        JobExtra jobExtra = new JobExtra();
//        jobExtra.setChannel("xunhuan");
//        syncOrganizationalAndStaffJob.execute(JSONObject.toJSONString(jobExtra));
//        xunHuanFailCompensationJob.execute("");
        String s = "{\"actionSerial\":\"382a26a0-1322-4c4a-9238-ecadda4ea28f\",\"bizSerial\":\"71e681d0-bb54-4652-bf4d-6845b2b80f19\",\"createdAt\":1652431043000,\"customParam\":\"{\\\"gender\\\":\\\"女\\\",\\\"agentNo\\\":\\\"8006\\\",\\\"contactName\\\":\\\"哈哈_给循环\\\",\\\"textType\\\":\\\"MSG\\\",\\\"overDueAmts\\\":\\\"998.76\\\",\\\"overDueDays\\\":\\\"10\\\",\\\"textId\\\":\\\"1071\\\",\\\"caseNumber\\\":\\\"02021122022113372\\\",\\\"staffModule\\\":\\\"1-3\\\",\\\"relationship\\\":\\\"朋友\\\",\\\"contactPhone\\\":\\\"*******2222\\\",\\\"is_self\\\":\\\"1\\\",\\\"callTime\\\":\\\"1650878166000\\\"}\",\"dataType\":\"text\",\"id\":1401,\"isManual\":false,\"pushNum\":5,\"pushStatus\":true,\"qualityDataId\":\"1071\",\"qualityDataSource\":\"SMS\",\"session\":\"贷后测试\",\"staffId\":\"moguangxue\",\"taskId\":\"23630\",\"uid\":\"cgxh_uid_testuid1234\",\"updatedAt\":1652431421482}";
        PushQualityOrder pushQualityOrder = JSON.parseObject(s, PushQualityOrder.class);
        PushQualityOrder updateOrder = new PushQualityOrder();
        updateOrder.setId(pushQualityOrder.getId());
        updateOrder.setPushStatus(pushQualityOrder.getPushStatus());
        updateOrder.setPushNum(pushQualityOrder.getPushNum());
        Integer update = pushQualityOrderBORepository.update(updateOrder);
        Assert.assertNotNull(update);
        System.out.println(1);

    }

    @Test
    public void test4() {
        List<StaffInfoRequest> requests = new ArrayList<>();
        StaffInfoRequest staffInfoRequest = StaffInfoRequest.builder()
                .id("4403081406063")
                .dept_id("root")
                .name("xxx")
                .email("xxx@mail.com")
                .manager("4401081404008")
                .is_dimission(false)
                .gender("男")
                .hire_date("2014-06-23 00:00:00")
                .build();
        requests.add(staffInfoRequest);
        StaffInfoMainRequest request = new StaffInfoMainRequest();
        request.setData(requests);
        CycleSyncStaffInfoResp cycleSyncStaffInfoResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.SYNC_STAFF_INFO, JSONObject.toJSONString(request), CycleSyncStaffInfoResp.class);
        Assert.assertNotNull(cycleSyncStaffInfoResp);
    }

    @Test
    public void test5() {
//        long count = pcFriendMessageMapper.countToday(1233211L, 2323L);
//        List<PcFriendMessage> pcFriendMessages = pcFriendMessageMapper.loadByCondition(1233211L, 2323L, 0, 10);
//        List<PcWechatFriend> pcWechatFriends = pcWechatFriendMapper.loadByWechatFriendId("123");
//        List<PcAccount> data = pcAccountMapper.loadByAccountId("eb60637a9d86450180a8ec6efca2b17f");
//        List<SubDepartmentResponse> subDepartmentResponseList = aresFeignClient.queryAllDepartment();
//        QICallRecordResponse fse3nKjs = aresFeignClient.queryCallRecordByCallId("8r3bUw23");
//        MobileAccountMainResponse response = aresFeignClient.queryAccountInfoByDeviceOwnerId("testttttt", "2022-04-10");
//        CustomerInfoVo customerInfoVo = aresFeignClient.queryInfoByUid("6b8c5540-f8f9-449c-9c8e-a46dec27d3fd");
//        MobileAccountMainResponse response1 = aresFeignClient.queryAccountByPhone("18502021012", "2021-10-29 20:40:01");
        String responseStr = aresFeignClient.getAllUsersByDept("00000000_Bt2qCTOu");
        List<DeptStaffResp> allUsersByDept = JSON.parseArray(responseStr, DeptStaffResp.class);
//        List<SubDepartmentResponse> subDepartmentResponses = aresFeignClient.queryDepartmentByCode("00000000_Bt2qCTOu");
//        DeptStaffResp userById = aresFeignClient.getUserByUserName("SW");
//        Map<String, String> syncStaffMap = new HashMap<>();
//        syncStaffMap.put("test","test");
//        List<OrganizationRequest> data = new ArrayList<>();
//        OrganizationRequest organizationRequest = new OrganizationRequest();
//        organizationRequest.setLeader("test");
//        organizationRequest.setName("test");
//        data.add(organizationRequest);
//        OrganizationMainRequest request = new OrganizationMainRequest();
//        request.setData(data);
//        CompensationOrgAndStaffRequest compensationOrgAndStaffRequest = CompensationOrgAndStaffRequest.builder()
//                .organizationRequestList(JSONObject.toJSONString(request))
//                .syncStaffMap(syncStaffMap)
//                .build();
//        cycleUtil.addExternalCallCompensationLog("", "", JSONObject.toJSONString(compensationOrgAndStaffRequest), "test", "");
//        ExternalCallCompensationLog externalCallCompensationLog = externalCallCompensationLogBORepository.findByPrimaryKey(1L);
//        String param = externalCallCompensationLog.getParam();
//        CompensationOrgAndStaffRequest compensationOrgAndStaffRequest1 = JSONObject.parseObject(param, CompensationOrgAndStaffRequest.class);
//        String organizationRequestList = compensationOrgAndStaffRequest1.getOrganizationRequestList();
//        OrganizationMainRequest organizationMainRequest1 = JSONObject.parseObject(organizationRequestList, OrganizationMainRequest.class);
//        List<OrganizationRequest> data1 = organizationMainRequest1.getData();
//        Map<String, String> syncStaffMap1 = compensationOrgAndStaffRequest1.getSyncStaffMap();
//        List<ContactInfoVo> contactInfoVos = aresFeignClient.queryContactByUidAndPhone("15599999999", "6b8c5540-f8f9-449c-9c8e-a46dec27d3fd");
        Assert.assertNotNull(allUsersByDept);
        System.out.println(1);
    }
}
