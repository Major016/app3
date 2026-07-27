package cn.caijiajia.textengine.common.resp.inner;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人关系返回信息
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RobotRelationResp", description = "机器人关系返回信息")
public class RobotRelationResp {


    /**
     * 展示值
     */
    @ApiModelProperty(value = "展示值")
    private String label;

    /**
     * 真实值
     */
    @ApiModelProperty(value = "真实值")
    private String value;

    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private String desc;

    /**
     * 是否有意图
     */
    @ApiModelProperty("是否含有意图")
    private String isIntention;

}
