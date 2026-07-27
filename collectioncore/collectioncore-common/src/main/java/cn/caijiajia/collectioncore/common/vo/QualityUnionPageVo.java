package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 质检关联页面VO
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-09 15:23
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityUnionPageVo {


    @ApiModelProperty("关联页面编码")
    private String unionPageCode;

    @ApiModelProperty("关联页面名称")
    private String unionName;

    @ApiModelProperty("关联页面参数:唯一字段")
    private String unionIdentity;

    @ApiModelProperty("关联页面URL前缀")
    private String urlPrefix;
}
