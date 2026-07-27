package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CaseStopMsg
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStopMsg {


    /**
     * 案件号（真实的停催消息只有这个）
     */
    private String caseNumber;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 停催类型
     */
    private String stopType;

    /**
     * 停催原因
     */
    private String stopReason;

    /**
     * 停催开始时间
     */
    private String stopStart;

    /**
     * 停催结束时间
     */
    private String stopEnd;
}
