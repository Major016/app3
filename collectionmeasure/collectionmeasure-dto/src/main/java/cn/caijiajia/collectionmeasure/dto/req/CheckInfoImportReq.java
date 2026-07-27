package cn.caijiajia.collectionmeasure.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wangdayong
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckInfoImportReq{

    private String bizId;

    private String feeCode;

    private String checkCode;

    private String batchNo;

    private String checkAmount;

    private String price;

    private String businessNo;

    private Date businessTime;

    private Integer status;

    private String createdBy;

    private String updatedBy;

    private String bizScene;

    private String uid;

    private String staffName;

    private String supplierName;

    private String feeTypeName;

    private String chargingCount;

    private String chargingAmount;

    private String extraFee;

    private String commissionRate;

    private String queue;
}
