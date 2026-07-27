package cn.caijiajia.themis.infrastructure.themis.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * The type Law case merge info.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/16
 */
@Data
public class LawCaseMergeInfo {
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
    private String bnkNam;
    private Integer payOffCnt;
    private Date fstItsDte;
    private BigDecimal prcAmt;
    private BigDecimal lftRepPrc;
    private BigDecimal lftRepLatFee;
    private BigDecimal lftRepIts;
    private BigDecimal lftRepInt;
    private BigDecimal lftRepGuaFee;
    private String fndOrdNo;
    private String loanChannel;
    private String repayment;
    private Date fstOvdDte;
    private Date lstRepTim;
    private Date repBnkDte;
    private String sexTyp;
    private String idtNo;
    private String idtAdr;
    private String minZu;
    private String crdNo;
    private String crdBnkNam;
    private BigDecimal yerFeeRat;
    private BigDecimal actAmt;
    private String bnkCod;
}
