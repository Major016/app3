package cn.caijiajia.textengine.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 知识库相关配置
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KbcoreConfig {


    /**
     * 意图查询限制
     */
    private Integer searchIntentLimit = 3;

    /**
     * 意图机器人查询话术，业务类型映射关系
     * 业务类型_外呼对象
     * 业务类型(s1,s2)_外呼对象(BR,SF)
     */
    private Map<String, String> intentBusinessTypeMap = Map.of("S1_BR", "DHS1BR");


    /**
     * 知识库场景映射关系
     */
    private Map<String, String> tenantMap = Map.of("DH", "postLoan",
            "DX", "electricPin",
            "KF", "service",
            "RS", "manualAudit");

}
