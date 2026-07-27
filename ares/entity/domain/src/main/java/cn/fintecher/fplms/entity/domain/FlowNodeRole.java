package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 审批流节点角色表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_flow_node_role")
@org.hibernate.annotations.Table(appliesTo = "plc_flow_node_role", comment = "审批流节点角色表")
public class FlowNodeRole extends BaseNewEntity {
    //序列化版本号
    private static final long serialVersionUID = -101L;

    @ApiModelProperty(notes = "节点代码")
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '节点名称'")
    private String nodeCode;
    @ApiModelProperty(notes = "角色Id")
    @Column(columnDefinition = "bigint(20) NOT NULL COMMENT '角色Id'")
    private Long roleId;
}
