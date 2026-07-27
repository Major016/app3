package cn.caijiajia.collectioncore.service.systemparam;

import cn.caijiajia.collectioncore.config.configuration.AiCallTemplateParamsConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统实现参数取值分发服务。
 *
 * @author codex
 */
@Service
@Slf4j
public class SystemTypeParamValueService {

    @Autowired(required = false)
    private List<SystemTypeParamValueHandler> systemTypeParamValueHandlers = Collections.emptyList();

    @Autowired
    private Configs configs;

    @Autowired
    private SystemFormulaParamValueHandler systemFormulaParamValueHandler;

    private Map<String, SystemTypeParamValueHandler> systemTypeParamHandlerMap = Maps.newHashMap();
    /**
     * 初始化系统实现参数取值处理器
     */
    @PostConstruct
    public void init() {
        if (CollectionUtils.isEmpty(systemTypeParamValueHandlers)) {
            return;
        }
        systemTypeParamHandlerMap = systemTypeParamValueHandlers.stream()
                .filter(handler -> {
                    if (Objects.isNull(handler) || StringUtils.isBlank(handler.getParamKey())) {
                        log.warn("SystemTypeParamValueHandler paramKey is blank,handler:{}", handler);
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toMap(SystemTypeParamValueHandler::getParamKey, Function.identity(), (oldHandler, newHandler) -> {
                    log.warn("Duplicate SystemTypeParamValueHandler,paramKey:{},oldHandler:{},newHandler:{}",
                            oldHandler.getParamKey(), oldHandler.getClass().getName(), newHandler.getClass().getName());
                    return oldHandler;
                }));
    }

    /**
     * 获取系统实现参数值，返回结构对齐 FetchKeyService#getValue。
     *
     * @param fetchKeys key为模板参数paramKey，value为featureKey
     * @param uid       用户uid
     * @return key为模板参数paramKey，value为取值结果
     */
    public Map<String, String> getValue(Map<String, String> fetchKeys, String uid) {
        return getValue(fetchKeys, ParamExecuteContext.builder()
                .uid(uid)
                .outParams(Collections.emptyMap())
                .build());
    }

    /**
     * 获取系统实现参数值，返回结构对齐 FetchKeyService#getValue。
     *
     * @param fetchKeys key为模板参数paramKey，value为featureKey
     * @param uid       用户uid
     * @param outParams 已取到的魔方/特征参数值
     * @return key为模板参数paramKey，value为取值结果
     */
    public Map<String, String> getValue(Map<String, String> fetchKeys, String uid, Map<String, String> outParams) {
        return getValue(fetchKeys, ParamExecuteContext.builder()
                .uid(uid)
                .outParams(outParams)
                .build());
    }

    /**
     * 获取系统实现参数值，返回结构对齐 FetchKeyService#getValue。
     *
     * @param fetchKeys key为模板参数paramKey，value为featureKey
     * @param executeContext 系统实现参数执行上下文
     * @return key为模板参数paramKey，value为取值结果
     */
    public Map<String, String> getValue(Map<String, String> fetchKeys, ParamExecuteContext executeContext) {
        Map<String, String> values = Maps.newHashMap();
        if (MapUtils.isEmpty(fetchKeys)) {
            return values;
        }
        ParamExecuteContext context = Optional.ofNullable(executeContext).orElseGet(ParamExecuteContext::new);
        Map<String, String> workingOutParams = Optional.ofNullable(context.getOutParams())
                .map(HashMap::new)
                .orElseGet(HashMap::new);
        context.setOutParams(workingOutParams);

        List<String> requestParamKeys = new ArrayList<>(fetchKeys.keySet());
        List<String> executeParamKeys;
        try {
            executeParamKeys = topologicalSort(expandDependencies(requestParamKeys));
        } catch (Exception e) {
            log.error("SystemTypeParamValueHandler dependency sort error,paramKeys:{},uid:{}",
                    requestParamKeys, context.getUid(), e);
            requestParamKeys.forEach(paramKey -> values.put(paramKey, ErrorResponseConstant.D_999));
            return values;
        }

        for (String paramKey : executeParamKeys) {
            String value = getValue(paramKey, fetchKeys.get(paramKey), context);
            workingOutParams.put(paramKey, value);
            if (fetchKeys.containsKey(paramKey)) {
                values.put(paramKey, value);
            }
        }
        return values;
    }

    /**
     * 递归展开本次取值参数的系统参数依赖。
     *
     * @param paramKeys 本次请求参数
     * @return 本次请求参数和依赖参数
     */
    private List<String> expandDependencies(List<String> paramKeys) {
        LinkedHashSet<String> expandedParamKeys = new LinkedHashSet<>();
        for (String paramKey : paramKeys) {
            collectDependencies(paramKey, expandedParamKeys, new HashSet<>());
        }
        return new ArrayList<>(expandedParamKeys);
    }

    /**
     * 深度优先收集依赖，依赖参数会先加入集合。
     *
     * @param paramKey           参数key
     * @param expandedParamKeys  已展开参数集合
     * @param visitingParamKeys  当前递归链路
     */
    private void collectDependencies(String paramKey, LinkedHashSet<String> expandedParamKeys, Set<String> visitingParamKeys) {
        if (expandedParamKeys.contains(paramKey)) {
            return;
        }
        if (!visitingParamKeys.add(paramKey)) {
            throw new IllegalStateException("Circular dependency detected,paramKey:" + paramKey);
        }

        List<String> dependencies = getDependencies(paramKey);
        if (CollectionUtils.isNotEmpty(dependencies)) {
            for (String dependency : dependencies) {
                if (StringUtils.isBlank(dependency)) {
                    continue;
                }
                collectDependencies(dependency, expandedParamKeys, visitingParamKeys);
            }
        }

        visitingParamKeys.remove(paramKey);
        expandedParamKeys.add(paramKey);
    }

    /**
     * 对系统参数做拓扑排序，保证被依赖的参数先执行。
     *
     * @param paramKeys 参数key列表
     * @return 排序后的参数key列表
     */
    private List<String> topologicalSort(List<String> paramKeys) {
        Set<String> keySet = new HashSet<>(paramKeys);
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        for (String paramKey : paramKeys) {
            graph.putIfAbsent(paramKey, new ArrayList<>());
            inDegree.putIfAbsent(paramKey, 0);

            List<String> dependencies = getDependencies(paramKey);
            if (CollectionUtils.isEmpty(dependencies)) {
                continue;
            }

            for (String dependency : dependencies) {
                if (!keySet.contains(dependency)) {
                    continue;
                }
                graph.computeIfAbsent(dependency, key -> new ArrayList<>()).add(paramKey);
                inDegree.merge(paramKey, 1, Integer::sum);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (String paramKey : paramKeys) {
            if (inDegree.getOrDefault(paramKey, 0) == 0) {
                queue.offer(paramKey);
            }
        }

        List<String> sortedParamKeys = new ArrayList<>(paramKeys.size());
        while (!queue.isEmpty()) {
            String current = queue.poll();
            sortedParamKeys.add(current);
            for (String next : graph.getOrDefault(current, Collections.emptyList())) {
                int newDegree = inDegree.merge(next, -1, Integer::sum);
                if (newDegree == 0) {
                    queue.offer(next);
                }
            }
        }

        if (sortedParamKeys.size() < paramKeys.size()) {
            throw new IllegalStateException("Circular dependency detected,paramKeys:" + paramKeys);
        }
        return sortedParamKeys;
    }


    /**
     * @param paramKey   模板参数key，对应 ai_call_template_params.param_key。
     * @param featureKey 系统实现参数的配置key，对应 ai_call_template_params.feature_key。
     * @param executeContext        执行上下文
     * @return 参数值
     */
    private String getValue(String paramKey, String featureKey, ParamExecuteContext executeContext) {
        Optional<AiCallTemplateParamsConfig.SystemParamFormulaConfig> formulaConfig = getFormulaConfig(paramKey);
        if (formulaConfig.isPresent()) {
            SystemTypeParamValueHandler formulaHandler = getFormulaHandler();
            if (Objects.isNull(formulaHandler)) {
                log.warn("SystemFormulaParamValueHandler not found,paramKey:{},featureKey:{},uid:{}",
                        paramKey, featureKey, executeContext.getUid());
                return ErrorResponseConstant.D_999;
            }
            return getValue(formulaHandler, paramKey, featureKey, executeContext);
        }

        SystemTypeParamValueHandler handler = systemTypeParamHandlerMap.get(paramKey);
        if (Objects.isNull(handler)) {
            log.warn("SystemTypeParamValueHandler not found,paramKey:{},featureKey:{},uid:{}", paramKey, featureKey, executeContext.getUid());
            return ErrorResponseConstant.D_999;
        }
        return getValue(handler, paramKey, featureKey, executeContext);
    }

    /**
     * 使用指定 handler 获取参数值。
     *
     * @param handler        参数处理器
     * @param paramKey       模板参数key，对应 ai_call_template_params.param_key
     * @param featureKey     系统实现参数的配置key，对应 ai_call_template_params.feature_key
     * @param executeContext 执行上下文
     * @return 参数值
     */
    private String getValue(SystemTypeParamValueHandler handler, String paramKey, String featureKey,
                            ParamExecuteContext executeContext) {
        try {
            SystemTypeParamValueContext context = SystemTypeParamValueContext.builder()
                    .paramKey(paramKey)
                    .featureKey(featureKey)
                    .uid(executeContext.getUid())
                    .mobile(executeContext.getMobile())
                    .tenant(executeContext.getTenant())
                    .aiCallTemplateCode(executeContext.getAiCallTemplateCode())
                    .bizSerial(executeContext.getBizSerial())
                    .aiDecision(executeContext.getAiDecision())
                    .outParams(executeContext.getOutParams())
                    .build();
            return StringUtils.defaultString(handler.getValue(context));
        } catch (Exception e) {
            log.error("SystemTypeParamValueHandler get value error,paramKey:{},featureKey:{},uid:{}", paramKey, featureKey, executeContext.getUid(), e);
            return ErrorResponseConstant.D_999;
        }
    }

    /**
     * 获取系统参数依赖。公式配置优先，专用 handler 兜底。
     *
     * @param paramKey 系统参数 key
     * @return 依赖参数 key
     */
    private List<String> getDependencies(String paramKey) {
        Optional<AiCallTemplateParamsConfig.SystemParamFormulaConfig> formulaConfig = getFormulaConfig(paramKey);
        if (formulaConfig.isPresent()) {
            return Optional.ofNullable(formulaConfig.get().getDependencies()).orElseGet(Collections::emptyList);
        }

        SystemTypeParamValueHandler handler = systemTypeParamHandlerMap.get(paramKey);
        return Optional.ofNullable(handler)
                .map(SystemTypeParamValueHandler::getDependencies)
                .orElseGet(Collections::emptyList);
    }

    /**
     * 获取通用公式 handler。
     * <p>
     * Spring 场景下该 handler 会以特殊 key 注册到 handlerMap；测试或手工构造场景下允许直接注入兜底。
     *
     * @return 通用公式 handler
     */
    private SystemTypeParamValueHandler getFormulaHandler() {
        return Optional.ofNullable(systemTypeParamHandlerMap.get(SystemFormulaParamValueHandler.PARAM_KEY))
                .orElse(systemFormulaParamValueHandler);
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
}
