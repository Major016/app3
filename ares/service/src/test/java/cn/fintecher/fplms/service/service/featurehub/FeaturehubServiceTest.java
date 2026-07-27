package cn.fintecher.fplms.service.service.featurehub;

import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.magicquery.pojo.FeatureIdTypeMetaBo;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * FeaturehubServiceTest
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class FeaturehubServiceTest {
    @Mock
    private FeaturehubApiFeignClient featurehubApiFeignClient;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private FeatureKeyFeignClient featureKeyFeignClient;
    @Mock
    private FeatureIdTypeService featureIdTypeService;
    @InjectMocks
    private FeaturehubService featurehubService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetValueSwitch() throws Exception {
        FeatureIdTypeMetaBo featureIdTypeMetaBo = new FeatureIdTypeMetaBo();
        featureIdTypeMetaBo.setIdType("");
        featureIdTypeMetaBo.setSecondPrefix("");
        featureIdTypeMetaBo.setObtainField("");
        when(featureIdTypeService.valueOf(any())).thenReturn(featureIdTypeMetaBo);

        FeatureValueReq req = new FeatureValueReq();
        req.setFeatureList("1,2");
        req.setIdentifier("UID");
        req.setIdType("UID");
        Map<String, String> result = featurehubService.getValue(req);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme