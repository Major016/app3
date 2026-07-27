package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import lombok.Data;

import javax.persistence.*;

/**
 * 减免规则表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_reduction_rule")
@org.hibernate.annotations.Table(appliesTo = "plc_reduction_rule", comment = "减免规则表")
public class ReductionRule extends BaseNewEntity {
    private static final long serialVersionUID = -8351980668901364503L;
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '减免Code'")
    private String code;
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '减免名称'")
    private String name;
    @Column(columnDefinition = "int(1) NOT NULL DEFAULT '1' COMMENT '状态：0 停用 1 启用'")
    private Integer status;
}
