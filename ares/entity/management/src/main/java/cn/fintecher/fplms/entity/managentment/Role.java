package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UpdateEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:12
 * @Description: 角色实体
 */
@Data
@Entity
@Table(name = "plc_role")
@org.hibernate.annotations.Table(appliesTo = "plc_role",comment = "角色表")
public class Role extends UpdateEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("角色名称")
    @Column(columnDefinition = "varchar(100) comment '角色名称'")
    private String roleName;

    @ApiModelProperty("角色状态")
    @Column(columnDefinition = "varchar(50) comment '角色状态'")
    @Enumerated(EnumType.STRING)
    private CommonState roleStatus;

    @ApiModelProperty("公司Code码")
    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
    private String companyCode;

    @ApiModelProperty("描述")
    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "plc_role_resource", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "reso_id"))
    private Set<Resource> resources;

}
