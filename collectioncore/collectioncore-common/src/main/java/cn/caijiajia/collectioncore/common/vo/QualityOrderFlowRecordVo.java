package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-02-28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityOrderFlowRecordVo {

    private String bpmOrderNo;

    private String bpmApproveStatus;

    private String bpmStaffNames;

    private String qualityOrderStatus;

    private String bpmIllegalResult;
}
