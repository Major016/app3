package cn.caijiajia.collectionmeasure.application.utils;

import junit.framework.TestCase;

public class PatternUtilTest extends TestCase {

    public void testCheckEmail() {
        assert PatternUtil.checkEmail("123@11.com");
        assert PatternUtil.checkEmail("123@qq.com");
        assert !PatternUtil.checkEmail("123qq.com");
        assert !PatternUtil.checkEmail("123qq.com@");
        assert !PatternUtil.checkEmail("@123qq.com");
    }

}