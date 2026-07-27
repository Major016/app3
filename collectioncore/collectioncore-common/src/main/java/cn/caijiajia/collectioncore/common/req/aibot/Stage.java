package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分段配置
 * 创建日期：2026/03/26
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "Stage", description = "分段配置")
public class Stage {

    /**
     * 分段
     */
    private String stage;

    /**
     * 分段类别
     */
    private String stageType;

    /**
     * 分段提示词
     */
    private String stageDesc;

}
