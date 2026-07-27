package cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="quality_order_flow_record")
public class QualityOrderFlowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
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