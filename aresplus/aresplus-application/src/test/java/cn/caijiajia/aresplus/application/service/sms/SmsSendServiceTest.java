package cn.caijiajia.aresplus.application.service.sms;

import cn.caijiajia.aresplus.application.repository.call.MobileAccountRepository;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanBnpResponse;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanTermResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSmsRecord;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneMsgReq;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SmsSendServiceTest {

    @Test
    public void testSumUnpaidAmtOnlyCountsSupportedTypes() {
        LoanBnpResponse principal = new LoanBnpResponse();
        principal.setBnpType("PRINCIPAL");
        principal.setUnpaidAmt(100);
        LoanBnpResponse interest = new LoanBnpResponse();
        interest.setBnpType("INTEREST");
        interest.setUnpaidAmt(20);
        LoanBnpResponse ignored = new LoanBnpResponse();
        ignored.setBnpType("OTHER");
        ignored.setUnpaidAmt(999);

        LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setBnpList(Arrays.asList(principal, interest, ignored));

        Assert.assertEquals(Integer.valueOf(120), SmsSendService.sumUnpaidAmt(loanTermResponse));
    }

    @Test
    public void testGenerateJsonWelcomeReplacesPlaceholders() {
        Map<String, Object> values = new HashMap<>();
        values.put("name", "张三");
        values.put("amount", 100);

        String actual = SmsSendService.generateJsonWelcome(values, "你好${name}，金额${amount}");

        Assert.assertEquals("你好张三，金额100", actual);
    }

    @Test
    public void testResolveCurrentSimPhoneUsesSecondSlotWhenConfigured() throws Exception {
        SmsSendService service = new SmsSendService();
        MobileAccountRepository mobileAccountRepository = mock(MobileAccountRepository.class);
        ReflectionTestUtils.setField(service, "mobileAccountRepository", mobileAccountRepository);

        PlcMobileAccount account = new PlcMobileAccount();
        account.setCurrentSimSlot(2);
        account.setMobileNumber("13800000000");
        account.setMobileNumber2("13900000000");
        when(mobileAccountRepository.findByStaffUserNameAndIsDeleted("u1", false))
                .thenReturn(Collections.singletonList(account));

        Method method = SmsSendService.class.getDeclaredMethod("resolveCurrentSimPhone", String.class, boolean.class);
        method.setAccessible(true);

        String simPhone = (String) method.invoke(service, "u1", true);

        Assert.assertEquals("13900000000", simPhone);
    }

    @Test
    public void testResolveCurrentSimPhoneReturnsEmptyWhenOptionalAndAccountMissing() throws Exception {
        SmsSendService service = new SmsSendService();
        MobileAccountRepository mobileAccountRepository = mock(MobileAccountRepository.class);
        ReflectionTestUtils.setField(service, "mobileAccountRepository", mobileAccountRepository);
        when(mobileAccountRepository.findByStaffUserNameAndIsDeleted("u1", false)).thenReturn(Collections.emptyList());

        Method method = SmsSendService.class.getDeclaredMethod("resolveCurrentSimPhone", String.class, boolean.class);
        method.setAccessible(true);

        String simPhone = (String) method.invoke(service, "u1", false);

        Assert.assertEquals("", simPhone);
    }

    @Test
    public void testSetWorkPhoneMsgSimSlotDoesNotThrowWhenMethodMissing() throws Exception {
        SmsSendService service = new SmsSendService();
        Method method = SmsSendService.class.getDeclaredMethod("setWorkPhoneMsgSimSlot", WorkPhoneMsgReq.class, Integer.class);
        method.setAccessible(true);

        WorkPhoneMsgReq request = new WorkPhoneMsgReq();
        request.setMsgId("msg-1");
        method.invoke(service, request, 2);

        Assert.assertEquals("msg-1", request.getMsgId());
    }

    @Test
    public void testNormalizeSimSlotDefaultsToOne() throws Exception {
        SmsSendService service = new SmsSendService();
        Method method = SmsSendService.class.getDeclaredMethod("normalizeSimSlot", Integer.class);
        method.setAccessible(true);

        Assert.assertEquals(Integer.valueOf(1), method.invoke(service, 1));
        Assert.assertEquals(Integer.valueOf(2), method.invoke(service, 2));
        Assert.assertEquals(Integer.valueOf(1), method.invoke(service, 3));
        Assert.assertEquals(Integer.valueOf(1), method.invoke(service, new Object[]{null}));
    }

    @Test
    public void testResolveCurrentSimPhoneThrowsWhenRequiredAndAccountMissing() throws Exception {
        SmsSendService service = new SmsSendService();
        MobileAccountRepository mobileAccountRepository = mock(MobileAccountRepository.class);
        ReflectionTestUtils.setField(service, "mobileAccountRepository", mobileAccountRepository);
        when(mobileAccountRepository.findByStaffUserNameAndIsDeleted("u2", false)).thenReturn(Collections.emptyList());

        Method method = SmsSendService.class.getDeclaredMethod("resolveCurrentSimPhone", String.class, boolean.class);
        method.setAccessible(true);

        try {
            method.invoke(service, "u2", true);
            Assert.fail("expected exception");
        } catch (Exception e) {
            Assert.assertTrue(e.getCause() instanceof CjjClientException);
        }
    }

    @Test
    public void testSendAOCHUANGSmsUsesCurrentSlotAndCallsFeign() throws Exception {
        SmsSendService service = new SmsSendService();
        MobileAccountRepository mobileAccountRepository = mock(MobileAccountRepository.class);
        CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient = mock(CloudWorkPhoneFeignClient.class);
        ReflectionTestUtils.setField(service, "mobileAccountRepository", mobileAccountRepository);
        ReflectionTestUtils.setField(service, "cloudWorkPhoneFeignClient", cloudWorkPhoneFeignClient);

        PlcMobileAccount account = new PlcMobileAccount();
        account.setCurrentSimSlot(2);
        account.setMobileNumber("13800000000");
        account.setMobileNumber2("13900000000");
        account.setDeviceId("device-1");
        when(mobileAccountRepository.findByStaffUserNameAndIsDeleted("u3", false))
                .thenReturn(Collections.singletonList(account));

        PlcSmsRecord smsRecord = new PlcSmsRecord();
        smsRecord.setBizNo("sms-biz-1");
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid-1");
        UserModel userModel = UserModel.builder().userName("u3").build();

        Method method = SmsSendService.class.getDeclaredMethod("sendAOCHUANGSms",
                PlcSmsRecord.class, CaseInfo.class, String.class, String.class, UserModel.class);
        method.setAccessible(true);
        method.invoke(service, smsRecord, caseInfo, "13700000000", "短信内容", userModel);

        ArgumentCaptor<WorkPhoneMsgReq> captor = ArgumentCaptor.forClass(WorkPhoneMsgReq.class);
        verify(cloudWorkPhoneFeignClient).workPhoneMsgSend(captor.capture());
        Assert.assertEquals("sms-biz-1", captor.getValue().getMsgId());
        Assert.assertEquals("uid-1", captor.getValue().getUid());
        Assert.assertEquals("device-1", captor.getValue().getDeviceId());
        Assert.assertEquals(Collections.singletonList("13700000000"), captor.getValue().getPhones());
    }
}
