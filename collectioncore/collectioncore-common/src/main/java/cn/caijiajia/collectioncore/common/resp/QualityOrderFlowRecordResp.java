package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wdy
 * @date 2022-03-02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityOrderFlowRecordResp{

    private Long id;

    private String qualityOrderNo;

    private String bpmOrderNo;

    private String bpmInstanceNo;

    private String bpmProcessName;

    private String bpmStaffIds;

    private String bpmStaffNames;

    private String bpmApproveStatus;

    private String qualityDetailUrl;

    private Date createdAt;

    private Date updatedAt;

    private String createdBy;

    private String updatedBy;
}
