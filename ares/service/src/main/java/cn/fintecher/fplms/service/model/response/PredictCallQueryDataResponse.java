package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 观远
 * @Date 2021/11/27 15:49
 **/
@Data
public class PredictCallQueryDataResponse {

    @ApiModelProperty("状态")
    private String resultCode;

    @ApiModelProperty("返回信息描述")
    private String message;

    @ApiModelProperty("返回信息描述")
    private List<PredictCallQueryDetail> result;
}
