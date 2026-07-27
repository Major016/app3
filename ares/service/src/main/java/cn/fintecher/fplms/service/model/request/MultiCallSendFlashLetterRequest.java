package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 一键多呼闪信发送请求
 *
 * @author shijianpeng
 */
@Data
@ApiModel("一键多呼闪信发送请求")
public class MultiCallSendFlashLetterRequest {
    @ApiModelProperty(notes = "拨打CallId", required = true)
    @NotBlank(message = "拨打CallId不能为空")
    private String callId;
}
