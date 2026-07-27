package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class PorecastNotifyRequest {


    @ApiModelProperty(value = "唯一id")
    private String id;

    @ApiModelProperty(value = "状态:true、false")
    private String status;

    @ApiModelProperty(value = "结果")
    private String result;


}
