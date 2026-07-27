package cn.fintecher.fplms.service.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Properties;

/**
 * @author
 */
public class PlaceholderResolverTest {
    PlaceholderResolver placeholderResolver = null;

    @Test
    public void testGetResolver() throws Exception {
        PlaceholderResolver result = PlaceholderResolver.getResolver("placeholderPrefix", "placeholderSuffix");
    }

    @Test(expected = Exception.class)
    public void testResolve() throws Exception {
        String result = placeholderResolver.resolve("content", "values");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testResolve2() throws Exception {
        String result = placeholderResolver.resolve("content", new Object[]{"values"});
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testResolveByRule() throws Exception {
        String result = placeholderResolver.resolveByRule("content", null);
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testResolveByMap() throws Exception {
        String result = placeholderResolver.resolveByMap("content", new HashMap<String, Object>() {{
            put("valueMap", "valueMap");
        }});
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testResolveByProperties() throws Exception {
        String result = placeholderResolver.resolveByProperties("content", new Properties());
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme