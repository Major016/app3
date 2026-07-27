package cn.caijiajia.textengine.service;

import cn.caijiajia.textengine.common.domain.AccessorInfo;
import cn.caijiajia.textengine.common.domain.AccessorRobotAuthInfo;
import cn.caijiajia.textengine.common.domain.RobotInfo;
import cn.caijiajia.textengine.common.domain.RobotRelationConfigInfo;
import cn.caijiajia.textengine.config.Configs;
import cn.caijiajia.textengine.config.configbean.CacheConfig;
import cn.caijiajia.textengine.repository.AccessorRepository;
import cn.caijiajia.textengine.repository.MessageRepository;
import cn.caijiajia.textengine.repository.RobotRepository;
import cn.caijiajia.textengine.repository.pojo.TextEngineMessage;
import cn.caijiajia.textengine.core.manage.RedisManage;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 缓存服务
 * 使用 Caffeine 本地缓存
 */
@Slf4j
@Service
public class CacheService {

    @Resource
    private AccessorRepository accessorRepository;

    @Resource
    private RobotRepository robotRepository;

    @Resource
    private MessageRepository messageRepository;


    @Resource
    private RedisManage redisManage;

    @Resource
    private Configs configs;

    private static final String ACCESSOR_AUTH_KEY = "textengine:robotauth:%s:%s";

    private static final String ACCESSOR_KEY = "textengine:accessor:%s";

    private static final String ROBOT_CONFIG_KEY = "textengine:robot:%s";

    private static final String MESSAGE_SESSION_KEY = "textengine:message:session:%s";

    /**
     * 异常计数缓存 key：记录每个 sessionId 的异常次数
     */
    private static final String ERROR_COUNT_KEY = "textengine:error:count:%s";

    private static final String GREETING_KEY = "textengine:greeting:%s";


    private static final String RELATION_MODEL_CONFIG_KEY = "textengine:relation:model:config:%s:%s";



    /**
     * 从接入方缓存获取数据
     *
     * @param accessorCode 三方接入 code
     * @return AccessorInfo
     */
    public AccessorInfo getAccessorCache(String accessorCode) {
        long startTime = System.currentTimeMillis();
        CacheConfig.CacheBizConfDate accessorCacheConf = configs.getCacheConfig().getAccessorCacheConf();

        String redisKey = String.format(ACCESSOR_KEY, accessorCode);


        JSONObject supplierCache = redisManage.getSupplierCache(redisKey, () -> Optional.ofNullable(accessorRepository.findByAccessorCode(accessorCode))
                .map(accessor -> AccessorInfo.builder()
                        .id(accessor.getId())
                        .accessorCode(accessor.getAccessorCode())
                        .accessorName(accessor.getAccessorName())
                        .apiKey(accessor.getApiKey())
                        .build()).orElse(null), accessorCacheConf.getExpireTime(), TimeUnit.MINUTES, accessorCacheConf.getIsLoadCache());

        AccessorInfo result = Optional.ofNullable(supplierCache).map(json -> json.toJavaObject(AccessorInfo.class)).orElse(null);
        log.info("[CacheService][getAccessorCache] END, key={}, cacheHit={}, cost={}ms",
                redisKey, result != null, System.currentTimeMillis() - startTime);
        return result;
    }


    /**
     * 从接入方模型授权缓存获取数据
     *
     * @param accessorCode 三接入 code
     * @param robotUuid    机器人唯一编码
     * @return AccessorRobotAuthInfo
     */
    public AccessorRobotAuthInfo getAccessorAuthCache(String accessorCode, String robotUuid) {
        long startTime = System.currentTimeMillis();
        String redisKey = String.format(ACCESSOR_AUTH_KEY, accessorCode, robotUuid);
        CacheConfig.CacheBizConfDate accessorAuthCacheConf = configs.getCacheConfig().getAccessorAuthCacheConf();

        JSONObject supplierCache = redisManage.getSupplierCache(redisKey, () -> Optional.ofNullable(accessorRepository.findAuthByAccessorCode(accessorCode, robotUuid))
                .map(accessorAuth -> AccessorRobotAuthInfo.builder()
                        .id(accessorAuth.getId())
                        .accessorId(accessorAuth.getAccessorId())
                        .accessorCode(accessorAuth.getAccessorCode())
                        .robotUuid(accessorAuth.getRobotUuid())
                        .build()).orElse(null), accessorAuthCacheConf.getExpireTime(), TimeUnit.MINUTES, accessorAuthCacheConf.getIsLoadCache());

        AccessorRobotAuthInfo result = Optional.ofNullable(supplierCache).map(json -> json.toJavaObject(AccessorRobotAuthInfo.class)).orElse(null);

        log.info("[CacheService][getAccessorAuthCache] END, key={}, cacheHit={}, cost={}ms",
                redisKey, result != null, System.currentTimeMillis() - startTime);
        return result;
    }


