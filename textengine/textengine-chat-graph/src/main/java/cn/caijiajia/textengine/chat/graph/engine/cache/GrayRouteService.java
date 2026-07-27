package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.admin.model.SamplingConfigModel;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingMethod;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.RedisConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 灰度路由服务，负责从生效版本列表中根据采样配置选出目标版本。
 * <p>
 * 灰度判定逻辑：
 * <ol>
 *   <li>从传入的版本列表中分离 PUBLISHED 和 GRAY 版本</li>
 *   <li>若存在 GRAY 版本且有有效的灰度采样配置，根据采样方式判断是否命中：
 *     <ul>
 *       <li>RATIO：按 uid 哈希取模百分比</li>
 *       <li>COUNT：基于 Redis 原子计数，每日限量</li>
 *     </ul>
 *   </li>
 *   <li>命中灰度 → 返回灰度版本；未命中 → 返回发布版本</li>
 * </ol>
 *
 * @author AI
 * @date 2026-05-09
 */
@Component
public class GrayRouteService {

    private static final Logger log = LoggerFactory.getLogger(GrayRouteService.class);

    private static final String GRAY_COUNT_KEY_PREFIX = RedisConstants.GRAY_COUNT_KEY_PREFIX;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** Redis 客户端，用于灰度计数采样 */
    @Resource(name = "textengine")
    private RedisClient redisClient;

    /**
     * 灰度路由：从版本列表中选出实际生效的版本。
     *
     * @param versions 生效版本列表（DRY_RUN / GRAY / PUBLISHED）
     * @param uid      用户ID，用于灰度哈希计算
     * @return 选中的版本 Model
     * @throws IllegalArgumentException 流程无可用的已发布版本
     */
    public FlowVersionWithSamplingModel route(List<FlowVersionWithSamplingModel> versions, String uid) {
        if (versions == null || versions.isEmpty()) {
            throw new IllegalArgumentException("版本列表为空");
        }

        FlowVersionWithSamplingModel publishedVersion = null;
        FlowVersionWithSamplingModel grayVersion = null;
        String flowCode = null;

        for (FlowVersionWithSamplingModel version : versions) {
            if (flowCode == null) {
                flowCode = Constants.UNKNOWN_FLOW_CODE;
            }
            if (version.getStatus() == FlowVersionStatus.PUBLISHED) {
                publishedVersion = version;
            } else if (version.getStatus() == FlowVersionStatus.GRAY) {
                grayVersion = version;
            }
        }

        if (publishedVersion == null) {
            throw new IllegalArgumentException("流程无已发布版本: " + flowCode);
        }

        if (grayVersion != null && isHitGrayWithConfig(uid, grayVersion)) {
            log.info("灰度命中, flowCode={}, uid={}, grayVersionId={}", flowCode, uid, grayVersion.getFlowVersionId());
            return grayVersion;
        }

        log.debug("使用已发布版本, flowCode={}, versionId={}", flowCode, publishedVersion.getFlowVersionId());
        return publishedVersion;
    }

    /**
     * 根据灰度采样配置判断是否命中灰度。
     * <p>
     * 采样方式：
     * <ul>
     *   <li>RATIO：按 uid 哈希取模百分比判定</li>
     *   <li>COUNT：基于 Redis 原子递增，当日累计不超过采样值则命中</li>
     * </ul>
     * 若采样方式不匹配以上任何一种，默认返回 false。
     *
     * @param uid         用户ID
     * @param grayVersion 灰度版本（含采样配置）
     * @return true 表示命中灰度
     */
    private boolean isHitGrayWithConfig(String uid, FlowVersionWithSamplingModel grayVersion) {
        SamplingConfigModel grayConfig = findGraySamplingConfig(grayVersion);
        if (grayConfig == null) {
            log.debug("灰度版本无有效采样配置, versionId={}", grayVersion.getFlowVersionId());
            return false;
        }

        if (!isSamplingConfigActive(grayConfig)) {
            log.debug("灰度采样配置已过期, versionId={}", grayVersion.getFlowVersionId());
            return false;
        }

        if (grayConfig.getSamplingType() == FlowSamplingMethod.RATIO) {
            return isHitByRatio(uid, grayConfig);
        }

        if (grayConfig.getSamplingType() == FlowSamplingMethod.COUNT) {
            return isHitByCount(grayVersion, grayConfig);
        }

        log.debug("未知的灰度采样方式, samplingType={}, 默认不命中, uid={}", grayConfig.getSamplingType(), uid);
        return false;
    }

