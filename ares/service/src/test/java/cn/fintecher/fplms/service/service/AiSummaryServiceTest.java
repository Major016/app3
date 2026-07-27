package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.repository.ResourceRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
/**
 * dc
 *
 * @ClassName AiSummaryServiceTest
 * @Author liuyafei
 * @Date 2025/9/17 10:27
 * @Version 1.0
 */

@RunWith(MockitoJUnitRunner.class)
public class AiSummaryServiceTest {

    @InjectMocks
    private AiSummaryService aiSummaryService;

    @Mock
    private Configs configs;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private ResourceRepository resourceRepository;
    @Mock
    private RedisManager redisManager;

    @Before
    public void setUp() {
        // 可选初始化
    }

    @Test
    public void testAiSummarySwitch_switchIs0() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(0);
        assertFalse(aiSummaryService.aiSummarySwitch(123L));
    }

    @Test
    public void testAiSummarySwitch_switchIs2() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(2);
        assertTrue(aiSummaryService.aiSummarySwitch(123L));
    }

    @Test
    public void testAiSummarySwitch_switchIs1_cacheHitTrue() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(1);
        when(redisManager.getValueFromRedis(anyString())).thenReturn("1");
        assertTrue(aiSummaryService.aiSummarySwitch(123L));
    }

    @Test
    public void testAiSummarySwitch_switchIs1_cacheHitFalse() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(1);
        when(redisManager.getValueFromRedis(anyString())).thenReturn("0");
        assertFalse(aiSummaryService.aiSummarySwitch(123L));
    }

    @Test
    public void testAiSummarySwitch_switchIs1_cacheMiss_count0() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(1);
        when(redisManager.getValueFromRedis(anyString())).thenReturn(null);
        when(configs.getAiSummaryRoleId()).thenReturn("10");
        when(resourceRepository.countByRoleIdAndUserId(10L, 123L)).thenReturn(0);
        assertFalse(aiSummaryService.aiSummarySwitch(123L));
        verify(redisManager).setToRedis(anyString(), eq("0"), eq(10L), eq(TimeUnit.MINUTES));
    }

    @Test
    public void testAiSummarySwitch_switchIs1_cacheMiss_count1() {
        when(switchConfigs.getAiSummarySwitch()).thenReturn(1);
        when(redisManager.getValueFromRedis(anyString())).thenReturn(null);
        when(configs.getAiSummaryRoleId()).thenReturn("10");
        when(resourceRepository.countByRoleIdAndUserId(10L, 123L)).thenReturn(1);
        assertTrue(aiSummaryService.aiSummarySwitch(123L));
        verify(redisManager).setToRedis(anyString(), eq("1"), eq(10L), eq(TimeUnit.MINUTES));
    }

    @Test
    public void testGetRedisKey() {
        String key = aiSummaryService.getRedisKey(456L);
        assertEquals("ares:ai:summary:switch:456", key);
    }
}
