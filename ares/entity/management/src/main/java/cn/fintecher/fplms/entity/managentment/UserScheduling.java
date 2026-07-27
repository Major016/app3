package cn.fintecher.fplms.entity.managentment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 客户订单信息
 * Created by liang on 2020/11/18.
 */
@Data
@Entity
@Table(name = "plc_user_scheduling")
@org.hibernate.annotations.Table(appliesTo = "plc_user_scheduling",comment = "人员排班表")
public class UserScheduling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("用户id")
    @Column(columnDefinition = "bigint(20) comment '用户id'")
    private Long userId;

    @ApiModelProperty("排班日期")
    @Column(columnDefinition = "date comment '排班日期'")
    private Date schedulingDate ;

    @ApiModelProperty("是否参与分案")
    @Column(columnDefinition = "varchar(4) comment '是否参与分案'")
    private String partScheduling;

    @ApiModelProperty("排班")
    @Column(columnDefinition = "varchar(50) comment '排班'")
    private String scheduling;

    @ApiModelProperty("排休")
    @Column(columnDefinition = "varchar(50) comment '排休'")
    private String schedulingRest;

    @ApiModelProperty("年假")
    @Column(columnDefinition = "varchar(50) comment '年假'")
    private String annualLeave;

    @ApiModelProperty("事假")
    @Column(columnDefinition = "varchar(50) comment '事假'")
    private String compassionateLeave;

    @ApiModelProperty("病假")
    @Column(columnDefinition = "varchar(50) comment '病假'")
    private String sickLeave;

    @ApiModelProperty("其他")
    @Column(columnDefinition = "varchar(50) comment '其他'")
    private String schedulingOther;

    @ApiModelProperty("备注")
    @Column(columnDefinition = "varchar(350) comment '备注'")
    private String remake;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
