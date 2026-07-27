package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.UploadType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description 经办历史
 * @Date 2020/11/18 14:23
 **/
@Data
@Entity
@Table(name = "plc_handle_history")
@org.hibernate.annotations.Table(appliesTo = "plc_handle_history",comment = "经办表")
public class HandleHistory implements Serializable{
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("规则码Id")
    @Column(columnDefinition = "bigint(20) COMMENT '规则码Id'")
    private Long ruleId;

    @ApiModelProperty("经办ID")
    @Column(columnDefinition = "bigint(20) COMMENT '经办Id'")
    private Long userId;

    @ApiModelProperty("操作类型")
    @Column(columnDefinition = "varchar(32) COMMENT '操作类型'")
    @Enumerated(EnumType.STRING)
    private UploadType type;

    @ApiModelProperty("删除标记 1：已删除  0：未删除")
    @Column(columnDefinition = "tinyint(1) COMMENT '删除标记 1：已删除  0：未删除'")
    private Integer delFlag;


    @ApiModelProperty("创建人Id")
    @Column(columnDefinition = "bigint(20)  comment '创建人ID'")
    private Long createdBy;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改人Id")
    @Column(columnDefinition = "bigint(20)  comment '创建人ID'")
    private Long updatedBy;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String updatedRealName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date updatedAt;

}
