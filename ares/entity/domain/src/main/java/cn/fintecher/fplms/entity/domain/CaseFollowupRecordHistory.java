package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author 跟进记录表
 */
@Data
@Entity
@Table(name = "plc_case_followup_record_history")
@org.hibernate.annotations.Table(appliesTo = "plc_case_followup_record_history",comment = "跟进记录历史表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseFollowupRecordHistory {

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

    @ApiModelProperty("社会关系")
    @Column(columnDefinition = "varchar(100) comment '社会关系'")
    private String relationShip;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(200) comment '联系人姓名'")
    private String contName;

    @ApiModelProperty("联系电话")
    @Column(columnDefinition = "varchar(64) comment '联系电话'")
    private String targetPhone;

    @ApiModelProperty("电话码")
    @Column(columnDefinition = "varchar(64) comment '电话码'")
    private String phoneCode;

    @ApiModelProperty(value = "承诺金额")
    @Column(columnDefinition = "decimal(19,2) comment '承诺金额'")
    private double followAmount;

    @ApiModelProperty("下次跟进时间")
    @Column(columnDefinition = "datetime comment '下次跟进时间'")
    private Date checkTime;

    @ApiModelProperty("催记描述")
    @Column(columnDefinition = "varchar(255) comment '催记描述'")
    private String followContent;

    @ApiModelProperty("复核时间")
    @Column(columnDefinition = "datetime comment '复核时间'")
    private Date checkAt;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("操作时间")
    @Column(columnDefinition = "datetime comment '操作时间'")
    private Date operatorTime;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;

    @ApiModelProperty("0:呼出1:呼入")
    @Column(columnDefinition = "int(1) comment '0:呼出1:呼入'")
    private Integer callType;

    //新增"催记内容"
    @ApiModelProperty("催记内容")
    @Column(columnDefinition = "varchar(100) comment '催记内容'")
    private String reminderContent;

    @ApiModelProperty("进线原因代码")
    @Column(columnDefinition = "varchar(100) comment '进线原因代码'")
    private String inboundReasonId;

    @ApiModelProperty("进线原因")
    @Column(columnDefinition = "varchar(100) comment '进线原因'")
    private String inboundReason;
    @ApiModelProperty("号码来源")
    @Column(columnDefinition = "varchar(10) comment '号码来源ori_sys(原始)/phn_sys（号码平台）'")
    private String source;

    @ApiModelProperty("号码场景")
    @Column(columnDefinition = "varchar(100) comment '号码平台号码的号码场景，开放api中的sourceScene字段'")
    private String sourceScene;

    @ApiModelProperty("号码平台的主键id")
    @Column(columnDefinition = "varchar(100) comment '号码平台的主键id'")
    private String contactServiceId;


}
