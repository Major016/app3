package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * ManualDeductResultMsg
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductResultMsg {


    /**
     * uid
     */
    private String uid;


    /**
     * 流水号
     */
    private String bizSerial;


    /**
     * 消息延迟时间
     */
    private Long delayMillis;


    /**
     * 扣款日期
     */
    private Date deductDate;


    /**
     * 操作人id
     */
    private String operatorId;


    /**
     * 扣款状态
     */
    private String deductStatus;


    /**
     * 扣款金额
     */
    private BigDecimal deductAmount;

}
