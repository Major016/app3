package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ai查询相似度
 */
@Data
public class ViewSimilarityResp {

    @ApiModelProperty(value = "用户id")
    private String uid;

    @ApiModelProperty(value = "相似度")
    private BigDecimal similarity;

    @ApiModelProperty(value = "相似度查询记录表加密后的id")
    private String id;
}
