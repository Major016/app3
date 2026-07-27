package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_manual_deduct")
@org.hibernate.annotations.Table(appliesTo = "plc_manual_deduct", comment = "划扣信息记录表")
public class ManualDeduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("经办代号")
    @Column(columnDefinition = "varchar(40) comment '经办代号'")
    private String handCode;

    @ApiModelProperty("划扣次数")
    @Column(columnDefinition = "varchar(40) comment '划扣次数'")
    private int manualCount;

    @ApiModelProperty("划扣日期")
    @Column(columnDefinition = "varchar(40) comment '划扣日期'")
    private Date manualDate;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
