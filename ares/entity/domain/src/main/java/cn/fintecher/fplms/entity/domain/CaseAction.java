package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.Table;

/**
 *  @author
 */
@Data
@Entity
@Table(name = "plc_case_action")
@org.hibernate.annotations.Table(appliesTo = "plc_case_action",comment = "行动流水表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseAction extends BaseNewEntity {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("客户号")
//    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_number", columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "行动码")
    @Column(name = "action_code", columnDefinition = "varchar(64) comment '行动码'")
    private String actionCode;

    @ApiModelProperty(value = "行动码释义")
    @Column(name = "action_code_paraphrase", columnDefinition = "varchar(100) comment '行动码释义'")
    private String actionCodeParaphrase;

    @ApiModelProperty(value = "备注内容")
    @Column(columnDefinition = "varchar(500) comment '备注内容'")
    private String remark;

}
