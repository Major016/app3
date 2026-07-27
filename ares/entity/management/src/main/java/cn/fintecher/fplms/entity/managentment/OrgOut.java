package cn.fintecher.fplms.entity.managentment;


import cn.fintecher.fplms.common.model.OrgOutEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;
/**
 * @Author: maguoqiang
 * @Date: 2020-12-01 10:12
 * @Description: 外包机构
 */
@Data
@Entity
@Table(name = "plc_org_out")
@org.hibernate.annotations.Table(appliesTo = "plc_org_out",comment = "外包机构表")
public class OrgOut extends OrgOutEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("外包机构名称")
    @Column(columnDefinition = "varchar(32) comment '外包机构名称'")
    private String outOrgName;

    @ApiModelProperty("外包机构类型1：外包催收 2：外包诉讼")
    @Column(columnDefinition = "int(11) comment '外包机构类型1：外包催收 2：外包诉讼'")
    private int outOrgType;

    @ApiModelProperty("工商登记码")
    @Column(columnDefinition = "varchar(128) comment '工商登记码'")
    private String registrationCode;

    @ApiModelProperty("分案代码")
    @Column(columnDefinition = "varchar(128) comment '分案代码'")
    private String divisionCode;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(32) comment '联系人姓名'")
    private String contactsName;

    @ApiModelProperty("联系人手机号")
    @Column(columnDefinition = "varchar(32) comment '联系人手机号'")
    private String contactsPhone;

    @ApiModelProperty("联系人地址")
    @Column(columnDefinition = "varchar(128) comment '联系人地址'")
    private String contactsArea;

    @ApiModelProperty("联系人邮箱")
    @Column(columnDefinition = "varchar(32) comment '联系人邮箱'")
    private String contactsEmail;

    @ApiModelProperty("机构管理员")
    @Column(columnDefinition = "varchar(32) comment '机构管理员'")
    private String orgAdmin;

    @ApiModelProperty("签约日期")
    @Column(columnDefinition = "datetime comment '签约日期'")
    private Date signTime;

    @ApiModelProperty("催收区域")
    @Column(columnDefinition = "varchar(2000) comment '催收区域'")
    private String collectionArea;

    @ApiModelProperty("分案状态 0:开启  1：关闭")
    @Column(columnDefinition = "smallint(2) comment '分案状态 0:开启  1：关闭'")
    private Integer divisionStatus;

    @ApiModelProperty("备注")
    @Column(columnDefinition = "varchar(500) comment '备注'")
    private String remark;

    @ApiModelProperty("状态0：启用 1：停用")
    @Column(columnDefinition = "smallint(2) comment '状态0：启用 1：停用'")
    private Integer status;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long updateUserId;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(32) comment '修改人姓名'")
    private String updateRealName;

    @ApiModelProperty("合同到期日期")
    @Column(columnDefinition = "datetime comment '合同到期日期'")
    private Date contractDueDate;
}
