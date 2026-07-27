package cn.fintecher.fplms.service.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import feign.Response;
import org.apache.http.entity.mime.content.InputStreamBody;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class FeignClientUtilsTest {


    @Mock
    private Response.Body body;

    @Mock
    private HttpServletResponse servletResponse;

    @Mock
    private InputStream inputStream;

    @Mock
    private ServletOutputStream outputStream;


    @Before
    public void setUp() throws Exception {

    }

    @Test(expected = CjjClientException.class)
    public void testFeignResp2ServletRespWhenFeignResponseIsPresentThenContentIsCopied() throws Exception {

        Map<String, Collection<String>> map = new HashMap<>();
        List<String> list = new ArrayList();
        list.add("test");
        map.put("Content-Type",list);
        Response feignResponse = Response.builder().headers(map).status(200).build();
        // Act
        FeignClientUtils.feignResp2ServletResp(feignResponse, servletResponse);

        // Assert
    }


}