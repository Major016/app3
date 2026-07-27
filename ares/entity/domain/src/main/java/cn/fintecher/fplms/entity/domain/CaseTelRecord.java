//package cn.fintecher.fplms.entity.domain;
//
//import cn.fintecher.fplms.common.enums.CallType;
//import cn.fintecher.fplms.common.enums.CustType;
//import cn.fintecher.fplms.common.enums.PhoneStatus;
//import cn.fintecher.fplms.common.enums.Relationship;
//import cn.fintecher.fplms.common.model.BaseEntity;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.Data;
//
//import javax.persistence.*;
//import java.math.BigDecimal;
//import java.util.Date;
//
///**
// * @Author: jian.li
// * @Description: 案件总结记录/电话记录
// * @Date 2018/9/29
// */
//@Data
//@Entity
//@Table(name = "plc_case_tel_record")
//@org.hibernate.annotations.Table(appliesTo = "plc_case_tel_record",comment = "电话记录表")
//public class CaseTelRecord extends BaseEntity {
//    private static final long serialVersionUID = -1L;
//    @ApiModelProperty(value = "案件ID")
//    @Column(columnDefinition = "bigint(20) comment '案件ID'")
//    private Long caseId;
//
//    @ApiModelProperty(value = "公司CODE")
//    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
//    private String companyCode;
//
//    @ApiModelProperty(value = "客户姓名")
//    @Column(columnDefinition = "varchar(30) comment '客户姓名'")
//    private String personalName;
//
//    @ApiModelProperty("与客户关系")
//    @Column(columnDefinition = "varchar(30) comment '与客户关系'")
//    private Relationship relationship;
//
//    @ApiModelProperty(value = "姓名")
//    @Column(columnDefinition = "varchar(30) comment '姓名'")
//    private String targetName;
//
//    @ApiModelProperty(value = "联系电话")
//    @Column(columnDefinition = "varchar(30) comment '联系电话'")
//    private String targetPhone;
//
//    @ApiModelProperty(value = "电话状态/电话码")
//    @Enumerated(EnumType.STRING)
//    @Column(columnDefinition = "varchar(30) comment '电话状态/电话码'")
//    private PhoneStatus phoneStatus;
//
//    @ApiModelProperty(value = "电话码时间")
//    @Column(columnDefinition = "datetime comment '电话码时间'")
//    private Date phoneStatusDate;
//
//    @ApiModelProperty(value = "承诺还款金额")
//    @Column(columnDefinition = "decimal(19,2) comment '承诺还款金额'")
//    private BigDecimal promiseAmt;
//
//    @ApiModelProperty("承诺还款时间")
//    @Column(columnDefinition = "datetime comment '承诺还款时间'")
//    private Date checkTime;
//
//    @ApiModelProperty(value = "行动备注")
//    @Column(columnDefinition = "varchar(300) comment '行动备注'")
//    private String remark;
//
//    @ApiModelProperty(value = "电话录音外部ID")
//    @Column(columnDefinition = "varchar(50) comment '电话录音外部ID'")
//    private String recordOutId;
//
//    @ApiModelProperty(value = "电话录音外部URL")
//    @Column(columnDefinition = "varchar(150) comment '电话录音外部URL'")
//    private String recordOutUrl;
//
//    @ApiModelProperty(value = "录音开始时间")
//    @Column(columnDefinition = "datetime comment '录音开始时间'")
//    private Date recordStartTime;
//
//    @ApiModelProperty(value = "录音结束时间")
//    @Column(columnDefinition = "datetime comment '录音结束时间'")
//    private Date recordEndTime;
//
//    @ApiModelProperty(value = "通话时长，单位：秒")
//    @Column(columnDefinition = "int(5) comment '通话时长，单位：秒'")
//    private Integer callDuration;
//
//    @ApiModelProperty(value = "呼叫类型")
//    @Enumerated(EnumType.STRING)
//    @Column(columnDefinition = "varchar(30) comment '呼叫类型'")
//    private CallType callType;
//
//    @ApiModelProperty("机构名称")
//    @Column(columnDefinition = "varchar(100) comment '机构名称'")
//    private String deptName;
//
//    @ApiModelProperty("机构Id")
//    @Column(columnDefinition = "bigint(20) comment '机构Id'")
//    private Long deptId;
//
//    @ApiModelProperty("客户类型")
//    @Column(columnDefinition = "varchar(50) comment '客户类型'")
//    @Enumerated(EnumType.STRING)
//    private CustType custType;
//
//}
