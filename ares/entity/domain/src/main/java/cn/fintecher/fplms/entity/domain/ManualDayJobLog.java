package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 流转记录
 * @Author: xixi.wang
 */
@Data
@Entity
@Table(name = "plc_manual_day_job_log")
@org.hibernate.annotations.Table(appliesTo = "plc_manual_day_job_log",comment = "日批手动处理操作日志")
public class ManualDayJobLog  implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @Column(name = "id", columnDefinition = "bigint(20) comment '记录id'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("操作人姓名")
    @Column(name = "operator_real_name", columnDefinition = "varchar(255) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作时间")
    @Column(name = "operator_time", columnDefinition = "datetime comment '操作时间'")
    private Date operatorTime;

    @ApiModelProperty("操作类型")
    @Enumerated(EnumType.STRING)
    @Column(name = "operator_type", columnDefinition = "varchar(100) comment '操作类型'")
    private OperatorType operatorType;

    @ApiModelProperty("任务处理状态")
    @Column(name = "job_status", columnDefinition = "varchar(10) comment '任务处理状态'")
    private TaskStatus jobStatus;

    @ApiModelProperty("任务处理日志")
    @Column(name = "job_log", columnDefinition = "varchar(200) comment '任务处理日志'")
    private String jobLog;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
