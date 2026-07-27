package cn.caijiajia.collectioncore.common.req.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 外呼机器人测试请求
 * 创建日期：2026/03/27
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallTestReq", description = "外呼机器人测试请求")
public class AiRobotCallTestReq {

    /**
     * 机器人id
     */
    @NotBlank(message = "机器人id不能为空")
    private String aiRobotId;

    /**
     * 机器人版本
     */
    @NotBlank(message = "机器人版本不能为空")
    private Integer version;

    /**
     * 主叫号码
     */
    @NotBlank(message = "主叫号码不能为空")
    private String callingNumber;

    /**
     * 被叫号码
     */
    @NotBlank(message = "被叫号码不能为空")
    private String mobile;

    /**
     * 线路前缀
     */
    @NotBlank(message = "线路前缀不能为空")
    private String phoneCircuitPrefix;

    /**
     * 用户信息参数
     */
    private Map<String, String> properties;
}
