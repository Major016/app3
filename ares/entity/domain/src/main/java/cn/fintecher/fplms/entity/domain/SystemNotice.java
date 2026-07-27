package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.PublishStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_system_notice")
@org.hibernate.annotations.Table(appliesTo = "plc_system_notice",comment = "系统广播表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SystemNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("uid")
    @Column(columnDefinition = "varchar(350) COMMENT 'uid'")
    private String uid;

    @ApiModelProperty("广播内容")
    @Column(columnDefinition = "varchar(512) COMMENT '广播内容'")
    private String noticeContent;

    @ApiModelProperty("发布状态")
    @Column(columnDefinition = "varchar(32) comment '发布状态：NOT_PUBLISH 未发布，PUBLISHING 发布中，INVALID 终止'")
    @Enumerated(EnumType.STRING)
    private PublishStatus publishStatus;

    @ApiModelProperty("更新人Id")
    @Column(columnDefinition = "bigint(20) comment '更新人Id'")
    private Long updateId;

    @ApiModelProperty("更新人姓名")
    @Column(columnDefinition = "varchar(255) comment '更新人姓名'")
    private String updateRealName;

    @ApiModelProperty("发布时间")
    @Column(columnDefinition = "datetime comment '发布时间'")
    private Date publishTime;

    @ApiModelProperty("消息失效时间")
    @Column(columnDefinition = "datetime comment '消息失效时间'")
    private Date noticeDueTime;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(255) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("创建人Id")
    @Column(columnDefinition = "bigint(20) comment '创建人Id'")
    private Long createdId;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("是否删除")
    @Column(columnDefinition = "int(1) comment '是否删除：0 未删除，1 已删除'")
    private Integer isDelete;
}
