package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 外呼机器人测试获取对话文本请求参数
 * 创建日期：2026/03/27
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallTestReq", description = "外呼机器人测试获取对话文本")
public class AiRobotCallTestTextReq {

    /**
     * 機器人版本主键id
     */
    private Long robotVersionId;

    /**
     * 通话id
     * 不传默认是历史最新的一次通话
     * 历史的需要传当前展示的通话id 根据id查上一条的通话记录
     */
    @ApiModelProperty("通话id")
    private Long id;

}
