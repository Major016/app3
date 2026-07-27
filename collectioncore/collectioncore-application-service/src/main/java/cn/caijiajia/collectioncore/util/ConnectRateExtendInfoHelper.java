package cn.caijiajia.collectioncore.util;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 接通率透传辅助类（REQ-34649）
 *
 * <p>collectioncore 4 个 AI 入口（贷后 / 电销 AI 发送 + 削峰填谷）共用此 helper，避免重复代码：
 * <ul>
 *   <li>{@link #putDhRates}：透传贷后 dh_line_callanswer_rate_off / _1h（读 amqueHistory Redis 实例）</li>
 *   <li>{@link #putDxRates}：透传电销 dx_line_callanswer_rate_off / _1h（读 telmarketcore Redis 实例）</li>
 * </ul>
 *
 * <p>要求 collectioncore 在 confplus 上配置：
 * <ul>
 *   <li>{@code redis.clients.amqueHistory.host/port/database}（读 collection 仓库写入的 dh_* key）</li>
 *   <li>{@code redis.clients.telmarketcore.host/port/database}（读 telmarketcore 仓库写入的 dx_* key）</li>
 * </ul>
 *
 * @author REQ-34649
 */
@Component
@Slf4j
public class ConnectRateExtendInfoHelper {

    /**
     * 软获取 RedisClient bean：collectioncore 上 amqueHistory / telmarketcore bean 是 REQ-34649 才新增的，
     * 历史环境 confplus 还没配齐时直接 @Resource 注入会让 Spring 启动失败。
     * 改走 ApplicationContext.containsBean → getBean 模式，bean 不存在时仅 putXxxRates 返回 null，应用正常启动。
     */
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Configs configs;

    private volatile RedisClient amqueHistoryRedis;
    private volatile RedisClient telmarketcoreRedis;

    @PostConstruct
    public void initRedisClients() {
        this.amqueHistoryRedis = resolveBean("amqueHistory");
        this.telmarketcoreRedis = resolveBean("telmarketcore");
        log.info("[REQ-34649] ConnectRateExtendInfoHelper init, amqueHistoryRedis={}, telmarketcoreRedis={}",
                amqueHistoryRedis == null ? "MISSING" : "OK",
                telmarketcoreRedis == null ? "MISSING" : "OK");
    }

    private RedisClient resolveBean(String beanName) {
        try {
            if (applicationContext != null && applicationContext.containsBean(beanName)) {
                return applicationContext.getBean(beanName, RedisClient.class);
            }
        } catch (Exception e) {
            log.warn("[REQ-34649] resolve RedisClient bean failed, name={}", beanName, e);
        }
        return null;
    }

    // REQ-34649 Redis key 临时本地常量，避免依赖 collection-base 新接口推 nexus 时序问题
    private static final String DH_OFF_KEY = "COLLECTION:DH_CALLANSWER_RATE:OFF";
    private static final String DH_RT_KEY_PREFIX = "COLLECTION:DH_CALLANSWER_RATE:RT:";

    /**
     * 透传贷后线路接通率（dh_line_callanswer_rate_off / _1h）。
     * 读取失败不抛异常，仅 log（避免阻塞主外呼链路）。
     */
    public void putDhRates(Map<String, Object> extendInfo) {
        if (extendInfo == null) {
            return;
        }
        try {
            String slotKey = ConnectRateSlotUtil.calcPreviousSlotKey(new Date(), resolveDhWindowMinutes());
            String offRaw = safeGet(amqueHistoryRedis, DH_OFF_KEY);
            String rtRaw = safeGet(amqueHistoryRedis, DH_RT_KEY_PREFIX + slotKey);
            // REQ-34649：业务方 Wiki 要求 facts/extendInfo 的 value 为 List<Map>（参考 pageId=422968977），
            // 这里 parseArray 后再 put；Redis 原值为 JSON 字符串（DxConnectRateService / SupplierConnectRateService 用 JSON.toJSONString 写入）。
            extendInfo.put("dh_line_callanswer_rate_off", parseOrEmpty(offRaw, "dh_off"));
            extendInfo.put("dh_line_callanswer_rate_rt", parseOrEmpty(rtRaw, "dh_rt"));
        } catch (Exception e) {
            log.warn("[REQ-34649] putDhRates failed, skip", e);
        }
    }

    /**
     * 透传电销线路接通率（dx_line_callanswer_rate_off / _1h）。
     */
    public void putDxRates(Map<String, Object> extendInfo) {
        if (extendInfo == null) {
            return;
        }
        try {
            String slotKey = ConnectRateSlotUtil.calcPreviousSlotKey(new Date(), resolveDxWindowMinutes());
            // 电销 key 名称跟 telmarketcore.RedisKeyConstants.DX_CALLANSWER_RATE_* 保持一致
            String offRaw = safeGet(telmarketcoreRedis, "telmarketcore:DX_CALLANSWER_RATE:OFF");
            String rtRaw = safeGet(telmarketcoreRedis, "telmarketcore:DX_CALLANSWER_RATE:RT:" + slotKey);
            // REQ-34649：业务方 Wiki 要求 facts/extendInfo 的 value 为 List<Map>（参考 pageId=422968977），
            // 这里 parseArray 后再 put；Redis 原值为 JSON 字符串。
            extendInfo.put("dx_line_callanswer_rate_off", parseOrEmpty(offRaw, "dx_off"));
            extendInfo.put("dx_line_callanswer_rate_rt", parseOrEmpty(rtRaw, "dx_rt"));
        } catch (Exception e) {
            log.warn("[REQ-34649] putDxRates failed, skip", e);
        }
    }

    private static String safeGet(RedisClient redisClient, String key) {
        if (redisClient == null) {
            return null;
        }
        try {
            return redisClient.getRedisOps().opsForValue().get(key);
        } catch (Exception e) {
            log.warn("[REQ-34649] redis get failed, key={}", key, e);
            return null;
        }
    }

    /**
     * 把 Redis 原 JSON 字符串解析为 List<JSONObject>，blank / parse 失败均回退空 list（不阻塞主外呼链路）。
     * 业务方期望透传 value 是数组对象（List<Map>），参考 wiki pageId=422968977。
     */
    private static List<?> parseOrEmpty(String raw, String tag) {
        if (StringUtils.isBlank(raw)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseArray(raw);
        } catch (Exception e) {
            log.warn("[REQ-34649] parseArray failed, tag={}, raw={}", tag, raw, e);
            return Collections.emptyList();
        }
    }

    /** 贷后侧窗口（来自 confplus dh_rate_window_minutes，非法值兜底 60） */
    private int resolveDhWindowMinutes() {
        Integer cfg = configs == null ? null : configs.getDhRateWindowMinutes();
        if (cfg == null || cfg <= 0 || 60 % cfg != 0) {
            return 60;
        }
        return cfg;
    }

    /** 电销侧窗口（来自 confplus dx_rate_window_minutes，非法值兜底 60） */
    private int resolveDxWindowMinutes() {
        Integer cfg = configs == null ? null : configs.getDxRateWindowMinutes();
        if (cfg == null || cfg <= 0 || 60 % cfg != 0) {
            return 60;
        }
        return cfg;
    }
}
