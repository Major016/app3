package cn.caijiajia.collection.form.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 短信统计响应
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "SmsCountResp", description = "短信统计响应")
public class SmsCountResp implements Serializable {
    private static final long serialVersionUID = -5971228599077930748L;
    @ApiModelProperty("短信Count")
    private Long smsCount;
}
