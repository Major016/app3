package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyAuth;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * 审批申请分发表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_case_apply_record_distribute")
@org.hibernate.annotations.Table(appliesTo = "plc_case_apply_record_distribute", comment = "审批申请分发表")
public class CaseApplyRecordDistribute extends BaseNewEntity {
    private static final long serialVersionUID = -8351980668901364503L;
    @ApiModelProperty("申请号")
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '申请号'")
    private String applyNo;
    @ApiModelProperty("步数")
    @Column(columnDefinition = "int(10) NOT NULL COMMENT '步数'")
    private Integer step;
    @ApiModelProperty("节点代码")
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '节点代码'")
    private String nodeCode;
    @ApiModelProperty("审批权限")
    @Column(columnDefinition = "varchar(10) NOT NULL DEFAULT 'DEPARTMENT' COMMENT '审批权限：DEPARTMENT-该角色所在机构及子机构，ROLE-仅角色'")
    @Enumerated(EnumType.STRING)
    private ApplyAuth applyAuth;
    @ApiModelProperty("角色Id")
    @Column(columnDefinition = "bigint(20) NOT NULL COMMENT '角色Id'")
    private Long roleId;
    @ApiModelProperty("是否是当前进度")
    @Column(columnDefinition = "char(3) NOT NULL DEFAULT 'NO' COMMENT '是否是当前进度: YES 是 NO 否'")
    @Enumerated(EnumType.STRING)
    private CommonFlag isCurrent;
    @ApiModelProperty(notes = "审批对象")
    @Column(columnDefinition = "varchar(10) NOT NULL DEFAULT 'ROLE' COMMENT '审批对象：ROLE-角色,SYSTEM-系统'")
    private String type;
}
