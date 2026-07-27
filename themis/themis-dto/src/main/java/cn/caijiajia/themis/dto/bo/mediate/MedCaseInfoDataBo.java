package cn.caijiajia.themis.dto.bo.mediate;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author qiumingli
 * @date 2024/8/6 10:04
 */
@Data
public class MedCaseInfoDataBo {

    private String applyName;

    private String respondentName;

    private String medOperatorName;

    private String medMoney;

    private Date medFilingDate;

    private String medNo;

    private Long id;

    private String medFilingDateFormat;

    private BigDecimal DBMedMoney;
}
