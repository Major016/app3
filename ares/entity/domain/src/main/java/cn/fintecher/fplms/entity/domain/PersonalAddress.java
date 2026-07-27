package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.UUID;

/**
 * @Author: SunHao
 * @Description: 客户地址信息
 * @Date 2018/9/11
 */

@Data
@Entity
@Table(name = "plc_personal_address")
@org.hibernate.annotations.Table(appliesTo = "plc_personal_address", comment = "客户地址信息表")
public class PersonalAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("客户信息id")
    @Column(name = "personal_id", columnDefinition = "bigint(20) comment '客户信息id'")
    private Long personalId;

    @ApiModelProperty("个人编号或企业编号")
    @Column(columnDefinition = "varchar(40) comment '个人编号或企业编号'")
    private String personalNo;

    @Column(columnDefinition = "varchar(50) COMMENT '地址状态'")
    @ApiModelProperty(value = "地址状态")
    @Enumerated(EnumType.STRING)
    private AddressStatus addressStatus;

    @Column(columnDefinition = "varchar(100) COMMENT '联系人姓名'")
    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ExcelAnno(cellName = "关系", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(columnDefinition = "varchar(20) comment '关系'")
    @ApiModelProperty(value = "关系")
    @Enumerated(EnumType.STRING)
    private Relationship relation;

    @ApiModelProperty("全地址")
    @Column(columnDefinition = "varchar(255) comment '全地址'")
    private String fullAddress;

    @Column(columnDefinition = "varchar(50) COMMENT '地址类型'")
    @ApiModelProperty(value = "地址类型")
    @Enumerated(EnumType.STRING)
    private AddressType addressType;

    @ApiModelProperty("工作单位")
    @Column(columnDefinition = "varchar(100) comment '工作单位'")
    private String companyName;

    @ApiModelProperty("数据来源")
    @Column(columnDefinition = "varchar(10) comment '数据来源'")
    @Enumerated(EnumType.STRING)
    private DataSource dataSource;

    @ApiModelProperty("地址最后维护时间")
    @Column(columnDefinition = "datetime comment '地址最后维护时间'")
    private Date updateTime;

    @Column(columnDefinition = "varchar(32) COMMENT '省份'")
    @ApiModelProperty(value = "省份")
    private String province;

    @Column(columnDefinition = "varchar(32) COMMENT '城市'")
    @ApiModelProperty(value = "城市")
    private String city;

    @Column(columnDefinition = "varchar(10) COMMENT '邮编'")
    @ApiModelProperty(value = "邮编")
    private String postcode;

    @Column(columnDefinition = "varchar(20) COMMENT '地区'")
    @ApiModelProperty(value = "地区")
    private String areaId;

    @Column(columnDefinition = "varchar(50) COMMENT '外访标识'")
    @ApiModelProperty(value = "外访标识 通过审核标识来判断")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @Column(columnDefinition = "varchar(50) COMMENT '停催信函标记'")
    @ApiModelProperty(value = "停催信函标记")
    @Enumerated(EnumType.STRING)
    private CommonFlag pauseLetter;

    @Column(columnDefinition = "datetime COMMENT '停催信函时间'")
    @ApiModelProperty(value = "停催信函时间")
    private Date pauseLetterDate;

    @Column(columnDefinition = "datetime COMMENT '停催信函到期时间'")
    @ApiModelProperty(value = "停催信函到期时间")
    private Date pauseLetterDueDate;

    @Column(columnDefinition = "varchar(4) COMMENT '公司code'")
    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("操作时间")
    @Column(columnDefinition = "datetime comment '操作时间'", name = "created_at")
    private Date createTime;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(100) COMMENT '操作人姓名'", name = "created_by")
    private String operatorRealName;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @Column(columnDefinition = "varchar(64) comment '催记同步标志'")
    private String syncFlag;

    @Override
    public String toString() {
        return "PersonalAddress{" +
                "id=" + id +
                ", personalId=" + personalId +
                ", personalNo='" + personalNo + '\'' +
                ", addressStatus=" + addressStatus +
                ", contName='" + contName + '\'' +
                ", relation=" + relation +
                ", fullAddress='" + fullAddress + '\'' +
                ", addressType=" + addressType +
                ", companyName='" + companyName + '\'' +
                ", dataSource=" + dataSource +
                ", updateTime=" + updateTime +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", postcode='" + postcode + '\'' +
                ", areaId='" + areaId + '\'' +
                ", applyStatus=" + applyStatus +
                ", pauseLetter=" + pauseLetter +
                ", pauseLetterDate=" + pauseLetterDate +
                ", pauseLetterDueDate=" + pauseLetterDueDate +
                ", companyCode='" + companyCode + '\'' +
                ", createTime=" + createTime +
                ", operatorId=" + operatorId +
                ", operatorRealName='" + operatorRealName + '\'' +
                ", timeCreated=" + timeCreated +
                ", timeModified=" + timeModified +
                ", syncFlag='" + syncFlag + '\'' +
                '}';
    }
}
