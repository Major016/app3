package cn.caijiajia.themis.domain.asset;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * LawCaseExtraInfoBO
 *
 * @author qiumingli3368
 */
@Data
public class AssetCaseExtraInfoBO implements Serializable {
    private static final long serialVersionUID = 8725135046596297961L;
    private Long id;
    private String orderNo;
    private String fndOrdNo;
    private String loanChannel;
    private String repayment;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date fstOvdDte;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date lstRepTim;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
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
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
    private Date updatedAt;
}
