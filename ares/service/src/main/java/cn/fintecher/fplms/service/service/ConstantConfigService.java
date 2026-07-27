package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.RoleConstantRelationRepository;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/26 18:22
 * @Description:
 */
@Slf4j
@Service
public class ConstantConfigService {

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private RoleConstantRelationRepository roleConstantRelationRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 根据父类常量code 和 子常量code 查找子常量的值
     *
     * @param parenParamCode
     * @param paramCode
     * @return
     */
    public ConstantConfig findConstantConfig(String parenParamCode, String paramCode, String constant) {
        BooleanBuilder builder = new BooleanBuilder();
        QConstantConfig config = QConstantConfig.constantConfig;
        if (StringUtils.isNotBlank(parenParamCode)) {
            builder.and(config.parentParamCode.eq(parenParamCode));
        }
        builder.and(config.paramCode.eq(paramCode));
        Optional<ConstantConfig> optional = constantConfigRepository.findOne(builder);
        if (!optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, constant);
        }
        return optional.get();
    }

    /**
     * 根据父级常量代码查出子级常量值
     *
     * @param parenParamCode
     * @return
     */
    public List<String> childrenParamValue(String parenParamCode) {
        List<String> values = new ArrayList<>();
        BooleanBuilder builder = new BooleanBuilder();
        QConstantConfig config = QConstantConfig.constantConfig;
        builder.and(config.parentParamCode.eq(parenParamCode));
        builder.and(config.paramStatus.eq(1));
        List<ConstantConfig> constantConfigs = IterableUtils.toList(constantConfigRepository.findAll(builder));
        if (!constantConfigs.isEmpty()) {
            values = constantConfigs.stream().map(ConstantConfig::getParamValue).collect(Collectors.toList());
        }
        return values;
    }

    /**
     * 根据父级常量代码查出子级常量对象
     *
     * @param parenParamCode 父级代码
     * @return 子集合
     */
    public List<ConstantConfig> findByParentCode(String parenParamCode) {
        BooleanBuilder builder = new BooleanBuilder();
        QConstantConfig config = QConstantConfig.constantConfig;
        builder.and(config.parentParamCode.eq(parenParamCode));
        builder.and(config.paramStatus.eq(1));
        return IterableUtils.toList(constantConfigRepository.findAll(builder));
    }

    /**
     * 根据角色Id查询关联常量信息
     *
     * @param roleId 角色id
     * @return 关联集合
     */
    public List<RoleConstantRelation> constantRelationByRoleId(Long roleId) {
        return roleConstantRelationRepository.findByRoleIdAndIsDeleted(roleId, (byte) 0);
    }

    /**
     * 根据角色Id集合查询关联常量信息
     *
     * @param roleId 角色idList
     * @return 关联集合
     */
    public List<RoleConstantRelation> constantRelationByRoleIdList(List<Long> roleId) {
        return roleConstantRelationRepository.findByRoleIdInAndIsDeleted(roleId, (byte) 0);
    }

    /**
     * 根据角色Id和常量代码查询关联常量信息
     *
     * @param roleId        角色id
     * @param paramCodeList 常量代码
     * @return 关联集合
     */
    public List<RoleConstantRelation> constantRelationByRoleIdAndParamCode(Long roleId, List<String> paramCodeList) {
        return roleConstantRelationRepository.findByRoleIdAndIsDeletedAndParamCodeIn(roleId, (byte) 0, paramCodeList);
    }

    /**
     * 根据角色Id、是否删除、paramCodeList查询
     *
     * @param roleId        角色Id
     * @param paramCodeList paramCodeList
     * @return Set<String>
     */
    public Set<String> findParamCodeByRoleIdAndIsDeletedAndParamCodeIn(Long roleId, List<String> paramCodeList) {
        return roleConstantRelationRepository.findParamCodeByRoleIdAndIsDeletedAndParamCodeIn(roleId, (byte) 0, paramCodeList);
    }

    /**
     * 删除角色关联的配置
     */
    public void updateRelation(List<RoleConstantRelation> roleConstantRelationList) {
        roleConstantRelationRepository.saveAll(roleConstantRelationList);
    }

    /**
     * 保存角色常量关联
     */
    public void saveRoleConstantRelation(Long roleId, List<String> paramCodeList, UserModel userModel) {
        Date now = new Date();
        List<RoleConstantRelation> relationList = paramCodeList.stream().map(param -> {
            RoleConstantRelation record = new RoleConstantRelation();
            record.setRoleId(roleId);
            record.setParamCode(param);
            record.setOperatorId(userModel.getUserId());
            record.setIsDeleted((byte) 0);
            record.setCreatedAt(now);
            record.setUpdatedAt(now);
            return record;
        }).collect(Collectors.toList());
        roleConstantRelationRepository.saveAll(relationList);
    }



    public ConstantConfig findByParamCode(String paramCode){
        BooleanBuilder builder = new BooleanBuilder();
        QConstantConfig config = QConstantConfig.constantConfig;
        builder.and(config.paramCode.eq(paramCode));
        Iterable<ConstantConfig> iterable = constantConfigRepository.findAll(builder);
        List<ConstantConfig> constantConfigList = IterableUtils.toList(iterable);
        return CollectionUtils.isEmpty(constantConfigList) ? null : constantConfigList.get(0);
    }

    public Map<String, String> getAllConstantByParamCode(String roleCodeGroup) {
        String json = redisTemplate.opsForValue().get(Constants.CONSTANT_CONFIG_REDIS + roleCodeGroup);
        if (StringUtils.isNotBlank(json)) {
            Map<String, String> result = JSONObject.parseObject(json, Map.class);
            return result;
        }
        HashMap<String, String> result = new HashMap<>();
        List<ConstantConfig> roleCodes = constantConfigRepository.findByParentParamCode(roleCodeGroup);
        Map<String, String> paramCode = roleCodes.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        Iterable<ConstantConfig> constantConfigs = constantConfigRepository.findAll(QConstantConfig.constantConfig.parentParamCode.in(paramCode.keySet())
                .and(QConstantConfig.constantConfig.paramStatus.eq(1)));
        if (!IterableUtils.isEmpty(constantConfigs)) {
            List<ConstantConfig> configs = IterableUtils.toList(constantConfigs);
            configs.forEach(c -> result.put(c.getParamValue(), paramCode.get(c.getParentParamCode())));
            redisTemplate.opsForValue().set(Constants.CONSTANT_CONFIG_REDIS + roleCodeGroup, JSONObject.toJSONString(result), 30l, TimeUnit.MINUTES);
        }
        return result;
    }

    public List<ConstantConfig> queryListByParentParamCode(String parentParamCode) {
        Iterable<ConstantConfig> all = constantConfigRepository.findAll(QConstantConfig.constantConfig.parentParamCode.eq(parentParamCode).
                and(QConstantConfig.constantConfig.paramStatus.eq(1)));
        if (IterableUtils.isEmpty(all)) {
            return Lists.newArrayList();
        }
        return IterableUtils.toList(all);
    }

    /**
     * 根据父级Code+名称查询
     *
     * @param parentParamCode parentParamCode
     * @param paramName paramName
     * @return String
     */
    public String getConstantConfigFromCache(String parentParamCode, String paramName) {
        String key = Constants.CONSTANT_CONFIG_PARENT + parentParamCode;
        String paramCode = (String) redisTemplate.opsForHash().get(key, paramName);
        if (StringUtils.isBlank(paramCode)) {
            paramCode = constantConfigRepository.queryByParentParamCodeAndParamName(parentParamCode, paramName);
            if (StringUtils.isNotBlank(paramCode)) {
                redisTemplate.opsForHash().put(key, paramName, paramCode);
                redisTemplate.expire(key, 30L, TimeUnit.MINUTES);
            }
        }
        return paramCode;
    }

    /**
     * 获取闪信模板
     *
     * @param phoneCircuitPrefix 线路前缀
     * @return String 闪信模板号
     */
    public String tyrGetFlashLetterTemplateNo(String phoneCircuitPrefix) {
        // 线路前缀未输出
        if (StringUtils.isBlank(phoneCircuitPrefix)) {
            return null;
        }
        ConstantRequest request = new ConstantRequest();
        // 线路前缀
        request.setParamName(phoneCircuitPrefix);
        // 闪信模板配置Code
        request.setParentParamCode(cn.caijiajia.collectionbase.common.Constants.FLASH_SMS);
        // 请求获取常量
        List<ConstantConfigResponse> constantConfigResponseList = null;
        try {
            constantConfigResponseList = systemBasisFeignClient.queryConstantByParamCache(request);
        } catch (Exception e) {
            log.error("get constant error,req:{}", request, e);
        }
        if (CollectionUtils.isEmpty(constantConfigResponseList)) {
            // 未配置常量
            return null;
        }
        // 某个线路前缀配置处的常量，只能有一个
        if (constantConfigResponseList.size() > 1) {
            log.error("FLASH_SMSt constant size error,req:{}", request);
        }
        ConstantConfigResponse constantConfigResponse = constantConfigResponseList.get(0);
        // 常量值为闪信模板号
        return constantConfigResponse.getParamValue();
    }

    /**
     * 获取停催原因
     *
     * @param paramCode 线路前缀
     * @return String 闪信模板号
     */
    public String tryGetStopUrgingReasonParamValue(String paramCode) {
        return this.getValueByCodeAndParentCode(paramCode, ConstantsConfig.STOP_URGING_REASON);
    }

    /**
     * 获取停催原因
     *
     * @param paramCode 线路前缀
     * @return ConstantConfigResponse
     */
    public ConstantConfigResponse tryGetStopUrgingReason(String paramCode) {
        return this.getByCodeAndParentCode(paramCode, ConstantsConfig.STOP_URGING_REASON);
    }

    /**
     * 获取常量名称
     *
     * @param paramCode       常量Code
     * @param parentParamCode 父级别Code
     * @return String
     */
    public String getNameByCodeAndParentCode(String paramCode, String parentParamCode) {
        ConstantConfigResponse constantConfigResponse = this.getByCodeAndParentCode(paramCode, parentParamCode);
        if (constantConfigResponse == null) {
            return null;
        }
        // 常量值
        return constantConfigResponse.getParamName();
    }

    /**
     * 获取常量value
     *
     * @param paramCode       常量Code
     * @param parentParamCode 父级别Code
     * @return String
     */
    public String getValueByCodeAndParentCode(String paramCode, String parentParamCode) {
        ConstantConfigResponse constantConfigResponse = this.getByCodeAndParentCode(paramCode, parentParamCode);
        if (constantConfigResponse == null) {
            return null;
        }
        // 常量值
        return constantConfigResponse.getParamValue();
    }

    /**
     * 获取常量
     *
     * @param paramCode       常量Code
     * @param parentParamCode 父级别Code
     * @return ConstantConfigResponse
     */
    public ConstantConfigResponse getByCodeAndParentCode(String paramCode, String parentParamCode) {
        // 组装参数
        ConstantRequest req = new ConstantRequest();
        req.setParamCode(paramCode);
        req.setParentParamCode(parentParamCode);
        // 请求获取常量
        List<ConstantConfigResponse> constantConfigResponseList = null;
        try {
            constantConfigResponseList = systemBasisFeignClient.queryConstantByParamCache(req);
        } catch (Exception e) {
            log.error("get constant error,req:{}", req, e);
        }
        if (CollectionUtils.isEmpty(constantConfigResponseList)) {
            // 未配置常量
            return null;
        }
        // 只能有一个
        if (constantConfigResponseList.size() > 1) {
            log.warn("size error,req:{}", req);
        }
        return constantConfigResponseList.get(0);
    }
}
