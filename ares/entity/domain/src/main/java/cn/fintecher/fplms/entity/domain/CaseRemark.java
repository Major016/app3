package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 *  @author
 */
@Data
@Entity
@Table(name = "plc_case_remark")
@org.hibernate.annotations.Table(appliesTo = "plc_case_remark",comment = "案件批注表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseRemark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("客户号")
    @JoinColumn(name = "case_number", columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "备注内容")
    @Column(columnDefinition = "varchar(500) comment '备注内容'")
    private String contents;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
