package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @Author: 刘亚飞
 * @Description: 角色租户权限映射表
 * @Date 2022/03/01
 */
@Entity
@Table(name = "plc_role_tenant")
@org.hibernate.annotations.Table(appliesTo = "plc_role_tenant",comment = "角色租户权限映射表")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlcRoleTenant implements Serializable {

    private static final long serialVersionUID = -3536230182688543368L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "租户编号")
    private String tenantCode;

    @ApiModelProperty(value = "角色ID")
    private Long roleId;





}
