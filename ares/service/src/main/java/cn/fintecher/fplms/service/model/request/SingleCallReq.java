package cn.fintecher.fplms.service.model.request;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 点呼请求
 *
 * @ClassName SingleCallReq
 * @Author liuyafei
 * @Date 2025/6/30 20:05
 * @Version 1.0
 */
@Data
public class SingleCallReq {

    @NotBlank(message = "会话id不能为空")
    @ApiModelProperty(value = "当前会话Id")
    private String bizCallId;

    @ApiModelProperty(value = "业务场景码")
    private String businessCode;

    @ApiModelProperty(value = "案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人ID")
    private Long contId;

    @ApiModelProperty(value = "外显号码")
    private String callingNumber;

    @NotBlank(message = "虚拟号码不能为空")
    @ApiModelProperty(value = "虚拟号码")
    private String virtualCode;
    @ApiModelProperty(value = "随路数据")
    private JSONObject userData;

    @NotBlank(message = "heccSessionId不能为空")
    @ApiModelProperty(value = "heccSessionId")
    private String sessionId;

    @NotBlank(message = "线路前缀不能为空")
    @ApiModelProperty(value = "线路前缀")
    private String circuitPrefix;



}
