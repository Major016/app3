package cn.caijiajia.textengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 枚举选项响应。
 * <p>
 * 用于前端枚举字典展示，包含 value、label 以及样式属性（color、bg、iconColor 等）。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "EnumOptionResp", description = "枚举选项响应")
public class EnumOptionResp {

    @ApiModelProperty(value = "枚举值", example = "DRAFT")
    private String value;

    @ApiModelProperty(value = "显示标签", example = "草稿")
    private String label;

    @ApiModelProperty(value = "前景色（十六进制）", example = "#1677ff")
    private String color;

    @ApiModelProperty(value = "背景色（十六进制或 rgba）", example = "#1677ff15")
    private String bg;

    @ApiModelProperty(value = "图标颜色（十六进制）", example = "#1677ff")
    private String iconColor;

    @ApiModelProperty(value = "是否虚线", example = "true")
    private Boolean dashed;

    @ApiModelProperty(value = "虚线样式（SVG stroke-dasharray）", example = "6 3")
    private String dashPattern;

    @ApiModelProperty(value = "命中高亮色", example = "#845ef7")
    private String hitColor;
}
