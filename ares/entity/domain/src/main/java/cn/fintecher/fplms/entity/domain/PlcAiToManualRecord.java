package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* AI转人工流水表
* @TableName plc_ai_to_manual_record
 */
@Data
@Entity
@Table( name ="plc_ai_to_manual_record")
@org.hibernate.annotations.Table(appliesTo = "plc_ai_to_manual_record",comment = "AI转人工流水表")
public class PlcAiToManualRecord implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
    * 主键
    */
    @ApiModelProperty("主键")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 场景
    */
    @ApiModelProperty("场景")
    private String scene;
    /**
    * 上游唯一id
    */
    @ApiModelProperty("上游唯一id")
    private String bizNo;
    /**
    * 案件uid
    */
    @ApiModelProperty("案件uid")
    private String uid;
    /**
    * 规则码
    */
    @ApiModelProperty("规则码")
    private String ruleCode;
    /**
    * 案件号
    */
    @ApiModelProperty("案件号")
    private String caseNumber;
    /**
    * 案件状态
    */
    @ApiModelProperty("案件状态")
    private String allocatedStatus;
    /**
    * 经办id
    */
    @ApiModelProperty("经办id")
    private Long userId;
    /**
    * 失败原因
    */
    @ApiModelProperty("失败原因")
    private String errorMsg;
    /**
     * 拓展字段
     */
    @ApiModelProperty("拓展字段")
    private String extendInfo;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'" , updatable = false,insertable = false)
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;


}
