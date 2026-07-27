package cn.caijiajia.textengine.agent.cs.skill;

import cn.caijiajia.textengine.feignclient.kbcore.client.SkillFeignClient;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailRequest;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaListRequest;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.ApiResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillQueryItem;
import cn.caijiajia.textengine.feignclient.kbcore.dto.ReferenceDetail;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AgentSkill 服务
 *
 * <p>负责与知识库服务交互，查询 SKILL 元数据和详情</p>
 * <p>使用固定的 tenant 值 "cs"</p>
 * <p>使用 Caffeine 缓存提升性能，降低知识库服务压力</p>
 *
 * <p>缓存策略：</p>
 * <ul>
 *   <li>SKILL 列表缓存：5 分钟</li>
 *   <li>SKILL 详情缓存：10 分钟</li>
 *   <li>最大缓存条目：1000</li>
 * </ul>
 *
 * <p>降级策略：</p>
 * <ul>
 *   <li>知识库服务不可用时，返回空列表而不是抛出异常</li>
 *   <li>优先使用缓存数据</li>
 *   <li>记录详细的错误日志，便于问题排查</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SkillManager {

    private final SkillFeignClient agentSkillClient;

    /**
     * 固定的租户标识
     */
    private static final String TENANT = "service";

    /**
     * SKILL 列表缓存
     * Key: levelTags 的字符串表示
     * Value: SKILL 元数据列表
     */
    private Cache<String, List<SkillMetaResponse>> skillListCache;

    /**
     * SKILL 详情缓存
     * Key: skillName
     * Value: SKILL 详情
     */
    private Cache<String, SkillDetailResponse> skillDetailCache;

    /**
     * 初始化缓存
     */
    @PostConstruct
    public void init() {
        // SKILL 列表缓存：60 分钟过期
        skillListCache = Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(60, TimeUnit.MINUTES)
                .recordStats()
                .build();

        // SKILL 详情缓存：60 分钟过期
        skillDetailCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(60, TimeUnit.MINUTES)
                .recordStats()
                .build();

        log.info("AgentSkillService 缓存初始化完成");
    }

    /**
     * 查询技能列表
     *
     * @param levelTags 等级标签列表
     * @return 技能元数据列表
     */
    public List<SkillMetaResponse> listSkills(List<String> levelTags) {
        String cacheKey = buildListCacheKey(levelTags);

        // 1. 尝试从缓存获取
        List<SkillMetaResponse> cached = skillListCache.getIfPresent(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取技能列表: levelTags={}, count={}", levelTags, cached.size());
            return cached;
        }

        // 2. 缓存未命中，调用知识库服务
        log.info("查询技能列表, tenant={}, levelTags={}", TENANT, levelTags);

        try {
            SkillMetaListRequest request = SkillMetaListRequest.builder()
                    .tenant(TENANT)
                    .levelTags(levelTags)
                    .build();

            ApiResponse<List<SkillMetaResponse>> response = agentSkillClient.listSkills(request);

            if (response.getSuccess() && response.getData() != null) {
                List<SkillMetaResponse> skills = response.getData();
                log.info("查询技能列表成功, 共 {} 条", skills.size());

                // 3. 写入缓存
                skillListCache.put(cacheKey, skills);

                return skills;
            } else {
                log.error("查询技能列表失败, code={}, message={}", response.getCode(), response.getMessage());
                return new ArrayList<>();
            }

        } catch (Exception e) {
            log.error("查询技能列表异常, tenant={}, levelTags={}", TENANT, levelTags, e);
            // 降级：返回空列表
            return new ArrayList<>();
        }
    }

    /**
     * 查询技能详情
     *
     * <p>优化策略：</p>
     * <ol>
     *   <li>优先从缓存获取完整的 SKILL 内容（包含所有 references）</li>
     *   <li>在内存中过滤出需要的 references</li>
     *   <li>只有缓存未命中时才调用远程服务</li>
     * </ol>
     *
     * @param skillQueryItems 技能查询列表
     * @return 技能详情列表
     */
    public List<SkillDetailResponse> getSkillDetails(List<SkillQueryItem> skillQueryItems) {
        if (skillQueryItems == null || skillQueryItems.isEmpty()) {
            log.warn("skillQueryItems 为空，返回空列表");
            return new ArrayList<>();
        }

        List<SkillDetailResponse> results = new ArrayList<>();
        List<SkillQueryItem> uncachedItems = new ArrayList<>();

        // 1. 尝试从缓存获取完整的 SKILL，然后在内存中过滤 references
        for (SkillQueryItem item : skillQueryItems) {
            String skillName = item.getSkillName();
            List<String> requestedRefNames = item.getRefNames();

            SkillDetailResponse cached = skillDetailCache.getIfPresent(skillName);

            if (cached != null) {
                log.debug("从缓存获取技能详情: skillName={}", skillName);

                // 如果指定了 refNames，在内存中过滤 references
                if (requestedRefNames != null && !requestedRefNames.isEmpty()) {
                    SkillDetailResponse filtered = filterReferences(cached, requestedRefNames);
                    results.add(filtered);
                    log.debug("内存过滤 references: skillName={}, requested={}, filtered={}",
                            skillName, requestedRefNames.size(),
                            filtered.getReferences() != null ? filtered.getReferences().size() : 0);
                } else {
                    // 未指定 refNames，返回完整内容
                    results.add(cached);
                }
            } else {
                uncachedItems.add(item);
            }
        }

        // 2. 如果全部命中缓存，直接返回
        if (uncachedItems.isEmpty()) {
            log.debug("所有 SKILL 均命中缓存，直接返回");
            return results;
        }

        // 3. 批量查询未缓存的 SKILL（不指定 refNames，获取完整内容用于缓存）
        log.info("查询技能详情, tenant={}, uncachedCount={}", TENANT, uncachedItems.size());

        try {
            // 构建查询请求，移除 refNames 以获取完整内容
            List<SkillQueryItem> fullQueryItems = uncachedItems.stream()
                    .map(item -> SkillQueryItem.builder()
                            .skillName(item.getSkillName())
                            .build())
                    .collect(Collectors.toList());

            SkillDetailRequest request = SkillDetailRequest.builder()
                    .tenant(TENANT)
                    .skillQueryItems(fullQueryItems)
                    .build();

            ApiResponse<List<SkillDetailResponse>> response = agentSkillClient.getSkillDetails(request);

            if (response.getSuccess() && response.getData() != null) {
                List<SkillDetailResponse> skills = response.getData();
                log.info("查询技能详情成功, 共 {} 条", skills.size());

                // 4. 写入缓存（完整内容）并根据请求过滤 references
                Map<String, List<String>> refNamesMap = uncachedItems.stream()
                        .collect(Collectors.toMap(
                                SkillQueryItem::getSkillName,
                                item -> item.getRefNames() != null ? item.getRefNames() : new ArrayList<>(),
                                (a, b) -> a
                        ));

                for (SkillDetailResponse skill : skills) {
                    // 缓存完整内容
                    skillDetailCache.put(skill.getSkillName(), skill);

                    // 根据原始请求过滤 references
                    List<String> requestedRefNames = refNamesMap.get(skill.getSkillName());
                    if (requestedRefNames != null && !requestedRefNames.isEmpty()) {
                        SkillDetailResponse filtered = filterReferences(skill, requestedRefNames);
                        results.add(filtered);
                    } else {
                        results.add(skill);
                    }
                }

                return results;
            } else {
                log.error("查询技能详情失败, code={}, message={}", response.getCode(), response.getMessage());
                return results; // 返回已缓存的部分
            }

        } catch (Exception e) {
            log.error("查询技能详情异常, tenant={}, uncachedCount={}", TENANT, uncachedItems.size(), e);
            // 降级：返回已缓存的部分
            return results;
        }
    }

    /**
     * 在内存中过滤 SKILL 的 references
     *
     * <p>创建一个新的 SkillDetailResponse 对象，只包含指定的 references</p>
     *
     * @param skill        完整的 SKILL 详情
     * @param refNames     需要保留的 reference 名称列表
     * @return 过滤后的 SKILL 详情
     */
    private SkillDetailResponse filterReferences(SkillDetailResponse skill, List<String> refNames) {
        if (skill == null) {
            return null;
        }

        // 如果没有 references 或不需要过滤，直接返回
        if (skill.getReferences() == null || skill.getReferences().isEmpty() ||
            refNames == null || refNames.isEmpty()) {
            return skill;
        }

        // 创建新对象，避免修改缓存中的数据
        SkillDetailResponse filtered = new SkillDetailResponse();
        filtered.setSkillName(skill.getSkillName());
        filtered.setContent(skill.getContent());
        filtered.setTools(skill.getTools());

        // 过滤 references
        Set<String> refNameSet = new HashSet<>(refNames);
        List<ReferenceDetail> filteredRefs = skill.getReferences().stream()
                .filter(ref -> refNameSet.contains(ref.getRefName()))
                .collect(Collectors.toList());

        filtered.setReferences(filteredRefs);

        return filtered;
    }

    /**
     * 根据技能名称查询单个技能详情
     *
     * @param skillName 技能名称
     * @param refNames  Reference 名称列表（可选）
     * @return 技能详情
     */
    public SkillDetailResponse getSkillDetail(String skillName, List<String> refNames) {
        log.info("查询单个技能详情, tenant={}, skillName={}, refNames={}", TENANT, skillName, refNames);

        SkillQueryItem queryItem = SkillQueryItem.builder()
                .skillName(skillName)
                .refNames(refNames)
                .build();

        List<SkillDetailResponse> details = getSkillDetails(List.of(queryItem));

        return details.isEmpty() ? null : details.get(0);
    }

    /**
     * 清空缓存
     */
    public void clearCache() {
        skillListCache.invalidateAll();
        skillDetailCache.invalidateAll();
        log.info("AgentSkillService 缓存已清空");
    }

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    public String getCacheStats() {
        return String.format(
                "SkillList Cache: %s, SkillDetail Cache: %s",
                skillListCache.stats(),
                skillDetailCache.stats()
        );
    }

    /**
     * 构建列表缓存 Key
     *
     * @param levelTags 等级标签列表
     * @return 缓存 Key
     */
    private String buildListCacheKey(List<String> levelTags) {
        if (levelTags == null || levelTags.isEmpty()) {
            return "all";
        }
        return String.join(",", levelTags);
    }
}
