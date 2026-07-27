package cn.caijiajia.collectioncore.service.systemparam;

import java.util.Collections;

import java.util.List;

/**
 * 系统实现参数取值处理器。
 * 每个处理器负责一个模板参数key，不同参数key可以有完全不同的实现方式。
 *
 * @author codex
 */
public interface SystemTypeParamValueHandler {

    /**
     * 当前处理器支持的模板参数key，对应 ai_call_template_params.param_key。
     *
     * @return 模板参数key
     */
    String getParamKey();

    /**
     * 获取系统实现参数值。
     *
     * @param context 取值上下文
     * @return 参数值
     */
    String getValue(SystemTypeParamValueContext context);

    /**
     * 当前处理器依赖的其他参数key列表。
     * 依赖的参数会优先于当前参数执行，结果写入上下文后供当前参数读取。
     * 默认无依赖。
     *
     * @return 依赖的 paramKey 列表
     */
    default List<String> getDependencies() {
        return Collections.emptyList();
    }
}
