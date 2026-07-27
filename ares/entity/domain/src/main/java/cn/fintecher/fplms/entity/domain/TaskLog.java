package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.enums.TaskType;
import cn.fintecher.fplms.common.model.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description 分案任务日志
 * @Date 2020/11/19 13:19
 **/
@Entity
@Table(name = "plc_task_log")
@org.hibernate.annotations.Table(appliesTo = "plc_task_log",comment = "分案任务日志")
@Data
public class TaskLog implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("总案件数")
    @Column(name="case_count",columnDefinition = "int(18) COMMENT '总案件数'")
    private Integer caseCount;

    @ApiModelProperty("催收资源数量")
    @Column(name = "handle_count",columnDefinition = "int(18) COMMENT '催收资源数量'")
    private Integer handleCount;

    @ApiModelProperty("任务类型")
    @Column(name = "task_Type",columnDefinition = "varchar(64) COMMENT '任务类型'")
    @Enumerated(EnumType.STRING)
    private TaskType taskType;

    @ApiModelProperty("任务状态")
    @Column(name = "task_status",columnDefinition = "varchar(64) COMMENT '任务状态'")
    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("选择的规则码信息")
    @Column(columnDefinition = "varchar(2000) comment '规则码信息'")
    @JSONField(name="ruleCodes")
    private String ruleCodes;

    @ApiModelProperty("失败原因")
    @Column(columnDefinition = "varchar(2000) comment '失败原因'")
    private String failReason;

    @ApiModelProperty("操作人ID")
    @Column(columnDefinition = "bigint(20) comment '操作人ID'")
    private Long createdId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(150) comment '操作人姓名'")
    private String createdRealName;

    @ApiModelProperty("任务批次")
    @Column(columnDefinition = "varchar(100) comment '任务批次'")
    private String batchNo;
}
