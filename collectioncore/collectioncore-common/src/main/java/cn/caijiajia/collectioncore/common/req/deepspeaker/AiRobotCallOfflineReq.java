package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 灰度请求参数（外呼场景）
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallGrayReq", description = "灰度请求")
public class AiRobotCallOfflineReq {
    @NotNull(message = "下线版本号不能为空")
    @ApiModelProperty("下线版本号")
    private Integer version;

    @NotNull(message = "下线机器人id不能为空")
    @ApiModelProperty("下线机器人id")
    private String aiRobotId;

    @NotNull(message = "灰度数据不能为空")
    @ApiModelProperty("机器人灰度比例调整数据")
    private List<AiRobotGray> aiRobotGrays;
    /**
     * 灰度上线
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AiRobotGray{

        @ApiModelProperty("状态")
        private Integer status;

        @ApiModelProperty("版本说明")
        private String description;

        @ApiModelProperty("版本")
        private Integer version;

        @ApiModelProperty("调整前比例")
        private String grayRatioBefore;

        @ApiModelProperty("调整后比例")
        private String grayRatioAfter;

    }

}
