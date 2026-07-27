package cn.caijiajia.collectionmeasure.application.utils;

import junit.framework.TestCase;

public class MathUtilTest extends TestCase {

    public void testRound() {
        assert 3.141593 == MathUtil.round(3.1415926, 6);
    }

}