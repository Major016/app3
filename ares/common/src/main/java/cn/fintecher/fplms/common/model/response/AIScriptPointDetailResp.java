package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI剧本详情响应(返回指定压力点的完整script)
 *
 * @author liuyafei
 * @date 2025/11/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIScriptPointDetailResp {

    /**
     * 客户uid
     */
    @ApiModelProperty(value = "客户uid")
    private String uid;

    /**
     * 业务来源
     */
    @ApiModelProperty(value = "业务来源")
    private String source;

    /**
     * 压力点说明
     */
    @ApiModelProperty(value = "压力点说明")
    private String point;

    /**
     * 完整话术列表
     */
    @ApiModelProperty(value = "完整话术列表")
    private List<String> scripts;
}