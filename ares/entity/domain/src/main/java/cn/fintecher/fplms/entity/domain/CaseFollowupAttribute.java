package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_case_followup_attribute")
@org.hibernate.annotations.Table(appliesTo = "plc_case_followup_attribute",comment = "电话催记记录案件属性拓展关联表")
public class CaseFollowupAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键'")
    private long id;

    @ApiModelProperty("电话流水表plc_case_followup_record业务主键")
    @Column(columnDefinition = "bigint(20) comment '电话流水表plc_case_followup_record业务主键'")
    private Long followupId;

    @ApiModelProperty("case_number")
    @Column(columnDefinition = "varchar(64) comment 'case_number'")
    private String caseNumber;

    @ApiModelProperty("属性编码")
    @Column(columnDefinition = "varchar(64) comment '属性编码'")
    private String attributeCode;

    @ApiModelProperty("属性值")
    @Column(columnDefinition = "datetime comment '属性值'")
    private String attributeValue;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "int(11) comment '创建人id'")
    private Integer operatorId;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;
}
