package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;

public class IntervalUtilTest {

    @Test
    public void testIsInTheInterval() {
                IntervalUtil.isInTheInterval("22", "12");
    }
}
