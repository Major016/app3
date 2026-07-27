package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 *案件信息扩展表
 *
 */
@Data
@Entity
@Table(name = "plc_case_info_extend")
@org.hibernate.annotations.Table(appliesTo = "plc_case_info_extend",comment = "案件信息扩展表")
public class PlcCaseInfoExtend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "ptp电话码")
    @Column(columnDefinition = "varchar(64) comment 'ptp电话码'")
    private String ptpCode;

    @ApiModelProperty(value = "ptp修改时间")
    @Column(columnDefinition = "datetime comment 'ptp修改时间'")
    private Date ptpUpdateAt;

    @ApiModelProperty(value = "分案表id")
    @Column(columnDefinition = "bigint(20) comment '分案表id'")
    private Long caseInfoRecordId;


    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'",updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'",updatable = false,insertable = false)
    private Date updatedAt;


}
