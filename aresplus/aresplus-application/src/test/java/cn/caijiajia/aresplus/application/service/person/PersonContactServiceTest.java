package cn.caijiajia.aresplus.application.service.person;

import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseDaycallMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcLostContactDetailMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcLostContactVirtualIdMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseDaycall;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactDetail;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactVirtualId;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.vo.PhoneTypeRoleVo;
import cn.caijiajia.collectionbase.resp.PersonalContactsResponse;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PersonContactServiceTest {

    @Test
    public void testBuildLostContactResponseUsesNegativeOneIdAndVirtualId() throws Exception {
        PersonContactService service = new PersonContactService();
        PlcLostContactDetail detail = new PlcLostContactDetail();
        Date repairSuccessTime = new Date();
        detail.setContactId(12345L);
        detail.setRepairSuccessTime(repairSuccessTime);

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        Date latelyContactTime = new Date();
        Date latelyAnswerTime = new Date(latelyContactTime.getTime() + 1000L);
        virtualId.setVirtualId("virtual-id-001");
        virtualId.setLatelyContactTime(latelyContactTime);
        virtualId.setLatelyAnswerTime(latelyAnswerTime);
        virtualId.setLatelyPhoneCode("A01");

        Method method = PersonContactService.class.getDeclaredMethod("buildLostContactResponse",
                PlcLostContactDetail.class, PlcLostContactVirtualId.class, String.class,
                cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig.class, java.util.Map.class);
        method.setAccessible(true);

        PersonalContactsResponse response = (PersonalContactsResponse) method.invoke(service,
                detail, virtualId, "张三", null, Collections.emptyMap());

        Assert.assertEquals(-1L, response.getId());
        Assert.assertEquals("失联辅助", response.getContactRelation());
        Assert.assertEquals("失联辅助", response.getPhoneType());
        Assert.assertEquals("virtual-id-001", response.getContValue());
        Assert.assertEquals("A01", response.getPhoneCode());
        Assert.assertEquals(latelyContactTime, response.getFollowTime());
        Assert.assertEquals(latelyAnswerTime, response.getFollowAcceptedTime());
        Assert.assertEquals(repairSuccessTime, response.getCreatedAt());
    }

    @Test
    public void testBuildLostContactResponseAlwaysUsesNegativeOneIdWhenSourceContactIdMissing() throws Exception {
        PersonContactService service = new PersonContactService();
        PlcLostContactDetail detail = new PlcLostContactDetail();
        detail.setRepairSuccessTime(new Date());

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        virtualId.setVirtualId("virtual-id-002");

        Method method = PersonContactService.class.getDeclaredMethod("buildLostContactResponse",
                PlcLostContactDetail.class, PlcLostContactVirtualId.class, String.class,
                cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig.class, java.util.Map.class);
        method.setAccessible(true);

        PersonalContactsResponse response = (PersonalContactsResponse) method.invoke(service,
                detail, virtualId, "张三", null, Collections.emptyMap());

        Assert.assertEquals(-1L, response.getId());
        Assert.assertEquals("virtual-id-002", response.getContValue());
    }

    @Test
    public void testBuildLostContactResponseUsesDefaultNameAndIgnoresInvalidSortLevel() throws Exception {
        PersonContactService service = new PersonContactService();
        PlcLostContactDetail detail = new PlcLostContactDetail();
        detail.setRepairSuccessTime(new Date());

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        virtualId.setVirtualId("virtual-id-003");

        ConstantConfig config = ConstantConfig.builder()
                .paramCode("SLFZ")
                .paramName("失联辅助")
                .paramValue("invalid-number")
                .build();

        Method method = PersonContactService.class.getDeclaredMethod("buildLostContactResponse",
                PlcLostContactDetail.class, PlcLostContactVirtualId.class, String.class,
                ConstantConfig.class, java.util.Map.class);
        method.setAccessible(true);

        PersonalContactsResponse response = (PersonalContactsResponse) method.invoke(service,
                detail, virtualId, "", config, Collections.emptyMap());

        Assert.assertEquals("失联辅助", response.getContName());
        Assert.assertEquals("SLFZ", response.getSortCode());
        Assert.assertNull(response.getSortLevel());
    }

    @Test
    public void testAppendLostContactContactsExpandsDistinctVirtualIdsAndFillsDaycallStats() throws Exception {
        PersonContactService service = new PersonContactService();

        SwitchConfigs switchConfigs = mock(SwitchConfigs.class);
        when(switchConfigs.getAresPhoneAuthControl()).thenReturn(0);
        ReflectionTestUtils.setField(service, "switchConfigs", switchConfigs);

        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCustomerName("张三");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-001")).thenReturn(caseInfo);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);

        PlcCaseDaycallMapper plcCaseDaycallMapper = mock(PlcCaseDaycallMapper.class);
        PlcCaseDaycall daycall = new PlcCaseDaycall();
        daycall.setPhone("virtual-id-001");
        daycall.setTodayDial(3L);
        daycall.setTodayAccepted(2L);
        when(plcCaseDaycallMapper.findByCaseNumber(anyString(), anyString())).thenReturn(Collections.singletonList(daycall));
        ReflectionTestUtils.setField(service, "plcCaseDaycallMapper", plcCaseDaycallMapper);

        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactDetail detail = new PlcLostContactDetail();
        detail.setId(1L);
        detail.setRepairSuccessTime(new Date());
        when(detailMapper.selectSuccessAndNotExpiredByCaseNumberOrUid(anyString(), anyString(), any(Date.class)))
                .thenReturn(Collections.singletonList(detail));
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);

        PlcLostContactVirtualIdMapper virtualIdMapper = mock(PlcLostContactVirtualIdMapper.class);
        PlcLostContactVirtualId virtualId1 = new PlcLostContactVirtualId();
        virtualId1.setDetailId(1L);
        virtualId1.setVirtualId("virtual-id-001");
        virtualId1.setLatelyPhoneCode("A01");

        PlcLostContactVirtualId virtualId1Duplicate = new PlcLostContactVirtualId();
        virtualId1Duplicate.setDetailId(1L);
        virtualId1Duplicate.setVirtualId("virtual-id-001");

        PlcLostContactVirtualId virtualId2 = new PlcLostContactVirtualId();
        virtualId2.setDetailId(1L);
        virtualId2.setVirtualId("virtual-id-002");

        PlcLostContactVirtualId invalidVirtualId = new PlcLostContactVirtualId();
        invalidVirtualId.setDetailId(1L);
        invalidVirtualId.setVirtualId("");

        when(virtualIdMapper.selectByDetailIds(anyList()))
                .thenReturn(java.util.Arrays.asList(virtualId1, virtualId1Duplicate, virtualId2, invalidVirtualId));
        ReflectionTestUtils.setField(service, "plcLostContactVirtualIdMapper", virtualIdMapper);

        ConstantConfig config = ConstantConfig.builder()
                .paramCode("SLFZ")
                .paramName("失联辅助")
                .paramValue("9")
                .build();

        Method method = PersonContactService.class.getDeclaredMethod("appendLostContactContacts",
                String.class, String.class, List.class, UserModel.class, List.class);
        method.setAccessible(true);

        List<PersonalContactsResponse> origin = new ArrayList<>();
        PersonalContactsResponse existing = new PersonalContactsResponse();
        existing.setContValue("existing-contact");
        origin.add(existing);

        @SuppressWarnings("unchecked")
        List<PersonalContactsResponse> responses = (List<PersonalContactsResponse>) method.invoke(service,
                "CASE-001", "UID-001", origin, null, Collections.singletonList(config));

        Assert.assertEquals(3, responses.size());
        Assert.assertEquals("existing-contact", responses.get(0).getContValue());

        PersonalContactsResponse lost1 = responses.get(1);
        Assert.assertEquals(-1L, lost1.getId());
        Assert.assertEquals("张三", lost1.getContName());
        Assert.assertEquals("virtual-id-001", lost1.getContValue());
        Assert.assertEquals(3, lost1.getTodayDial());
        Assert.assertEquals(2, lost1.getTodayAccepted());
        Assert.assertEquals("SLFZ", lost1.getSortCode());
        Assert.assertEquals(Integer.valueOf(9), lost1.getSortLevel());

        PersonalContactsResponse lost2 = responses.get(2);
        Assert.assertEquals("virtual-id-002", lost2.getContValue());
        Assert.assertEquals(0, lost2.getTodayDial());
        Assert.assertEquals(0, lost2.getTodayAccepted());
    }

    @Test
    public void testGetLostContactContactConfigReturnsMatchedConfig() throws Exception {
        PersonContactService service = new PersonContactService();
        Method method = PersonContactService.class.getDeclaredMethod("getLostContactContactConfig", List.class);
        method.setAccessible(true);

        ConstantConfig config = ConstantConfig.builder().paramName("失联辅助").paramCode("SLFZ").build();

        ConstantConfig result = (ConstantConfig) method.invoke(service,
                java.util.Arrays.asList(ConstantConfig.builder().paramName("其他").build(), config));

        Assert.assertEquals("SLFZ", result.getParamCode());
    }

    @Test
    public void testGetLostContactContactConfigReturnsNullWhenConfigListEmpty() throws Exception {
        PersonContactService service = new PersonContactService();
        Method method = PersonContactService.class.getDeclaredMethod("getLostContactContactConfig", List.class);
        method.setAccessible(true);

        Assert.assertNull(method.invoke(service, Collections.emptyList()));
    }

    @Test
    public void testHasPhoneTypeAuthUsesAuthMapWhenSwitchEnabled() throws Exception {
        PersonContactService service = new PersonContactService();
        SwitchConfigs switchConfigs = new SwitchConfigs();
        ReflectionTestUtils.setField(switchConfigs, "aresPhoneAuthControl", 1);
        ReflectionTestUtils.setField(service, "switchConfigs", switchConfigs);

        PersonalContactsResponse response = new PersonalContactsResponse();
        response.setSortCode("SLFZ");

        PhoneTypeRoleVo auth = new PhoneTypeRoleVo();
        auth.setParamCode("SLFZ");
        auth.setAuthFlag(false);
        Map<String, List<PhoneTypeRoleVo>> authMap = Collections.singletonMap("SLFZ", Collections.singletonList(auth));

        Method method = PersonContactService.class.getDeclaredMethod("hasPhoneTypeAuth", PersonalContactsResponse.class, Map.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(service, response, authMap);

        Assert.assertFalse(result);
    }

    @Test
    public void testHasPhoneTypeAuthReturnsTrueWhenSwitchDisabled() throws Exception {
        PersonContactService service = new PersonContactService();
        SwitchConfigs switchConfigs = new SwitchConfigs();
        ReflectionTestUtils.setField(switchConfigs, "aresPhoneAuthControl", 0);
        ReflectionTestUtils.setField(service, "switchConfigs", switchConfigs);

        PersonalContactsResponse response = new PersonalContactsResponse();
        response.setSortCode("SLFZ");

        Method method = PersonContactService.class.getDeclaredMethod("hasPhoneTypeAuth", PersonalContactsResponse.class, Map.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(service, response, Collections.emptyMap());

        Assert.assertTrue(result);
    }

    @Test
    public void testGetLostContactAuthMapReturnsEmptyWhenUserOrConfigMissing() throws Exception {
        PersonContactService service = new PersonContactService();
        SwitchConfigs switchConfigs = new SwitchConfigs();
        ReflectionTestUtils.setField(switchConfigs, "aresPhoneAuthControl", 1);
        ReflectionTestUtils.setField(service, "switchConfigs", switchConfigs);

        Method method = PersonContactService.class.getDeclaredMethod("getLostContactAuthMap", UserModel.class, List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, List<PhoneTypeRoleVo>> result = (Map<String, List<PhoneTypeRoleVo>>) method.invoke(service, null, Collections.emptyList());

        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testAppendLostContactContactsReturnsOriginWhenCaseAndUidBlank() throws Exception {
        PersonContactService service = new PersonContactService();
        Method method = PersonContactService.class.getDeclaredMethod("appendLostContactContacts",
                String.class, String.class, List.class, UserModel.class, List.class);
        method.setAccessible(true);

        List<PersonalContactsResponse> origin = new ArrayList<>();
        PersonalContactsResponse existing = new PersonalContactsResponse();
        existing.setContValue("origin-phone");
        origin.add(existing);

        @SuppressWarnings("unchecked")
        List<PersonalContactsResponse> result = (List<PersonalContactsResponse>) method.invoke(
                service, "", "", origin, null, null);

        Assert.assertEquals(1, result.size());
        Assert.assertEquals("origin-phone", result.get(0).getContValue());
    }
}
