package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallPushCaseInfoAddReq {

    /**
     *策略id
     */
    private String strategyCode;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * uid
     */
    private String uid;

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 号码类型
     */
    private String contactType;
    /**
     * 号码
     */
    private String phone;
    /**
     * 联系人id
     */
    private Long contId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 策略名称
     */
    private String strategyName;

    /**
     * 轮次号
     */
    private Integer roundNumber;

    /**
     * 推送时间
     */
    private Date pushTime;

    /**
     * 案件状态
     */
    private String status;

    /**
     * 排序号
     */
    private String sortNumber;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 失败原因
     */
    private String failMsg;

    private String city;

    private String activeFlag;
}
