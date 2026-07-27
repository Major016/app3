package cn.caijiajia.collectioncore.service.systemparam;

import cn.caijiajia.collectioncore.config.configuration.AiCallTemplateParamsConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.collectioncore.util.SystemParamCalculateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 配置公式系统参数通用处理器。
 * <p>
 * 本 handler 使用固定特殊 key 注册到系统参数 handler 集合中，实际执行时根据
 * {@link SystemTypeParamValueContext#getParamKey()} 读取对应公式配置。
 *
 * @author codex
 */
@Service
@Slf4j
public class SystemFormulaParamValueHandler implements SystemTypeParamValueHandler {

    public static final String PARAM_KEY = "__system_formula__";

    public static final String ACTION_PARAMS_ENV_KEY = "aiActionParams";

    @Autowired
    private Configs configs;

    @Autowired
    private ActionExecuteRepository actionExecuteRepository;

    @Override
    public String getParamKey() {
        return PARAM_KEY;
    }

    @Override
    public String getValue(SystemTypeParamValueContext context) {
        String paramKey = Optional.ofNullable(context)
                .map(SystemTypeParamValueContext::getParamKey)
                .orElse(null);
        Optional<AiCallTemplateParamsConfig.SystemParamFormulaConfig> formulaConfig = getFormulaConfig(paramKey);
        if (!formulaConfig.isPresent()) {
            log.warn("SystemFormulaParamValueHandler formula config not found,paramKey:{}", paramKey);
            return ErrorResponseConstant.D_999;
        }

        AiCallTemplateParamsConfig.SystemParamFormulaConfig config = formulaConfig.get();
        if (shouldValidateSourceDependencies(config) && hasInvalidSourceDependency(config, context)) {
            return ErrorResponseConstant.D_999;
        }

        String expression = config.getFormula();
        return StringUtils.defaultIfBlank(SystemParamCalculateUtil.executeExpression(
                expression, buildExpressionEnv(config, context), paramKey, config.getResultScale()), ErrorResponseConstant.D_999);
    }

    /**
     * 获取公式配置。
     *
     * @param paramKey 系统参数 key
     * @return 公式配置
     */
    private Optional<AiCallTemplateParamsConfig.SystemParamFormulaConfig> getFormulaConfig(String paramKey) {
        return Optional.ofNullable(configs)
                .map(Configs::getAiCallTemplateParamsConfig)
                .map(AiCallTemplateParamsConfig::getSystemParamFormulaMap)
                .map(formulaMap -> formulaMap.get(paramKey));
    }

    /**
     * 只把公式声明的依赖变量放入计算环境。
     *
     * @param formulaConfig 公式配置
     * @param context       系统参数执行上下文
     * @return 公式变量 map
     */
    private Map<String, String> buildExpressionOutParams(AiCallTemplateParamsConfig.SystemParamFormulaConfig formulaConfig,
                                                         SystemTypeParamValueContext context) {
        Map<String, String> outParams = Optional.ofNullable(context)
                .map(SystemTypeParamValueContext::getOutParams)
                .orElseGet(Collections::emptyMap);
        LinkedHashSet<String> dependencyKeys = new LinkedHashSet<>();
        dependencyKeys.addAll(Optional.ofNullable(formulaConfig.getDependencies()).orElseGet(Collections::emptyList));
        dependencyKeys.addAll(Optional.ofNullable(formulaConfig.getSourceDependencies()).orElseGet(Collections::emptyList));
        if (dependencyKeys.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, String> expressionOutParams = Maps.newLinkedHashMap();
        for (String dependencyKey : dependencyKeys) {
            if (StringUtils.isBlank(dependencyKey)) {
                continue;
            }
            expressionOutParams.put(dependencyKey, outParams.get(dependencyKey));
        }
        return expressionOutParams;
    }

    /**
     * 构建 Aviator 表达式执行环境。
     *
     * @param formulaConfig 公式配置
     * @param context       系统参数执行上下文
     * @return 表达式执行环境
     */
    private Map<String, Object> buildExpressionEnv(AiCallTemplateParamsConfig.SystemParamFormulaConfig formulaConfig,
                                                   SystemTypeParamValueContext context) {
        Map<String, Object> env = Maps.newHashMap();
        buildExpressionOutParams(formulaConfig, context)
                .forEach((paramKey, value) -> env.put(paramKey, convertParamValue(value)));
        // 公式未使用 AI 动作参数时不查询 action_execute_record。
        if (!shouldBuildAiActionExpressionEnv(formulaConfig, context)) {
            return env;
        }
        // AI 动作参数只补充不存在的变量，避免覆盖已声明的 outParams。
        buildAiActionExpressionEnv(context).forEach(env::putIfAbsent);
        return env;
    }

    /**
     * 转换 Aviator 变量值。
     *
     * @param value 原始参数值
     * @return Aviator 环境变量值
     */
    private Object convertParamValue(String value) {
        if (StringUtils.isBlank(value) || ErrorResponseConstant.D_999.equals(value)) {
            return null;
        }
        return SystemParamCalculateUtil.parseNumber(value)
                .<Object>map(number -> number)
                .orElse(value);
    }

    /**
     * 是否需要构建 AI 决策动作参数上下文。
     *
     * @param formulaConfig 公式配置
     * @param context       系统参数执行上下文
     * @return true 表示需要构建
     */
    private boolean shouldBuildAiActionExpressionEnv(AiCallTemplateParamsConfig.SystemParamFormulaConfig formulaConfig,
                                                     SystemTypeParamValueContext context) {
        return Objects.nonNull(context)
                && Boolean.TRUE.equals(context.getAiDecision())
                && StringUtils.isNotBlank(context.getBizSerial())
                && StringUtils.contains(formulaConfig.getFormula(), ACTION_PARAMS_ENV_KEY);
    }

    /**
     * 构建 AI 决策动作参数上下文。
     * <p>
     * 大小脑外呼场景会把 action_execute_record.params_json 解析后注入为 aiActionParams，
     * 公式可通过 aiActionParams.xxx 读取 JSON 字段。
     *
     * @param context 系统参数执行上下文
     * @return AI 决策动作参数上下文
     */
    private Map<String, Object> buildAiActionExpressionEnv(SystemTypeParamValueContext context) {
        Map<String, Object> aiActionExpressionEnv = Maps.newHashMap();
        JSONObject actionParams = queryActionParams(context.getBizSerial());
        if (Objects.nonNull(actionParams)) {
            putJsonEnv(aiActionExpressionEnv, ACTION_PARAMS_ENV_KEY, actionParams);
        }
        return aiActionExpressionEnv;
    }

    /**
     * 查询并解析大小脑动作参数。
     *
     * @param bizSerial 业务流水号
     * @return 动作参数 JSON
     */
    private JSONObject queryActionParams(String bizSerial) {
        try {
            ActionExecuteRecord actionExecuteRecord = actionExecuteRepository.queryByBizSerial(bizSerial);
            if (Objects.isNull(actionExecuteRecord) || StringUtils.isBlank(actionExecuteRecord.getParamsJson())) {
                log.warn("SystemFormulaParamValueHandler action params not found,bizSerial:{}", bizSerial);
                return null;
            }
            return JSON.parseObject(actionExecuteRecord.getParamsJson());
        } catch (Exception e) {
            log.warn("SystemFormulaParamValueHandler query action params error,bizSerial:{}", bizSerial, e);
            return null;
        }
    }

    /**
     * 将 JSON 对象同时按根对象和路径变量注入表达式环境。
     *
     * @param env    表达式环境
     * @param prefix 变量路径
     * @param value  JSON 节点值
     */
    private void putJsonEnv(Map<String, Object> env, String prefix, Object value) {
        if (StringUtils.isBlank(prefix) || Objects.isNull(value)) {
            return;
        }
        env.put(prefix, value);
        if (value instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) value;
            for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                if (StringUtils.isBlank(entry.getKey())) {
                    continue;
                }
                putJsonEnv(env, prefix + "." + entry.getKey(), entry.getValue());
            }
            return;
        }
        if (value instanceof JSONArray) {
            JSONArray jsonArray = (JSONArray) value;
            for (int i = 0; i < jsonArray.size(); i++) {
                putJsonEnv(env, prefix + "[" + i + "]", jsonArray.get(i));
            }
        }
    }

    /**
     * 是否需要在执行公式前校验原始依赖。
     *
     * @param formulaConfig 公式配置
     * @return true 表示执行前校验
     */
    private boolean shouldValidateSourceDependencies(AiCallTemplateParamsConfig.SystemParamFormulaConfig formulaConfig) {
        return !Boolean.FALSE.equals(formulaConfig.getValidateSourceDependencies());
    }

    /**
     * 判断公式原始依赖是否存在不可用值。
     *
     * @param formulaConfig 公式配置
     * @param context       系统参数执行上下文
     * @return true 表示存在不可用原始依赖
     */
    private boolean hasInvalidSourceDependency(AiCallTemplateParamsConfig.SystemParamFormulaConfig formulaConfig,
                                               SystemTypeParamValueContext context) {
        List<String> sourceDependencies = Optional.ofNullable(formulaConfig.getSourceDependencies())
                .orElseGet(Collections::emptyList);
        if (CollectionUtils.isEmpty(sourceDependencies)) {
            return false;
        }
        Map<String, String> outParams = Optional.ofNullable(context)
                .map(SystemTypeParamValueContext::getOutParams)
                .orElseGet(Collections::emptyMap);
        return sourceDependencies.stream()
                .filter(StringUtils::isNotBlank)
                .anyMatch(paramKey -> !SystemParamCalculateUtil.isValidSourceValue(outParams.get(paramKey)));
    }
}
