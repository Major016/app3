package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author andone1024
 * @date 2022/3/31
 * description: 人工质检完成回调请求实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ManualQualityDoneRequest", description = "人工质检完成回调请求实体")
public class ManualQualityDoneRequest {
    @NotNull
    @ApiModelProperty("质检流水号")
    private String source_id;

    @NotNull
    @ApiModelProperty("质检确认时间")
    private Date verify_time;

    @NotNull
    @ApiModelProperty("质检人id")
    private String staff_id;

    @NotNull
    @ApiModelProperty("质检人姓名")
    private String staff_name;

}
