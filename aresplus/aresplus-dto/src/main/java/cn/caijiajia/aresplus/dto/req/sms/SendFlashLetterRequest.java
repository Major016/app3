package cn.caijiajia.aresplus.dto.req.sms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * SendFlashLetterRequest
 *
 * @author shijianpeng
 */
@Data
@ApiModel("闪信发送请求")
public class SendFlashLetterRequest implements Serializable {
    private static final long serialVersionUID = 3523304831708862766L;
    @ApiModelProperty(value = "拨打CallId", required = true)
    @NotBlank(message = "拨打CallId不能为空")
    private String callId;
    @ApiModelProperty(value = "联系人Id", required = true)
    @NotNull(message = "联系人Id不能为空")
    private Long contId;
    @ApiModelProperty(value = "闪信模板No", required = true)
    @NotBlank(message = "闪信模板No不能为空")
    private String flashLetterTemplateNo;
    @ApiModelProperty(value = "操作人Id", required = true)
    @NotNull(message = "操作人Id不能为空")
    private Long operatorId;
}