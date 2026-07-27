package cn.caijiajia.collection.common.bo;


import cn.caijiajia.awsservice.common.S3Store;
import cn.caijiajia.awsservice.common.SerializerType;
import cn.caijiajia.awsservice.serializer.ProtoStuffSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@S3Store(keys = "uid", serializer = SerializerType.PROTO_STUFF)
public class OrderSnapShotBO {

    private String uid;

    Map<String, List<StageOrder>> orderSnapShot;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class StageOrder {

        private Integer etlId;

        private String orderNo;

        private String uid;

        private String cardId;

        private Long principle;

        private Long stage;

        private String status;

        private BigDecimal feeRate;

        private BigDecimal cooperatorFeeRate;

        private BigDecimal interestRate;

        private BigDecimal cooperatorInterestRate;

        private BigDecimal lateFeeRate;

        private BigDecimal cooperatorLateFeeRate;

        private String exceedStatus;

        private Long exceedDay;

        private Date firstInterestDate;

        private Date createdAt;

        private Date updatedAt;

        private String transLogId;

        private String earlySettlement;

        private String contractNo;

        private String cusOrderNo;

        private String bank;

        private String accountNo;

        private String businessType;

        private Long refund;

        private String product;

        private String creationSerial;

        private String ext;

        private Date recordTime;

        private String day;

        private Date etlCrtTim;

        private Date etlUpdTim;

        private List<StagePlan> planList;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class StagePlan {

        private Integer etlId;

        private String stagePlanNo;

        private String uid;

        private String accountNo;

        private String orderNo;

        private Long principle;

        private Long fee;

        private Long cooperatorFee;

        private Long selfFee;

        private Long interest;

        private Long cooperatorInterest;

        private Long selfInterest;

        private Long lateFee;

        private Long cooperatorLateFee;

        private Long selfLateFee;

        private Long stageNo;

        private Long stageTotal;

        private String status;

        private String exceedStatus;

        private Date repaymentDate;

        private Date repaidAt;

        private String transLogId;

        private Date lastDeductAt;

        private Long aheadRepay;

        private Date createdAt;

        private Date updatedAt;

        private String deductType;

        private Long cutDayAmount;

        private Long amount;

        private Long cutDayPrincipal;

        private Long cutDayFee;

        private Long cutDayLateFee;

        private Long cutDayInterest;

        private Long calFeePrincipal;

        private Long cutDayCalFeePrincipal;

        private Date lastCalInterestDate;

        private Long leftPrincipal;

        private Long leftFee;

        private Long leftLateFee;

        private Long leftInterest;

        private Long leftAmount;

        private Long cutDayLeftPrincipal;

        private Long cutDayLeftFee;

        private Long cutDayLeftLateFee;

        private Long cutDayLeftInterest;

        private Long cutDayLeftAmount;

        private String compensationStatus;

        private Long leftCooperatorFee;

        private Long cutDayCooperatorFee;

        private Long cutDayLeftCooperatorFee;

        private Long leftSelfFee;

        private Long cutDaySelfFee;

        private Long cutDayLeftSelfFee;

        private Long calFeePrinciple;

        private Long cutDayCalFeePrinciple;

        private Date recordTime;

        private String day;

        private Date etlCrtTim;

        private Date etlUpdTim;
    }
}
