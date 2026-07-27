package cn.caijiajia.aresplus.dto.resp.notary;

import cn.caijiajia.aresplus.dto.model.NotaryOrderModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 公证订单信息返回类
 * @author liuyafei
 */
@Data
public class NotaryOrderInfoResponse extends NotaryOrderModel {



    @ApiModelProperty(value = "业务模式")
    private String businessMode;




}
