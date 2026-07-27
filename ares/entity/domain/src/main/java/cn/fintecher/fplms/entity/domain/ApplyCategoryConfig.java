package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @author
 */
@Data
@Entity
@Table(name = "plc_apply_category_config")
@org.hibernate.annotations.Table(appliesTo = "plc_apply_category_config",comment = "审批类型表")
public class ApplyCategoryConfig extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "审批类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '审批类型'")
    private ApplyCategory applyCategory;

    @ApiModelProperty(notes = "状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '状态'")
    private CommonState commonState;

    @ApiModelProperty(value = "公司code")
    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
    private String companyCode;
}
