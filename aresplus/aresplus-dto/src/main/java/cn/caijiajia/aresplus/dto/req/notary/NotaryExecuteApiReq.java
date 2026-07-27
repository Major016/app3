package cn.caijiajia.aresplus.dto.req.notary;

import cn.caijiajia.aresplus.dto.model.NotaryOverdueAmountModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 诉讼执行请求类
 * @author liuyafei
 */
@Data
public class NotaryExecuteApiReq extends NotaryOverdueAmountModel {


    @ApiModelProperty(value = "业务流水号")
    private String businessNo;

    @ApiModelProperty(value = "操作人")
    private Long operId;

    @ApiModelProperty(value = "是否继续执行")
    private String isContinued;
}
