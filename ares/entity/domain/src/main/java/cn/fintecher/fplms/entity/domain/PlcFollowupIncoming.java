package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/7/29 14:08
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_followup_incoming")
@org.hibernate.annotations.Table(appliesTo = "plc_followup_incoming",comment = "呼入总结表")
public class PlcFollowupIncoming {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("电话流水ID，内部业务主键")
    @Column(columnDefinition = "bigint(20) comment '电话流水ID，内部业务主键'")
    private String callId;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(200) comment '联系人姓名'")
    private String contName;

    @ApiModelProperty("联系电话")
    @Column(columnDefinition = "varchar(64) comment '联系电话'")
    private String targetPhone;

    @ApiModelProperty("电话码")
    @Column(columnDefinition = "varchar(64) comment '电话码'")
    private String phoneCode;

    @ApiModelProperty("催记描述")
    @Column(columnDefinition = "varchar(255) comment '催记描述'")
    private String followContent;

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
