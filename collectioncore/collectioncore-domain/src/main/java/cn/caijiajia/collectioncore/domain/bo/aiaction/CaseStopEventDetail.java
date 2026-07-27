package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 停催事件详情
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStopEventDetail {

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 停催开始时间
     */
    private String caseStopStartDate;

    /**
     * 停催结束时间
     */
    private String caseStopEndDate;

    /**
     * 停催的类型
     */
    private String caseStopType;

    /**
     * 停催原因
     */
    private String caseStopReason;
}
