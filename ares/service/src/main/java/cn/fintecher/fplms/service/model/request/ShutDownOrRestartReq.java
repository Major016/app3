package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/11 11:31
 */
@Data
public class ShutDownOrRestartReq {

    @ApiModelProperty("操作类型,关机：SHUTDOWN，重启：RESTART")
    private String workPhoneOpType;

    @ApiModelProperty("申请原因")
    private String reason;

    @ApiModelProperty("工作手机号")
    private String workPhoneNumber;
}
