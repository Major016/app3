package cn.caijiajia.textengine.acl.resp.kbcore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 知识资源项
 *
 * @author ouguobao
 * @date 2026/02/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("知识资源项")
public class KnowledgeResourceItem {

    @ApiModelProperty("资源编码（know_point_code）")
    private String resourceCode;

    @ApiModelProperty("资源类型（know_type）")
    private String resourceType;

    @ApiModelProperty("标题（know_point_title）")
    private String title;

    @ApiModelProperty("内容（content）")
    private String content;

    @ApiModelProperty("业务线（tenant）")
    private String tenant;

    @ApiModelProperty("关联意图编码（话术场景，ref_intent_code）")
    private String intentCode;

    @ApiModelProperty("业务类型（话术场景，business_type）")
    private String businessType;

    @ApiModelProperty("状态（status）")
    private Integer status;

    @ApiModelProperty("扩展属性")
    private Map<String, Object> attributes;

    @ApiModelProperty("创建人（created_by）")
    private String createdBy;

    @ApiModelProperty("更新人（updated_by）")
    private String updatedBy;

    @ApiModelProperty("创建时间（created_at）")
    private Date createdAt;

    @ApiModelProperty("更新时间（updated_at）")
    private Date updatedAt;
}