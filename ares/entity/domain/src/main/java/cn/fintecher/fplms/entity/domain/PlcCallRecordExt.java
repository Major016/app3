package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author kounn
 * @date 2021/9/27
 * @Description
 */
@Data
@Entity
@Table(name = "plc_call_record_ext")
@org.hibernate.annotations.Table(appliesTo = "plc_call_record_ext",comment = "话务流水扩展表")
public class PlcCallRecordExt implements Serializable {

    private static final long serialVersionUID = -5576851201959140955L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "话务流水id")
    @Column(columnDefinition = "varchar(50) comment '话务流水id'")
    private String callId;

    @ApiModelProperty(value = "呼损标识:0：非呼损，1：呼损")
    @Column(columnDefinition = "varchar(50) comment '呼损标识:0：非呼损，1：呼损'")
    private String lostCall;


    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'", updatable = false,insertable = false)
    private Date updatedAt;

    @ApiModelProperty(value = "businessCode")
    @Column(columnDefinition = "varchar(100) comment 'businessCode'")
    private String businessCode;


}
