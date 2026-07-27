package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author 电话催记总结补充记录表
 */
@Data
@Entity
@Table(name = "plc_case_followup_record_repair")
@org.hibernate.annotations.Table(appliesTo = "plc_case_followup_record_repair",comment = "电话催记总结补充记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseFollowupRecordRepair {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("电话流水ID，内部业务主键")
    @Column(columnDefinition = "varchar(64) comment '电话流水ID，内部业务主键'")
    private String callId;

    @ApiModelProperty("呼叫类型")
    @Column(columnDefinition = "int(1) comment '呼叫类型'")
    private String callType;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(350) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "拨打时间")
    @Column(columnDefinition = "datetime comment '拨打时间'")
    private Date callTime;

    @ApiModelProperty(value = "结束时间")
    @Column(columnDefinition = "datetime comment '结束时间'")
    private Date endTime;

    @ApiModelProperty(value = "电话拨打人")
    @Column(columnDefinition = "varchar(50) comment '电话拨打人'")
    private String callName;

    @ApiModelProperty("补充催记处理状态：0未处理，1已处理")
    @Column(columnDefinition = "int(1) comment '补充催记处理状态：0未处理，1已处理'")
    private Integer status;

    @ApiModelProperty("补充催记流水号")
    @Column(columnDefinition = "varchar(64) comment '补充催记流水号'")
    private String flowId;

    @ApiModelProperty(value = "补充催记时间")
    @Column(columnDefinition = "datetime comment '补充催记时间'")
    private Date repairTime;

    @ApiModelProperty("补充催记操作人id")
    @Column(columnDefinition = "bigint(20) comment '补充催记操作人id'")
    private Long repairId;

    @ApiModelProperty("补充催记操作人姓名")
    @Column(columnDefinition = "varchar(200) comment '补充催记操作人姓名'")
    private String repairName;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人id'")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(200) comment '创建人姓名'")
    private String createdName;

    @ApiModelProperty(value = "更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;

    @ApiModelProperty("更新人id")
    @Column(columnDefinition = "bigint(20) comment '更新人id'")
    private Long updatedId;

    @ApiModelProperty("更新人姓名")
    @Column(columnDefinition = "varchar(200) comment '更新人姓名'")
    private String updatedName;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(50) comment '联系人姓名'")
    private String contName;

    @ApiModelProperty("社会关系")
    @Column(columnDefinition = "varchar(100) comment '社会关系'")
    private String socialRelation;

    @ApiModelProperty("号码类型")
    @Column(columnDefinition = "varchar(100) comment '号码类型'")
    private String contactRelation;

    @ApiModelProperty("电话号码")
    @Column(columnDefinition = "varchar(120) comment '电话号码'")
    private String contValue;

    @ApiModelProperty(value = "客户联系人表id")
    @Column(columnDefinition = "bigint(20 comment '客户联系人表id'")
    private Long contId;

}
