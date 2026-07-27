package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 案件信息扩展表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_case_info_ext")
@org.hibernate.annotations.Table(appliesTo = "plc_case_info_ext", comment = "案件信息扩展表")
public class CaseInfoExt implements Serializable {
    private static final long serialVersionUID = -4968145219801990892L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "case_number")
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @Column(name = "real_time_total_overdue_amount")
    @ApiModelProperty(notes = "客户实时逾期总金额(单位:分)")
    private BigDecimal realTimeTotalOverdueAmount;

    @Column(name = "channel_cust_no")
    @ApiModelProperty(notes = "客户号")
    private String channelCustNo;

    @Column(name = "id_card_address")
    @ApiModelProperty(notes = "证件地址")
    private String idCardAddress;
}
