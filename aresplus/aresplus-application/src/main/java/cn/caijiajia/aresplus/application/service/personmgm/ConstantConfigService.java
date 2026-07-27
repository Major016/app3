package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.ConstantConfigConverter;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.domain.bo.config.CacheConfig;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.system.ConstantAddRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantDeleteRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.system.ConstantDeleteResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConstantConfigService {
    @Resource
    private ConstantConfigConverter constantConfigConverter;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private RedisTemplate<String, Object> jsonRedisTemplate;
    @Resource
    private Configs configs;

    /**
     * 常量分页查询-缓存
     *
     * @param req req
     * @return List<ConstantConfigResponse>
     */
    public List<ConstantConfigResponse> queryConstantByParamCache(ConstantRequest req) {
        String paramCode = req.getParamCode();
        String parentParamCode = req.getParentParamCode();
        if (StringUtils.isBlank(paramCode) && StringUtils.isBlank(parentParamCode)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量Code或父级常量Code两者必传一个！");
        }
        // 查询缓存
        List<ConstantConfig> constantConfigList = constantConfigRepository.queryConstantByParamCache(parentParamCode, paramCode);
        // 过滤数据
        this.filterOtherParam(req, constantConfigList);
        // 数据转换
        return constantConfigConverter.toConstantConfigResponse(constantConfigList);
    }

    /**
     * 获取队列和规则列表
     * @return
     */
    public List<QueueRuleCodeVo> queryALlQueueRuleCode(){
        Map<String, CacheConfig> redisCacheConfigMap = configs.getCacheConfigMap();
        CacheConfig cacheConfig = redisCacheConfigMap.get(RedisCacheKey.CONSTANT_CONFIG_QUEUE_RULE.name());
        String queueKey = cacheConfig.getKey();
        String queueMsg = (String) jsonRedisTemplate.opsForValue().get(queueKey);
        if (StringUtils.isBlank(queueMsg)) {
            //缓存中查询
            List<QueueRuleCodeVo> constantConfigs = constantConfigRepository.queryQueueRuleCodeByRuleCodeGroup();
            queueMsg = JSON.toJSONString(constantConfigs);
            jsonRedisTemplate.opsForValue().set(queueKey, queueMsg, cacheConfig.getExpire(), cacheConfig.getTimeUnit());
        }
        return JSON.parseArray(queueMsg,QueueRuleCodeVo.class);
    }

    /**
     * 根据规则码来获取队列信息
     * @param ruleCode
     * @return
     */
    public Optional<QueueRuleCodeVo> getQueueRuleCodeByRule(String ruleCode){
        if(StringUtils.isNotBlank(ruleCode)){
            return queryALlQueueRuleCode().stream().filter(queueRuleCodeVo -> ruleCode.equals(queueRuleCodeVo.getRuleCode())).findFirst();
        }
        return Optional.empty();
    }


    /**
     * 根据规则码列表来获取队列信息
     * @param ruleCodes
     * @return
     */
    public List<QueueRuleCodeVo> getQueueRuleCodeByRules(List<String> ruleCodes){

        return queryALlQueueRuleCode().stream().filter(queueRuleCodeVo -> ruleCodes.contains(queueRuleCodeVo.getRuleCode())).collect(Collectors.toList());
    }

    /**
     * 常量新增
     *
     * @param req       req
     * @param userModel userModel
     */
    public void addConstantConfig(ConstantAddRequest req, UserModel userModel) {
        String paramCode = req.getParamCode();
        String paramName = req.getParamName();
        String parentParamCode = req.getParentParamCode();
        // 校验常量代码是否存在
        boolean paramCodeExist = constantConfigRepository.countByParamCodeAndStatus(paramCode, CommonFlag.YES.getCodeIntValue()) > 0;
        if (paramCodeExist) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量代码已存在，新增失败！");
        }
        if (StringUtils.isNotBlank(parentParamCode)) {
            // 校验同一父级常量下，名称是否存在
            boolean paramNameExist = constantConfigRepository.countByParam(paramName, parentParamCode, CommonFlag.YES.getCodeIntValue()) > 0;
            if (paramNameExist) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量名称已存在，新增失败！");
            }
        }
        // 组装数据，并保存
        ConstantConfig constantConfig = constantConfigConverter.toConstantConfig(req);
        constantConfig.setParamStatus(CommonFlag.YES.getCodeIntValue());
        constantConfig.setOperatorId(userModel.getUserId());
        constantConfig.setOperatorRealName(userModel.getRealName());
        int row = constantConfigRepository.saveByHints(constantConfig);
        // 新增成功
        if (row > 0) {
            // 删除缓存
            constantConfigRepository.deleteConstantCacheByParent(parentParamCode);
        }
    }

    /**
     * 逻辑删除常量
     *
     * @param req       req
     * @param userModel userModel
     * @return ConstantDeleteResponse
     */
    public ConstantDeleteResponse deleteConstantConfig(ConstantDeleteRequest req, UserModel userModel) {
        List<Long> idList = req.getIdList();
        // 校验删除的id
        List<ConstantConfig> constantConfigList = constantConfigRepository.findAllByIdList(idList);
        // 数据是否存在
        if (idList.size() != constantConfigList.size()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量不存在，不能删除！");
        }
        List<String> errorList = new ArrayList<>();
        constantConfigList.forEach(constantConfig -> {
            String paramCode = constantConfig.getParamCode();
            long count = constantConfigRepository.countByParentParamCodeAndStatus(paramCode, CommonFlag.YES.getCodeIntValue());
            if (count > 0) {
                // 错误数据返回页面
                errorList.add(paramCode);
            } else {
                // 正常数据，则更新数据
                ConstantConfig updateConstantConfig = new ConstantConfig();
                updateConstantConfig.setId(constantConfig.getId());
                updateConstantConfig.setParamStatus(CommonFlag.NO.getCodeIntValue());
                updateConstantConfig.setOperatorId(userModel.getUserId());
                updateConstantConfig.setOperatorRealName(userModel.getRealName());
                int row = constantConfigRepository.updateByPrimaryKeyHints(updateConstantConfig);
                // 更新成功
                if (row > 0) {
                    // 删除缓存
                    String parentParamCode = constantConfig.getParentParamCode();
                    constantConfigRepository.deleteConstantCacheByParam(paramCode, parentParamCode);
                }
            }
        });
        // 组装返回
        ConstantDeleteResponse resp = new ConstantDeleteResponse();
        resp.setErrorList(errorList);
        return resp;
    }

    /**
     * 更新常量
     *
     * @param req       req
     * @param userModel userModel
     */
    public void updateConstantConfig(ConstantUpdateRequest req, UserModel userModel) {
        Long id = req.getId();
        String paramName = req.getParamName();
        // 校验常量是否存在
        ConstantConfig constantConfig = constantConfigRepository.findByPrimaryKey(id);
        if (constantConfig == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量不存在！");
        }
        String parentParamCode = constantConfig.getParentParamCode();
        if (StringUtils.isNotBlank(parentParamCode)) {
            // 校验同一父级常量下，名称是否存在
            boolean paramNameExist = constantConfigRepository.countByParam(id, paramName, parentParamCode, CommonFlag.YES.getCodeIntValue()) > 0;
            if (paramNameExist) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "常量名称已存在，修改失败！");
            }
        }
        // 组装数据，并保存
        ConstantConfig updateConstantConfig = constantConfigConverter.toConstantConfig(req);
        updateConstantConfig.setOperatorId(userModel.getUserId());
        updateConstantConfig.setOperatorRealName(userModel.getRealName());
        int row = constantConfigRepository.updateByPrimaryKeyHints(updateConstantConfig);
        // 更新成功
        if (row > 0) {
            // 删除缓存
            String paramCode = constantConfig.getParamCode();
            constantConfigRepository.deleteConstantCacheByParam(paramCode, parentParamCode);
        }
    }

    /**
     * 过滤其他搜索条件
     *
     * @param req                req
     * @param constantConfigList 常量
     */
    private void filterOtherParam(ConstantRequest req, List<ConstantConfig> constantConfigList) {
        // 常量名称
        String paramName = req.getParamName();
        if (StringUtils.isNotBlank(paramName)) {
            constantConfigList.removeIf(constantConfig -> !paramName.equals(constantConfig.getParamName()));
        }
    }
}
