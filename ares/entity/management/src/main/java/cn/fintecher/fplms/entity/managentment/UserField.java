package cn.fintecher.fplms.entity.managentment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.util.Date;

/**
 * 用户信息字段表
 */
@Data
@Entity
@ToString
@Table(name = "plc_user_field")
@org.hibernate.annotations.Table(appliesTo = "plc_user_field", comment = "用户信息字段表")
public class UserField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键id'")
    private Long id;

    @ApiModelProperty("用户id")
    @Column(columnDefinition = "bigint(20) comment '用户id'", name = "user_id")
    private Long userId;

    @ApiModelProperty("字段code")
    @Column(columnDefinition = "varchar(100) comment '字段code'")
    private String fieldCode;

    @ApiModelProperty("字段value")
    @Column(columnDefinition = "varchar(100) comment '字段value'")
    private String fieldValue;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long operatorId;

    @ApiModelProperty("修改人")
    @Column(columnDefinition = "varchar(100) comment '修改人'")
    private String operatorRealName;

}
