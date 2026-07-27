package cn.caijiajia.collectioncore.common.vo.airobot.text;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识点搜索结果项 VO（底部标签选择弹窗用）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "知识点搜索结果项")
public class KnowledgeSearchItemVo {

    @ApiModelProperty("知识内容ID（知识点/导图/多轮ID）")
    private String refId;

    @ApiModelProperty("知识内容类型：QA / MAP / DIALOG")
    private String refType;

    @ApiModelProperty("知识内容名称（标准问/导图名称/多轮名称）")
    private String refName;

    @ApiModelProperty("知识内容qa_id")
    private String refQaId;

    @ApiModelProperty("所属分类名称")
    private String categoryName;
}