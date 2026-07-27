package cn.caijiajia.collectioncore.common.vo;

import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人知识配置 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "机器人知识配置")
public class KnowledgeConfigVo {

    @ApiModelProperty("问答知识点分类列表（含勾选状态）")
    private List<KnowledgeCategoryItemVo> qaCategories;

    @ApiModelProperty("知识导图分类列表（含勾选状态）")
    private List<KnowledgeCategoryItemVo> mapCategories;
}