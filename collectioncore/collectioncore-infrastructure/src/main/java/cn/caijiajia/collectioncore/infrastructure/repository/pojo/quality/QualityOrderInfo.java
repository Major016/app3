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
@Table(name="quality_order_info")
public class QualityOrderInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String planBizSerial;

    private String actionSerial;

    private String taskId;

    private String externalBizSerial;

    private String qualityOrderNo;

    private String qualityItemCode;

    private String bpmProcessKey;

    private String bizSceneCode;

    private String liableStaffId;

    private String liableStaffName;

    private String unionPageCode;

    private String unionPagePkValue;

    private String bpmOrderNo;

    private String qualityOrderStatus;

    private String bpmIllegalResult;

    private String remark;

    private Date createdAt;

    private Date updatedAt;

    private String createdBy;

    private String updatedBy;

    private String tenant;

}