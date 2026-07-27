package cn.caijiajia.aibotengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 内容选择SDK要求
 *
 * @author liuxiang
 * @date 2021/11/17 16:06
 */
@Data
public class ContentSelectSdkReq {

    @ApiModelProperty("交互模块id")
    private Long moduleId;

    @ApiModelProperty("api对应的请求参数")
    private Map<String, String> apiRequestParams;

    @ApiModelProperty("经营计划流程编号")
    private String bizKey;

    @ApiModelProperty("经营计划流程版本")
    private String versionNo;

    @ApiModelProperty("多轮空跑标记")
    private Boolean dryRunEnabled;

    @ApiModelProperty("八斗聊天id")
    private String badouChatId;




}
