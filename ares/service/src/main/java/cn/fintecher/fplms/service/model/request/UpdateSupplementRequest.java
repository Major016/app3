package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSupplementRequest {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("唯一流水号")
    private String bizSerial;

    @ApiModelProperty("文本内容")
    private String supplementInfo;


}
