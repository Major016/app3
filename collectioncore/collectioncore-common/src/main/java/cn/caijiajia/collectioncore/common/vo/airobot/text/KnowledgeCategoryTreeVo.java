package cn.caijiajia.collectioncore.common.vo.airobot.text;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 知识分类条目 VO（含当前机器人的勾选状态）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "知识分类条目")
public class KnowledgeCategoryTreeVo {

    @ApiModelProperty("分类ID（来自 kbcore）")
    private String categoryId;

    @ApiModelProperty("BD分类ID")
    private String bdCategoryId;

    @ApiModelProperty("分类名称")
    private String categoryName;

    @ApiModelProperty("所有子节点数量")
    private Integer childrenCount;

    private List<KnowledgeCategoryTreeVo> children;
}