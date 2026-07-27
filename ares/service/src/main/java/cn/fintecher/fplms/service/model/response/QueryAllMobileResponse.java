package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.CardModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 获取所有的工作手机设备号
 *
 * @author duanchengmin
 */
@Data
public class QueryAllMobileResponse  {
    @ApiModelProperty("响应码，200成功，其他失败")
    private int code;

    @ApiModelProperty("消息")
    private String msg;

    @ApiModelProperty("工作手机设备信息")
    private List<String> deviceIds;

    public QueryAllMobileResponse(int code, String msg, List<String> deviceIds) {
        this.code = code;
        this.msg = msg;
        this.deviceIds = deviceIds;
    }
}
