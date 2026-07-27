package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 底部标签排序请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "底部标签排序请求")
public class BottomTagSortReq {

    @NotEmpty(message = "排序列表不能为空")
    @ApiModelProperty(value = "调整后的完整 id 有序列表，后端按此顺序批量更新 sort_order", required = true)
    private List<Long> ids;
}