package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description 队列标记历史
 * @Date 2020/11/27 13:11
 **/
@Data
@Entity
@Table(name = "plc_queue_sign_history")
@org.hibernate.annotations.Table(appliesTo = "plc_queue_sign_history",comment = "队列标记历史表")
public class QueueSignHistory implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(notes = "队列ID")
    @Column(columnDefinition = "bigint(20) comment '队列ID'")
    private Long queueId;

    @ApiModelProperty(notes = "队列标记内容")
    @Column(columnDefinition = "varchar(500) comment '队列标记内容'")
    private String signContent;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createName;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64) comment '修改人姓名'")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
