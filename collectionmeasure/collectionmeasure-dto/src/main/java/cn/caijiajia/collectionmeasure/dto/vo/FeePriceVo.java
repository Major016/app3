package cn.caijiajia.collectionmeasure.dto.vo;

import lombok.Data;

import java.util.Date;

@Data
public class FeePriceVo {

    private String feeCode;

    private String price;

    private Date effectiveTime;

    private Date invainTime;

    private String createdBy;

    private String updatedBy;

    private Integer rowId;
}
