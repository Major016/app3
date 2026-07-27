package cn.fintecher.fplms.common.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 消息队列发送请求对象
 * @Date: 10:15 2020/12/21
 */

@Data
public class FMQRequest {
    @ApiModelProperty(value = "消息主题")
    private String topic;

    @ApiModelProperty(value = "消息体")
    private List<String> message;

    @ApiModelProperty(value = "不知道有什么用")
    private String businessId;
}
