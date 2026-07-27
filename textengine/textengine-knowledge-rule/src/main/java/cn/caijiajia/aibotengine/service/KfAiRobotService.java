package cn.caijiajia.aibotengine.service;

import cn.caijiajia.aibotengine.pojo.dto.CoreSlotModelDto;
import cn.caijiajia.aibotengine.pojo.po.*;
import cn.caijiajia.textengine.core.manage.RedisManage;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


/**
 * KF AI 机器人服务
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Service
@Slf4j
public class KfAiRobotService {

    /**
     * Redis key 前缀，用于存储各 moduleId 对应的在线版本详情
     */
    private static final String INTERACTIVE_MODULE_ONLINE_CACHE_KEY = "textengine:interactive_module_detail:";

    /**
     * Redis key 前缀，按 id 存储对应的 CoreApi 数据
     */
    private static final String CORE_API_CACHE_KEY_PREFIX = "textengine:core_api:";

    /**
     * Redis key 前缀，按 apiId 存储对应的字段列表
     */
    private static final String CORE_FIELD_CACHE_KEY_PREFIX = "textengine:core_field:api:";

    /**
     * Redis key 前缀，按 name 存储对应的 CoreSlot 数据
     */
    private static final String CORE_SLOT_CACHE_KEY_PREFIX = "textengine:core_slot:";

    /**
     *  Redis key 前缀，按 modelId 存储对应的 CoreWord 列表
     */
    private static final String CORE_WORD_CACHE_KEY_PREFIX = "textengine:core_word:";


    @Autowired
    private RedisManage redisManage;

    /**
     * 获取模块的在线版本详情
     * 根据给定的模块ID，从Redis缓存中读取对应的在线版本配置
     *
     * @param id 模块ID，用于查找在线版本的模块详情
     * @return 如果找到在线版本，则返回模块详情对象；否则返回null
     */
    public KfAiRobotInteractiveModuleDetail getOnlineVersion(Long id) {
        if (id == null) {
            log.warn("[KfAiRobotService][getOnlineVersion] 模块ID为空");
            return null;
        }
        String cacheKey = INTERACTIVE_MODULE_ONLINE_CACHE_KEY + id;
        String cacheValue = redisManage.getRedisOpsValue(cacheKey);
        if (StringUtils.isBlank(cacheValue)) {
            log.warn("[KfAiRobotService][getOnlineVersion] Redis缓存未命中，moduleId={}", id);
            return null;
        }
        return JSON.parseObject(cacheValue, KfAiRobotInteractiveModuleDetail.class);
    }

    /**
     * 根据 apiId 从 Redis 缓存中获取 CoreApi 信息
     *
     * @param apiId CoreApi 主键 ID
     * @return 对应的 CoreApi 对象；缓存未命中时返回 null
     */
    public CoreApi getCoreApiByApiId(String apiId) {
        if (StringUtils.isBlank(apiId)) {
            log.warn("[KfAiRobotService][getCoreApiByApiId] apiId为空");
            return null;
        }
        String cacheKey = CORE_API_CACHE_KEY_PREFIX + apiId;
        String cacheValue = redisManage.getRedisOpsValue(cacheKey);
        if (StringUtils.isBlank(cacheValue)) {
            log.warn("[KfAiRobotService][getCoreApiByApiId] Redis缓存未命中，apiId={}", apiId);
            return null;
        }
        return JSON.parseObject(cacheValue, CoreApi.class);
    }

    /**
     * 根据 apiId 从 Redis 缓存中获取 CoreField 列表
     * CoreField 按 apiId 分组存储，一个 api 对应多个字段定义
     *
     * @param apiId CoreApi 主键 ID
     * @return 对应的 CoreField 列表；缓存未命中时返回空列表
     */
    public List<CoreField> getCoreFieldsByApiId(String apiId) {
        if (StringUtils.isBlank(apiId)) {
            log.warn("[KfAiRobotService][getCoreFieldsByApiId] apiId为空");
            return Collections.emptyList();
        }
        String cacheKey = CORE_FIELD_CACHE_KEY_PREFIX + apiId;
        String cacheValue = redisManage.getRedisOpsValue(cacheKey);
        if (StringUtils.isBlank(cacheValue)) {
            log.warn("[KfAiRobotService][getCoreFieldsByApiId] Redis缓存未命中，apiId={}", apiId);
            return Collections.emptyList();
        }
        return JSON.parseObject(cacheValue, new TypeReference<>() {});
    }

    /**
     * 根据 name 从 Redis 缓存中获取 CoreSlot 信息
     *
     * @param name CoreSlot 名称（name 字段）
     * @return 对应的 CoreSlot 对象；缓存未命中时返回 null
     */
    public CoreSlotModelDto getCoreSlotByName(String name) {
        if (StringUtils.isBlank(name)) {
            log.warn("[KfAiRobotService][getCoreSlotByName] name为空");
            return null;
        }
        String cacheKey = CORE_SLOT_CACHE_KEY_PREFIX + name;
        String cacheValue = redisManage.getRedisOpsValue(cacheKey);
        if (StringUtils.isBlank(cacheValue)) {
            log.warn("[KfAiRobotService][getCoreSlotByName] Redis缓存未命中，name={}", name);
            return null;
        }
        return JSON.parseObject(cacheValue, CoreSlotModelDto.class);
    }

    /**
     * 根据 modelId 从 Redis 缓存中获取 CoreWord 列表
     * CoreWord 按 modelId 分组存储，一个实体对应多个核心词定义
     *
     * @param modelId 实体ID
     * @return 对应的 CoreWord 列表；缓存未命中时返回空列表
     */
    public List<CoreWord> getCoreWordByModelId(String modelId) {
        if (StringUtils.isBlank(modelId)) {
            log.warn("[KfAiRobotService][getCoreWordByModelId] modelId为空");
            return Collections.emptyList();
        }
        String cacheKey = CORE_WORD_CACHE_KEY_PREFIX + modelId;
        String cacheValue = redisManage.getRedisOpsValue(cacheKey);
        if (StringUtils.isBlank(cacheValue)) {
            log.warn("[KfAiRobotService][getCoreWordByModelId] Redis缓存未命中，modelId={}", modelId);
            return Collections.emptyList();
        }
        return JSON.parseObject(cacheValue, new TypeReference<>() {});
    }
}
