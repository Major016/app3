package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class AmqueHistoryAddCallRecordRequest extends AddCallRecordRequest{

    @ApiModelProperty(value = "是否本人 1是 0否")
    private String isSelf;
}
