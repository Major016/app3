package cn.caijiajia.collectionmeasure.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierByFeeCodeResp {

    private String supplierCode;

    private String supplierShortName;

    private String priceMode;

    private String valuationDimension;

    private String billingMode;

    private String price;

    private String feeName;

}
