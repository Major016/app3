package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 银行卡请求
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "CardRequest", description = "银行卡请求")
public class CardRequest implements Serializable {
    private static final long serialVersionUID = -7347224206879342759L;
    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;
    @NotBlank(message = "银行卡Id不能为空")
    @ApiModelProperty("银行卡Id")
    private String cardId;
    @ApiModelProperty(value = "客户端IP", hidden = true)
    private String clientIp;
}
