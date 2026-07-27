package cn.fintecher.fplms.service.service.magic;

import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author
 */

@RunWith(MockitoJUnitRunner.class)
public class MagicServiceTest {
    @Mock
    private MagicQueryApiService mockMagicQueryApiService;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private MagicQueryApiService magicQueryApiService;
    @Mock
    private FeatureKeyFeignClient featureKeyFeignClient;
    @InjectMocks
    private MagicService magicService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGetValue() throws Exception {
        Map<String, String> result = magicService.getValue("uid", Arrays.<String>asList("keys"), new HashMap<String, Object>() {{
            put("params", "params");
        }});
    }

}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme