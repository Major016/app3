package cn.caijiajia.aresplus.dto.req.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 诉讼发送短信请求类
 * @author liuyafei
 */
@Data
public class SendSmsReq {


    @ApiModelProperty(value = "业务编号")
    private String businessNo;


}