    /**
     * 从机器人配置缓存获取数据
     *
     * @param robotUuid 机器人唯一编码
     * @return RobotInfo
     */
    public RobotInfo getRobotConfigCache(String robotUuid) {
        long startTime = System.currentTimeMillis();
        CacheConfig.CacheBizConfDate robotCacheConf = configs.getCacheConfig().getRobotCacheConf();

        String redisKey = String.format(ROBOT_CONFIG_KEY, robotUuid);

        JSONObject supplierCache = redisManage.getSupplierCache(redisKey, () -> Optional.ofNullable(robotRepository.findRobotConfigByUuid(robotUuid))
                .map(robot -> RobotInfo.builder()
                        .id(robot.getId())
                        .robotName(robot.getRobotName())
                        .robotUuid(robot.getRobotUuid())
                        .robotType(robot.getRobotType())
                        .build()).orElse(null), robotCacheConf.getExpireTime(), TimeUnit.MINUTES, robotCacheConf.getIsLoadCache());

        RobotInfo result = Optional.ofNullable(supplierCache).map(json -> json.toJavaObject(RobotInfo.class)).orElse(null);

        log.info("[CacheService][getRobotConfigCache] END, key={}, cacheHit={}, cost={}ms",
                redisKey, result != null, System.currentTimeMillis() - startTime);
        return result;
    }


    /**
     * 会话 id 获取缓存上下文
     *
     * @param sessionId 会话 id
     * @return 缓存的上下文
     */
    public List<TextEngineMessage> getMessageCache(String sessionId) {
        long startTime = System.currentTimeMillis();
        CacheConfig.CacheBizConfDate contentCacheConf = configs.getCacheConfig().getContentCacheConf();

        //不走缓存
        if (!contentCacheConf.getIsLoadCache()) {
            return messageRepository.findMessageBySessionId(sessionId);
        }

        //缓存逻辑
        String redisKey = String.format(MESSAGE_SESSION_KEY, sessionId);

        String cachedJson = redisManage.getRedisOpsValue(redisKey);

        if (StringUtils.isNotBlank(cachedJson)) {
            List<TextEngineMessage> result = JSON.parseArray(cachedJson, TextEngineMessage.class);
            log.info("[CacheService][getMessageCache] CACHE HIT, sessionId={}, size={}, totalCost={}ms",
                    sessionId, result.size(), System.currentTimeMillis() - startTime);
            return result;
        }

        // 缓存未命中，查数据库
        List<TextEngineMessage> messageBySessionId = messageRepository.findMessageBySessionId(sessionId);

        if (CollectionUtils.isNotEmpty(messageBySessionId)) {
            log.info("[CacheService][getMessageCache] DB HIT, sessionId={}, size={}, totalCost={}ms",
                    sessionId, messageBySessionId.size(), System.currentTimeMillis() - startTime);
            return messageBySessionId;
        }

        log.info("[CacheService][getMessageCache] MISS, sessionId={}, size=0, totalCost={}ms",
                sessionId, System.currentTimeMillis() - startTime);
        return new ArrayList<>();
    }


    /**
     * 更新上下文缓存
     *
     * @param sessionId         会话 id
     * @param messageList 上下文消息
     */
    public void updateMessageCache(String sessionId, List<TextEngineMessage> messageList) {
        CacheConfig.CacheBizConfDate contentCacheConf = configs.getCacheConfig().getContentCacheConf();
        String redisKey = String.format(MESSAGE_SESSION_KEY, sessionId);
        redisManage.setRedisOpsValue(redisKey, JSON.toJSONString(messageList), contentCacheConf.getExpireTime(), TimeUnit.MINUTES);
    }


    /**
     * 获取会话的异常次数
     *
     * @param sessionId 会话 ID
     * @return 异常次数（0 表示无异常记录）
     */
    public int getErrorCount(String sessionId) {
        String redisKey = String.format(ERROR_COUNT_KEY, sessionId);
        String count = redisManage.getRedisOpsValue(redisKey);
        return StringUtils.isNotBlank(count) ? Integer.parseInt(count) : 0;
    }

