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
public class KnowledgeCategoryItemVo {

    @ApiModelProperty("知识类型：QA / ATLAS")
    private String knowType;

    @ApiModelProperty("知识类型：问答知识点 / 知识导图 ")
    private String knowTypeName;

    @ApiModelProperty("该分类下知识点/导图数量")
    private Integer knowledgeCount;

    @ApiModelProperty("知识分类树")
    private List<KnowledgeCategoryTreeVo> categoryTree;
}