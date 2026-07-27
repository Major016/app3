package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author andone1024
 * @date 2022/7/5
 * description: 循环asr回调请求body
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CycleAsrDoneRequest", description = "Asr回调请求实体")
public class CycleAsrDoneRequest {

    @ApiModelProperty("状态码")
    private Integer code;

    @ApiModelProperty("状态码对应描述")
    private String message;

    @NotNull(message = "status is null")
    @ApiModelProperty("录音是否识别成功")
    private Boolean status;

    @NotNull(message = "source_id is null")
    @ApiModelProperty("质检流水号")
    private String source_id;

    @ApiModelProperty("录音更新时间")
    private String update_time;


}
