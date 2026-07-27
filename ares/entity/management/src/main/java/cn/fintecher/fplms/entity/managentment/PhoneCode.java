package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.*;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

@Data
@Entity
@Table(name = "plc_phone_code")
@org.hibernate.annotations.Table(appliesTo = "plc_phone_code",comment = "电话码表")
public class PhoneCode  {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("电话码")
    @Column(columnDefinition = "varchar(100) comment '电话码'")
    private String telephoneCode;

    @ApiModelProperty("电话码释义")
    @Column(columnDefinition = "varchar(100) comment '电话码释义'")
    private String phoneCodeParaphrase;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
//    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
//    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("行动码")
    @Column(columnDefinition = "varchar(100) comment '行动码'")
    private String actionCode;

    @ApiModelProperty("行动码释义")
    @Column(columnDefinition = "varchar(100) comment '行动码释义'")
    private String actionCodeParaphrase;

    @ApiModelProperty("是否联系到人")
    @Column(columnDefinition = "varchar(100) comment '是否联系到人'")
    private State isCanContactPerson;

    @ApiModelProperty("是否联系到本人")
    @Column(columnDefinition = "varchar(50) comment '是否联系到本人'")
    private State isCanContactSelf;

    @ApiModelProperty("优先级")
    @Column(columnDefinition = "varchar(50) comment '优先级'")
    private String priority;

    @ApiModelProperty("启用状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '启用状态'")
    private CommonState enabledStatus;

    @ApiModelProperty("承诺金额与复核时间是否必填")
    @Enumerated(EnumType.STRING)
    @Column(name = "money_time_require", columnDefinition = "varchar(10) comment '承诺金额与复核时间是否必填'")
    private CommonFlag moneyTimeRequire;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("是否是ptp YES是 NO否")
    @Column(columnDefinition = "varchar(30) comment '是否是ptp YES是 NO否'")
    @Enumerated(EnumType.STRING)
    private State ptpStatus;

    @ApiModelProperty("催收方式")
    @Column(columnDefinition = "varchar(100) comment '催收方式'")
    private String collectionType;

    @ApiModelProperty("用途")
    @Column(columnDefinition = "varchar(100) comment '用途'")
    private String purpose;

    @ApiModelProperty(value = "是否可见")
    @Column(name = "visible", columnDefinition = "tinyint(1) comment '是否可见 1:可见 0:不可见'")
    private Integer visible;

}