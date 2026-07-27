package cn.caijiajia.themis.application.utils;

import org.junit.jupiter.api.Test;

class PatternUtilTest {

    @Test
    void checkEmail() {
        assert PatternUtil.checkEmail("1457@tet.com");
    }

}