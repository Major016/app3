package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 案件分案信息待处理表
* @TableName plc_record_extend_pending
*/
@Data
@Entity
@Table(name = "plc_record_extend_pending")
@org.hibernate.annotations.Table(appliesTo = "plc_record_extend_pending", comment = "案件分案信息待处理表")
public class PlcRecordExtendPending implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -1087661210L;

    /**
    * 主键id
    */
    @ApiModelProperty("主键id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 客户号
    */
    @ApiModelProperty("客户号")
    private String caseNumber;
    /**
    * 类型:PTP 电话码
    */
    @ApiModelProperty("类型:PTP 电话码")
    private String type;
    /**
    * 待处理信息参数
    */
    @ApiModelProperty("待处理信息参数")
    private String caseParam;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'",updatable = false,insertable = false)
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '修改时间'",updatable = false,insertable = false)
    private Date updatedAt;



}
