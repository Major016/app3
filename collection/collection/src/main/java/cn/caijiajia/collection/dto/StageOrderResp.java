package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StageOrderResp {
    private String orderNo;
    private String accountNo;
    private String uid;
    private String businessType;
    private String status;
    private String bank;
    private Integer exceedDay;
    private Integer principle;
    private Integer stage;
    private BigDecimal feeRate;
    private Date createdAt;
    private String exceedStatus;
    private BigDecimal interestRate;
    private Date firstInterestDate;
    private BigDecimal firstStageExtraFeeRate;
    private BigDecimal earlySettleFeeRate;
    private String creationSerial;
}
