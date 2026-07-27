package cn.caijiajia.collectioncore.service.systemparam;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 系统实现参数取值上下文。
 *
 * @author codex
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemTypeParamValueContext {

    /**
     * 模板参数key，对应 ai_call_template_params.param_key。
     */
    private String paramKey;

    /**
     * 系统实现参数的配置key，对应 ai_call_template_params.feature_key。
     * 如果是计算类这里就是公式
     */
    private String featureKey;

    /**
     * 用户uid。
     */
    private String uid;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 模板code
     */
    private String aiCallTemplateCode;

    /**
     * 租户code
     */
    private String tenant;



    /**
     * 唯一流水号
     */
    private String bizSerial;


    /**
     * 是否为大小脑 true 是;null or false 不是
     */
    private Boolean aiDecision;



    /**
     * 依赖的特征参数或者魔方参数
     */
    private Map<String,String> outParams;
}
