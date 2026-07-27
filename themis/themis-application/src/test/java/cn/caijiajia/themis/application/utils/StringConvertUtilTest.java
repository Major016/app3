package cn.caijiajia.themis.application.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @author
 */
public class StringConvertUtilTest {

    @Test
    public void testGetUUID() throws Exception {
        String result = StringConvertUtil.getUUID();
    }

    @Test
    public void testTrimAndEscapeAllLike_() throws Exception {
        String result = StringConvertUtil.trimAndEscapeAllLike_("condStr");
    }

    @Test
    public void testEscapeLike_() throws Exception {
        String result = StringConvertUtil.escapeLike_("condStr");
    }

    @Test
    public void testEscapeAllLike_() throws Exception {
        String result = StringConvertUtil.escapeAllLike_("condStr");
    }

    @Test
    public void testEscapeLikeSelfStr() throws Exception {
        String result = StringConvertUtil.escapeLikeSelfStr("condStr");
    }

    @Test
    public void testStr2List() throws Exception {
        List<String> result = StringConvertUtil.str2List("str", "spot");
    }

    @Test
    public void testList2Str() throws Exception {
        String result = StringConvertUtil.list2Str(Arrays.<String>asList("strList"), "spot");
    }

    @Test
    public void testExpStrContainsAllCode() throws Exception {
        boolean result = StringConvertUtil.expStrContainsAllCode("expStr", Arrays.<String>asList("subIndexCodes"));
    }

    @Test
    public void testExpCodeNameConvert() throws Exception {
        String result = StringConvertUtil.expCodeNameConvert("expStr", new HashMap<String, String>() {{
            put("subIndexCodesMap", "subIndexCodesMap");
        }});
    }

    @Test
    public void testExpressionSplit() throws Exception {
        List<String> result = StringConvertUtil.expressionSplit("expression");
    }

    @Test
    public void testPadStringWithSpaces() throws Exception {
        String result = StringConvertUtil.padStringWithSpaces("str", 0);
    }

    @Test
    public void testCutShort() throws Exception {
        String result = StringConvertUtil.cutShort("msg", Integer.valueOf(0));
    }

    @Test
    public void testFormatFileName() throws Exception {
        String result = StringConvertUtil.formatFileName("1Aa英文逗号,中文逗号，一个点.无数个点...jpg");
        Assert.assertEquals("1Aa英文逗号中文逗号，一个点无数个点.jpg", result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme