package cn.caijiajia.themis.dto.bo.mediate;

import lombok.Data;
import lombok.Getter;

import java.io.Serializable;

/**
 * 调解结案策略输出
 *
 * @author shijianpeng
 */
@Data
public class MedResolvedStrategyBo implements Serializable {
    private static final long serialVersionUID = -2564044226061244551L;
    /**
     * 执行是否成功
     */
    private Boolean isSuccess;
    /**
     * 结案状态
     */
    private String resolvedResult;
    /**
     * 结案说明
     */
    private String resolvedMsg;
    /**
     * 失败原因
     */
    private String failReason;
}