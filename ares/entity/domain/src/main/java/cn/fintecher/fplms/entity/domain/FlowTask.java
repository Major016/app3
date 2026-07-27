package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OverdueUnit;
import cn.fintecher.fplms.common.enums.SendMsgFlag;
import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Author: jian.li
 * @Description: 审批流
 * @Date 2018/10/18
 */
@Entity
@Table(name = "plc_flow_task")
@org.hibernate.annotations.Table(appliesTo = "plc_flow_task",comment = "审批流表")
@Data
public class FlowTask extends BaseNewEntity {
    private static final long serialVersionUID = -1L;

    @Column(columnDefinition = "varchar(100) COMMENT '任务名称'")
    @ApiModelProperty(notes = "任务名称")
    private String taskName;
    @Column(columnDefinition = "varchar(50) COMMENT '任务名称'")
    @ApiModelProperty(notes = "任务代码")
    private String taskCode;

    @Column(columnDefinition = "varchar(50) COMMENT '任务类型'")
    @ApiModelProperty(notes = "任务类型")
    @Enumerated(EnumType.STRING)
    private ApplyCategory applyCategory;

    @Column(columnDefinition = "varchar(50) COMMENT '状态'")
    @ApiModelProperty(value = "状态")
    @Enumerated(EnumType.STRING)
    private CommonState commonState;

    @Column(columnDefinition = "char(2) NOT NULL DEFAULT 'N' COMMENT '是否发送消息：Y-是，N-否'")
    @ApiModelProperty(value = "是否发送消息：Y-是，N-否")
    @Enumerated(EnumType.STRING)
    private SendMsgFlag sendMsgFlag;

    @Column(columnDefinition = "int(11) NOT NULL DEFAULT '0' COMMENT '过期时效(计数)'")
    @ApiModelProperty(value = "过期时效(计数)")
    private Integer overdueNum;

    @Column(columnDefinition = "char(4) NOT NULL DEFAULT 'DAY' COMMENT '过期时效(单位)'")
    @ApiModelProperty(value = "过期时效(单位)")
    @Enumerated(EnumType.STRING)
    private OverdueUnit overdueUnit;

    @Column(columnDefinition = "varchar(400) DEFAULT NULL COMMENT '备注'")
    @ApiModelProperty(value = "备注")
    private String remark;
}

