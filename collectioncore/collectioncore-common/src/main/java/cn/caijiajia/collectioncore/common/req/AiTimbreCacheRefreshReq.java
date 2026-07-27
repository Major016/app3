package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * 文件名：AiTimbreCacheRefreshReq
 * 创建日期：2025/6/13
 * 作者：wangtianqi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreCacheRefreshReq", description = "AI音色缓存刷新请求")
public class AiTimbreCacheRefreshReq {

    @ApiModelProperty(value = "音色key")
    @NotEmpty(message = "音色key不能为空")
    private String timbreKey;

    @ApiModelProperty(value = "缓存文本")
    @NotEmpty(message = "缓存文本不能为空")
    private String cacheText;
}