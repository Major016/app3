package cn.caijiajia.aresplus.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallAssistInfo {

    @ApiModelProperty("坐席辅助token")
    private String assistToken;

    @ApiModelProperty("是否初始化init信息")
    private boolean initVisible;

    @ApiModelProperty("会话结束是否显示sdk信息")
    private boolean stopVisible;

    @ApiModelProperty("是否需要缓存")
    private boolean cacheLogin;

    @ApiModelProperty("是否实时坐席辅助")
    private boolean onlyUseKnowledgebase;

    @ApiModelProperty("失败的时候返回信息")
    private String message;
}
