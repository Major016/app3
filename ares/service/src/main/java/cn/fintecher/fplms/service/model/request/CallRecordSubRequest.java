package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 获取电话流水列表 入参
 *
 * @author shijianpeng
 */
@Data
public class CallRecordSubRequest {
    @ApiModelProperty("电话流水ID")
    private String callId;
    @ApiModelProperty("亿讯外呼唯一标识")
    private String connId;
}
