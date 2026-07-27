package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 取数来源下拉项
 * @author codex
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FetchValueSourceResp", description = "取数来源下拉项")
public class FetchValueSourceResp {

    @ApiModelProperty("取数来源编码")
    private Integer code;

    @ApiModelProperty("取数来源值")
    private String value;

    @ApiModelProperty("取数来源展示名称")
    private String label;
}
