package cn.fintecher.fplms.entity.managentment;


import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.OrgOutEntity;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @Author: maguoqiang
 * @Date: 2021-12-01 10:12
 * @Description: 委外公司信息
 */
@Data
@Entity
@Table(name = "plc_out_source_company")
@org.hibernate.annotations.Table(appliesTo = "plc_out_source_company",comment = "委外公司信息")
public class OutSourceCompany  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("公司名称")
    @Column(columnDefinition = "varchar(100) comment '公司名称'")
    private String companyName;

    @ApiModelProperty("公司代码")
    @Column(columnDefinition = "varchar(64) comment '公司代码'")
    private String companyCode;

//    @ApiModelProperty("组织机构ID")
//    @Column(columnDefinition = "bigint(20) comment '公司代码ID'")
//    private Long deptId;
//
//    @ApiModelProperty("组织机构名称")
//    @Column(columnDefinition = "varchar(100) comment '组织机构名称'")
//    private String deptName;
//
//    @ApiModelProperty("组织机构Code")
//    @Column(columnDefinition = "varchar(100) comment '组织机构Code'")
//    private String deptCode;


    @ApiModelProperty("组织机构")
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "plc_company_department", joinColumns = @JoinColumn(name = "company_id"), inverseJoinColumns = @JoinColumn(name = "dept_id"))
    private List<Department> departments;

    @ApiModelProperty("联系人姓名")
    @Column(columnDefinition = "varchar(120) comment '联系人姓名'")
    private String contactName;

    @ApiModelProperty("公司状态")
    @Column(columnDefinition = "varchar(50) comment '公司状态'")
    @Enumerated(EnumType.STRING)
    private CommonState companyStatus;

    @ApiModelProperty("联系人电话")
    @Column(columnDefinition = "varchar(120) comment '联系人电话'")
    private String contactPhone;

    @ApiModelProperty("联系邮箱")
    @Column(columnDefinition = "varchar(120) comment '联系邮箱'")
    private String contactEmail;

    @ApiModelProperty("开始作业时间")
    @Column(columnDefinition = "date comment '开始作业时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startWork;

    @ApiModelProperty("适用手别")
    @Column(columnDefinition = "varchar(100) comment '适用手别'")
    private String handLevel;

    @ApiModelProperty("签约日期")
    @Column(columnDefinition = "date comment '签约日期'")
    @JSONField(format = "yyyy-MM-dd")
    private Date contractDate;

    @ApiModelProperty("合同到期日期")
    @Column(columnDefinition = "date comment '签约日期'")
    @JSONField(format = "yyyy-MM-dd")
    private Date contractDueDate;

    @ApiModelProperty("备注")
    @Column(columnDefinition = "varchar(500) comment '备注'")
    private String remark;

    @ApiModelProperty("催收区域")
    @Column(columnDefinition = "bigint(20) comment '催收区域'")
    private Long  collectionAreaId;

    @ApiModelProperty("Sftp地址")
    @Column(columnDefinition = "varchar(100) comment '催收区域'")
    private String sftpHost;

    @ApiModelProperty("Sftp端口")
    @Column(columnDefinition = "varchar(100) comment 'Sftp端口'")
    private String sftpPort;

    @ApiModelProperty("Sftp路径")
    @Column(columnDefinition = "varchar(100) comment 'Sftp路径'")
    private String sftpPath;

    @ApiModelProperty("Sftp账户")
    @Column(columnDefinition = "varchar(100) comment 'Sftp账户'")
    private String sftpAccount;

    @ApiModelProperty("Sftp密码")
    @Column(columnDefinition = "varchar(100) comment 'Sftp密码'")
    private String sftpPassword;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("创建人ID")
    @Column(columnDefinition = "bigint(20) comment '创建人ID'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(32) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(32) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("删除标记 0 未删除  1已删除")
    @Column(columnDefinition = "tinyint(2) comment '删除标记 0 未删除  1已删除'")
    private Integer archive;

    @ApiModelProperty("日更开关：ENABLED启用  DISABLED 禁用")
    @Column(columnDefinition = "varchar(64) comment '日更开关：ENABLED启用  DISABLED 禁用'")
    @Enumerated(EnumType.STRING)
    private CommonState dailySwitch;

    @ApiModelProperty("案件字段")
    @Column(columnDefinition = "varchar(32) comment '修改人姓名'")
    private String caseFile;

    @ApiModelProperty("订单字段")
    @Column(columnDefinition = "varchar(32) comment '修改人姓名'")
    private String orderFile;

    @ApiModelProperty("催记回传")
    @Column(columnDefinition = "varchar(50) comment '催记回传'")
    private String followupFlag;
}
