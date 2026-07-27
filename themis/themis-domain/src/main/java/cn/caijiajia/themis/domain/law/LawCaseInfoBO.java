package cn.caijiajia.themis.domain.law;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * LawCaseInfoBO
 *
 * @author shijianpeng
 */
@Data
public class LawCaseInfoBO implements Serializable {
    private static final long serialVersionUID = -7021098155887357243L;
    private Long id;
    private String batchNo;
    private String companyCode;
    private String companyShortName;
    private String orderNo;
    private String uid;
    private String caseStatus;
    private String caseProgress;
    private Date entrustEndDate;
    private String subMai;
    private String guaCmp;
    private String cusNam;
    private String regMob;
    private Integer stgNum;
    private Integer ovdDay;
    private String bnkCod;
    private String bnkNam;
    private Integer payOffCnt;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date fstItsDte;
    private BigDecimal prcAmt;
    private BigDecimal lftRepPrc;
    private BigDecimal lftRepLatFee;
    private BigDecimal lftRepIts;
    private BigDecimal lftRepInt;
    private BigDecimal lftRepGuaFee;
    private String dpBatchNo;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
    private Date updatedAt;
}
