package cn.caijiajia.aresplus.dto.req.notary;

import cn.caijiajia.aresplus.dto.model.NotaryRepayPlantModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 诉讼生成还款计划请求类
 * @author liuyafei
 */
@Data
public class RepayPlantRequest extends NotaryRepayPlantModel {


    @ApiModelProperty("businessNo")
    private String businessNo;

    @ApiModelProperty("tenantCode")
    private String tenantCode;


}
