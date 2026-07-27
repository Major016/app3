
package cn.fintecher.fplms.service.utils;

import cn.fintecher.fplms.service.config.Configs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrivacyUtilTest {

    @Mock
    private Configs configs;

    @InjectMocks
    private PrivacyUtil privacyUtil;


    @Before
    public void setUp() {
    }

    @Test
    public void testEncryptPhoneRecordSidWhenValidPhoneRecordSidProvided() {
        String phoneRecordSid = "123-456-789";
        String recordSidPassword = "password";
        when(configs.getRecordSidPassword()).thenReturn(recordSidPassword);
        String expected = "123-456-" + AESUtils.AESEncode("789", recordSidPassword);
        String result = privacyUtil.encryptPhoneRecordSid(phoneRecordSid);
        assertEquals(expected, result);
        privacyUtil.encryptBankAcct(null);
        privacyUtil.encryptBankAcct("6228481234564568");
        privacyUtil.encryptBankAcct4("6228481234564568",1,6);
        privacyUtil.encryptBankAcct4(null,1,6);

        privacyUtil.encryptIdCard("410411199611295632");
        privacyUtil.encryptIdCard(null);

        privacyUtil.encryptIdCard2("410411199611295632");
        privacyUtil.encryptIdCard2(null);
        privacyUtil.encryptIdCard3("123132");

        privacyUtil.encryptEmail("11@qq.com");
        privacyUtil.encryptEmail("123456@qq.com");

        privacyUtil.encryptSensitiveInfo(null,null);



        privacyUtil.desensitizedAdr(null);
        privacyUtil.desensitizedAdr("上海市浦东新区长泰广场2865弄101号");

        privacyUtil.address(null,2);

        privacyUtil.address("上海市浦东新区长泰广场2865弄101号",2);

        privacyUtil.encryptMobile(null);
        privacyUtil.encryptMobile("15899876543");

        privacyUtil.encryptEveryWord(null);
        privacyUtil.encryptEveryWord("15899876543");


        privacyUtil.encryptPhoneRecordSid(null);

        privacyUtil.encryptPhoneRecordSid("15899876543");

        privacyUtil.encryptPhoneRecordSid("158-99876543");


        privacyUtil.encryptPhoneRecordSid("158-998-765-43");
        List<String> list = new ArrayList<>();
        list.add("15899876543");

        privacyUtil.encryptMobileWhenMatch(null);

        privacyUtil.encryptMobileWhenMatch("15899876543");

        privacyUtil.encryptMobileWhenMatch("158998a76543");

        privacyUtil.encryptPassword("158998a76543");
        privacyUtil.encryptPassword("");

    }
}