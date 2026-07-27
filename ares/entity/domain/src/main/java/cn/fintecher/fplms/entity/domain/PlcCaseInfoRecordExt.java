package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 案件分案信息扩展表
* @TableName plc_case_info_record_extend
*/
@Data
@Entity
@Table(name = "plc_case_info_record_ext")
@org.hibernate.annotations.Table(appliesTo = "plc_case_info_record_ext", comment = "案件分案信息扩展表")
public class PlcCaseInfoRecordExt implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -1011898110L;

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
    * ptp电话码
    */
    @ApiModelProperty("ptp电话码")
    private String ptpCode;
    /**
    * ptp修改时间
    */
    @ApiModelProperty("ptp修改时间")
    private Date ptpUpdateAt;
    /**
    * 分案表id
    */
    @ApiModelProperty("分案表id")
    private Long caseInfoRecordId;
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
    /**
    * 案件备注
    */
    @ApiModelProperty("案件备注")
    private String caseRemark;

}
