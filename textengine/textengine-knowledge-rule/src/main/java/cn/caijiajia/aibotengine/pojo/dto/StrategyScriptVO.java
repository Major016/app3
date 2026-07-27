package cn.caijiajia.aibotengine.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Title: 策略话术VO
 * Description: 策略话术视图对象，用于文本机器人查询接口返回
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "策略话术视图对象")
public class StrategyScriptVO {
    /**
     * 业务主键:话术编码
     */
    @ApiModelProperty(value = "业务主键:话术编码")
    private String scriptCode;

    /**
     * 话术内容(富文本格式)
     */
    @ApiModelProperty(value = "话术内容(富文本格式)")
    private String content;

    /**
     * 排序序号(决定回复顺序)
     */
    @ApiModelProperty(value = "排序序号(决定回复顺序)")
    private Integer sortOrder;
}
