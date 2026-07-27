package cn.caijiajia.textengine.agent.cs.skill;

import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * SkillCacheWarmer 单元测试
 *
 * @author zhangshixi + claude
 * @since 2026-03-09
 */
class SkillCacheWarmerTest {

    private SkillManager skillManager;
    private CsAgentProperties csAgentProperties;
    private SkillCacheWarmer skillCacheWarmer;

    @BeforeEach
    void setUp() {
        skillManager = mock(SkillManager.class);
        csAgentProperties = mock(CsAgentProperties.class);
        skillCacheWarmer = new SkillCacheWarmer(skillManager, csAgentProperties);

        // 模拟配置
        CsAgentProperties.SkillCacheWarmup warmupConfig = new CsAgentProperties.SkillCacheWarmup();
        warmupConfig.setEnabled(true);
        warmupConfig.setBatchSize(50);
        when(csAgentProperties.getSkillCacheWarmup()).thenReturn(warmupConfig);
    }

    @Test
    void testWarmUpCache_Success() {
        // 模拟 listSkills 返回
        SkillMetaResponse meta1 = new SkillMetaResponse();
        meta1.setSkillName("skill1");
        SkillMetaResponse meta2 = new SkillMetaResponse();
        meta2.setSkillName("skill2");

        when(skillManager.listSkills(any())).thenReturn(Arrays.asList(meta1, meta2));

        // 模拟 getSkillDetails 返回
        SkillDetailResponse detail1 = new SkillDetailResponse();
        detail1.setSkillName("skill1");
        SkillDetailResponse detail2 = new SkillDetailResponse();
        detail2.setSkillName("skill2");

        when(skillManager.getSkillDetails(any())).thenReturn(Arrays.asList(detail1, detail2));
        when(skillManager.getCacheStats()).thenReturn("mock stats");

        // 执行预热
        skillCacheWarmer.warmUpCacheAsync();

        // 验证调用
        verify(skillManager, times(2)).listSkills(any()); // L1 + L2
        verify(skillManager, atLeastOnce()).getSkillDetails(any());
        verify(skillManager, times(1)).getCacheStats();
    }

    @Test
    void testWarmUpCache_Disabled() {
        // 禁用预热
        CsAgentProperties.SkillCacheWarmup warmupConfig = new CsAgentProperties.SkillCacheWarmup();
        warmupConfig.setEnabled(false);
        when(csAgentProperties.getSkillCacheWarmup()).thenReturn(warmupConfig);

        // 执行
        skillCacheWarmer.onApplicationReady();

        // 验证没有调用 SkillManager
        verify(skillManager, never()).listSkills(any());
        verify(skillManager, never()).getSkillDetails(any());
    }

    @Test
    void testWarmUpCache_PartialFailure() {
        // 第一个Level成功，第二个失败
        SkillMetaResponse meta = new SkillMetaResponse();
        meta.setSkillName("skill1");

        when(skillManager.listSkills(any()))
                .thenReturn(List.of(meta))
                .thenThrow(new RuntimeException("Network error"));

        when(skillManager.getSkillDetails(any())).thenReturn(List.of(new SkillDetailResponse()));
        when(skillManager.getCacheStats()).thenReturn("mock stats");

        // 执行预热（不应抛出异常）
        skillCacheWarmer.warmUpCacheAsync();

        // 验证仍然尝试了两次
        verify(skillManager, times(2)).listSkills(any());
    }

    @Test
    void testWarmUpCache_EmptySkills() {
        // 模拟返回空列表
        when(skillManager.listSkills(any())).thenReturn(List.of());
        when(skillManager.getCacheStats()).thenReturn("mock stats");

        // 执行预热
        skillCacheWarmer.warmUpCacheAsync();

        // 验证调用了listSkills但没有调用getSkillDetails
        verify(skillManager, times(2)).listSkills(any());
        verify(skillManager, never()).getSkillDetails(any());
    }

    @Test
    void testWarmUpCache_BatchProcessing() {
        // 模拟大量skill，测试分批处理
        SkillMetaResponse[] metas = new SkillMetaResponse[120];
        for (int i = 0; i < 120; i++) {
            metas[i] = new SkillMetaResponse();
            metas[i].setSkillName("skill" + i);
        }

        when(skillManager.listSkills(any())).thenReturn(Arrays.asList(metas));
        when(skillManager.getSkillDetails(any())).thenReturn(List.of(new SkillDetailResponse()));
        when(skillManager.getCacheStats()).thenReturn("mock stats");

        // 执行预热
        skillCacheWarmer.warmUpCacheAsync();

        // 验证分批调用：120个skill，每批50个，应该调用3次
        verify(skillManager, times(3)).getSkillDetails(any());
    }
}
