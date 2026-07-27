package cn.caijiajia.textengine.agent.cs.skill;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillQueryItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Skill缓存预热器
 *
 * <p>在应用启动后异步预热Skill缓存，包括：</p>
 * <ul>
 *   <li>所有Level的Skill元数据列表</li>
 *   <li>所有Skill的详细内容</li>
 * </ul>
 *
 * <p>预热策略：</p>
 * <ul>
 *   <li>异步执行，不阻塞应用启动</li>
 *   <li>分批加载详情，避免单次请求过大</li>
 *   <li>部分失败不影响整体，静默降级</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-09
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SkillCacheWarmer {

    private final SkillManager skillManager;
    private final CsAgentProperties csAgentProperties;

    /**
     * 监听应用启动完成事件，触发缓存预热
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (!csAgentProperties.getSkillCacheWarmup().getEnabled()) {
            log.info("Skill缓存预热已禁用，跳过预热");
            return;
        }

        // 异步执行预热
        warmUpCacheAsync();
    }

    /**
     * 异步执行缓存预热
     */
    @Async
    public void warmUpCacheAsync() {
        log.info("========== 开始预热Skill缓存 ==========");
        long startTime = System.currentTimeMillis();

        int totalMetaCount = 0;
        int totalDetailCount = 0;
        Set<String> allSkillNames = new HashSet<>();

        // 1. 预热所有Level的metadata列表
        for (AgentLevel level : AgentLevel.values()) {
            try {
                List<String> levelTags = List.of(level.getLevelTag());
                List<SkillMetaResponse> metas = skillManager.listSkills(levelTags);
                totalMetaCount += metas.size();

                // 收集所有skillName
                metas.forEach(meta -> allSkillNames.add(meta.getSkillName()));

                log.info("预热Level={} metadata成功, count={}", level.name(), metas.size());
            } catch (Exception e) {
                log.error("预热Level={} metadata失败", level.name(), e);
                // 继续预热其他Level
            }
        }

        // 2. 批量预热所有skill详情
        if (!allSkillNames.isEmpty()) {
            totalDetailCount = warmUpSkillDetails(allSkillNames);
        }

        // 3. 输出统计信息
        long duration = System.currentTimeMillis() - startTime;
        log.info("========== Skill缓存预热完成 ==========");
        log.info("耗时: {}ms", duration);
        log.info("Metadata总数: {}", totalMetaCount);
        log.info("Detail总数: {}", totalDetailCount);
        log.info("缓存统计: {}", skillManager.getCacheStats());
    }

    /**
     * 批量预热Skill详情
     *
     * @param skillNames 所有skill名称
     * @return 成功预热的详情数量
     */
    private int warmUpSkillDetails(Set<String> skillNames) {
        List<String> skillNameList = new ArrayList<>(skillNames);
        int batchSize = csAgentProperties.getSkillCacheWarmup().getBatchSize();
        int totalCount = 0;

        int totalBatches = (skillNameList.size() + batchSize - 1) / batchSize;

        for (int i = 0; i < skillNameList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, skillNameList.size());
            List<String> batch = skillNameList.subList(i, end);

            try {
                // 构建查询项（不指定refNames，获取完整详情）
                List<SkillQueryItem> queryItems = batch.stream()
                        .map(name -> SkillQueryItem.builder()
                                .skillName(name)
                                .build())
                        .collect(Collectors.toList());

                List<SkillDetailResponse> details = skillManager.getSkillDetails(queryItems);
                totalCount += details.size();

                log.info("预热Skill详情批次[{}/{}]成功, count={}/{}",
                        (i / batchSize + 1), totalBatches, details.size(), batch.size());
            } catch (Exception e) {
                log.error("预热Skill详情批次[{}-{}]失败", i, end, e);
                // 继续预热下一批
            }
        }

        return totalCount;
    }
}
