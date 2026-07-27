package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 角色数据权限映射表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_role_data_auth")
@org.hibernate.annotations.Table(appliesTo = "plc_role_data_auth",comment = "角色数据权限映射表")
public class PlcRoleDataAuth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;
    @ApiModelProperty(value = "租户编号")
    @Column(name = "auth_type",columnDefinition = "varchar(20) NOT NULL DEFAULT 'SELF' COMMENT '权限类型：SELF-本人，ALL-全部，DEPARTMENT-当前机构及子机构'")
    private String authType;
    @ApiModelProperty(value = "角色ID")
    @Column(name = "role_id",columnDefinition = "bigint(20) NOT NULL COMMENT '角色ID'")
    private Long roleId;
}
