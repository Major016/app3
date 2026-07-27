package cn.caijiajia.aresplus.application.repository.constantconfig;

import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcConstantConfigMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 常量
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class ConstantConfigRepository {
    @Resource
    private PlcConstantConfigMapper plcConstantConfigMapper;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 根据常量Id查询
     *
     * @param idList id
     * @return long count
     */
    public List<ConstantConfig> findAllByIdList(List<Long> idList) {
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and().andIn(ConstantConfig::getId, idList);
        return plcConstantConfigMapper.findAllByCondition(condition);
    }

    /**
     * 根据id查询
     *
     * @param id id
     * @return ConstantConfig
     */
    public ConstantConfig findByPrimaryKey(Long id) {
        return plcConstantConfigMapper.findByPrimaryKey(id);
    }

    /**
     * 根据参数统计
     *
     * @param paramCode   常量Code
     * @param paramStatus 常量状态
     * @return long
     */
    public long countByParentParamCodeAndStatus(String paramCode, Integer paramStatus) {
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and()
                .andEqual(ConstantConfig::getParamStatus, paramStatus)
                .andEqual(ConstantConfig::getParentParamCode, paramCode);
        return plcConstantConfigMapper.countByCondition(condition);
    }

    /**
     * 根据参数统计
     *
     * @param paramCode   常量Code
     * @param paramStatus 常量状态
     * @return long
     */
    public long countByParamCodeAndStatus(String paramCode, Integer paramStatus) {
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and()
                .andEqual(ConstantConfig::getParamStatus, paramStatus)
                .andEqual(ConstantConfig::getParamCode, paramCode);
        return plcConstantConfigMapper.countByCondition(condition);
    }

    /**
     * 根据参数统计
     *
     * @param paramName       常量名称
     * @param parentParamCode 父级常量Code
     * @param paramStatus     常量状态
     * @return long
     */
    public long countByParam(String paramName, String parentParamCode, Integer paramStatus) {
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and()
                .andEqual(ConstantConfig::getParamName, paramName)
                .andEqual(ConstantConfig::getParentParamCode, parentParamCode)
                .andEqual(ConstantConfig::getParamStatus, paramStatus);
        return plcConstantConfigMapper.countByCondition(condition);
    }

    /**
     * 根据参数统计
     *
     * @param excludeId       排除Id
     * @param paramName       常量名称
     * @param parentParamCode 父级常量Code
     * @param paramStatus     常量状态
     * @return long
     */
    public long countByParam(Long excludeId, String paramName, String parentParamCode, Integer paramStatus) {
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and()
                .andNotEqual(ConstantConfig::getId, excludeId)
                .andEqual(ConstantConfig::getParamName, paramName)
                .andEqual(ConstantConfig::getParentParamCode, parentParamCode)
                .andEqual(ConstantConfig::getParamStatus, paramStatus);
        return plcConstantConfigMapper.countByCondition(condition);
    }

    public String findParamNameByCode(String handLevel) {
        return plcConstantConfigMapper.queryParamNameByCode(handLevel);
    }

    public String queryParamValueByCode(String paramCode) {
        return plcConstantConfigMapper.queryParamValueByCode(paramCode);
    }

    public List<ConstantConfig> queryConstantByParam(String paramCode, String paramName,
                                                     String parentParamCode, Integer paramStatus){

        List<ConstantConfig> constantConfigs = plcConstantConfigMapper.queryConstantByParam(paramCode,paramName, parentParamCode, paramStatus);
        return constantConfigs;
    }

    /**
     * 根据父参数集合查询常量配置
     * @param constantConfigs
     * @return
     */
    public List<ConstantConfig> queryConstantInParentParam(List<ConstantConfig> constantConfigs){
        List<String> stringList =
                constantConfigs.stream().map(ConstantConfig::getParamCode).collect(Collectors.toList());

        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and().andIn(ConstantConfig::getParentParamCode, stringList)
                .andEqual(ConstantConfig::getParamStatus, 1);

        List<ConstantConfig> response = plcConstantConfigMapper.findAllByCondition(condition);
        return response;
    }

    public List<ConstantConfig> findPByParamCodes(List<String> paramCodes){
        Condition<ConstantConfig> condition = new Condition<>(ConstantConfig.class);
        condition.and().andIn(ConstantConfig::getParamCode, paramCodes)
                .andEqual(ConstantConfig::getParamStatus, 1);

        return plcConstantConfigMapper.findAllByCondition(condition);
    }

    public List<QueueRuleCodeVo> queryQueueRuleCodeByRuleCodeGroup(){
        return plcConstantConfigMapper.queryQueueRuleCodeByRuleCodeGroup();
    }

    public List<ConstantConfig> findByParamCodeList(List<String> handLevels) {
        return plcConstantConfigMapper.findByParamCodeList(handLevels);
    }

    /**
     * 根据paramCode查询
     *
     * @param paramCode paramCode
     * @return List<ConstantConfig>
     */
    public List<ConstantConfig> findByParentParamCode(String paramCode) {
        return plcConstantConfigMapper.findByParentParamCode(paramCode);
    }

    /**
     * 更新
     *
     * @param constantConfig 常量
     * @return int
     */
    public int updateByPrimaryKeyHints(ConstantConfig constantConfig) {
        return plcConstantConfigMapper.updateByPrimaryKeyHints(constantConfig, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 保存
     *
     * @param constantConfig 常量
     * @return int
     */
    public int saveByHints(ConstantConfig constantConfig) {
        return plcConstantConfigMapper.saveByHints(constantConfig, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 删除常量缓存
     *
     * @param paramCode       常量Code
     * @param parentParamCode 父级常量Code
     */
    public void deleteConstantCacheByParam(String paramCode, String parentParamCode) {
        jacksonObjectRedisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            // base key
            String key = RedisCacheKey.CONSTANT_CONFIG.getCode();
            String childKey = Constants.CHILD + Constants.COLON_EN + paramCode;
            // 删除子级key
            jacksonObjectRedisTemplate.delete(key + childKey);
            // 父级存在时
            if (StringUtils.isBlank(parentParamCode)) {
                log.debug("delete constant cache suc,paramCode:{}", paramCode);
                return null;
            }
            String parentKey = Constants.PARENT + Constants.COLON_EN + parentParamCode;
            // 删除父级key
            jacksonObjectRedisTemplate.delete(key + parentKey);
            // 删除父子级key
            jacksonObjectRedisTemplate.delete(key + parentKey + childKey);
            log.debug("delete constant cache suc,paramCode:{},parentParamCode:{}", paramCode, parentParamCode);
            return null;
        });
    }

    /**
     * 删除常量缓存
     *
     * @param parentParamCode 父级常量Code
     */
    public void deleteConstantCacheByParent(String parentParamCode) {
        jacksonObjectRedisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            // 仅删除父级key
            String key = RedisCacheKey.CONSTANT_CONFIG.getCode();
            jacksonObjectRedisTemplate.delete(key + Constants.PARENT + Constants.COLON_EN + parentParamCode);
            log.debug("delete constant cache suc,parentParamCode:{}", parentParamCode);
            return null;
        });
    }

    /**
     * 常量查询-缓存，输出Map，key=paramCode,value=paramName
     *
     * @param parentParamCode 父级常量Code
     * @return Map<String, String>
     */
    public Map<String, String> queryConstantByParamCacheMap(String parentParamCode) {
        List<ConstantConfig> personnelTypeConstantList = Optional.ofNullable(this.queryConstantByParamCache(parentParamCode, null))
                .orElse(Collections.emptyList());
        return personnelTypeConstantList.stream()
                .collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName, (k1, k2) -> k1));
    }

    /**
     * 常量查询-缓存，输出Map，key=paramValue,value=paramName
     *
     * @param parentParamCode 父级常量Code
     * @return Map<String, String>
     */
    public Map<String, String> queryValueAndNameMap(String parentParamCode) {
        List<ConstantConfig> personnelTypeConstantList = Optional.ofNullable(this.queryConstantByParamCache(parentParamCode, null))
                .orElse(Collections.emptyList());
        return personnelTypeConstantList.stream()
                .collect(Collectors.toMap(ConstantConfig::getParamValue, ConstantConfig::getParamName, (k1, k2) -> k1));
    }

    /**
     * 根据ParamCode查询缓存
     *
     * @param paramCode Code
     * @return String
     */
    public String queryConstantByParamCache(String paramCode) {
        // 查询缓存
        List<ConstantConfig> constantConfigList = this.queryConstantByParamCache(null, paramCode);
        // 判空
        if (CollectionUtils.isEmpty(constantConfigList)) {
            return null;
        }
        // 存在，则返回Value值
        ConstantConfig constantConfig = constantConfigList.get(0);
        return constantConfig.getParamValue();
    }

    /**
     * 常量查询-缓存
     *
     * @param parentParamCode 父级常量Code
     * @param paramCode       常量Code
     * @return List<ConstantConfig>
     */
    public List<ConstantConfig> queryConstantByParamCache(String parentParamCode,
                                                          String paramCode) {
        // 缓存key
        String key = RedisCacheKey.CONSTANT_CONFIG.getCode();
        if (StringUtils.isNotBlank(parentParamCode)) {
            // 父级key
            String parentKey = Constants.PARENT + Constants.COLON_EN + parentParamCode;
            key += parentKey;
        }
        if (StringUtils.isNotBlank(paramCode)) {
            // 子级key
            String childKey = Constants.CHILD + Constants.COLON_EN + paramCode;
            key += childKey;
        }
        // 查缓存
        List<ConstantConfig> constantConfigList = null;
        try {
            String cacheValue = (String) jacksonObjectRedisTemplate.opsForValue().get(key);
            if (StringUtils.isNotBlank(cacheValue)) {
                constantConfigList = JsonUtil.readValue(cacheValue, new TypeReference<List<ConstantConfig>>() {
                });
            }
        } catch (Exception e) {
            log.error("get constant cache error,paramCode:{},parentParamCode:{}", paramCode, parentParamCode, e);
        }
        if (CollectionUtils.isEmpty(constantConfigList)) {
            // 查DB
            constantConfigList = plcConstantConfigMapper.queryConstantByParam(paramCode, null, parentParamCode, CommonFlag.YES.getCodeIntValue());
            if (CollectionUtils.isNotEmpty(constantConfigList)) {
                // 排序
                constantConfigList.sort(Comparator.comparing(ConstantConfig::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
                // 写入缓存
                String cacheValue = JsonUtil.writeValueAsString(constantConfigList);
                jacksonObjectRedisTemplate.opsForValue().set(key, cacheValue,
                        RedisCacheKey.CONSTANT_CONFIG.getExpire(), RedisCacheKey.CONSTANT_CONFIG.getTimeUnit());
                log.debug("set constant cache suc,paramCode:{},parentParamCode:{},cacheValue:{}", paramCode, parentParamCode, cacheValue);
            }
        }
        return constantConfigList;
    }

    /**
     * 翻译带逗号分隔的值
     *
     * @param parentParamCode 父级Code
     * @param value           值
     * @return String
     */
    public String transformExpertiseAreasDesc(String parentParamCode, String value) {
        if (StringUtils.isBlank(value)) {
            return StringUtils.EMPTY;
        }
        // 获取常量
        Map<String, String> expertiseAreasCodeAndValueMap = this.queryConstantByParamCacheMap(parentParamCode);
        // 翻译
        return this.transformExpertiseAreasDesc(expertiseAreasCodeAndValueMap, value);
    }

    /**
     * 翻译带逗号分隔的值
     *
     * @param expertiseAreasCodeAndValueMap 常量
     * @param value                         值
     * @return String
     */
    public String transformExpertiseAreasDesc(Map<String, String> expertiseAreasCodeAndValueMap, String value) {
        if (StringUtils.isBlank(value)) {
            return StringUtils.EMPTY;
        }
        // 翻译
        StringBuilder sb = new StringBuilder();
        String[] expertiseAreasArr = value.split(Constants.COMMA_EN);
        for (int i = 0; i < expertiseAreasArr.length; i++) {
            String str = expertiseAreasArr[i];
            // 翻译
            sb.append(expertiseAreasCodeAndValueMap.getOrDefault(str, str));
            // 是否还有下一个
            boolean hasNext = i < expertiseAreasArr.length - 1;
            if (hasNext) {
                // 连接
                sb.append(Constants.COMMA_EN);
            }
        }
        return sb.toString();
    }
}
