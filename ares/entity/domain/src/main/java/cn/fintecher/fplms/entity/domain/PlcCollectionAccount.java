package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CustomFollowMode;
import cn.fintecher.fplms.common.enums.CustomFollowState;
import cn.fintecher.fplms.common.enums.CustomFollowType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description
 * @Author liang
 * @Date 2020-12-15 16:07:45
 */
@Data
@Entity
@Table(name = "plc_collection_account")
@org.hibernate.annotations.Table(appliesTo = "plc_collection_account", comment = "大数据自定义出入催中间表")
public class PlcCollectionAccount implements Serializable {

    private static final long serialVersionUID = 3139610375658838285L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty(value = "更新时间")
    @Column(name = "modified_time", columnDefinition = "datetime comment '更新时间'")
    private Date modifiedTime;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "created_time", columnDefinition = "datetime comment '创建时间'")
    private Date createdTime;

    @ApiModelProperty(value = "客户号")
    @Column(name = "personal_no", columnDefinition = "varchar(25) comment '客户号'")
    private String personalNo;

    @ApiModelProperty(value = "客户姓名")
    @Column(name = "personal_name", columnDefinition = "varchar(25) comment '客户姓名'")
    private String personalName;

    @ApiModelProperty(value = "账户号")
    @Column(name = "account_number", columnDefinition = "varchar(25) comment '账户号'")
    private String accountNumber;

    @ApiModelProperty(value = "删除标识，字段值为”Y“或”N“")
    @Column(name = "is_delete", columnDefinition = "varchar(2) comment '删除标识，字段值为”Y“或”N“'")
    private String isDelete;

    @ApiModelProperty(value = "请求类型-出催/入催")
    @Column(name = "case_type", columnDefinition = "varchar(25) comment '请求类型-出催/入催'")
    private String caseType;

    @ApiModelProperty(value = "请求状态-待请求/已入催/请求失败")
    @Column(name = "case_state", columnDefinition = "varchar(25) comment '请求状态-待请求/已入催/请求失败'")
    private String caseState;

    @ApiModelProperty(value = "请求方式-账户号/客户号")
    @Column(name = "case_mode", columnDefinition = "varchar(25) comment '请求方式-账户号/客户号'")
    private String caseMode;

    @ApiModelProperty("操作人Id")
    @Column(name = "operator_id", columnDefinition = "varchar(25) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(name = "operator_name", columnDefinition = "varchar(25) comment '操作人姓名'")
    private String operatorName;
}
