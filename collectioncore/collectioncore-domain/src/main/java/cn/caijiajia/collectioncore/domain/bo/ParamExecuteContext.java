package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 参数执行上下文。
 *
 * @author codex
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParamExecuteContext {

    /**
     * 用户uid。
     */
    private String uid;

    /**
     * 手机号。
     */
    private String mobile;

    /**
     * 租户code。
     */
    private String tenant;

    /**
     * 模板code。
     */
    private String aiCallTemplateCode;


    /**
     * 唯一流水号
     */
    private String bizSerial;


    /**
     * 是否为大小脑 true 是;null or false 不是
     */
    private Boolean aiDecision;



    /**
     * 已取到的参数值。
     */
    private Map<String, String> outParams;
}
