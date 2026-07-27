package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 9:58
 */
@Data
public class IdRequest {
    @ApiModelProperty("数据id")
    private Long id;
    @ApiModelProperty("拨打CallId")
    private String callId;
}
