package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author wangdayong
 */
@Data
public class SuppliersReq {

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
}
