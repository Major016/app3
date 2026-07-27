package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_role_constant_relation")
@org.hibernate.annotations.Table(appliesTo = "plc_role_constant_relation",comment = "号码类型配置和角色关联表")
public class RoleConstantRelation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键'")
    private long id;

    @ApiModelProperty("job类型")
    @Column(columnDefinition = "bigint(20) comment 'roleId'")
    private Long roleId;

    @ApiModelProperty("常量配置表code")
    @Column(columnDefinition = "varchar(64) comment '常量配置表code'")
    private String paramCode;

    @ApiModelProperty("操作人id")
    @Column(columnDefinition = "bigint(20) comment '操作人id'")
    private Long operatorId;

    @ApiModelProperty("是否删除")
    @Column(columnDefinition = "tinyint(4) comment '是否删除'")
    private byte isDeleted;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;
}
