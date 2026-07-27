package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/4 20:36
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_call_record_history")
@org.hibernate.annotations.Table(appliesTo = "plc_call_record_history",comment = "电话流水实体历史表")
public class PlcCallRecordHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(50) comment '通话ID'")
    private String callId;

    @ApiModelProperty(value = "亿讯uuID")
    @Column(columnDefinition = "varchar(255) comment '亿讯uuID'")
    private String callUuid;

    @ApiModelProperty(value = "亿讯通话ID")
    @Column(columnDefinition = "varchar(50) comment '亿讯通话ID'")
    private String connId;

    @ApiModelProperty(value = "客户号")
    @JoinColumn(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "客户联系人表id")
    @Column(columnDefinition = "bigint(20 comment '客户联系人表id'")
    private Long contId;

    @ApiModelProperty(value = "联系人姓名")
    @Column(columnDefinition = "varchar(50) comment '联系人姓名'")
    private String contName;

    @ApiModelProperty(value = "社会关系")
    @Column(columnDefinition = "varchar(50) comment '社会关系'")
    private String socialRelations;

    @ApiModelProperty(value = "呼叫方式 0:人工;1:AI")
    @Column(columnDefinition = "int(1) comment '呼叫方式 0:人工;1:AI'")
    private String callMode;

    @ApiModelProperty(value = "联系人电话类型")
    @Column(columnDefinition = "varchar(25) comment '联系人电话类型'")
    private String phoneType;

    @ApiModelProperty(value = "主叫号码")
    @Column(columnDefinition = "varchar(32) comment '主叫号码'")
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    @Column(columnDefinition = "varchar(32) comment '被叫号码'")
    private String dnis;

    @ApiModelProperty(value = "坐席工号")
    @Column(columnDefinition = "varchar(64) comment '坐席工号'")
    private String agentId;

    @ApiModelProperty(value = "坐席分机")
    @Column(columnDefinition = "varchar(64) comment '坐席分机'")
    private String agentExt;

    @ApiModelProperty(value = "外呼结果(0:接通 1：振铃未接 2、关机等)")
    @Column(columnDefinition = "varchar(32) comment '外呼结果(0:接通 1：振铃未接 2、关机等)'")
    private String ringingResult;

    @ApiModelProperty(value = "拨打时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "datetime comment '拨打时间YYYYMMDDHHMMSS'")
    private Date callTime;

    @ApiModelProperty(value = "应答时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "datetime comment '应答时间YYYYMMDDHHMMSS'")
    private Date answerTime;

    @ApiModelProperty(value = "结束时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "datetime comment '结束时间YYYYMMDDHHMMSS'")
    private Date endTime;

    @ApiModelProperty(value = "振铃时长-秒")
    @Column(columnDefinition = "varchar(32) comment '振铃时长-秒'")
    private String ringLength;

    @ApiModelProperty(value = "通话时长-秒")
    @Column(columnDefinition = "varchar(32) comment '通话时长-秒'")
    private String talkLength;

    @ApiModelProperty(value = "录音文件地址")
    @Column(columnDefinition = "varchar(255) comment '录音文件地址'")
    private String recordFileUrl;

    @ApiModelProperty(value = "呼叫类型 ")
    @Column(columnDefinition = "int(1) comment '呼叫类型'")
    private String callType;

    @ApiModelProperty(value = "机构ID")
    @Column(columnDefinition = "bigint(20 comment '机构ID'")
    private Long deptId;

    @ApiModelProperty(value = "机构名称")
    @Column(columnDefinition = "varchar(64) comment '机构名称'")
    private String deptName;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;

    /**
     * 线路前缀
     */
    @Column(columnDefinition = "varchar(10) default NULL comment '线路前缀'")
    private String phoneCircuitPrefix;
    /**
     * 被叫号码，不带线路前缀
     */
    @Column(columnDefinition = "varchar(20) default NULL comment '被叫号码，不带线路前缀'")
    private String phone;

    @Column(columnDefinition = "varchar(64) default NULL comment '话务供应商'")
    private String telService;
}
