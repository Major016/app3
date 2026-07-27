package cn.caijiajia.aibotengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 内容筛选sdk动作请求实体
 *
 * @author liuxiang
 * @date 2021/11/17 16:06
 * @description 内容筛选sdk动作请求实体
 */
@Data
public class InfoConfirmSdkReq {

    @ApiModelProperty("交互模块id")
    private Long moduleId;

    @ApiModelProperty("富文本中的占位符对应的请求参数")
    private Map<String,Object> placeholdersParams;

    @ApiModelProperty("经营计划流程编号")
    private String bizKey;

    @ApiModelProperty("经营计划流程版本")
    private String versionNo;
}
