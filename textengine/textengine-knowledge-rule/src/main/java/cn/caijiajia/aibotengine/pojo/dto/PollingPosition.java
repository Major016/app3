package cn.caijiajia.aibotengine.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Title: 话术轮询位置VO
 * Description: 用于存储用户在特定ACD策略下的话术轮询位置信息
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "话术轮询位置视图对象")
public class PollingPosition {
    /**
     * 会话ID
     */
    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    /**
     * ACD编码
     */
    @ApiModelProperty(value = "ACD编码")
    private String acdCode;

    /**
     * 当前轮询位置索引(从0开始)
     */
    @ApiModelProperty(value = "当前轮询位置索引(从0开始)")
    private Integer currentIndex;

    /**
     * 话术总数
     */
    @ApiModelProperty(value = "话术总数")
    private Integer totalScripts;

    /**
     * 最后返回的话术编码
     */
    @ApiModelProperty(value = "最后返回的话术编码")
    private String lastScriptCode;

    /**
     * 累计轮询次数
     */
    @ApiModelProperty(value = "累计轮询次数")
    private Long pollingCount;

    /**
     * 最后更新时间戳(毫秒)
     */
    @ApiModelProperty(value = "最后更新时间戳(毫秒)")
    private Long lastUpdatedTime;
}
