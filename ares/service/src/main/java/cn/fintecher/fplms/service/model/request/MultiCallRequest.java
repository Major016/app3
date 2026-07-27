package cn.fintecher.fplms.service.model.request;

import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author kounn
 * @date 2021/9/29
 * @Description 一键多呼后台调用亿讯接口请求对象
 */
@Data
public class MultiCallRequest {

    @ApiModelProperty(value = "任务名称")
    private String campaignName;

    @ApiModelProperty(value = "客户信息集合")
    private JSONArray customers;

    @ApiModelProperty(value = "外呼结果通知地址")
    private String notificationUrl;

    @ApiModelProperty(value = "转人工目标id")
    private String transferTargetId;

    @ApiModelProperty(value = "坐席工号")
    private String agentId;

    @ApiModelProperty(value = "外呼并发数量")
    private Integer concurrent;

}
