package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 策略扣款
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeductStrategyMsg implements Serializable {
    private static final long serialVersionUID = 916885261733040817L;
    /**
     * 流水号
     */
    private String deductNo;
    /**
     * 操作经办
     */
    private String operatorUserName;
    /**
     * 操作时间
     */
    private String operatorTime;
    /**
     * uid
     */
    private String uid;
    /**
     * 扣款类型
     */
    private Integer deductType;
}
