package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wangdayong
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReconciliationFrequencyResp {

    private String feeCode;

    private String feeName;

    private String supplierCode;

    private String supplierShortName;

}
