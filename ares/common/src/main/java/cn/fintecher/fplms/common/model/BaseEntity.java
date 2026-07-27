package cn.fintecher.fplms.common.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author
 * Created by ChenChang on 2017/10/8.
 */
@EqualsAndHashCode(callSuper = false)
@Data
@MappedSuperclass
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class BaseEntity implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    @Column(columnDefinition = "varchar(30) comment '操作人代号'")
//    @Transient
    private String operatorCode;

    @ApiModelProperty("新增时间")
//    @Transient
    private Date createTime;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
