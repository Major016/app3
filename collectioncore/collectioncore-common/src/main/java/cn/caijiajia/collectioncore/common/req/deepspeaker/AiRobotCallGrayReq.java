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
public class AiRobotCallGrayReq {

    @NotNull(message = "灰度数据不能为空")
    @ApiModelProperty(value = "灰度数据")
    private AiRobotGrayReleaseReq grayReleaseReq;

}
