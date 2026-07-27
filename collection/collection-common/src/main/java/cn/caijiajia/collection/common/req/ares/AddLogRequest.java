package cn.caijiajia.collection.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddLogRequest {

    @ApiModelProperty("日志内容")
    private String content;

}
