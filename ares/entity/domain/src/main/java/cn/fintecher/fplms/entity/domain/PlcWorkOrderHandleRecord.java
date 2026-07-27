package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.WorkOrderHandleType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Author: gufeng
 * @Description: 工单
 * @Date 2022/03/01
 */
@Entity
@Table(name = "plc_work_order_handle_record")
@org.hibernate.annotations.Table(appliesTo = "plc_work_order_handle_record",comment = "客服工单表")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlcWorkOrderHandleRecord implements Serializable {

    private static final long serialVersionUID = -3536230182688543368L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "申请号")
    private String applyNo;

    @ApiModelProperty("工单编号")
    private String bpmNo;

    @ApiModelProperty("处理人id")
    private Long operatorId;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("处理人id")
    private Long updatedBy;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("处理类型")
    @Enumerated(EnumType.STRING)
    private WorkOrderHandleType handleType;

    @ApiModelProperty("处理意见")
    private String handleResult;

    @ApiModelProperty("处理结果")
    private String contactResult;

    @ApiModelProperty("沟通号码")
    private String contactMobile;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("电话流水id")
    private String callId;

    @ApiModelProperty("催办人姓名")
    private String urgeName;

}
