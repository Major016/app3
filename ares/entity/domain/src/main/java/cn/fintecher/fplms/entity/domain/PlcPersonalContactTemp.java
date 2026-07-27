package cn.fintecher.fplms.entity.domain;


import cn.fintecher.fplms.common.enums.PhoneRank;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description
 * @Author liang
 * @Date 2020-12-15 16:07:57
 */
@Data
@Entity
@Table(name = "plc_personal_contact_temp")
@org.hibernate.annotations.Table(appliesTo = "plc_personal_contact_temp", comment = "联系人中间表")
public class PlcPersonalContactTemp implements Serializable {

    private static final long serialVersionUID = 2880094526258258608L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("批次号")
    @Column(columnDefinition = "varchar(40) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("客户编号")
    @Column(columnDefinition = "varchar(40) comment '客户编号'")
    private String personalNo;

    @ApiModelProperty("联系人类型:本人SELF 父母 PARENT;配偶 SPOUSE;子女 CHILDREN;其他联系人 KINSMAN;同学 CLASSMATE;同事 COLLEAGUE;朋友 FRIEND")
    @Column(columnDefinition = "varchar(25) comment '联系人类型:本人SELF 父母 PARENT;配偶 SPOUSE;子女 CHILDREN;其他联系人 KINSMAN;同学 CLASSMATE;同事 COLLEAGUE;朋友 FRIEND'")
    private String contType;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(100) comment '联系人姓名'")
    private String contName;

    @ApiModelProperty("联系人手机")
    @Column(columnDefinition = "varchar(25) comment '联系人手机'")
    private String phone;

    @ApiModelProperty("工作单位")
    @Column(columnDefinition = "varchar(100) comment '工作单位'")
    private String companyName;

    @ApiModelProperty("单位电话")
    @Column(columnDefinition = "varchar(25) comment '单位电话'")
    private String companyPhone;

    @ApiModelProperty("居住地址")
    @Column(columnDefinition = "varchar(255) comment '居住地址'")
    private String contAddress;

    @ApiModelProperty("固定电话")
    @Column(columnDefinition = "varchar(25) comment '固定电话'")
    private String fixedPhone;

    @ApiModelProperty("职务")
    @Column(columnDefinition = "varchar(25) comment '职务'")
    private String post;

    @ApiModelProperty("地址类型:家庭地址HOME;工作地址WORK;户籍地址REGIST 法人LEGAL 经营地MANAGE  送达函SEND")
    @Column(columnDefinition = "varchar(25) comment '地址类型:家庭地址HOME;工作地址WORK;户籍地址REGIST 法人LEGAL 经营地MANAGE  送达函SEND'")
    private String addressType;

    @ApiModelProperty("省份")
    @Column(columnDefinition = "varchar(25) comment '省份'")
    private String province;

    @ApiModelProperty("城市")
    @Column(columnDefinition = "varchar(25) comment '城市'")
    private String city;

    @ApiModelProperty("邮编")
    @Column(columnDefinition = "varchar(25) comment '邮编'")
    private String postcode;

    @ApiModelProperty("全地址")
    @Column(columnDefinition = "varchar(255) comment '全地址'")
    private String fullAddress;

    @ApiModelProperty("地址最后维护时间")
    @Column(columnDefinition = "datetime comment '地址最后维护时间'")
    private Date updateTime;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @ApiModelProperty(value = "联系人电话等级")
    @Column(columnDefinition = "varchar(25) comment '联系人电话等级'")
    @Enumerated(EnumType.STRING)
    private PhoneRank phoneRank;

    @Override
    public String toString() {
        return "{" +
                "id='" + id + '\'' +
                "batchNo='" + batchNo + '\'' +
                "personalNo='" + personalNo + '\'' +
                "contType='" + contType + '\'' +
                "contName='" + contName + '\'' +
                "phone='" + phone + '\'' +
                "companyName='" + companyName + '\'' +
                "companyPhone='" + companyPhone + '\'' +
                "contAddress='" + contAddress + '\'' +
                "fixedPhone='" + fixedPhone + '\'' +
                "post='" + post + '\'' +
                "addressType='" + addressType + '\'' +
                "province='" + province + '\'' +
                "city='" + city + '\'' +
                "postcode='" + postcode + '\'' +
                "fullAddress='" + fullAddress + '\'' +
                "updateTime='" + updateTime + '\'' +
                '}';
    }

}
