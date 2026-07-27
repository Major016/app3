package cn.caijiajia.aibotengine.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Title: 话术项
 * Description: 用于存储在版本表scripts字段的JSON数组元素
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("话术项")
public class ScriptItem {

    /**
     * 话术业务主键（全局唯一，格式：SCRIPT_yyyyMMddHHmmss_随机6位）
     */
    @ApiModelProperty(value = "话术业务主键", required = true)
    @NotBlank(message = "话术编码不能为空")
    private String scriptCode;

    /**
     * 话术内容（富文本格式），最多5000字符
     */
    @ApiModelProperty(value = "话术内容", required = true)
    @NotBlank(message = "话术内容不能为空")
    private String content;

    /**
     * 排序序号（决定回复顺序）
     */
    @ApiModelProperty(value = "排序序号", required = true)
    @NotNull(message = "排序序号不能为空")
    private Integer sortOrder;
}
