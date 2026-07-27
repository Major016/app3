package cn.caijiajia.aibotengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 八斗API调用sdk动作请求实体
 *
 * @author liuxiang
 * @date 2021/11/17 16:06
 * @description 八斗API调用sdk动作请求实体
 */
@Data
public class BaDouApiInvokeSdkReq {

    @ApiModelProperty("交互模块id")
    private String apiId;

    @ApiModelProperty("api对应的请求参数")
    private Map<String,String> apiRequestParams;

    @ApiModelProperty("经营计划流程编号")
    private String bizKey;

    @ApiModelProperty("经营计划流程版本")
    private String versionNo;

    @ApiModelProperty("多轮空跑标记")
    private Boolean dryRunEnabled;

    @ApiModelProperty("八斗聊天id")
    private String badouChatId;




}