    /**
     * RATIO 采样判定：按 uid 哈希取模百分比。
     *
     * @param uid        用户ID
     * @param grayConfig 采样配置
     * @return true 表示命中灰度
     */
    private boolean isHitByRatio(String uid, SamplingConfigModel grayConfig) {
        int samplingValue = grayConfig.getSamplingValue() != null ? grayConfig.getSamplingValue() : 0;
        if (samplingValue <= 0) {
            return false;
        }
        int hash = Math.abs(uid != null ? uid.hashCode() : 0);
        boolean hit = (hash % 100) < samplingValue;
        log.debug("灰度比例判定, uid={}, samplingValue={}, hash={}, hit={}", uid, samplingValue, hash, hit);
        return hit;
    }

    /**
     * COUNT 采样判定：基于 Redis 原子递增实现每日限量。
     * <p>
     * Redis Key 格式：{@code te:gray:count:{flowVersionId}:{yyyyMMdd}}，
     * 每次请求原子递增，当日累计未超过采样值则命中。
     * Key 过期时间为当天结束，次日自动清零。
     *
     * @param grayVersion 灰度版本
     * @param grayConfig  采样配置
     * @return true 表示命中灰度（当日累计未超限）
     */
    private boolean isHitByCount(FlowVersionWithSamplingModel grayVersion, SamplingConfigModel grayConfig) {
        int samplingValue = grayConfig.getSamplingValue() != null ? grayConfig.getSamplingValue() : 0;
        if (samplingValue <= 0) {
            return false;
        }

        String today = LocalDate.now().format(DATE_FMT);
        String redisKey = GRAY_COUNT_KEY_PREFIX + grayVersion.getFlowVersionId() + ":" + today;

        try {
            Long currentCount = redisClient.getRedisOps().opsForValue().increment(redisKey, 1);
            if (currentCount == null) {
                currentCount = 1L;
            }

            if (currentCount == 1L) {
                long secondsUntilMidnight = secondsUntilEndOfDay();
                redisClient.getRedisOps().expire(redisKey, secondsUntilMidnight, TimeUnit.SECONDS);
            }

            boolean hit = currentCount <= samplingValue;
            log.debug("灰度计数判定, flowVersionId={}, samplingValue={}, currentCount={}, hit={}",
                    grayVersion.getFlowVersionId(), samplingValue, currentCount, hit);
            return hit;
        } catch (Exception e) {
            log.warn("灰度计数采样Redis异常, 默认不命中, flowVersionId={}, error={}",
                    grayVersion.getFlowVersionId(), e.getMessage());
            return false;
        }
    }

    /**
     * 计算从当前时刻到当天结束（次日 00:00:00）的秒数。
     *
     * @return 到当天结束的剩余秒数，最小返回 1 秒
     */
    private long secondsUntilEndOfDay() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
        long seconds = Duration.between(now, midnight).getSeconds();
        return Math.max(seconds, 1L);
    }

    /**
     * 从版本的采样配置列表中查找 GRAY 类型的采样配置。
     *
     * @param version 版本 Model，包含采样配置列表
     * @return GRAY 采样配置，不存在返回 null
     */
    private SamplingConfigModel findGraySamplingConfig(FlowVersionWithSamplingModel version) {
        if (version.getSamplingConfigs() == null) {
            return null;
        }
        for (SamplingConfigModel config : version.getSamplingConfigs()) {
            if (config.getConfigType() == FlowSamplingConfigType.GRAY) {
                return config;
            }
        }
        return null;
    }

    /**
     * 判断采样配置当前是否有效（在时间范围内）。
     *
     * @param config 采样配置
     * @return true 表示配置当前有效；false 表示未到开始时间或已过期
     */
    private boolean isSamplingConfigActive(SamplingConfigModel config) {
        if (config.getStartAt() == null && config.getEndAt() == null) {
            return true;
        }
        Date now = new Date();
        if (config.getStartAt() != null && now.before(config.getStartAt())) {
            return false;
        }
        if (config.getEndAt() != null && now.after(config.getEndAt())) {
            return false;
        }
        return true;
    }
}
