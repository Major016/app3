package cn.fintecher.fplms.service.utils;

import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.impl.client.CloseableHttpClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class HttpUtilTest {
    @Mock
    CloseableHttpClient httpclient;
    @InjectMocks
    HttpUtil httpUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testDoGet() throws Exception {
        when(httpclient.execute(any(HttpUriRequest.class))).thenReturn(null);

        String result = HttpUtil.doGet("url", new HashMap<String, String>() {{
            put("param", "param");
        }});
    }

    @Test
    public void testHttpGet() throws Exception {
        when(httpclient.execute(any(HttpUriRequest.class))).thenReturn(null);

        String result = HttpUtil.httpGet("url", "userName", "password");
    }

    @Test
    public void testDoGet2() throws Exception {
        when(httpclient.execute(any(HttpUriRequest.class))).thenReturn(null);

        String result = HttpUtil.doGet("url");
    }

    @Test(expected = Exception.class)
    public void testDoPost() throws Exception {
        when(httpclient.execute(any(HttpUriRequest.class))).thenReturn(null);

        String result = HttpUtil.doPost("url", new HashMap<String, String>() {{
            put("param", "param");
        }});
        verify(httpclient).close();
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test
    public void testDoPostJson() throws Exception {
        when(httpclient.execute(any(HttpUriRequest.class))).thenReturn(null);

        String result = HttpUtil.doPostJson("url", "json");
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme