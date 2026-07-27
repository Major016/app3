package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**  分案结果明细
 * @Author: chenyuhu
 * @Date: 2021/6/15 17:02
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_allot_result_detail")
@org.hibernate.annotations.Table(appliesTo = "plc_allot_result_detail",comment = "分配结果明细")
public class AllotResultDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("客户号")
    @Column(name = "case_number", columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "规则码code")
    @Column(columnDefinition = "varchar(50) comment '规则码code'")
    private String ruleCode;

    @ApiModelProperty("所属机构ID")
    @Column(columnDefinition = "bigint(20) comment '所属机构Id'")
    private Long deptId;

    @ApiModelProperty("所属机构编码")
    @Column(columnDefinition = "varchar(100) comment '所属机构编码'")
    private String deptCode;

    @ApiModelProperty("所属机构名称")
    @Column(columnDefinition = "varchar(200) comment '机构名称'")
    private String deptName;

    @ApiModelProperty("普通催收员ID")
    @Column(columnDefinition = "bigint(20) comment '普通催收员ID'")
    private Long currentCollectorId;

    @ApiModelProperty("催收员代号（经办代号）")
    @Column(columnDefinition = "varchar(50) comment '经办代号'")
    private String currentCollectorCode;

    @ApiModelProperty("普通催收员")
    @Column(columnDefinition = "varchar(100) comment '普通催收员真实姓名'")
    private String currentCollectorRealName;

    @Column(columnDefinition = "varchar(50) comment '催收类型'")
    @ApiModelProperty("催收类型")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty(value = "留案到期日期（指定锁定时间）")
    @Column(columnDefinition = "datetime comment '（指定锁定时间）'")
    private Date leaveDueDate;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
