package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;


/**
 * The type Plc hecc record.
 */
@Data
@Entity
@Table(name = "plc_hecc_record")
@org.hibernate.annotations.Table(appliesTo = "plc_hecc_record",comment = "hecc流水表")
public class PlcHeccRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(50) comment '通话ID'")
    private String callId;

    @ApiModelProperty(value = "挂断方")
    @Column(columnDefinition = "varchar(255) comment '挂断方'")
    private String hangUp;



    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;


}
