package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description 经办
 * @Date 2020/11/18 14:23
 **/
@Data
@Entity
@Table(name = "plc_handle")
@org.hibernate.annotations.Table(appliesTo = "plc_handle",comment = "经办表")
public class Handle implements Serializable{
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

    @ApiModelProperty("创建人Id")
    @Column(columnDefinition = "bigint(20)  comment '创建人ID'")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("修改人ID")
    @Column(columnDefinition = "bigint(20)  comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64)  comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;


}
