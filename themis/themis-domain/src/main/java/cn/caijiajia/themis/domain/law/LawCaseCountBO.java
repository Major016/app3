package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 案件统计
 *
 * @author shijianpeng
 */
@Data
public class LawCaseCountBO implements Serializable {
    private static final long serialVersionUID = -8504770469610822610L;
    /**
     * 公司简称
     */
    private String companyShortName;
    /**
     * 生成批次时纳入批次的客户数，即纳入批次的案件uid去重
     */
    private Long uidCount;
    /**
     * 生成批次时纳入批次的案件数，即纳入批次的orderNo去重
     */
    private Long caseCount;
    /**
     * 生成批次时纳入批次的案件“剩余未还本金”之和
     */
    private BigDecimal lftRepPrcSum;
    /**
     * 业务模式
     */
    private String lawsuitMode;
}
