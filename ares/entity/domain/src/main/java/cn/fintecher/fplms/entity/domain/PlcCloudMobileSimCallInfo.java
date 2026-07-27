package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: wangtianqi
 * @Date: 2024/11/27 17:49
 * @Project: ares
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlcCloudMobileSimCallInfo implements Serializable {

    private static final long serialVersionUID = -5598893645259844181L;

    @ApiModelProperty("呼叫id")
    private String callId;

    @ApiModelProperty("外显号码")
    private String callingNumber;

    @ApiModelProperty("前缀+虚拟号")
    private String virtualCode;

    @ApiModelProperty("业务code")
    private String businessCode;



}
