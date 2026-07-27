package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 电话流水副表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_call_record_sub")
@org.hibernate.annotations.Table(appliesTo = "plc_call_record_sub", comment = "电话流水副表")
public class PlcCallRecordSub {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;
    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(50) comment '通话ID'")
    private String callId;
    @ApiModelProperty(value = "亿讯通话ID")
    @Column(columnDefinition = "varchar(50) comment '亿讯通话ID'")
    private String connId;
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;
    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
