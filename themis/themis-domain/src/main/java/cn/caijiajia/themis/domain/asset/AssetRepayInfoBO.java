package cn.caijiajia.themis.domain.asset;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * LawRepayInfoBO
 *
 * @author qiumingli3368
 */
@Data
public class AssetRepayInfoBO implements Serializable {
    private static final long serialVersionUID = -6769387258689008311L;
    private Long id;
    private String companyCode;
    private String orderNo;
    private String uid;
    private String stgPlnNo;
    private Integer stgNo;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date repDte;
    private String dedTyp;
    private String ovdStt;
    private String stgStt;
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date dueDte;
    private BigDecimal prcAmt;
    private BigDecimal latFee;
    private BigDecimal itsFee;
    private BigDecimal shdSum;
    private BigDecimal repPrc;
    private BigDecimal repFee;
    private BigDecimal repLatFee;
    private BigDecimal repIts;
    private BigDecimal repSum;
    private BigDecimal schPayInt;
    private BigDecimal schPayGurAmt;
    private BigDecimal repWryFee;
    private BigDecimal lftPayPrc;
    private BigDecimal lftPayInt;
    private BigDecimal lftPayGurAmt;
    private BigDecimal lftPayIts;
    private BigDecimal lftPayLatFee;
    private BigDecimal lftPaySum;
    private String dpBatchNo;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
    private Date updatedAt;
}
