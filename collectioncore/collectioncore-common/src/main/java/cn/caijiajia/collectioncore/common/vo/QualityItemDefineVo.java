package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wdy
 * @date 2022-02-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityItemDefineVo{

    @ApiModelProperty("质检项编码")
    private String qualityItemCode;

    @ApiModelProperty("质检项名称")
    private String qualityItemName;

    @ApiModelProperty("关联页面编码")
    private String unionPageCode;
}
