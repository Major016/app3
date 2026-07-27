package cn.fintecher.fplms.service.utils;

import org.apache.poi.ss.formula.functions.T;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author
 */
public class ServiceUtilsTest {
    ServiceUtils serviceUtils = new ServiceUtils();

    @Test
    public void testSetApplicationContext() throws Exception {
        serviceUtils.setApplicationContext(null);
    }

    @Test(expected = Exception.class)
    public void testGetBean() throws Exception {
        Object result = ServiceUtils.getBean("name");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testGetBean3() throws Exception {
        T result = ServiceUtils.getBean("name", null);
        Assert.assertEquals(new T(), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme