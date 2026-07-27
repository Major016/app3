package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description 经办设置注记表
 * @Date 2021/01/20 14:23
 **/
@Data
@Entity
@Table(name = "plc_handle_remark")
@org.hibernate.annotations.Table(appliesTo = "plc_handle_remark",comment = "经办设置注记表")
public class HandleRemark implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("队列Id")
    @Column(columnDefinition = "bigint(20) COMMENT '队列Id'")
    private Long caseQueueId;

    @ApiModelProperty("注记")
    @Column(columnDefinition = "varchar(500) COMMENT '注记'")
    private String remark;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    @Column(columnDefinition = "varchar(30) comment '操作人代号'")
    private String operatorCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdDate;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date modifiedDate;

}
