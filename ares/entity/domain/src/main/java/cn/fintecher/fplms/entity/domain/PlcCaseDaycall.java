package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/24 19:46
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_case_daycall")
@org.hibernate.annotations.Table(appliesTo = "plc_case_daycall",comment = "当日拨打次数记录表")
public class PlcCaseDaycall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "客户号")
    @JoinColumn(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "联系人手机号")
    @JoinColumn(columnDefinition = "varchar(64) comment '联系人手机号'")
    private String phone;

    @ApiModelProperty(value = "当天日期")
    @JoinColumn(columnDefinition = "varchar(255) comment '当天日期'")
    private String todayDate;

    @ApiModelProperty(value = "今日已拨打")
    @JoinColumn(columnDefinition = "bigint(20) comment '今日已拨打'")
    private long todayDial;

    @ApiModelProperty(value = "今日已接通")
    @JoinColumn(columnDefinition = "bigint(20) comment '今日已接通'")
    private long todayAccepted;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
