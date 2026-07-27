package cn.caijiajia.aibotengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 收集单词 SDK Req
 *
 * @author liuxiang
 * @date 2021/11/17 16:06
 */
@Data
public class CollectWordSdkReq {

    @ApiModelProperty("交互模块id")
    private Long moduleId;


    @ApiModelProperty("经营计划流程编号")
    private String bizKey;

    @ApiModelProperty("经营计划流程版本")
    private String versionNo;

}
