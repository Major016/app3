package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author andone1024
 * @date 2022/3/31
 * description: 质检完成（AI或人工）回调请求实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityDoneRequest", description = "质检完成回调请求实体")
public class QualityDoneRequest {
    @NotNull(message = "event_type is null")
    @ApiModelProperty("事件类型")
    private String event_type;

    @ApiModelProperty("回调时间")
    private Date create_time;

    @ApiModelProperty("描述")
    private String summary;

    @Valid
    @NotNull(message = "data is null")
    @ApiModelProperty("数据")
    private QualityData data;

    @Data
    public static class QualityData {
        @NotNull(message = "checklist_id is null")
        @ApiModelProperty("循环质检单单号")
        private String checklist_id;

        @NotNull(message = "source_id is null")
        @ApiModelProperty("流水号")
        private String source_id;

        @ApiModelProperty("流水号")
        private String source_type;

    }


}
