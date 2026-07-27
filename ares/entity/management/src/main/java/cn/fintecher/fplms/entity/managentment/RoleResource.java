package cn.fintecher.fplms.entity.managentment;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:12
 * @Description: 角色实体
 */
@Data
@Entity
@Table(name = "plc_role_resource")
@IdClass(value = RoleResourceIdKey.class)
@org.hibernate.annotations.Table(appliesTo = "plc_role_resource",comment = "角色资源表")
public class RoleResource implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @Column(name = "role_id", nullable = false, columnDefinition = "bigint(20) comment '用户ID'", unique = false)
    private Long roleId;
    @Id
    @Column(name = "reso_id", nullable = false, columnDefinition = "bigint(20) comment '角色ID'", unique = false)
    private Long resoId;
}
