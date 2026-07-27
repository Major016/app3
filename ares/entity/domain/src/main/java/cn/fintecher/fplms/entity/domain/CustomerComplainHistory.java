package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ComplainStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Table(name = "plc_customer_complain_history")
@org.hibernate.annotations.Table(appliesTo = "plc_customer_complain_history",comment = "客诉历史跟进纪录")
public class CustomerComplainHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("客诉表主键")
    @Column(columnDefinition = "bigint(20) comment '客诉表主键'")
    private Long customerComplainId;

    @ApiModelProperty("跟进情况")
    @Column(columnDefinition = "text comment '跟进情况'")
    private String followUp;

    @ApiModelProperty(notes = "处理状态")
    @Column(columnDefinition = "varchar(16) comment '处理状态 WAIT:待处理 HANDLING:跟进中 OVER(Y):结案(接收) OVER(N):结案(不接受)'")
    @Enumerated(EnumType.STRING)
    private ComplainStatus complainStatus;

    @ApiModelProperty("最近处理人代号")
    @Column(columnDefinition = "bigint(20) comment '最近处理人代号'")
    private Long latestHandleNo;

    @ApiModelProperty("最近处理人姓名")
    @Column(columnDefinition = "varchar(20) comment '最近处理人姓名'")
    private String latestHandleName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createTime;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;
}
