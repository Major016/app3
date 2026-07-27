package cn.caijiajia.aresplus.application.service.tag;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.config.CacheConfig;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserTagMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 客户标签
 *
 * @author shijianpeng
 */
@Service
public class TagService {
    @Resource
    private PlcUserTagMapper plcUserTagMapper;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Resource
    private Configs configs;

    /**
     * 获取有效的客户标签
     *
     * @param userModel userModel
     * @return List<String>
     */
    public List<String> getEffectiveNameList(UserModel userModel) {
        // 获取缓存配置
        Map<String, CacheConfig> redisCacheConfigMap = configs.getCacheConfigMap();
        // 获取缓存key
        CacheConfig cacheConfig = redisCacheConfigMap.get(RedisCacheKey.EFFECTIVE_NAME_LIST.name());
        // 用户当前租户
        String tenantCode = userModel.getSelectTenantCode();
        // 缓存key
        String effectiveNameListKey = cacheConfig.getKey() + tenantCode;
        // 获取缓存
        String effectiveNameListValue = (String) jacksonObjectRedisTemplate.opsForValue().get(effectiveNameListKey);
        if (StringUtils.isBlank(effectiveNameListValue)) {
            // 查询数据库
            List<String> effectiveNameList = plcUserTagMapper.selectEffectiveName(tenantCode);
            // 缓存
            effectiveNameListValue = JsonUtil.writeValueAsString(effectiveNameList);
            jacksonObjectRedisTemplate.opsForValue().set(effectiveNameListKey, effectiveNameListValue, cacheConfig.getExpire(), cacheConfig.getTimeUnit());
        }
        return JsonUtil.readValue(effectiveNameListValue, new TypeReference<List<String>>() {
        });
    }
}
