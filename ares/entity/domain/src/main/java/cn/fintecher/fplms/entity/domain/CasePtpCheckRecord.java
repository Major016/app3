package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 预测外呼PTP复核表
 */
@Entity
@Table(name = "plc_case_ptp_check_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_ptp_check_record",comment = "预测外呼PTP复核表")
@Data
public class CasePtpCheckRecord extends BaseNewEntity {
    private static final long serialVersionUID = -1L;

    @Column(columnDefinition = "varchar(350) COMMENT '案件号'")
    @ApiModelProperty(notes = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "复核时间yyyy-mm-dd hh:mm:ss")
    @Column(columnDefinition = "datetime comment '复核时间yyyy-mm-dd hh:mm:ss'")
    private Date checkAt;

    @ApiModelProperty(notes = "复核金额")
    @Column(columnDefinition = "decimal(19,2) comment '复核金额'")
    private BigDecimal checkAmount;

    @ApiModelProperty(notes = "累计还款金额")
    @Column(columnDefinition = "decimal(19,2) comment '累计还款金额'")
    private BigDecimal totalRepayAmount;

    @Column(columnDefinition = "varchar(32) COMMENT 'BP状态：Y、N'")
    @ApiModelProperty(notes = "BP状态：Y、N")
    private String bpStatus;

    @Column(columnDefinition = "bigint(20) COMMENT '经办人id'")
    @ApiModelProperty(notes = "经办人id")
    private Long handlerId;

}

