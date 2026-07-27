package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 机器人相关配置信息
 * 创建日期：2026/03/30
 * 作者：pf
 */

@ApiModel(value = "AiRobotConfigsOptionsResp", description = "机器人相关配置信息")
public class AiRobotConfigsOptionsResp {
    /**
     * 对话模型展示名称
     */
    @ApiModelProperty("对话模型展示名称")
    private String label;
    /**
     * 对话模型值
     */
    @ApiModelProperty("对话模型值")
    private String value;
    /**
     * 对话模型描述
     */
    @ApiModelProperty("对话模型描述")
    private String desc;

    /**
     * 是否有意图
     */
    @ApiModelProperty("是否含有意图")
    private String isIntention;


    /**
     * 默认构造函数
     */
    public AiRobotConfigsOptionsResp() {
    }

    /**
     * key name构造函数
     * @param value 业务线key
     * @param label 展示名称
     */
    public AiRobotConfigsOptionsResp(String label, String value) {
        this.label = label;
        this.value = value;
    }


    /**
     * key name desc构造函数
     * @param value 业务线key
     * @param label 展示名称
     * @param desc 业务线描述
     */
    public AiRobotConfigsOptionsResp(String value, String label, String desc) {
        this.value = value;
        this.desc = desc;
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }


    public String getIsIntention() {
        return isIntention;
    }

    public void setIsIntention(String isIntention) {
        this.isIntention = isIntention;
    }

}
