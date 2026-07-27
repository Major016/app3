package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityItemDefineResp", description = "质检单列表搜索下拉列表响应")
public class QualityOrderInfoQueryVo{

    @ApiModelProperty("责任人下拉列表")
    private List<LiableStaffNameVo> liableStaffNames;

    @ApiModelProperty("违规分类列表")
    private List<QualityIllegalClassifyVo> classifyVoList;

    @ApiModelProperty("质检项列表")
    private List<QualityItemDefineVo> itemDefines;
}
