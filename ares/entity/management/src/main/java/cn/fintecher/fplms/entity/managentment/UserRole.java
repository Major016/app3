package cn.fintecher.fplms.entity.managentment;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 09:21
 * @Description: 用户实体
 */
@Data
@Entity
@Table(name = "plc_user_role")
@IdClass(value = UserRoleIdKey.class)
@org.hibernate.annotations.Table(appliesTo = "plc_user_role",comment = "用户角色表")
public class UserRole implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", nullable = false, columnDefinition = "bigint(20) comment '用户ID'", unique = false)
    private Long userId;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id", nullable = false, columnDefinition = "bigint(20) comment '角色ID'", unique = false)
    private Long roleId;
}
