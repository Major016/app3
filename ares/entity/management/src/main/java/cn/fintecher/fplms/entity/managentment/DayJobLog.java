package cn.fintecher.fplms.entity.managentment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:04
 * @Description: 系统日志实体
 */

@Data
@Entity
@Table(name = "plc_day_job_log")
@org.hibernate.annotations.Table(appliesTo = "plc_day_job_log",comment = "日批运行日志表")
public class DayJobLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "开始时间")
    @Column(columnDefinition = "datetime comment '开始时间'")
    private Date beginTime;

    @ApiModelProperty(notes = "结束时间")
    @Column(columnDefinition = "datetime comment '结束时间'")
    private Date endTime;

    @ApiModelProperty(notes = "job运行耗时")
    @Column(columnDefinition = "varchar(100) comment 'job运行耗时'")
    private String runDuration;

    @ApiModelProperty(notes = "处理环节")
    @Column(columnDefinition = "varchar(20) comment '处理环节'")
    private String jobName;

    @ApiModelProperty(notes = "批次号")
    @Column(columnDefinition = "varchar(350) comment '批次号'")
    private String batchNo;

    @ApiModelProperty(notes = "任务处理状态")
    @Column(columnDefinition = "varchar(200) comment '任务处理状态'")
    private String runJobStatus;

    @ApiModelProperty(notes = "处理日志")
    @Column(columnDefinition = "varchar(500) comment '处理日志'")
    private String runJobLog;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