    /**
     * 增加会话的异常次数（使用 Redis 原子自增 + 每次刷新 TTL）
     *
     * 说明：
     * - 使用 increment() 原子自增，线程安全
     * - 每次自增后都刷新 TTL，确保计数在 N 分钟内有效
     * - 简单可靠，无需 Lua 脚本
     *
     * @param sessionId 会话 ID
     * @return 增加后的异常次数
     */
    public int incrementErrorCount(String sessionId) {
        String redisKey = String.format(ERROR_COUNT_KEY, sessionId);
        Integer cacheTtl = configs.getOpenAiChatApiConfig().getErrorCountCacheTtl();

        // 使用 Redis 原子自增
        Long newCount = redisManage.getRedisClient().getRedisOps().opsForValue().increment(redisKey, 1);

        // 每次都刷新过期时间（简单可靠，确保最后一次异常后 N 分钟清零）
        redisManage.getRedisClient().getRedisOps().expire(redisKey, cacheTtl, TimeUnit.MINUTES);

        int count = newCount != null ? newCount.intValue() : 1;
        log.info("[CacheService][incrementErrorCount] sessionId={}, newCount={}, ttl={}min",
                sessionId, count, cacheTtl);

        return count;
    }

    /**
     * 清除会话的异常次数（用于重置或测试）
     *
     * @param sessionId 会话 ID
     */
    public void clearErrorCount(String sessionId) {
        String redisKey = String.format(ERROR_COUNT_KEY, sessionId);
        redisManage.deleteRedisOpsValue(redisKey);
        log.info("[CacheService][clearErrorCount] sessionId={} 异常计数已清除", sessionId);
    }

    /**
     * 获取开场白
     *
     * @param greetingUuid 获取开场白uuid
     * @return String
     */
    public String getGreetingMsg(String greetingUuid) {

        if (StringUtils.isBlank(greetingUuid)) {
            return StringUtils.EMPTY;
        }

        CacheConfig.CacheBizConfDate contentCacheConf = configs.getCacheConfig().getContentCacheConf();
        String redisKey = String.format(GREETING_KEY, greetingUuid);

        JSONObject supplierCache = redisManage.getSupplierCache(redisKey, () -> messageRepository.findOneFirstByGreeting(greetingUuid)
                , contentCacheConf.getExpireTime(),
                TimeUnit.MINUTES, contentCacheConf.getIsLoadCache());

        return Optional.ofNullable(supplierCache)
                .map(json -> json.toJavaObject(TextEngineMessage.class))
                .map(TextEngineMessage::getRobotContent)
                .orElse(StringUtils.EMPTY);
    }


    /**
     * 获取开场白模型配置信息
     *
     * @param robotRelationUuid robotRelationUuid
     * @param modelType modelType
     * @return RobotRelationConfigInfo
     */
    public RobotRelationConfigInfo getRobotModelConfigCache(String robotRelationUuid, String modelType) {

        CacheConfig.CacheBizConfDate contentCacheConf = configs.getCacheConfig().getContentCacheConf();
        String redisKey = String.format(RELATION_MODEL_CONFIG_KEY, robotRelationUuid, modelType);

        JSONObject supplierCache = redisManage.getSupplierCache(redisKey, () -> Optional.ofNullable(robotRepository.findRobotModelRelationByUuid(robotRelationUuid))
                        .filter(relation -> StringUtils.isNotBlank(relation.getRelationData()))
                        .map(relation -> {
                            Map<String, RobotRelationConfigInfo> modelTypeMap = Optional.ofNullable(JSON.parseArray(relation.getRelationData(), RobotRelationConfigInfo.class))
                                    .orElse(new ArrayList<>()).stream()
                                    .collect(Collectors.toMap(RobotRelationConfigInfo::getModelType, Function.identity(), (o, n) -> n));
                            //意图模型没有业务可配置的信息
                            return Optional.ofNullable(modelTypeMap.get(modelType))
                                    .map(robotRelationConfigInfo -> RobotRelationConfigInfo.builder()
                                            .relationUuid(relation.getRelationUuid())
                                            .isSystem(NumberUtils.BYTE_ONE.equals(relation.getIsSystem()))
                                            .modelUrl(robotRelationConfigInfo.getModelUrl())
                                            .build())
                                    .orElse(null);
                        })
                , contentCacheConf.getExpireTime(),
                TimeUnit.MINUTES, contentCacheConf.getIsLoadCache());
        return Optional.ofNullable(supplierCache).map(json -> json.toJavaObject(RobotRelationConfigInfo.class)).orElse(null);

    }






}
