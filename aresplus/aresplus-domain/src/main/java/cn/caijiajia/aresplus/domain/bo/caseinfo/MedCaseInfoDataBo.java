package cn.caijiajia.aresplus.domain.bo.caseinfo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * MedCaseInfoDataBo
 * @author qiumingli
 * @date 2024/8/6 10:04
 */
@Data
public class MedCaseInfoDataBo {

    /**
     * 申请人姓名
     */
    private String applyName;

    /**
     * 被申请人姓名
     */
    private String respondentName;

    /**
     * 催收员姓名
     */
    private String medOperatorName;

    /**
     * 金额
     */
    private String medMoney;

    /**
     * 提交时间
     */
    private Date medFilingDate;

    /**
     * 编号
     */
    private String medNo;

    /**
     * 主键
     */
    private Long id;

    /**
     * 提交时间格式化
     */
    private String medFilingDateFormat;

    /**
     * 金额
     */
    private BigDecimal DBMedMoney;
}
