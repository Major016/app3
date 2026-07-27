package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author lyf
 * @Date 2023/1/6 14:52
 * @Desc
 */
@Data
@Entity
@Table( name ="plc_alarm_log")
@org.hibernate.annotations.Table(appliesTo = "plc_alarm_log",comment = "告警日志表")
public class PlcAlarmLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("业务名字")
    @Column(columnDefinition = "varchar(64) comment '业务名字'")
    private String  businessName;

    @ApiModelProperty("告警类型：ERROR:报错,FUSE:熔断")
    @Column(columnDefinition = "varchar(64) comment '告警类型：ERROR:报错,FUSE:熔断'")
    private String  alarmType;


    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
