package cn.caijiajia.aresplus.application.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.Assert;
import org.junit.Test;

import java.net.URLEncoder;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class PinganSigUtilTest {

    @Test
    public void testGenerateSignatureSortsKeysAndValues() {
        Map<String, String> params = new HashMap<>();
        params.put("b", "2");
        params.put("a", "1");
        params.put("", "ignored");

        String actual = PinganSigUtil.generateSignature(params, "secret", false, false);
        String expected = bytesToHexUpper(DigestUtils.sha256("a=1&b=2&key=secret"));

        Assert.assertEquals(expected, actual);
    }

    @Test
    public void testGenerateSignatureSupportsLowerCaseKeysAndUrlEncode() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("Name", "张 三");

        String encoded = URLEncoder.encode("张 三", "UTF-8");
        String expected = bytesToHexUpper(DigestUtils.sha256("name=" + encoded + "&key=secret"));

        String actual = PinganSigUtil.generateSignature(params, "secret", true, true);

        Assert.assertEquals(expected, actual);
    }

    @Test
    public void testBytesToHexPadsSingleDigitBytes() throws Exception {
        Method method = PinganSigUtil.class.getDeclaredMethod("bytesToHex", byte[].class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, new Object[]{new byte[]{0x00, 0x0f, (byte) 0xff}});

        Assert.assertEquals("000fff", result);
    }

    private String bytesToHexUpper(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString().toUpperCase();
    }
}
