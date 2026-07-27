package cn.caijiajia.themis.infrastructure.themis.pojo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * AssetCaseMergeInfo
 *
 * @author shijianpeng
 */
@Data
public class AssetCaseMergeInfo implements Serializable {
    private static final long serialVersionUID = 1580407991335356939L;
    private String batchNo;
    private String companyCode;
    private String companyShortName;
    private String orderNo;
    private String uid;
    private String caseStatus;
    private String caseProgress;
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
    private String userTag;
    private String bnkCod;
}
