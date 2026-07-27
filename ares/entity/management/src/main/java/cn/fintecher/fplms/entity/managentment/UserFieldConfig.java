package cn.fintecher.fplms.entity.managentment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.util.Date;

/**
 * 用户信息字段配置表
 */
@Data
@Entity
@ToString
@Table(name = "plc_user_field_config")
@org.hibernate.annotations.Table(appliesTo = "plc_user_field_config", comment = "用户信息字段配置表")
public class UserFieldConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键id'")
    private Long id;

    @ApiModelProperty("字段名")
    @Column(columnDefinition = "varchar(100) comment '字段名'")
    private String fieldName;

    @ApiModelProperty("字段code")
    @Column(columnDefinition = "varchar(100) comment '字段code'")
    private String fieldCode;

    @ApiModelProperty("text-文本 selection-选择框 date-日期框")
    @Column(columnDefinition = "varchar(50) comment 'text-文本 selection-选择框 date-日期框'")
    private String fieldType;

    @ApiModelProperty("字典表code")
    @Column(columnDefinition = "varchar(255) comment '字典表code'")
    private String constantCode;

    @ApiModelProperty("是否生效")
    @Column(columnDefinition = "tinyint(3) comment '是否生效 1-删除 0-未删除'")
    private Integer isDeleted;

    @ApiModelProperty("排序")
    @Column(columnDefinition = "int(2) comment '排序'")
    private Integer sort;

    @ApiModelProperty("页面")
    @Column(columnDefinition = "varchar(50) comment '页面'")
    private String page;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long operatorId;

    @ApiModelProperty("修改人")
    @Column(columnDefinition = "varchar(100) comment '修改人'")
    private String operatorRealName;

    @ApiModelProperty("是否父级")
    @Column(columnDefinition = "tinyint(3) comment '是否父级 1-是 0-否'")
    private String isParent;

    @ApiModelProperty("父级code")
    @Column(columnDefinition = "varchar(100) comment '父级code'")
    private String parentCode;

}
