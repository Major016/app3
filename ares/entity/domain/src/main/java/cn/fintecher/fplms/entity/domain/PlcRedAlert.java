package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/23 14:08
 * @Desc
 */
@Data
@Entity
@Table( name ="plc_red_alert")
@org.hibernate.annotations.Table(appliesTo = "plc_red_alert",comment = "红警名单表")
public class PlcRedAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("联系信息值(电话号码)")
    @Column(columnDefinition = "varchar(100) comment '联系信息值(电话号码)'")
    private String  contValue;

    @ApiModelProperty("单位名称")
    @Column(columnDefinition = "varchar(100) comment '单位名称'")
    private String  unitName;

    @ApiModelProperty("敏感类型")
    @Column(columnDefinition = "varchar(100) comment '敏感类型'")
    private String  agilityType;

    @ApiModelProperty("数据来源")
    @Column(columnDefinition = "varchar(64) comment '数据来源'")
    private String  fromSource;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人Id'")
    private Long cperatorId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(100) comment '创建人姓名'")
    private String  createdRealName;

    @ApiModelProperty(value = "修改人ID")
    @Column(columnDefinition = "bigint(20) comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty(value = "修改人姓名")
    @Column(columnDefinition = "varchar(255) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("删除状态  0：未删除；1：已删除")
    @Column(columnDefinition = "varchar(3) comment '删除状态  0：未删除；1：已删除'")
    private String deleteStatus;

}
