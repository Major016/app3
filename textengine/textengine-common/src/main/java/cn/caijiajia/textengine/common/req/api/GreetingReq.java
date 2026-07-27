package cn.caijiajia.textengine.common.req.api;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 开场白请求信息
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "GreetingReq", description = "开场白请求信息")
public class GreetingReq {

    /**
     * uid
     */
    @ApiModelProperty("uid")
    private String uid;


    /**
     * 机器人角色特点 - 职业
     */
    @ApiModelProperty("机器人角色特点 - 职业")
    private String occupation;


    /**
     * 场景
     */
    @ApiModelProperty("场景")
    @NotBlank(message = "场景不能为空")
    private String scene;

    /**
     * 业务类型
     */
    @ApiModelProperty("业务类型")
    @NotBlank(message = "业务类型不能为空")
    private String queue;

    /**
     * 历史沟通结果，jsonList
     */
    @ApiModelProperty("历史沟通结果")
    private String historyCommunication;

    /**
     * JSON
     * 客户信息
     */
    @ApiModelProperty("客户信息")
    @NotBlank(message = "客户信息不能为空")
    private String customerInformation;

    /**
     * api
     */
    @ApiModelProperty("api")
    private String isApi;

    /**
     * 开场白uuid
     */
    @ApiModelProperty("开场白uuid")
    @NotBlank(message = "开场白uuid不能为空")
    private String greetingUid;

    /**
     * 机器人与模型的关系id
     */
    @ApiModelProperty("机器人与模型的关系id")
    @NotBlank(message = "机器人与模型的关系id不能为空")
    private String llmId;

}
