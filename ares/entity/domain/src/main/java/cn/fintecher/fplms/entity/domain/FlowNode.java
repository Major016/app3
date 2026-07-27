package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyAuth;
import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Author: jian.li
 * @Description: 审批流节点
 * @Date 2018/10/18
 */
@Entity
@Table(name = "plc_flow_node")
@org.hibernate.annotations.Table(appliesTo = "plc_flow_node",comment = "审批流节点表")
@Data
public class FlowNode extends BaseNewEntity {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty(notes = "节点代码")
    @Column(columnDefinition = "varchar(50) COMMENT '节点名称'")
    private String nodeCode;

    @ApiModelProperty(notes = "任务代码")
    @Column(columnDefinition = "varchar(50) COMMENT '任务名称'")
    private String taskCode;

    @ApiModelProperty(notes = "当前步数")
    @Column(columnDefinition = "int(10) COMMENT '当前步数'")
    private Integer step;

    @ApiModelProperty(notes = "审批权限")
    @Column(columnDefinition = "varchar(10) NOT NULL DEFAULT 'DEPARTMENT' COMMENT '审批权限：DEPARTMENT-该角色所在机构及子机构，ROLE-仅角色'")
    @Enumerated(EnumType.STRING)
    private ApplyAuth applyAuth;

    @ApiModelProperty(notes = "审批对象")
    @Column(columnDefinition = "varchar(10) NOT NULL DEFAULT 'ROLE' COMMENT '审批对象：ROLE-角色,SYSTEM-系统'")
    private String type;
}
