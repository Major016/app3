package cn.fintecher.fplms.common.model.response;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI剧本是否有新数据的响应(不包含scriptContent)
 *
 * @author liuyafei
 * @date 2025/11/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIScriptStatusResp {

    /**
     * 状态：NULL或空表示无推荐剧本，Y表示有新剧本数据，N表示老数据
     */
    @ApiModelProperty(value = "状态: NULL或空表示无推荐剧本，Y表示有新剧本数据，N表示老数据")
    private String status;

}