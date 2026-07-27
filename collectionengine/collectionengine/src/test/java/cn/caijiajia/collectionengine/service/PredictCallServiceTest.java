package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.BaseTest;
import cn.caijiajia.collectionengine.feign.AresFeignClient;
import cn.caijiajia.conditioncomputestarter.service.ConditionComputeService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;

public class PredictCallServiceTest extends BaseTest {

    @InjectMocks
    private PredictCallService predictCallService;


    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Mock
    private AresFeignClient aresFeignClient;

    @Mock
    private ConditionComputeService conditionComputeService;

    @Before
    public void initThreadPool() {
        MockitoAnnotations.initMocks(this);
        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
        threadPoolTaskExecutor.setCorePoolSize(50);
        threadPoolTaskExecutor.setMaxPoolSize(100);
        threadPoolTaskExecutor.setQueueCapacity(10000);
        threadPoolTaskExecutor.setKeepAliveSeconds(300);
        threadPoolTaskExecutor.afterPropertiesSet();
        ReflectionTestUtils.setField(predictCallService, "threadPoolTaskExecutor", threadPoolTaskExecutor);
    }

    @Test
    public void loadStrategyMetaData() {
    }

    @Test
    public void removeStrategyCache() {
    }

    @Test
    public void executeRoundStrategy() {
    }
}