package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierShortNameResp {

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商全称")
    private String supplierFullName;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("供应商类型")
    private List<SupplierTypeResp> supplierTypes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierTypeResp{
        @ApiModelProperty("供应商类型code")
        private String label;

        @ApiModelProperty("供应商类型名称")
        private String value;
    }
}
